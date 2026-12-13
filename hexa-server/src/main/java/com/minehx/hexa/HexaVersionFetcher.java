package com.minehx.hexa;

import com.destroystokyo.paper.VersionHistoryManager;
import com.destroystokyo.paper.util.VersionFetcher;
import com.mojang.logging.LogUtils;
import io.papermc.paper.ServerBuildInfo;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.slf4j.Logger;

/**
 * The /version message: a framed card with the build and its update status from GitHub Releases
 * (see {@link HexaUpdater}). PaperVersionCommand shows {@link #getFullVersionMessage()} as the whole reply.
 */
@DefaultQualifier(NonNull.class)
public class HexaVersionFetcher implements VersionFetcher {
    private static final Logger LOGGER = LogUtils.getClassLogger();
    private static final MiniMessage MM = MiniMessage.miniMessage();

    // The banner's neon lime, from deep green through lime to pale glow and back.
    private static final String GRADIENT = "<gradient:#3FD26A:#9BE22D:#D8FF5C:#9BE22D:#3FD26A>";
    private static final String BAR = " ".repeat(22);
    private static final String TOP = GRADIENT + "<st>" + BAR + "</st><bold>  HEXA  </bold><st>" + BAR + "</st></gradient>";
    private static final String BOTTOM = GRADIENT + "<st>" + " ".repeat(58) + "</st></gradient>";
    private static final String ACCENT = "<#C8F25A>";
    private static final String MUTED = "<#8A9199>";
    private static final String DOT = " <#4A5058>·</#4A5058> ";

    @Override
    public long getCacheTime() {
        return 720000; // 12 minutes; unauthenticated GitHub API calls are limited to 60 an hour
    }

    /** Only the update status, for anything that asks the fetcher alone. */
    @Override
    public Component getVersionMessage() {
        return MM.deserialize(this.updateLine());
    }

    /** The whole framed /version reply: build, Minecraft and API versions, update status and history. */
    public Component getFullVersionMessage() {
        final ServerBuildInfo info = ServerBuildInfo.buildInfo();
        final StringBuilder card = new StringBuilder(TOP).append('\n');

        final StringBuilder build = new StringBuilder(" " + GRADIENT + "<bold>Hexa</bold></gradient> <white>" + info.minecraftVersionId() + "</white>");
        info.buildNumber().ifPresentOrElse(
            number -> build.append(DOT).append(MUTED).append("build ").append(ACCENT).append('#').append(number),
            () -> build.append(DOT).append(MUTED).append("custom build"));
        info.gitBranch().ifPresent(branch -> info.gitCommit().ifPresent(commit ->
            build.append(DOT).append(MUTED).append(branch).append('@').append(commit.length() > 7 ? commit.substring(0, 7) : commit)));
        card.append(build).append('\n');

        card.append(' ').append(MUTED).append("Minecraft <white>").append(info.minecraftVersionId()).append("</white>")
            .append(DOT).append(MUTED).append("API <white><api></white>\n");
        card.append(' ').append(this.updateLine()).append('\n');

        final @Nullable String previous = this.previousVersion();
        if (previous != null) {
            card.append(' ').append(MUTED).append("<italic>Previous version: <prev></italic>\n");
        }
        card.append(BOTTOM);

        return MM.deserialize(card.toString(),
            Placeholder.unparsed("api", Bukkit.getBukkitVersion()),
            Placeholder.unparsed("prev", previous != null ? previous : ""));
    }

    /** One MiniMessage line: latest, how far behind (with a clickable /update), or why it is unknown. */
    private String updateLine() {
        if (HexaUpdater.currentBuild().isEmpty()) {
            return "<yellow>⚠ Custom build without version information";
        }
        final HexaUpdater.Status status;
        try {
            status = HexaUpdater.check();
        } catch (Exception e) {
            LOGGER.debug("Could not fetch Hexa releases from GitHub", e);
            return "<yellow>⚠ Could not reach GitHub to check for updates";
        }
        if (status.latestBuild() < 0) {
            return "<yellow>⚠ No releases found on GitHub for this Minecraft version";
        }
        if (!status.updateAvailable()) {
            return ACCENT + "✔ You are running the latest build";
        }
        return "<#FFD447>⬆ " + status.behind() + "</#FFD447>" + MUTED + " (latest <white>#" + status.latestBuild() + "</white>)" + DOT
            + "<click:run_command:'/update'><hover:show_text:'Download and install build #" + status.latestBuild() + "'>"
            + ACCENT + "<u>/update</u></hover></click>"
            + DOT + "<click:open_url:'" + HexaUpdater.DOWNLOAD_PAGE + "'><hover:show_text:'" + HexaUpdater.DOWNLOAD_PAGE + "'>"
            + ACCENT + "<u>download</u></hover></click>";
    }

    private @Nullable String previousVersion() {
        final VersionHistoryManager.@Nullable VersionData data = VersionHistoryManager.INSTANCE.getVersionData();
        return data == null ? null : data.getOldVersion();
    }
}
