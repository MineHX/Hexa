package com.minehx.hexa;

import java.io.File;

/**
 * Renames files written by Pulse (the project Hexa was forked from) to their Hexa names,
 * so a server switching jars keeps its settings. Runs once; does nothing when the Hexa file exists.
 */
public final class LegacyFiles {
    private static final String[][] RENAMES = {
        {"pulse.yml", "hexa.yml"},
        {"pulse-sotw.txt", "hexa-sotw.txt"},
        {"pulse-optimized.txt", "hexa-optimized.txt"},
    };
    private static boolean done;

    private LegacyFiles() {}

    public static synchronized void migrate() {
        if (done) {
            return;
        }
        done = true;
        for (final String[] rename : RENAMES) {
            final File legacy = new File(rename[0]);
            final File current = new File(rename[1]);
            if (legacy.isFile() && !current.exists()) {
                if (legacy.renameTo(current)) {
                    System.out.println("[Hexa] Renamed " + rename[0] + " to " + rename[1]);
                } else {
                    System.out.println("[Hexa] Could not rename " + rename[0] + " to " + rename[1] + "; rename it by hand to keep its settings");
                }
            }
        }
    }
}
