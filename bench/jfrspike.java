import java.nio.file.*; import java.time.*; import java.util.*; import jdk.jfr.consumer.*;
/**
 * Finds the busiest windows of one thread and profiles them: where the spike ticks go.
 * java jfrspike.java file.jfr [windowMs=50] [windows=3] [rows=40] [thread]
 * Record with a short sample period (jdk.ExecutionSample#period=1 ms) so a single tick has enough samples.
 */
public class jfrspike {
    record S(long t, List<String> frames) {}
    public static void main(String[] a) throws Exception {
        long win = (a.length > 1 ? Long.parseLong(a[1]) : 50) * 1_000_000L; int windows = a.length > 2 ? Integer.parseInt(a[2]) : 3;
        int rows = a.length > 3 ? Integer.parseInt(a[3]) : 40; String thread = a.length > 4 ? a[4] : "Server thread";
        List<S> samples = new ArrayList<>(); List<long[]> gcs = new ArrayList<>();
        try (RecordingFile f = new RecordingFile(Path.of(a[0]))) { while (f.hasMoreEvents()) {
            RecordedEvent e = f.readEvent(); String type = e.getEventType().getName(); long t = e.getStartTime().toEpochMilli() * 1_000_000L + e.getStartTime().getNano() % 1_000_000;
            if (type.equals("jdk.GCPhasePause")) { gcs.add(new long[]{t, e.getDuration().toNanos()}); continue; }
            if (!type.equals("jdk.ExecutionSample")) continue;
            RecordedThread th = e.getThread("sampledThread"); if (th == null || !thread.equals(th.getJavaName()) || e.getStackTrace() == null) continue;
            List<String> fr = new ArrayList<>(); for (RecordedFrame x : e.getStackTrace().getFrames()) { String c = x.getMethod().getType().getName(); fr.add(c.substring(c.lastIndexOf('.') + 1) + "." + x.getMethod().getName() + ":" + x.getLineNumber()); }
            samples.add(new S(t, fr));
        } }
        samples.sort(Comparator.comparingLong(S::t));
        // Sliding window: count samples in [t, t+win).
        List<long[]> best = new ArrayList<>(); int j = 0;
        for (int i = 0; i < samples.size(); i++) { while (j < samples.size() && samples.get(j).t < samples.get(i).t + win) j++; best.add(new long[]{samples.get(i).t, j - i}); }
        best.sort((x, y) -> Long.compare(y[1], x[1]));
        List<long[]> picked = new ArrayList<>();
        for (long[] b : best) { if (picked.size() >= windows) break; boolean overlap = false; for (long[] p : picked) if (Math.abs(p[0] - b[0]) < win * 4) overlap = true; if (!overlap) picked.add(b); }
        System.out.printf("samples on '%s': %d%n", thread, samples.size());
        for (long[] p : picked) {
            double gc = 0; for (long[] g : gcs) if (g[0] >= p[0] - win && g[0] < p[0] + win) gc += g[1] / 1e6;
            Map<String, Integer> self = new HashMap<>(), incl = new HashMap<>(); int n = 0;
            for (S s : samples) { if (s.t < p[0] || s.t >= p[0] + win) continue; n++; self.merge(s.frames.get(0), 1, Integer::sum); for (String fr : new HashSet<>(s.frames)) incl.merge(fr, 1, Integer::sum); }
            System.out.printf("%n=== window at %s: %d samples in %d ms, gc pauses nearby %.1f ms%n", LocalTime.ofInstant(Instant.ofEpochMilli(p[0] / 1_000_000), ZoneId.systemDefault()), n, win / 1_000_000, gc);
            System.out.println("-- self"); self.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(15).forEach(e -> System.out.printf("%5d  %s%n", e.getValue(), e.getKey()));
            System.out.println("-- inclusive"); final int total = n; incl.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(rows).forEach(e -> System.out.printf("%5.1f%%  %s%n", e.getValue() * 100.0 / total, e.getKey()));
        }
    }
}
