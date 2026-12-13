package com.minehx.hexa;

import com.destroystokyo.paper.VersionHistoryManager;
import com.destroystokyo.paper.util.VersionFetcher;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import io.papermc.paper.ServerBuildInfo;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.OptionalInt;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.slf4j.Logger;

import static net.kyori.adventure.text.Component.text;
import static io.papermc.paper.ServerBuildInfo.StringRepresentation.VERSION_SIMPLE;

/**
 * Checks for updates against the GitHub Releases of the Hexa repository.
 * CI publishes every build of main as a release tagged {@code <minecraft version>-b<build number>},
 * and stamps the same build number into the jar.
 */
@DefaultQualifier(NonNull.class)
public class HexaVersionFetcher implements VersionFetcher {
    private static final Logger LOGGER = LogUtils.getClassLogger();

    // GitHub redirects these URLs if the repository moves to another owner.
    private static final String REPOSITORY = "burnet01/Hexa";
    private static final String RELEASES_API = "https://api.github.com/repos/" + REPOSITORY + "/releases?per_page=50";
    private static final String DOWNLOAD_PAGE = "https://github.com/" + REPOSITORY + "/releases/latest";
    private static final Pattern TAG = Pattern.compile("^(.+)-b(\\d+)$");

    private static final ServerBuildInfo BUILD_INFO = ServerBuildInfo.buildInfo();
    private static final String USER_AGENT = BUILD_INFO.brandName() + "/" + BUILD_INFO.asString(VERSION_SIMPLE) + " (Hexa version checker)";
    private static final Gson GSON = new Gson();

    @Override
    public long getCacheTime() {
        return 720000; // 12 minutes; unauthenticated GitHub API calls are limited to 60 an hour
    }

    @Override
    public Component getVersionMessage() {
        final Component updateMessage = this.getUpdateMessage();
        final @Nullable Component history = this.getHistory();
        return history != null ? Component.textOfChildren(updateMessage, Component.newline(), history) : updateMessage;
    }

    private Component getUpdateMessage() {
        final OptionalInt build = BUILD_INFO.buildNumber();
        if (build.isEmpty()) {
            return text("You are running a custom build of Hexa without version information", NamedTextColor.YELLOW);
        }
        final int current = build.getAsInt();
        final String minecraft = BUILD_INFO.minecraftVersionId();

        final JsonArray releases;
        try {
            releases = fetchReleases();
        } catch (Exception e) {
            LOGGER.debug("Could not fetch Hexa releases from GitHub", e);
            return text("Error obtaining version information from GitHub", NamedTextColor.YELLOW);
        }

        int latest = -1;
        int newer = 0;
        boolean currentListed = false;
        for (final JsonElement element : releases) {
            final JsonObject release = element.getAsJsonObject();
            if (release.get("draft").getAsBoolean() || release.get("prerelease").getAsBoolean()) {
                continue;
            }
            final Matcher tag = TAG.matcher(release.get("tag_name").getAsString());
            if (!tag.matches() || !tag.group(1).equals(minecraft)) {
                continue;
            }
            final int number = Integer.parseInt(tag.group(2));
            latest = Math.max(latest, number);
            if (number > current) {
                newer++;
            } else if (number == current) {
                currentListed = true;
            }
        }

        if (latest < 0) {
            return text("No Hexa releases found for Minecraft " + minecraft, NamedTextColor.YELLOW);
        }
        if (newer == 0) {
            return text("You are running the latest Hexa build (#" + current + ")", NamedTextColor.GREEN);
        }
        // Only the newest few releases are kept, so an old build may be further behind than the list shows.
        final String behind = currentListed ? newer + " build(s) behind" : "at least " + newer + " build(s) behind";
        return text("You are running Hexa build #" + current + ", " + behind + " (latest is #" + latest + ")", NamedTextColor.YELLOW)
            .append(Component.newline())
            .append(text("Download the latest build: ")
                .append(text(DOWNLOAD_PAGE, NamedTextColor.GOLD)
                    .hoverEvent(text("Click to open", NamedTextColor.WHITE))
                    .clickEvent(ClickEvent.openUrl(DOWNLOAD_PAGE))));
    }

    private static JsonArray fetchReleases() throws Exception {
        final HttpURLConnection connection = (HttpURLConnection) URI.create(RELEASES_API).toURL().openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setRequestProperty("User-Agent", USER_AGENT);
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        if (connection.getResponseCode() != 200) {
            throw new IllegalStateException("GitHub answered " + connection.getResponseCode());
        }
        try (Reader reader = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, JsonArray.class);
        }
    }

    private @Nullable Component getHistory() {
        final VersionHistoryManager.@Nullable VersionData data = VersionHistoryManager.INSTANCE.getVersionData();
        if (data == null) {
            return null;
        }
        final @Nullable String oldVersion = data.getOldVersion();
        if (oldVersion == null) {
            return null;
        }
        return text("Previous version: " + oldVersion, NamedTextColor.GRAY, TextDecoration.ITALIC);
    }
}
