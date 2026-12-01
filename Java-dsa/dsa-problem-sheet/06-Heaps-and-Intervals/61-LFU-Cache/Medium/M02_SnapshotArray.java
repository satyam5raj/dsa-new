/*
 * ============================================================================
 *  MEDIUM 02 : SNAPSHOT ARRAY                                 LeetCode #1146
 *  https://leetcode.com/problems/snapshot-array/
 *  Stage 6 · Pattern 61 · LFU Cache
 *  Run:  java M02_SnapshotArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    SnapshotArray(length) all zeros; set(index, val); snap() returns snap_id (0, 1, ...);
 *    get(index, snap_id) = value at that index when that snapshot was taken.
 *    length and calls up to 5·10^4.
 *
 *  HOW TO THINK ABOUT IT
 *    Copying the whole array per snap is O(length) each -> 2.5·10^9 work. Instead store, per
 *    index, only the CHANGES: a list of (snapId, value) in increasing snapId. A set during
 *    snap s overwrites the entry for s (or appends). get(i, s) = the value of the LAST entry
 *    with snapId <= s -> binary search (or TreeMap.floorEntry).
 *
 *        set(0,5) [snap 0], snap() -> 0, set(0,6) [snap 1]
 *        index 0 history: (0,5) (1,6) ; get(0, 0) -> floor(0) -> 5
 *
 *  APPROACH 1 · COPY THE ARRAY ON EVERY SNAP             snap O(length), get O(1)
 *  APPROACH 2 · PER-INDEX TreeMap<snapId, value>         set/get O(log s)
 *  APPROACH 3 · PER-INDEX LIST + BINARY SEARCH (best)    set O(1), get O(log s), compact
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Copy:  "Clone the array at each snapshot."
 *    Tree:  "Each index keeps a sorted map of snapshot id to value; get uses floorEntry."
 *    List:  "Snapshot ids only grow, so each index's history list is already sorted. set appends or
 *            overwrites the last entry if it's for the current snap; get binary-searches the last
 *            entry with id ≤ snap_id."
 *
 *  EDGE CASES   get before any set (0); several sets in one snapshot (last one wins).
 * ============================================================================
 */

import java.util.*;

public class M02_SnapshotArray {

    interface SA { void set(int i, int v); int snap(); int get(int i, int s); }

    static class Copying implements SA {
        int[] cur; final List<int[]> snaps = new ArrayList<>();
        Copying(int n) { cur = new int[n]; }
        public void set(int i, int v) { cur[i] = v; }
        public int snap() { snaps.add(cur.clone()); return snaps.size() - 1; }
        public int get(int i, int s) { return snaps.get(s)[i]; }
    }

    static class TreeSA implements SA {
        final List<TreeMap<Integer, Integer>> h = new ArrayList<>(); int snapId = 0;
        TreeSA(int n) { for (int i = 0; i < n; i++) { TreeMap<Integer, Integer> t = new TreeMap<>(); t.put(0, 0); h.add(t); } }
        public void set(int i, int v) { h.get(i).put(snapId, v); }
        public int snap() { return snapId++; }
        public int get(int i, int s) { return h.get(i).floorEntry(s).getValue(); }
    }

    static class SnapshotArray implements SA {
        private final List<List<int[]>> hist = new ArrayList<>();     // per index: {snapId, value}
        private int snapId = 0;
        SnapshotArray(int length) { for (int i = 0; i < length; i++) { List<int[]> l = new ArrayList<>(); l.add(new int[]{0, 0}); hist.add(l); } }
        public void set(int index, int val) {
            List<int[]> l = hist.get(index);
            int[] last = l.get(l.size() - 1);
            if (last[0] == snapId) last[1] = val; else l.add(new int[]{snapId, val});
        }
        public int snap() { return snapId++; }
        public int get(int index, int snap_id) {
            List<int[]> l = hist.get(index);
            int lo = 0, hi = l.size() - 1;                             // last entry with id <= snap_id
            while (lo < hi) { int mid = (lo + hi + 1) >>> 1; if (l.get(mid)[0] <= snap_id) lo = mid; else hi = mid - 1; }
            return l.get(lo)[1];
        }
    }

    public static void main(String[] args) {
        SnapshotArray s = new SnapshotArray(3);
        s.set(0, 5); int id = s.snap(); s.set(0, 6);
        check("example", List.of(0, 5), List.of(id, s.get(0, 0)));
        Random r = new Random(207);
        for (int t = 0; t < 100; t++) {
            int n = 1 + r.nextInt(6);
            SA a = new Copying(n), b = new TreeSA(n), c = new SnapshotArray(n);
            int snaps = 0;
            for (int op = 0; op < 60; op++) {
                int k = r.nextInt(3);
                if (k == 0) { int i = r.nextInt(n), v = r.nextInt(50); a.set(i, v); b.set(i, v); c.set(i, v); }
                else if (k == 1 || snaps == 0) { a.snap(); b.snap(); same("snap id", snaps, c.snap()); snaps++; }
                else { int i = r.nextInt(n), sid = r.nextInt(snaps); int w = a.get(i, sid); same("tree", w, b.get(i, sid)); same("list", w, c.get(i, sid)); }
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
