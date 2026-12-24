package de.joernott.c0denet.gametest;

import de.joernott.c0de.blockentity.TriggerBlockEntity;
import de.joernott.c0de.content.C0deBlocks;
import de.joernott.c0de.content.C0deItems;
import de.joernott.c0de.dimension.C0deDimension;
import de.joernott.c0de.item.ValueItem;
import de.joernott.c0de.library.ModLibraries;
import de.joernott.c0de.sheet.SheetValidation;
import de.joernott.c0denet.core.http.NetError;
import de.joernott.c0denet.library.MailLibrary;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * GameTests of c0de_net/mail (tasks 8.6 to 8.8): the library is registered, and a program gets the errors of a blocked
 * port and of a mail server that can't be reached, and it sends a message to a mail server in the test (task 10.2).
 * The calls go through the stand-in for the client ({@link LocalClients}), so Angus Mail runs in the game. Reading
 * mail is tested against GreenMail in core and runner.
 */
public final class MailTests {
    private MailTests() {}

    private static final String MAIL = """
            PROGRAM postbox
            NOOP
            INCLUDE c0de_net/mail
            NOOP
            FUNCTION run
                RESULT blocked INTEGER
                RESULT unreachable INTEGER
                RESULT unselected INTEGER
            BEGIN
                VARIABLE problem ERROR
                VARIABLE smtp STRUCT c0de_net/mail/SMTP_SERVER
                VARIABLE imap STRUCT c0de_net/mail/IMAP_SERVER
                ASSIGN smtp.server "127.0.0.1" ;
                ASSIGN smtp.port 25 ;
                ASSIGN smtp.from "steve@example.com" ;
                CALL c0de_net/mail/SMTP_SEND problem
                    PARAMETER server smtp ;
                    PARAMETER to "alex@example.com" ;
                ASSIGN blocked problem.code ;
                ASSIGN imap.server "127.0.0.1" ;
                ASSIGN imap.port 1 ;
                ASSIGN imap.security "none" ;
                ASSIGN imap.user "steve" ;
                ASSIGN imap.timeout 5 ;
                CALL c0de_net/mail/IMAP_LIST problem
                    PARAMETER server imap ;
                ASSIGN unreachable problem.code ;
                CALL c0de_net/mail/IMAP_EXPUNGE problem
                    PARAMETER server imap ;
                ASSIGN unselected problem.code ;
            END FUNCTION
            """;

    private static final String COURIER = """
            PROGRAM courier
            NOOP
            INCLUDE c0de_net/mail
            NOOP
            FUNCTION run
                PARAMETER port INTEGER
                RESULT sent INTEGER
                RESULT why STRING
            BEGIN
                VARIABLE problem ERROR
                VARIABLE smtp STRUCT c0de_net/mail/SMTP_SERVER
                ASSIGN smtp.server "127.0.0.1" ;
                ASSIGN smtp.port port ;
                ASSIGN smtp.security "none" ;
                ASSIGN smtp.from "steve@example.com" ;
                CALL c0de_net/mail/SMTP_SEND problem
                    PARAMETER server smtp ;
                    PARAMETER to "alex@example.com" ;
                    PARAMETER subject "The door" ;
                    PARAMETER text "The door is open." ;
                ASSIGN sent problem.code ;
                ASSIGN why problem.message ;
            END FUNCTION
            """;

    /**
     * A mail server for one message: it speaks as much SMTP as Angus Mail needs to send a message without
     * encryption and login, and keeps the message.
     */
    private static final class SmtpSink implements AutoCloseable {
        private final ServerSocket socket;
        private final CompletableFuture<String> message = new CompletableFuture<>();

        SmtpSink() throws IOException {
            // The programs connect to 127.0.0.1; the loopback address of Java may be ::1 (NeoForge prefers IPv6)
            socket = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"));
            Thread thread = new Thread(this::serve, "c0de net test smtp");
            thread.setDaemon(true);
            thread.start();
        }

        int port() {
            return socket.getLocalPort();
        }

        /** The message with its headers, or empty if none arrived. */
        String message() {
            return message.getNow("");
        }

        private void serve() {
            try (Socket client = socket.accept();
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                    Writer out = new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8)) {
                reply(out, "220 localhost ESMTP");
                for (String line = in.readLine(); line != null; line = in.readLine()) {
                    String command = line.toUpperCase(Locale.ROOT);
                    if (command.startsWith("DATA")) {
                        reply(out, "354 go ahead");
                        StringBuilder data = new StringBuilder();
                        for (String text = in.readLine(); text != null && !text.equals("."); text = in.readLine()) {
                            data.append(text).append('\n');
                        }
                        message.complete(data.toString());
                        reply(out, "250 ok");
                    } else if (command.startsWith("QUIT")) {
                        reply(out, "221 bye");
                        break;
                    } else {
                        // EHLO, MAIL FROM, RCPT TO
                        reply(out, "250 ok");
                    }
                }
            } catch (IOException e) {
                message.completeExceptionally(e);
            }
        }

