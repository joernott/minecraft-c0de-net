package de.joernott.c0denet.core.mail;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.icegreen.greenmail.configuration.GreenMailConfiguration;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import de.joernott.c0denet.core.http.NetError;
import de.joernott.c0denet.core.http.NetException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.lang.invoke.MethodHandle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

/**
 * The mail libraries in a class loader of their own, as in the game (task 10.2): the jars are the ones of the class
 * path of the test, so the parent has the libraries too, like a game with another mod that brings them.
 */
class MailClassLoaderTest {
    @RegisterExtension
    static GreenMailExtension mail = new GreenMailExtension(ServerSetupTest.SMTP_IMAP)
            .withConfiguration(GreenMailConfiguration.aConfig().withUser("steve@example.com", "steve", "pw"))
            .withPerMethodLifecycle(true);

    private static final MailRequest.Limits LIMITS = new MailRequest.Limits(64 << 10, 20, 1 << 20, 100);

    private static MailClassLoader loader;
    private static MethodHandle client;

    @BeforeAll
    static void loadsTheLibraries() throws Exception {
        List<byte[]> jars = new ArrayList<>();
        for (String name : List.of(
                "org.eclipse.angus.mail.smtp.SMTPTransport",
                "jakarta.mail.Session",
                "org.eclipse.angus.activation.MailcapRegistryProviderImpl",
                "jakarta.activation.DataHandler")) {
            Path jar = Path.of(Class.forName(name)
                    .getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI());
            assertTrue(Files.isRegularFile(jar), "a jar: " + jar);
            jars.add(Files.readAllBytes(jar));
        }
        loader = new MailClassLoader(jars, MailClassLoaderTest.class.getClassLoader());
        client = MailRuntime.client(loader);
    }

    private static MailAnswer run(MailRequest request) throws Throwable {
        return (MailAnswer) client.invokeExact(request);
    }

    private static MailServer smtp() {
        return MailServer.of(
                false, "localhost", 3025, "none", "steve", "pw", "Steve <steve@example.com>", "", 5, false, 30);
    }

    private static MailServer imap(String folder) {
        return MailServer.of(true, "localhost", 3143, "none", "steve", "pw", "", folder, 5, false, 30);
    }

    @Test
    void theLibrariesAndTheirUserAreClassesOfTheLoader() throws Exception {
        Class<?> session = loader.loadClass("jakarta.mail.Session");
        assertSame(loader, session.getClassLoader());
        assertNotSame(Session.class, session, "not the library of the parent");
        assertSame(loader, loader.loadClass(MailClassLoader.OWN + "MailClient").getClassLoader());
        assertSame(loader, loader.loadClass(MailClassLoader.OWN + "MailSearch").getClassLoader());
        // What crosses the border is of the parent
        assertSame(MailRequest.class, loader.loadClass(MailRequest.class.getName()));
        assertSame(NetException.class, loader.loadClass(NetException.class.getName()));
        assertThrows(ClassNotFoundException.class, () -> loader.loadClass(MailClassLoader.OWN + "Missing"));
    }

    @Test
    void theSettingsOfTheLibrariesAreTheOnesOfTheJars() throws Exception {
        assertEquals(
                1,
                Collections.list(loader.getResources("META-INF/services/jakarta.mail.Provider"))
                        .size());
        assertNotNull(loader.getResource("META-INF/mailcap"));
        try (var in = loader.getResourceAsStream("META-INF/mailcap")) {
            assertTrue(new String(in.readAllBytes()).contains("text/plain"));
        }
        // The parent has service files of other libraries (here of JUnit), which the libraries must not see
        String foreign = "META-INF/services/org.junit.platform.engine.TestEngine";
        assertNotNull(getClass().getClassLoader().getResource(foreign), "the parent has the file");
        assertNull(loader.getResource(foreign));
        assertFalse(loader.getResources(foreign).hasMoreElements());
        // Other resources are those of the parent
        assertNotNull(loader.getResource("de/joernott/c0denet/core/mail/MailRequest.class"));
    }

    @Test
    void sendsAndReadsMail() throws Throwable {
        MailAnswer sent = run(new MailRequest(
                MailOperation.SEND,
                smtp(),
                Map.of("subject", "Grüße", "text", "Die Tür ist offen."),
                Map.of("to", List.of("steve@example.com")),
                List.of(),
                false,
                LIMITS));
        assertFalse(sent.text().isEmpty(), "a Message-ID");
        MimeMessage[] received = mail.getReceivedMessages();
        assertEquals(1, received.length);
        assertEquals("Grüße", received[0].getSubject());
        assertTrue(((String) received[0].getContent()).contains("Die Tür ist offen."));

        List<Long> uids = run(new MailRequest(
                        MailOperation.SEARCH, imap("INBOX"), Map.of(), Map.of(), List.of(), false, LIMITS))
                .uids();
        assertEquals(1, uids.size());
        List<MailAnswer.Message> read = run(new MailRequest(
                        MailOperation.FETCH, imap("INBOX"), Map.of(), Map.of(), uids, true, LIMITS))
                .messages();
        assertEquals("Grüße", read.get(0).subject());
        assertEquals("Die Tür ist offen.", read.get(0).text().strip());
    }

    @Test
    void errorsAreTheOnesOfThePrograms() {
        NetException error = assertThrows(
                NetException.class,
                () -> run(new MailRequest(
                        MailOperation.SEND,
                        smtp(),
                        Map.of("subject", "x", "text", "x"),
                        Map.of("to", List.of("not an address")),
                        List.of(),
                        false,
                        LIMITS)));
        assertEquals(NetError.INVALID_ARGUMENT, error.error());
    }
}
