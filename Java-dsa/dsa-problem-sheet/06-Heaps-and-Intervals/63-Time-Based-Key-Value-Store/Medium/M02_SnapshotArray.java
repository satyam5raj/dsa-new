/*
 * ============================================================================
 *  MEDIUM 02 : SNAPSHOT ARRAY  (revisited as a time-based store)   LeetCode #1146
 *  https://leetcode.com/problems/snapshot-array/
 *  Stage 6 · Pattern 63 · Time-Based Key-Value Store
 *  Run:  java M02_SnapshotArray.java
 *  Full write-up (copying, TreeMap, list + binary search): 06-Heaps-and-Intervals/61-LFU-Cache/Medium/M02_SnapshotArray.java
 * ============================================================================
 *
 *  WHY IT'S A TIME-BASED KEY-VALUE STORE
 *    Map "index" -> key, "snap id" -> timestamp: set writes a version at the current time,
 *    get(index, snap) asks "value at the latest time <= snap". That is LC 981 with integer
 *    keys. Here it's written literally ON TOP of a TimeMap-style structure.
 *
 *  APPROACH 1 · COPY PER SNAPSHOT                        snap O(length)
 *  APPROACH 2 · TimeMap REUSE (keys = indices)           set O(1)*, get O(log v)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Snapshots are timestamps. Each index keeps its versions in time order; a get is a floor search.
 *     Several sets in the same snapshot overwrite the last version."
 * ============================================================================
 */

import java.util.*;

public class M02_SnapshotArray {

    static class Copying {
        int[] cur; final List<int[]> snaps = new ArrayList<>();
        Copying(int n) { cur = new int[n]; }
        void set(int i, int v) { cur[i] = v; } int snap() { snaps.add(cur.clone()); return snaps.size() - 1; } int get(int i, int s) { return snaps.get(s)[i]; }
    }

    static class SnapshotArray {
        private final Map<Integer, List<int[]>> versions = new HashMap<>();   // index -> {time, value}
        private int now = 0;
        SnapshotArray(int length) { }
        void set(int index, int val) {
            List<int[]> l = versions.computeIfAbsent(index, x -> new ArrayList<>());
            if (!l.isEmpty() && l.get(l.size() - 1)[0] == now) l.get(l.size() - 1)[1] = val;
            else l.add(new int[]{now, val});
        }
        int snap() { return now++; }
        int get(int index, int snapId) {
            List<int[]> l = versions.get(index);
            if (l == null) return 0;
            int lo = 0, hi = l.size() - 1, ans = -1;
            while (lo <= hi) { int m = (lo + hi) >>> 1; if (l.get(m)[0] <= snapId) { ans = m; lo = m + 1; } else hi = m - 1; }
            return ans < 0 ? 0 : l.get(ans)[1];
        }
    }

    public static void main(String[] args) {
        SnapshotArray s = new SnapshotArray(3);
        s.set(0, 5); int id = s.snap(); s.set(0, 6);
        check("example", List.of(0, 5), List.of(id, s.get(0, 0)));
        Random r = new Random(219);
        for (int t = 0; t < 100; t++) {
            int n = 1 + r.nextInt(6);
            Copying a = new Copying(n); SnapshotArray b = new SnapshotArray(n);
            int snaps = 0;
            for (int op = 0; op < 60; op++) {
                int k = r.nextInt(3);
                if (k == 0) { int i = r.nextInt(n), v = r.nextInt(50); a.set(i, v); b.set(i, v); }
                else if (k == 1 || snaps == 0) { a.snap(); b.snap(); snaps++; }
                else { int i = r.nextInt(n), sid = r.nextInt(snaps); same("get", a.get(i, sid), b.get(i, sid)); }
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
