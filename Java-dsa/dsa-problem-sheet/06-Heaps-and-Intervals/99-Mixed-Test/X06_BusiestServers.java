/*
 * ============================================================================
 *  MIXED 06 : FIND SERVERS THAT HANDLED MOST NUMBER OF REQUESTS   LeetCode #1606
 *  https://leetcode.com/problems/find-servers-that-handled-most-number-of-requests/
 *  Stage 6 · Mixed Test   ->  PATTERN: TreeSet of free servers + heap of busy ones
 *  Run:  java X06_BusiestServers.java
 * ============================================================================
 *
 *  PROBLEM
 *    k servers. Request i arrives at arrival[i] (strictly increasing) and takes load[i]. It
 *    goes to server (i % k) if free, else the next free server cyclically; dropped if none.
 *    Return all servers with the maximum number of handled requests.
 *      k 3, arrival [1,2,3,4,5], load [5,2,3,3,3] -> [1]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Next free server at or after i % k, wrapping around" = ceiling in a sorted set of free
 *    servers (with wrap to first()). Releases over time = min heap by end time.
 *
 *  HOW TO THINK ABOUT IT
 *    free = TreeSet of server ids; busy = min heap of (endTime, server).
 *    For request i at time t: release busy servers with end <= t into free;
 *    s = free.ceiling(i % k), or free.first() if null; none -> drop.
 *
 *  APPROACH 1 · SCAN k SERVERS CYCLICALLY PER REQUEST    Time O(n · k)
 *  APPROACH 2 · TreeSet + MIN HEAP (pattern)             Time O(n log k)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "Check servers i%k, i%k+1, … with wrap-around for one free at this time."
 *    Tree: "Free servers live in a TreeSet; ceiling(i % k) or first() finds the cyclic next. Busy
 *           servers wait in a heap by finish time and are returned to the set before each request."
 *
 *  EDGE CASES   all busy (dropped); k = 1; finishing exactly at the next arrival frees the server.
 * ============================================================================
 */

import java.util.*;

public class X06_BusiestServers {

    static List<Integer> viaScan(int k, int[] arrival, int[] load) {
        long[] freeAt = new long[k]; int[] cnt = new int[k];
        for (int i = 0; i < arrival.length; i++)
            for (int j = 0; j < k; j++) {
                int s = (i + j) % k;
                if (freeAt[s] <= arrival[i]) { freeAt[s] = (long) arrival[i] + load[i]; cnt[s]++; break; }
            }
        return maxServers(cnt);
    }
    static List<Integer> maxServers(int[] cnt) {
        int max = Arrays.stream(cnt).max().getAsInt();
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < cnt.length; i++) if (cnt[i] == max) res.add(i);
        return res;
    }

    static List<Integer> busiestServers(int k, int[] arrival, int[] load) {
        TreeSet<Integer> free = new TreeSet<>();
        for (int i = 0; i < k; i++) free.add(i);
        PriorityQueue<long[]> busy = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));   // {end, server}
        int[] cnt = new int[k];
        for (int i = 0; i < arrival.length; i++) {
            while (!busy.isEmpty() && busy.peek()[0] <= arrival[i]) free.add((int) busy.poll()[1]);
            if (free.isEmpty()) continue;                              // dropped
            Integer s = free.ceiling(i % k);
            if (s == null) s = free.first();                           // wrap around
            free.remove(s);
            busy.offer(new long[]{(long) arrival[i] + load[i], s});
            cnt[s]++;
        }
        return maxServers(cnt);
    }

    public static void main(String[] args) {
        check("example 1", List.of(1), busiestServers(3, new int[]{1, 2, 3, 4, 5}, new int[]{5, 2, 3, 3, 3}));
        check("example 2", List.of(0), busiestServers(3, new int[]{1, 2, 3, 4}, new int[]{1, 2, 1, 2}));
        check("example 3", List.of(0, 1, 2), busiestServers(3, new int[]{1, 2, 3}, new int[]{10, 12, 11}));
        Random r = new Random(230);
        for (int t = 0; t < 300; t++) {
            int k = 1 + r.nextInt(5), n = 1 + r.nextInt(20);
            int[] arr = new int[n]; int time = 0;
            for (int i = 0; i < n; i++) { time += 1 + r.nextInt(3); arr[i] = time; }
            int[] load = randArray(r, n, 1, 8);
            same("random", viaScan(k, arr, load), busiestServers(k, arr, load));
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
