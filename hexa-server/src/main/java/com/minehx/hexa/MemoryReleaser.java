package com.minehx.hexa;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;
import org.bukkit.Bukkit;

/**
 * Gives unused heap memory back to the operating system when the server has been empty for a while.
 * <p>
 * The JVM only shrinks the heap after a collection, and only down to -Xms. So when nobody is online for
 * {@code memory.release-after-idle-minutes}, one collection is requested; with -Xms below -Xmx the heap then
 * shrinks and the memory is returned. Runs at most once per empty period, never while players are online.
 */
public final class MemoryReleaser {

    private static long emptySince = -1L;
    private static boolean released;
    private static boolean warned;
    private static boolean blocked;

    private MemoryReleaser() {}

    /** Called once per second from the server tick. */
    public static void tick() {
        final int idleMinutes = ConfigManager.memoryReleaseIdleMinutes;
        if (idleMinutes <= 0) {
            return;
        }
        if (blocked) return; // a full collection would free nothing back to the OS
        if (!warned) {
            warned = true;
            final MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
            final boolean fixedHeap = heap.getInit() > 0 && heap.getMax() > 0 && heap.getInit() >= heap.getMax();
            final boolean noExplicitGc = ManagementFactory.getRuntimeMXBean().getInputArguments().contains("-XX:+DisableExplicitGC");
            // one line, and only the reason that matters: a fixed heap (-Xms = -Xmx, as in Aikar's flags) is usually
            // deliberate, so it isn't worth a warning on top of the GC flag
            if (fixedHeap || noExplicitGc) {
                System.out.println("[Hexa] Idle memory release is off with these JVM flags (" + (fixedHeap ? "-Xms equals -Xmx" : "-XX:+DisableExplicitGC")
                    + "). That's fine for a fixed-size server; set memory.release-after-idle-minutes: 0 in hexa.yml to hide this.");
                blocked = true;
                return;
            }
        }
        if (!Bukkit.getOnlinePlayers().isEmpty()) {
            emptySince = -1L;
            released = false;
            return;
        }
        final long now = System.currentTimeMillis();
        if (emptySince < 0L) {
            emptySince = now;
            return;
        }
        if (!released && now - emptySince >= idleMinutes * 60_000L) {
            released = true;
            final Runtime runtime = Runtime.getRuntime();
            final long before = runtime.totalMemory();
            System.gc();
            final long after = runtime.totalMemory();
            System.out.println("[Hexa] Server empty for " + idleMinutes + " min: released memory, heap " + (before >> 20) + " MB -> " + (after >> 20) + " MB");
        }
    }
}
