import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/**
 * Launcher for the standalone (all-in-one) Augustus Fabric jar.
 *
 * The outer jar only contains this class and a "runtime/" folder. On first launch it extracts
 * Fabric Loader, Minecraft 1.8.9 and the mod to a cache directory, then starts the game through
 * Fabric Loader.
 */
public class Start {
    private static final String RUNTIME_PREFIX = "runtime/";

    public static void main(String[] args) throws Exception {
        Path outerJar = getOuterJar();
        String stamp = outerJar.toFile().length() + "-" + outerJar.toFile().lastModified();
        Path runtimeDir = getRuntimeDir();
        Path stampFile = runtimeDir.resolve(".stamp");

        boolean extracted = false;
        if (!isExtracted(stampFile, stamp)) {
            System.out.println("[Augustus] Preparando runtime (solo la primera vez)...");
            deleteTree(runtimeDir);
            extractRuntime(outerJar, runtimeDir);
            Files.write(stampFile, stamp.getBytes(StandardCharsets.UTF_8));
            extracted = true;
        }

        Path libsDir = runtimeDir.resolve("libs");
        Path gameJar = runtimeDir.resolve("game").resolve("client.jar");
        Path mappingsJar = runtimeDir.resolve("mappings").resolve("intermediary.jar");
        Path modsDir = runtimeDir.resolve("mods");
        Path nativesDir = runtimeDir.resolve("natives");

        List<String> classpathEntries = new ArrayList<String>();
        DirectoryStream<Path> libs = Files.newDirectoryStream(libsDir, "*.jar");
        try {
            for (Path lib : libs) {
                classpathEntries.add(lib.toAbsolutePath().toString());
            }
        } finally {
            libs.close();
        }
        classpathEntries.add(mappingsJar.toAbsolutePath().toString());
        classpathEntries.add(gameJar.toAbsolutePath().toString());
        StringBuilder classpath = new StringBuilder();
        for (int i = 0; i < classpathEntries.size(); i++) {
            if (i > 0) classpath.append(File.pathSeparator);
            classpath.append(classpathEntries.get(i));
        }

        List<String> command = new ArrayList<String>();
        command.add(resolveJavaExecutable());
        command.add("-Djava.library.path=" + nativesDir.toAbsolutePath());
        command.add("-Dorg.lwjgl.librarypath=" + nativesDir.toAbsolutePath());
        command.add("-Djinput.library.path=" + nativesDir.toAbsolutePath());
        command.add("-Dfabric.modsFolder=" + modsDir.toAbsolutePath());
        command.add("-Dfabric.development=false");
        command.add("-cp");
        command.add(classpath.toString());
        command.add("net.fabricmc.loader.impl.launch.knot.KnotClient");

        String gameDir = hasArgument(args, "--gameDir") ? null : resolveGameDir(outerJar);
        if (gameDir != null) {
            command.add("--gameDir");
            command.add(gameDir);
        }
        if (!hasArgument(args, "--version")) {
            command.add("--version");
            command.add("1.8.9");
        }
        if (!hasArgument(args, "--accessToken")) {
            command.add("--accessToken");
            command.add("0");
        }
        if (!hasArgument(args, "--assetsDir")) {
            command.add("--assetsDir");
            command.add(resolveAssetsDir(outerJar));
        }
        if (!hasArgument(args, "--assetIndex")) {
            command.add("--assetIndex");
            command.add("1.8");
        }
        if (!hasArgument(args, "--userProperties")) {
            command.add("--userProperties");
            command.add("{}");
        }
        if (!hasArgument(args, "--width")) {
            command.add("--width");
            command.add("1366");
        }
        if (!hasArgument(args, "--height")) {
            command.add("--height");
            command.add("768");
        }
        command.addAll(Arrays.asList(args));

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(new File(System.getProperty("user.dir")));
        builder.inheritIO();
        Process process = builder.start();
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            System.err.println("[Augustus] El juego termino con codigo " + exitCode);
        }
        System.exit(exitCode);
    }

    private static Path getOuterJar() throws Exception {
        URI location = Start.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        File file = new File(location);
        if (file.isDirectory()) {
            // Allow running the launcher from an IDE/class directory during development.
            File[] candidates = new File("build/libs").listFiles();
            if (candidates != null) {
                Arrays.sort(candidates, new Comparator<File>() {
                    public int compare(File a, File b) {
                        return Long.compare(b.lastModified(), a.lastModified());
                    }
                });
                for (File candidate : candidates) {
                    if (candidate.getName().endsWith("-all.jar")) return candidate.toPath();
                }
            }
        }
        return file.toPath();
    }

    private static Path getRuntimeDir() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        File base;
        if (os.contains("win")) {
            String localAppData = System.getenv("LOCALAPPDATA");
            if (localAppData != null && !localAppData.isEmpty()) {
                base = new File(localAppData, "AugustusFabric");
            } else {
                base = new File(System.getProperty("user.home"), ".augustus-fabric");
            }
        } else {
            base = new File(System.getProperty("user.home"), ".cache/augustus-fabric");
        }
        return new File(base, "runtime").toPath();
    }

    private static boolean isExtracted(Path stampFile, String stamp) {
        try {
            if (!Files.isRegularFile(stampFile)) return false;
            String actual = new String(Files.readAllBytes(stampFile), StandardCharsets.UTF_8).trim();
            return stamp.equals(actual) && Files.isRegularFile(stampFile.getParent().resolve("game").resolve("client.jar"));
        } catch (IOException e) {
            return false;
        }
    }

    private static void extractRuntime(Path outerJar, Path runtimeDir) throws IOException {
        Files.createDirectories(runtimeDir);
        JarFile jar = new JarFile(outerJar.toFile());
        try {
            Enumeration<JarEntry> entries = jar.entries();
            byte[] buffer = new byte[65536];
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (!name.startsWith(RUNTIME_PREFIX)) continue;
                String relative = name.substring(RUNTIME_PREFIX.length());
                if (relative.isEmpty()) continue;
                Path target = runtimeDir.resolve(relative).normalize();
                if (!target.startsWith(runtimeDir)) {
                    throw new IOException("Entrada invalida en el jar: " + name);
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(target);
                    continue;
                }
                Path parent = target.getParent();
                if (parent != null) Files.createDirectories(parent);
                InputStream in = jar.getInputStream(entry);
                try {
                    OutputStream out = Files.newOutputStream(target);
                    try {
                        int read;
                        while ((read = in.read(buffer)) != -1) {
                            out.write(buffer, 0, read);
                        }
                    } finally {
                        out.close();
                    }
                } finally {
                    in.close();
                }
            }
        } finally {
            jar.close();
        }
    }

    private static String resolveJavaExecutable() {
        String current = System.getProperty("java.home", "");
        if (currentFeatureVersion() < 17) {
            String javaHome = System.getenv("JAVA_HOME");
            if (javaHome != null && !javaHome.isEmpty()) {
                File candidate = new File(javaHome, "bin/" + javaBinaryName());
                if (candidate.isFile() && isJava17OrNewer(candidate)) {
                    return candidate.getAbsolutePath();
                }
            }
        }
        return Paths.get(current, "bin", javaBinaryName()).toAbsolutePath().toString();
    }

    private static String javaBinaryName() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win") ? "java.exe" : "java";
    }

    private static int currentFeatureVersion() {
        String version = System.getProperty("java.specification.version", "8");
        try {
            if (version.startsWith("1.")) version = version.substring(2);
            int dot = version.indexOf('.');
            if (dot >= 0) version = version.substring(0, dot);
            return Integer.parseInt(version);
        } catch (NumberFormatException e) {
            return 8;
        }
    }

    private static boolean isJava17OrNewer(File javaExecutable) {
        try {
            Process process = new ProcessBuilder(javaExecutable.getAbsolutePath(), "-version")
                    .redirectErrorStream(true).start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            try {
                String line = reader.readLine();
                process.waitFor();
                if (line == null) return false;
                int start = line.indexOf('"');
                int end = line.indexOf('"', start + 1);
                if (start < 0 || end < 0) return false;
                String version = line.substring(start + 1, end);
                if (version.startsWith("1.")) version = version.substring(2);
                int dot = version.indexOf('.');
                if (dot >= 0) version = version.substring(0, dot);
                return Integer.parseInt(version) >= 17;
            } finally {
                reader.close();
            }
        } catch (Exception e) {
            return false;
        }
    }

    private static String resolveAssetsDir(Path outerJar) {
        File cwdAssets = new File("assets");
        if (new File(cwdAssets, "indexes/1.8.json").isFile()) return cwdAssets.getAbsolutePath();
        File runAssets = new File("run/assets");
        if (new File(runAssets, "indexes/1.8.json").isFile()) return runAssets.getAbsolutePath();
        File jarDir = outerJar.toAbsolutePath().getParent() != null ? outerJar.toAbsolutePath().getParent().toFile() : new File(".");
        File localAssets = new File(jarDir, "assets");
        if (new File(localAssets, "indexes/1.8.json").isFile()) return localAssets.getAbsolutePath();
        File mcAssets = new File(defaultMinecraftDirectory(), "assets");
        if (new File(mcAssets, "indexes/1.8.json").isFile()) return mcAssets.getAbsolutePath();
        return cwdAssets.getAbsolutePath();
    }

    private static String resolveGameDir(Path outerJar) {
        if (new File("build.gradle").isFile() && new File("run").isDirectory()) {
            return new File("run").getAbsolutePath();
        }
        File mcDir = defaultMinecraftDirectory();
        if (!mcDir.exists()) mcDir.mkdirs();
        return mcDir.getAbsolutePath();
    }

    private static File defaultMinecraftDirectory() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            if (appData != null && !appData.isEmpty()) return new File(appData, ".minecraft");
        } else if (os.contains("mac")) {
            return new File(System.getProperty("user.home"), "Library/Application Support/minecraft");
        }
        return new File(System.getProperty("user.home"), ".minecraft");
    }

    private static boolean hasArgument(String[] args, String wanted) {
        if (args == null) return false;
        for (String arg : args) {
            if (wanted.equalsIgnoreCase(arg)) return true;
        }
        return false;
    }

    private static void deleteTree(Path path) throws IOException {
        if (!Files.exists(path)) return;
        try (Stream<Path> stream = Files.walk(path)) {
            stream.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }
}
