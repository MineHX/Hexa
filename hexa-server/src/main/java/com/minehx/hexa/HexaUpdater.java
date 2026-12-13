package com.minehx.hexa;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import io.papermc.paper.ServerBuildInfo;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.server.MinecraftServer;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.slf4j.Logger;

/**
 * Finds and installs Hexa builds from the repository's GitHub Releases. No API key is needed:
 * the releases list and downloads are public.
 *
 * CI publishes every build of main as a release tagged {@code <minecraft version>-b<build number>} with the
 * server jar attached as {@code Hexa-<minecraft version>-b<build number>.jar}, and stamps that build number into the jar.
 */
public final class HexaUpdater {
    private static final Logger LOGGER = LogUtils.getClassLogger();

    // GitHub redirects these URLs if the repository moves to another owner.
    public static final String REPOSITORY = "burnet01/Hexa";
    public static final String DOWNLOAD_PAGE = "https://github.com/" + REPOSITORY + "/releases/latest";
    private static final String RELEASES_API = "https://api.github.com/repos/" + REPOSITORY + "/releases?per_page=50";
    private static final Pattern TAG = Pattern.compile("^(.+)-b(\\d+)$");
    private static final long STARTUP_DELAY_MS = 10_000;

    private static final ServerBuildInfo BUILD_INFO = ServerBuildInfo.buildInfo();
    private static final String USER_AGENT = "Hexa/" + BUILD_INFO.asString(ServerBuildInfo.StringRepresentation.VERSION_SIMPLE) + " (Hexa updater)";
    private static final Gson GSON = new Gson();

    private static final AtomicBoolean STARTUP_WATCH = new AtomicBoolean();
    private static final AtomicBoolean UPDATING = new AtomicBoolean();
    private static volatile int installedBuild = -1;

    private HexaUpdater() {}

    /** What GitHub knows about builds for this server's Minecraft version. */
    public record Status(int currentBuild, int latestBuild, int newerBuilds, boolean currentListed,
                         @Nullable String jarName, @Nullable String jarUrl, long jarSize, @Nullable String sha256) {
        public boolean updateAvailable() {
            return this.newerBuilds > 0;
        }

        /** "2 build(s) behind", or "at least 2 build(s) behind" when this build is older than every kept release. */
        public String behind() {
            return (this.currentListed ? "" : "at least ") + this.newerBuilds + " build(s) behind";
        }
    }

    /** The running build number, or empty for a local build made without one. */
    public static OptionalInt currentBuild() {
        return BUILD_INFO.buildNumber();
    }

    /** Asks GitHub for the releases. Blocking: call it off the main thread. */
    public static Status check() throws IOException {
        final OptionalInt build = currentBuild();
        if (build.isEmpty()) {
            throw new IllegalStateException("this is a custom build without a build number");
        }
        final int current = build.getAsInt();
        final String minecraft = BUILD_INFO.minecraftVersionId();

        int latest = -1;
        int newer = 0;
        boolean currentListed = false;
        JsonObject latestRelease = null;
        for (final JsonElement element : fetchReleases()) {
            final JsonObject release = element.getAsJsonObject();
            if (release.get("draft").getAsBoolean() || release.get("prerelease").getAsBoolean()) {
                continue;
            }
            final Matcher tag = TAG.matcher(release.get("tag_name").getAsString());
            if (!tag.matches() || !tag.group(1).equals(minecraft)) {
                continue;
            }
            final int number = Integer.parseInt(tag.group(2));
            if (number > latest) {
                latest = number;
                latestRelease = release;
            }
            if (number > current) {
                newer++;
            } else if (number == current) {
                currentListed = true;
            }
        }

        String jarName = null;
        String jarUrl = null;
        long jarSize = -1;
        String sha256 = null;
        if (latestRelease != null) {
            final String expected = "Hexa-" + minecraft + "-b" + latest + ".jar";
            for (final JsonElement element : latestRelease.getAsJsonArray("assets")) {
                final JsonObject asset = element.getAsJsonObject();
                if (expected.equals(asset.get("name").getAsString())) {
                    jarName = expected;
                    jarUrl = asset.get("browser_download_url").getAsString();
                    jarSize = asset.get("size").getAsLong();
                    if (asset.has("digest") && !asset.get("digest").isJsonNull()) {
                        final String digest = asset.get("digest").getAsString();
                        if (digest.startsWith("sha256:")) {
                            sha256 = digest.substring("sha256:".length());
                        }
                    }
                }
            }
        }
        return new Status(current, latest, newer, currentListed, jarName, jarUrl, jarSize, sha256);
    }

