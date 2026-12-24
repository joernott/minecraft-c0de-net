package de.joernott.c0denet.core.mail;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs the calls of c0de_net/mail with the mail libraries, wherever they are (task 10.2).
 *
 * <p>The mod has the jars of Jakarta Mail and Angus Mail as files in its jar (the folder {@value #FOLDER} with the
 * list {@code index.txt}), not as libraries of the game. They are read when the first call of a program runs, and
 * loaded with a {@link MailClassLoader}: a game in which no program uses mail never loads them. Where there is no
 * such folder, the libraries are on the class path: in the program runner and in the tests.
 */
public final class MailRuntime {
    /** The folder of the jars in the mod. */
    public static final String FOLDER = "c0de_net_lib/";

    private static final String CLIENT = MailClassLoader.OWN + "MailClient";

    private static MethodHandle run;

    private MailRuntime() {}

    /**
     * Runs a call.
     *
     * @throws de.joernott.c0denet.core.http.NetException the error the program sees
     */
    public static MailAnswer run(MailRequest request) {
        try {
            return (MailAnswer) client().invokeExact(request);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }

    /** MailClient.run of the class loader that has the libraries. */
    private static synchronized MethodHandle client() {
        if (run == null) {
            ClassLoader mod = MailRuntime.class.getClassLoader();
            List<byte[]> jars = jars(mod);
            run = client(jars.isEmpty() ? mod : new MailClassLoader(jars, mod));
        }
        return run;
    }

    /** MailClient.run of a class loader. */
    static MethodHandle client(ClassLoader loader) {
        try {
            return MethodHandles.publicLookup()
                    .findStatic(
                            Class.forName(CLIENT, true, loader),
                            "run",
                            MethodType.methodType(MailAnswer.class, MailRequest.class));
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new IllegalStateException("The mail libraries of c0de net can't be loaded: " + e, e);
        }
    }

    /** The jars of the folder in the mod; empty where there is none. */
    private static List<byte[]> jars(ClassLoader mod) {
        List<byte[]> jars = new ArrayList<>();
        try (InputStream index = mod.getResourceAsStream(FOLDER + "index.txt")) {
            if (index == null) {
                return jars;
            }
            for (String name : new String(index.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                if (name.isBlank()) {
                    continue;
                }
                try (InputStream jar = mod.getResourceAsStream(FOLDER + name.strip())) {
                    if (jar == null) {
                        throw new IllegalStateException("The mail library " + name.strip() + " is missing in c0de net");
                    }
                    jars.add(jar.readAllBytes());
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return jars;
    }
}
