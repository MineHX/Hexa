package com.minehx.hexa.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.minehx.hexa.ConfigManager;
import com.minehx.hexa.metrics.extensions.MetricsBar;
import com.minehx.hexa.metrics.Metrics;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.bukkit.command.CommandSender;

import java.util.concurrent.CompletableFuture;

public class HexaCommands {
    private static final String PREFIX = "<bold><gradient:#C8E06E:#9BC53D>Hexa</gradient></bold> <dark_gray>| ";
    private static final MiniMessage mm = MiniMessage.miniMessage();

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        registerSotw(dispatcher);
        registerUpdate(dispatcher);
        registerOptimize(dispatcher);
        com.minehx.hexa.HexaUpdater.watchStartup();
        dispatcher.register(
                Commands.literal("hexa")
                        .requires(stack -> stack.getBukkitSender().hasPermission("hexa.admin"))

                        .then(Commands.literal("reload")
                                .executes(HexaCommands::reload)
                        )

                        .then(Commands.literal("bar")
                                .executes(HexaCommands::toggleBar)
                        )

                        .then(Commands.literal("stats")
                                .executes(ctx -> sendStats(ctx, "all"))
                                .then(Commands.argument("type", StringArgumentType.word())
                                        .suggests(HexaCommands::suggestStatsTypes)
                                        .executes(ctx -> sendStats(ctx, StringArgumentType.getString(ctx, "type")))
                                )
                        )
        );
    }

    // Downloads the newest build from GitHub Releases and puts it in place of the running jar.
    private static void registerUpdate(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("update")
                        .requires(stack -> stack.getBukkitSender().hasPermission("hexa.update"))
                        .executes(ctx -> {
                            CommandSender sender = ctx.getSource().getBukkitSender();
                            com.minehx.hexa.HexaUpdater.update(message -> sender.sendMessage(mm.deserialize(PREFIX + message)));
                            return 1;
                        })
        );
    }

    // Tunes the server, Bukkit, Spigot, Paper and Purpur configs for performance. Nothing is changed until someone
    // runs this, so a fresh server keeps the stock defaults. Ops by default; others need hexa.command.optimize.
    private static void registerOptimize(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("optimize")
                        .requires(stack -> stack.getBukkitSender().hasPermission("hexa.command.optimize"))
                        .executes(HexaCommands::optimize)
        );
    }

    private static int optimize(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getBukkitSender();
        java.util.List<String> changed;
        try {
            changed = com.minehx.hexa.StartupOptimizer.optimize();
        } catch (Exception e) {
            sender.sendMessage(mm.deserialize(PREFIX + "<red>Could not update the configs: <white>" + MiniMessage.miniMessage().escapeTags(String.valueOf(e))));
            return 0;
        }
        if (changed.isEmpty()) {
            sender.sendMessage(mm.deserialize(PREFIX + "<gray>Nothing to change: every tuned setting already differs from its vanilla default."));
            return 1;
        }
        sender.sendMessage(mm.deserialize(PREFIX + "<green>Tuned <white>" + changed.size() + "</white> settings that were still at their vanilla defaults:"));
        sender.sendMessage(mm.deserialize("<gray>" + MiniMessage.miniMessage().escapeTags(String.join(", ", changed))));
        sender.sendMessage(mm.deserialize(PREFIX + "<yellow>Restart the server to apply them. <gray>Settings you changed yourself were left alone."));
        return 1;
    }

    // Start Of The World / grace period
    private static void registerSotw(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("sotw")
                        .executes(HexaCommands::sotwStatus)
                        .then(Commands.literal("enable")
                                .executes(HexaCommands::sotwOptOut))
                        .then(Commands.literal("start")
                                .requires(stack -> stack.getBukkitSender().hasPermission("hexa.sotw"))
                                .then(Commands.argument("duration", StringArgumentType.greedyString())
                                        .executes(ctx -> sotwStart(ctx, false))))
                        .then(Commands.literal("extend")
                                .requires(stack -> stack.getBukkitSender().hasPermission("hexa.sotw"))
                                .then(Commands.argument("duration", StringArgumentType.greedyString())
                                        .executes(ctx -> sotwStart(ctx, true))))
                        .then(Commands.literal("stop")
                                .requires(stack -> stack.getBukkitSender().hasPermission("hexa.sotw"))
                                .executes(ctx -> {
                                    com.minehx.hexa.Sotw.stop();
                                    ctx.getSource().getBukkitSender().sendMessage(mm.deserialize(PREFIX + "<red>SOTW stopped."));
                                    return 1;
                                }))
        );
    }

    private static int sotwStatus(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getBukkitSender();
        if (com.minehx.hexa.Sotw.isActive()) {
            sender.sendMessage(mm.deserialize(PREFIX + "<green>SOTW is active. <gray>Ends in <white>" + com.minehx.hexa.Sotw.format(com.minehx.hexa.Sotw.remainingMillis())
                + "</white>. Use <white>/sotw enable</white> to give up your protection early."));
        } else {
            sender.sendMessage(mm.deserialize(PREFIX + "<gray>SOTW is not active."));
        }
        return 1;
    }

    private static int sotwOptOut(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getBukkitSender();
        if (!(ctx.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer player)) {
            sender.sendMessage(mm.deserialize(PREFIX + "<red>Only players can do this."));
        } else if (com.minehx.hexa.Sotw.isOptedOut(player.getUUID())) {
            sender.sendMessage(mm.deserialize(PREFIX + "<gray>Your SOTW protection is already disabled."));
        } else if (com.minehx.hexa.Sotw.optOut(player.getUUID())) {
            sender.sendMessage(mm.deserialize(PREFIX + "<yellow>Your SOTW protection is disabled. You can now fight other players who did the same."));
        } else {
            sender.sendMessage(mm.deserialize(PREFIX + "<gray>SOTW is not active."));
        }
        return 1;
    }

    private static int sotwStart(CommandContext<CommandSourceStack> ctx, boolean extend) {
        CommandSender sender = ctx.getSource().getBukkitSender();
        long duration = com.minehx.hexa.Sotw.parseDuration(StringArgumentType.getString(ctx, "duration"));
        if (duration <= 0) {
            sender.sendMessage(mm.deserialize(PREFIX + "<red>Invalid duration. Examples: <white>30m</white>, <white>2h</white>, <white>1h30m</white>, <white>1d</white>"));
            return 0;
        }
        if (extend) {
            com.minehx.hexa.Sotw.extend(duration);
        } else {
            com.minehx.hexa.Sotw.start(duration);
        }
        return 1;
    }

    private static CompletableFuture<Suggestions> suggestStatsTypes(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        builder.suggest("network", Component.literal("Network PPS and Bandwidth metrics"));
        builder.suggest("cpu", Component.literal("CPU optimization and Syscalls analysis"));
        builder.suggest("ram", Component.literal("Memory impact and GC pressure relief"));
        builder.suggest("all", Component.literal("Show everything at once"));
        return builder.buildFuture();
    }

    private static int reload(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getBukkitSender();

        boolean hasIssues = ConfigManager.load();

        MetricsBar.reload();
        com.minehx.hexa.network.HexaBuffer.reload();

        if (!hasIssues) {
            sender.sendMessage(mm.deserialize(PREFIX + "<green>Configuration reloaded successfully!"));
        } else {
            sender.sendMessage(mm.deserialize(PREFIX + "<red>Configuration reloaded with ISSUES:"));
            sender.sendMessage(" ");

            for (net.kyori.adventure.text.Component line : ConfigManager.lastLoadReport) {
                sender.sendMessage(line);
            }

            sender.sendMessage(mm.deserialize("<grey>Safe default values were used for invalid settings."));
        }
        return 1;
    }

    private static int toggleBar(CommandContext<CommandSourceStack> ctx) {
        if (ctx.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer nmsPlayer) {
            MetricsBar.toggle(nmsPlayer.getBukkitEntity());
        } else {
            CommandSender sender = ctx.getSource().getBukkitSender();
            sender.sendMessage(mm.deserialize(PREFIX + "<red>Only for players!"));
        }
        return 1;
    }

    private static int sendStats(CommandContext<CommandSourceStack> ctx, String type) {
        CommandSender sender = ctx.getSource().getBukkitSender();
        type = type.toLowerCase();

        if (type.equals("network") || type.equals("all")) {
            double efficiency = 100 - (Metrics.ppsPhysical / Math.max(1, Metrics.ppsLogical) * 100);
            sender.sendMessage(mm.deserialize("<grey>--- [ <white>Hexa Network</white> ] ---"));
            sender.sendMessage(mm.deserialize(String.format("<grey>PPS (Logical):  <white>%d pkt/s <grey>(Vanilla)", (int) Metrics.ppsLogical)));
            sender.sendMessage(mm.deserialize(String.format("<grey>PPS (Physical): <white>%d pkt/s <#ff2929>(Hexa)", (int) Metrics.ppsPhysical)));
            sender.sendMessage(mm.deserialize(String.format("<grey>Calls Saved:    <white>%d/s <grey>(+%.1f%%)", (int) (Metrics.logicalCounter.get() - Metrics.physicalCounter.get()), efficiency)));
            sender.sendMessage(" ");
            sender.sendMessage(mm.deserialize(String.format("<grey>Bandwidth:      <green>%.2f<white> kB/s", Metrics.networkSpeedKbs)));
            sender.sendMessage(mm.deserialize(String.format("<grey>Optimized Chunks: <gold>%d <grey>(mass updates prevented)", Metrics.optimizedChunks.get())));
            sender.sendMessage(" ");
        }

        if (type.equals("cpu") || type.equals("all")) {
            double diff = Metrics.vanillaCpuEst - Metrics.cpuUsage;
            if (diff < 0) diff = 0;
            sender.sendMessage(mm.deserialize("<grey>--- [ <white>Hexa CPU Analyzer</white> ] ---"));
            sender.sendMessage(mm.deserialize(String.format("<grey>Current Usage: %.2f%%", Metrics.cpuUsage)));
            sender.sendMessage(mm.deserialize(String.format("<grey>Vanilla Est:   %.2f%%", Metrics.vanillaCpuEst)));
            sender.sendMessage(" ");
            sender.sendMessage(mm.deserialize(String.format("<white>Hexa Efficiency: <#ff2929>-%.3f%% Total Load", diff)));
            sender.sendMessage(" ");
        }

        if (type.equals("ram") || type.equals("all")) {
            sender.sendMessage(mm.deserialize("<grey>--- [ <white>Hexa Memory</white> ] ---"));
            sender.sendMessage(mm.deserialize(String.format("<grey>Saved Allocations: <white>%d MB <grey>(Total)", (Metrics.savedAllocationsBytes / 1024 / 1024))));
            sender.sendMessage(" ");
        }

        return 1;
    }

}