    /**
     * Once the server is up and has run for 10 seconds, logs whether a newer build is on GitHub.
     * Safe to call more than once; only the first call starts the watch.
     */
    public static void watchStartup() {
        if (!STARTUP_WATCH.compareAndSet(false, true)) {
            return;
        }
        final Thread thread = new Thread(() -> {
            try {
                MinecraftServer server;
                // A daemon thread: if the server stops before it is ready, the JVM simply ends it.
                while ((server = MinecraftServer.getServer()) == null || !server.isReady()) {
                    Thread.sleep(1000);
                }
                Thread.sleep(STARTUP_DELAY_MS);
                if (!server.isRunning()) {
                    return;
                }
                logStartupStatus();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }, "Hexa Update Check");
        thread.setDaemon(true);
        thread.start();
    }

    private static void logStartupStatus() {
        if (currentBuild().isEmpty()) {
            return; // local build, nothing to compare against
        }
        try {
            final Status status = check();
            if (status.latestBuild() < 0) {
                LOGGER.info("[Hexa] No Hexa releases found on GitHub for Minecraft {}", BUILD_INFO.minecraftVersionId());
            } else if (status.updateAvailable()) {
                LOGGER.warn("************************************************************");
                LOGGER.warn("* A newer Hexa build is available: #{} (you are on #{}, {})", status.latestBuild(), status.currentBuild(), status.behind());
                LOGGER.warn("* Run /update to download it, then restart the server.");
                LOGGER.warn("* Or download it from {}", DOWNLOAD_PAGE);
                LOGGER.warn("************************************************************");
            } else {
                LOGGER.info("[Hexa] You are running the latest Hexa build (#{})", status.currentBuild());
            }
        } catch (Exception e) {
            LOGGER.warn("[Hexa] Could not check GitHub for Hexa updates: {}", e.toString());
        }
    }

    /**
     * Downloads the newest build and puts it in place of the running jar, keeping the old one as {@code <jar>.old}.
     * Runs on its own thread; progress and the result go to {@code reply}. The new build starts on the next restart.
     */
    public static void update(final java.util.function.Consumer<String> reply) {
        if (!UPDATING.compareAndSet(false, true)) {
            reply.accept("<yellow>An update is already running.");
            return;
        }
        final Thread thread = new Thread(() -> {
            try {
                reply.accept(runUpdate(reply));
            } catch (Exception e) {
                LOGGER.warn("[Hexa] Update failed", e);
                reply.accept("<red>Update failed: " + e.getMessage() + ". Nothing was changed. You can download the build from <white>" + DOWNLOAD_PAGE);
            } finally {
                UPDATING.set(false);
            }
        }, "Hexa Updater");
        thread.setDaemon(true);
        thread.start();
    }

    private static String runUpdate(final java.util.function.Consumer<String> reply) throws Exception {
        if (currentBuild().isEmpty()) {
            return "<yellow>This is a custom build without a build number, so it can't be compared with GitHub. Download a build from <white>" + DOWNLOAD_PAGE;
        }
        reply.accept("<gray>Checking GitHub for a newer build...");
        final Status status = check();
        if (status.latestBuild() < 0) {
            return "<yellow>No Hexa releases found on GitHub for Minecraft " + BUILD_INFO.minecraftVersionId() + ".";
        }
        if (!status.updateAvailable()) {
            return "<green>You are running the latest Hexa build (#" + status.currentBuild() + ").";
        }
        if (installedBuild == status.latestBuild()) {
            return "<green>Build #" + installedBuild + " is already downloaded. Restart the server to use it.";
        }
        if (status.jarUrl() == null) {
            return "<yellow>Build #" + status.latestBuild() + " has no server jar attached yet. Try again in a minute.";
        }

        final Path running = runningJar();
        final Path folder = running != null ? running.toAbsolutePath().getParent() : Path.of("").toAbsolutePath();
        final Path download = folder.resolve(status.jarName() + ".download");
        reply.accept("<gray>Downloading build #" + status.latestBuild() + " (" + (status.jarSize() / (1024 * 1024)) + " MB)...");
        try {
            downloadAndVerify(status, download);
            if (running == null) {
                final Path saved = folder.resolve(status.jarName());
                Files.move(download, saved, StandardCopyOption.REPLACE_EXISTING);
                installedBuild = status.latestBuild();
                return "<green>Downloaded build #" + status.latestBuild() + " as <white>" + saved.getFileName() + "</white>. "
                    + "<yellow>The running jar could not be found, so start the server with the new file yourself.";
            }
            final Path backup = folder.resolve(running.getFileName() + ".old");
            Files.copy(running, backup, StandardCopyOption.REPLACE_EXISTING);
            try {
                Files.move(download, running, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException locked) {
                Files.deleteIfExists(backup); // nothing was replaced, so there is nothing to back up
                // Windows keeps the running jar locked. Leave the new one next to it.
                final Path saved = folder.resolve(status.jarName());
                Files.move(download, saved, StandardCopyOption.REPLACE_EXISTING);
                installedBuild = status.latestBuild();
                return "<green>Downloaded build #" + status.latestBuild() + " as <white>" + saved.getFileName() + "</white>. "
                    + "<yellow>" + running.getFileName() + " is in use, so stop the server and replace it with that file.";
            }
            installedBuild = status.latestBuild();
            return "<green>Installed build #" + status.latestBuild() + " in place of <white>" + running.getFileName()
                + "</white>. <yellow>Restart the server to use it.</yellow> <gray>The previous jar is saved as " + running.getFileName() + ".old.";
        } finally {
            Files.deleteIfExists(download);
        }
    }

    private static void downloadAndVerify(final Status status, final Path target) throws Exception {
        final HttpURLConnection connection = open(status.jarUrl(), "application/octet-stream");
        final MessageDigest sha = MessageDigest.getInstance("SHA-256");
        long size = 0;
        try (InputStream in = connection.getInputStream(); OutputStream out = Files.newOutputStream(target)) {
            final byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                sha.update(buffer, 0, read);
                size += read;
            }
        }
        if (status.jarSize() > 0 && size != status.jarSize()) {
            throw new IOException("the download was " + size + " bytes, GitHub listed " + status.jarSize());
        }
        if (status.sha256() != null && !HexFormat.of().formatHex(sha.digest()).equalsIgnoreCase(status.sha256())) {
            throw new IOException("the download's SHA-256 does not match GitHub's");
        }
        try (JarFile jar = new JarFile(target.toFile())) {
            if (jar.getManifest() == null || jar.getManifest().getMainAttributes().getValue("Main-Class") == null) {
                throw new IOException("the download is not a runnable server jar");
            }
        }
    }

    /** The jar the server was started from ({@code java -jar <file>}), or null if it can't be told. */
    private static @Nullable Path runningJar() {
        final String classPath = System.getProperty("java.class.path", "");
        if (classPath.isEmpty() || classPath.contains(File.pathSeparator) || !classPath.endsWith(".jar")) {
            return null;
        }
        final Path jar = Path.of(classPath);
        return Files.isRegularFile(jar) ? jar : null;
    }

    private static JsonArray fetchReleases() throws IOException {
        final HttpURLConnection connection = open(RELEASES_API, "application/vnd.github+json");
        try (Reader reader = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, JsonArray.class);
        }
    }

    private static HttpURLConnection open(final String url, final String accept) throws IOException {
        final HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(30_000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", USER_AGENT);
        connection.setRequestProperty("Accept", accept);
        final int code = connection.getResponseCode();
        if (code == 403 || code == 429) {
            throw new IOException("GitHub's rate limit was reached, try again later");
        }
        if (code != 200) {
            throw new IOException("GitHub answered " + code);
        }
        return connection;
    }
}
