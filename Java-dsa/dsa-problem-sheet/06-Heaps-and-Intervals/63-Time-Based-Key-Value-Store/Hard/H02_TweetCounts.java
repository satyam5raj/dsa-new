/*
 * ============================================================================
 *  HARD 02 : TWEET COUNTS PER FREQUENCY                       LeetCode #1348
 *  https://leetcode.com/problems/tweet-counts-per-frequency/
 *  Stage 6 · Pattern 63 · Time-Based Key-Value Store
 *  Run:  java H02_TweetCounts.java
 * ============================================================================
 *
 *  PROBLEM
 *    recordTweet(name, time) (any order); getTweetCountsPerFrequency(freq, name, start, end)
 *    splits [start, end] into chunks of 60 ("minute"), 3600 ("hour") or 86400 ("day")
 *    seconds (the last chunk may be shorter) and returns the tweet count in each chunk.
 *      record tweet3 at 0, 60, 10; minute [0,59] -> [2]; minute [0,60] -> [2,1]
 *
 *  HOW TO THINK ABOUT IT
 *    Per tweet name keep a TreeMap time -> count (times can repeat and arrive out of order).
 *    For a query, iterate only the entries inside [start, end] (subMap) and bucket each by
 *    (time - start) / chunk. Cost: O(log n + entries in range + number of chunks).
 *
 *  APPROACH 1 · LIST OF TIMES, SCAN EVERYTHING PER QUERY    O(n + chunks)
 *  APPROACH 2 · TreeMap PER NAME + subMap RANGE (best)     O(log n + k + chunks)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "For each recorded time of that tweet inside [start, end], increment its chunk."
 *    Tree: "Times per tweet in a sorted map with counts; the query visits only the range
 *           [start, end] and buckets by offset / chunk size."
 *
 *  EDGE CASES   duplicate times; end not aligned to a chunk (last chunk shorter); start == end.
 * ============================================================================
 */

import java.util.*;

public class H02_TweetCounts {

    static int chunk(String f) { return f.equals("minute") ? 60 : f.equals("hour") ? 3600 : 86400; }

    static class Scan {
        final Map<String, List<Integer>> m = new HashMap<>();
        void recordTweet(String n, int t) { m.computeIfAbsent(n, x -> new ArrayList<>()).add(t); }
        List<Integer> get(String f, String n, int s, int e) {
            int c = chunk(f); Integer[] res = new Integer[(e - s) / c + 1]; Arrays.fill(res, 0);
            for (int t : m.getOrDefault(n, List.of())) if (t >= s && t <= e) res[(t - s) / c]++;
            return Arrays.asList(res);
        }
    }

    static class TweetCounts {
        private final Map<String, TreeMap<Integer, Integer>> tweets = new HashMap<>();
        void recordTweet(String tweetName, int time) { tweets.computeIfAbsent(tweetName, x -> new TreeMap<>()).merge(time, 1, Integer::sum); }
        List<Integer> getTweetCountsPerFrequency(String freq, String tweetName, int startTime, int endTime) {
            int c = chunk(freq);
            Integer[] res = new Integer[(endTime - startTime) / c + 1];
            Arrays.fill(res, 0);
            TreeMap<Integer, Integer> tm = tweets.get(tweetName);
            if (tm != null)
                for (Map.Entry<Integer, Integer> e : tm.subMap(startTime, true, endTime, true).entrySet())
                    res[(e.getKey() - startTime) / c] += e.getValue();
            return Arrays.asList(res);
        }
    }

    public static void main(String[] args) {
        TweetCounts tc = new TweetCounts();
        tc.recordTweet("tweet3", 0); tc.recordTweet("tweet3", 60); tc.recordTweet("tweet3", 10);
        List<Object> got = new ArrayList<>();
        got.add(tc.getTweetCountsPerFrequency("minute", "tweet3", 0, 59));
        got.add(tc.getTweetCountsPerFrequency("minute", "tweet3", 0, 60));
        tc.recordTweet("tweet3", 120);
        got.add(tc.getTweetCountsPerFrequency("hour", "tweet3", 0, 210));
        check("example", List.of(List.of(2), List.of(2, 1), List.of(4)), got);
        Random r = new Random(224);
        String[] fs = {"minute", "hour", "day"};
        for (int t = 0; t < 100; t++) {
            Scan a = new Scan(); TweetCounts b = new TweetCounts();
            for (int op = 0; op < 40; op++) {
                String n = "t" + r.nextInt(2);
                if (r.nextBoolean()) { int tm = r.nextInt(10000); a.recordTweet(n, tm); b.recordTweet(n, tm); }
                else { int s = r.nextInt(8000), e = s + r.nextInt(3000); String f = fs[r.nextInt(3)]; same("counts", a.get(f, n, s, e), b.getTweetCountsPerFrequency(f, n, s, e)); }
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
