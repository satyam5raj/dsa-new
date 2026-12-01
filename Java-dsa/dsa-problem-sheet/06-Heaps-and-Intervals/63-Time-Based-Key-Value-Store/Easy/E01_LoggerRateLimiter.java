/*
 * ============================================================================
 *  EASY 01 : LOGGER RATE LIMITER                              LeetCode #359 (premium)
 *  https://leetcode.com/problems/logger-rate-limiter/
 *  Stage 6 · Pattern 63 · Time-Based Key-Value Store
 *  Run:  java E01_LoggerRateLimiter.java
 * ============================================================================
 *
 *  PROBLEM
 *    shouldPrintMessage(timestamp, message): a message may print at most once every 10
 *    seconds (if printed at t, it's blocked until t + 10). Timestamps are non-decreasing.
 *      (1,"foo") T, (2,"bar") T, (3,"foo") F, (8,"bar") F, (10,"foo") F, (11,"foo") T
 *
 *  HOW TO THINK ABOUT IT
 *    Only the LAST PRINTED time per message matters -> map message -> next allowed time.
 *    Memory grows with distinct messages; to bound it, keep a queue of (time, message) of
 *    recent prints and purge entries older than 10 s (both from the queue and the set).
 *
 *  APPROACH 1 · LIST OF ALL PRINTS, SCAN BACKWARDS       O(n) per call
 *  APPROACH 2 · MAP message -> next allowed time (best)  O(1) per call
 *  APPROACH 3 · QUEUE + SET OF RECENT MESSAGES           O(1) amortised, memory bounded by 10 s
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan:  "Look back through printed messages for the same text within 10 seconds."
 *    Map:   "Remember when each message may print again; allow if now ≥ that time, then update."
 *    Queue: "Keep only the last 10 seconds of printed messages in a queue and a set; evict expired
 *            ones before checking."
 *
 *  EDGE CASES   exactly 10 seconds later is allowed; a blocked message doesn't reset the timer.
 * ============================================================================
 */

import java.util.*;

public class E01_LoggerRateLimiter {

    interface L { boolean shouldPrintMessage(int t, String m); }

    static class Scan implements L {
        final List<Object[]> printed = new ArrayList<>();
        public boolean shouldPrintMessage(int t, String m) {
            for (int i = printed.size() - 1; i >= 0; i--) if (printed.get(i)[1].equals(m) && t - (int) printed.get(i)[0] < 10) return false;
            printed.add(new Object[]{t, m});
            return true;
        }
    }

    static class Logger implements L {
        private final Map<String, Integer> nextAllowed = new HashMap<>();
        public boolean shouldPrintMessage(int timestamp, String message) {
            if (timestamp < nextAllowed.getOrDefault(message, Integer.MIN_VALUE)) return false;
            nextAllowed.put(message, timestamp + 10);
            return true;
        }
    }

    static class QueueLogger implements L {
        final Deque<Object[]> q = new ArrayDeque<>(); final Set<String> recent = new HashSet<>();
        public boolean shouldPrintMessage(int t, String m) {
            while (!q.isEmpty() && t - (int) q.peekFirst()[0] >= 10) recent.remove((String) q.pollFirst()[1]);
            if (recent.contains(m)) return false;
            q.addLast(new Object[]{t, m}); recent.add(m);
            return true;
        }
    }

    public static void main(String[] args) {
        Logger lg = new Logger();
        check("example", List.of(true, true, false, false, false, true),
              List.of(lg.shouldPrintMessage(1, "foo"), lg.shouldPrintMessage(2, "bar"), lg.shouldPrintMessage(3, "foo"),
                      lg.shouldPrintMessage(8, "bar"), lg.shouldPrintMessage(10, "foo"), lg.shouldPrintMessage(11, "foo")));
        Random r = new Random(216);
        for (int t = 0; t < 100; t++) {
            L a = new Scan(), b = new Logger(), c = new QueueLogger();
            int time = 0;
            for (int op = 0; op < 60; op++) {
                time += r.nextInt(4);
                String m = "m" + r.nextInt(4);
                boolean w = a.shouldPrintMessage(time, m);
                same("map", w, b.shouldPrintMessage(time, m));
                same("queue", w, c.shouldPrintMessage(time, m));
            }
        }
        summary();
    }

    // ─────────────────────────── tiny test helper ───────────────────────────
    static int passed = 0, total = 0;

    static void check(String label, Object expected, Object actual) {
        String e = fmt(expected), a = fmt(actual);
        total++; if (e.equals(a)) passed++;
        System.out.printf("   %s  %-44s -> %s%s%n", e.equals(a) ? "PASS" : "FAIL", label, a,
                e.equals(a) ? "" : "   (expected " + e + ")");
    }

    /** Silent check used by random tests: prints only when something is wrong. */
    static void same(String label, Object expected, Object actual) {
        String e = fmt(expected), a = fmt(actual);
        total++; if (e.equals(a)) passed++;
        else System.out.printf("   FAIL  %s -> %s   (expected %s)%n", label, a, e);
    }

    static String fmt(Object o) {
        if (o instanceof int[] x) return Arrays.toString(x);
        if (o instanceof long[] x) return Arrays.toString(x);
        if (o instanceof double[] x) return Arrays.toString(x);
        if (o instanceof boolean[] x) return Arrays.toString(x);
        if (o instanceof char[] x) return new String(x);
        if (o instanceof Object[] x) return Arrays.deepToString(x);
        if (o instanceof Double d) return String.format("%.5f", d);
        if (o instanceof Collection<?> c) { StringJoiner j = new StringJoiner(", ", "[", "]"); for (Object x : c) j.add(fmt(x)); return j.toString(); }
        return String.valueOf(o);
    }

    static int[] randArray(Random r, int n, int lo, int hi) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = lo + r.nextInt(hi - lo + 1);
        return a;
    }

    static String randString(Random r, int n, String alphabet) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(alphabet.charAt(r.nextInt(alphabet.length())));
        return sb.toString();
    }

    static void summary() {
        System.out.println("   " + passed + "/" + total + " checks passed");
        if (passed != total) System.exit(1);
    }
}