        private static void reply(Writer out, String line) throws IOException {
            out.write(line + "\r\n");
            out.flush();
        }

        @Override
        public void close() {
            try {
                socket.close();
            } catch (IOException e) {
                // Closed anyway
            }
        }
    }

    /**
     * A program sends a message, which arrives at a mail server in the test: the mail libraries are loaded from the
     * files of the mod and find their protocols and the handler of plain text (task 10.2).
     */
    public static void programsSendMail(GameTestHelper helper) {
        ServerLevel c0de = helper.getLevel().getServer().getLevel(C0deDimension.LEVEL);
        SheetBuilder sheet = new SheetBuilder(c0de, 603).place(COURIER);
        SheetValidation.validate(c0de, 603);
        LocalClients.install();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        LocalClients.add(player.getUUID());
        SmtpSink server;
        try {
            server = new SmtpSink();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        helper.setBlock(BlockPos.ZERO, C0deBlocks.TRIGGER_BLOCK.get());
        TriggerBlockEntity trigger = (TriggerBlockEntity) TestCompat.blockEntity(helper, BlockPos.ZERO);
        trigger.configure(player, "courier", "run", 20);
        trigger.input().setItem(0, HttpTests.variable("port", "INTEGER", String.valueOf(server.port())));
        for (int i = 1; i < 3; i++) {
            trigger.input().setItem(i, new ItemStack(C0deItems.VARIABLE_ITEM.get()));
        }
        trigger.start();
        helper.assertTrue(trigger.isRunning(), "The process didn't start: " + trigger.status());
        TestCompat.await(helper, () -> !trigger.isRunning(), () -> {
            try {
                helper.assertTrue(!trigger.isRunning(), "The process is still running; the server got: " + server.message());
                helper.assertTrue(trigger.exitCode() == 0, "Exit code " + trigger.exitCode() + " " + trigger.error());
                Map<String, String> results = HttpTests.results(trigger);
                helper.assertTrue("0".equals(results.get("sent")), "The message wasn't sent: " + results);
                String message = server.message();
                boolean arrived = message.contains("Subject: The door")
                        && message.contains("To: alex@example.com")
                        && message.contains("The door is open.");
                helper.assertTrue(arrived, "The message that arrived is: " + message);
            } finally {
                server.close();
                LocalClients.remove(player.getUUID());
                sheet.clear();
                SheetValidation.validate(c0de, 603);
            }
            helper.succeed();
        });
    }

    /** The library c0de_net/mail is registered with c0de. */
    public static void libraryIsRegistered(GameTestHelper helper) {
        helper.assertTrue(
                ModLibraries.registry().find(MailLibrary.NAME).isPresent(),
                "The library " + MailLibrary.NAME + " is not registered");
        helper.succeed();
    }

    /**
     * A program gets PERMISSION_DENIED for port 25, REQUEST_FAILED for a server that can't be reached and
     * INVALID_ARGUMENT for IMAP_EXPUNGE without a selected folder.
     */
    public static void programsGetMailErrors(GameTestHelper helper) {
        ServerLevel c0de = helper.getLevel().getServer().getLevel(C0deDimension.LEVEL);
        SheetBuilder sheet = new SheetBuilder(c0de, 602).place(MAIL);
        SheetValidation.validate(c0de, 602);
        LocalClients.install();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        LocalClients.add(player.getUUID());
        helper.setBlock(BlockPos.ZERO, C0deBlocks.TRIGGER_BLOCK.get());
        TriggerBlockEntity trigger = (TriggerBlockEntity) TestCompat.blockEntity(helper, BlockPos.ZERO);
        trigger.configure(player, "postbox", "run", 20);
        for (int i = 0; i < 3; i++) {
            trigger.input().setItem(i, new ItemStack(C0deItems.VARIABLE_ITEM.get()));
        }
        trigger.start();
        helper.assertTrue(trigger.isRunning(), "The process didn't start: " + trigger.status());
        TestCompat.await(helper, () -> !trigger.isRunning(), () -> {
            try {
                helper.assertTrue(trigger.exitCode() == 0, "Exit code " + trigger.exitCode() + " " + trigger.error());
                Map<String, String> results = new HashMap<>();
                for (int i = 0; i < trigger.output().getContainerSize(); i++) {
                    ValueItem.Contents result = ValueItem.Contents.of(trigger.output().getItem(i));
                    results.put(result.name(), result.value());
                }
                boolean right = String.valueOf(NetError.PERMISSION_DENIED.code()).equals(results.get("blocked"))
                        && String.valueOf(NetError.REQUEST_FAILED.code()).equals(results.get("unreachable"))
                        && String.valueOf(NetError.INVALID_ARGUMENT.code()).equals(results.get("unselected"));
                helper.assertTrue(right, "The results are " + results);
            } finally {
                LocalClients.remove(player.getUUID());
                sheet.clear();
                SheetValidation.validate(c0de, 602);
            }
            helper.succeed();
        });
    }
}
