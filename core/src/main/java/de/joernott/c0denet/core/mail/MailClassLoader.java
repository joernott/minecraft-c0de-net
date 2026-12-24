package de.joernott.c0denet.core.mail;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;

/**
 * The class loader of the mail libraries in the game (task 10.2): it holds the files of the jars of Jakarta Mail and
 * Angus Mail in memory and defines their classes itself, before it asks its parent. So the libraries are no
 * libraries of the game, which would keep them in memory from the start, and they are the ones of c0de net even when
 * another mod brings mail libraries of its own.
 *
 * <p>The classes of the package {@code angus} of c0de net, which use the libraries, are defined by this loader too,
 * from their class files in the mod; all other classes of c0de net, the game and Java come from the parent.
 *
 * <p>The file of a class is dropped once the class is defined, so what stays in memory are the classes a game
 * never used and the other files of the jars.
 *
 * <p>The libraries find their protocols, the handlers of content and their settings as resources below META-INF:
 * these are only the ones of the jars, never those of the parent.
 */
final class MailClassLoader extends ClassLoader {
    /** The classes of c0de net that use the libraries. */
    static final String OWN = "de.joernott.c0denet.core.mail.angus.";

    private static final String PROTOCOL = "c0denetmail";

    /**
     * The files of the jars by name; a name that several jars have keeps all of them, in the order of the jars.
     * Other threads read resources while classes are loaded.
     */
    private final Map<String, List<byte[]>> files = new ConcurrentHashMap<>();

    private final URLStreamHandler handler = new URLStreamHandler() {
        @Override
        protected URLConnection openConnection(URL url) {
            return new URLConnection(url) {
                @Override
                public void connect() {}

                @Override
                public InputStream getInputStream() throws IOException {
                    // The path is /<index>/<name>
                    String path = url.getPath();
                    int slash = path.indexOf('/', 1);
                    List<byte[]> found = files.get(path.substring(slash + 1));
                    int index = Integer.parseInt(path.substring(1, slash));
                    if (found == null || index >= found.size()) {
                        throw new IOException("No such file in the mail libraries: " + path);
                    }
                    return new ByteArrayInputStream(found.get(index));
                }
            };
        }
    };

    /**
     * @param jars the jars of the libraries
     * @param parent the class loader of c0de net
     */
    MailClassLoader(List<byte[]> jars, ClassLoader parent) {
        super("c0de net mail", parent);
        for (byte[] jar : jars) {
            try (JarInputStream in = new JarInputStream(new ByteArrayInputStream(jar))) {
                for (JarEntry entry = in.getNextJarEntry(); entry != null; entry = in.getNextJarEntry()) {
                    if (!entry.isDirectory()) {
                        files.computeIfAbsent(entry.getName(), name -> new ArrayList<>())
                                .add(in.readAllBytes());
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            Class<?> loaded = findLoadedClass(name);
            if (loaded == null) {
                byte[] bytes = bytes(name);
                if (bytes == null) {
                    loaded = super.loadClass(name, false);
                } else {
                    loaded = defineClass(name, bytes, 0, bytes.length);
                    files.remove(file(name));
                }
            }
            if (resolve) {
                resolveClass(loaded);
            }
            return loaded;
        }
    }

    /** The class file of a class this loader defines, or null for a class of the parent. */
    private byte[] bytes(String name) throws ClassNotFoundException {
        String file = file(name);
        List<byte[]> library = files.get(file);
        if (library != null) {
            return library.get(0);
        }
        if (!name.startsWith(OWN)) {
            return null;
        }
        try (InputStream in = getParent().getResourceAsStream(file)) {
            if (in == null) {
                throw new ClassNotFoundException(name);
            }
            return in.readAllBytes();
        } catch (IOException e) {
            throw new ClassNotFoundException(name, e);
        }
    }

    private static String file(String name) {
        return name.replace('.', '/') + ".class";
    }

    @Override
    protected URL findResource(String name) {
        return files.containsKey(name) ? url(name, 0) : null;
    }

    @Override
    protected Enumeration<URL> findResources(String name) {
        List<URL> urls = new ArrayList<>();
        for (int i = 0; i < files.getOrDefault(name, List.of()).size(); i++) {
            urls.add(url(name, i));
        }
        return Collections.enumeration(urls);
    }

    @Override
    public URL getResource(String name) {
        URL own = findResource(name);
        return own != null || isolated(name) ? own : super.getResource(name);
    }

    @Override
    public Enumeration<URL> getResources(String name) throws IOException {
        return files.containsKey(name) || isolated(name) ? findResources(name) : super.getResources(name);
    }

    /** The resources that are never those of the parent: what the libraries look up to configure themselves. */
    private static boolean isolated(String name) {
        return name.startsWith("META-INF/");
    }

    private URL url(String name, int index) {
        try {
            return URL.of(new URI(PROTOCOL, null, "/" + index + "/" + name, null), handler);
        } catch (Exception e) {
            throw new IllegalStateException("No URL for " + name, e);
        }
    }
}
