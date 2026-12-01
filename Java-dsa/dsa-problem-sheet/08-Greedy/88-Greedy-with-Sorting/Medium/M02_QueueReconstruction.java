/*
 * ============================================================================
 *  MEDIUM 02 : QUEUE RECONSTRUCTION BY HEIGHT                 LeetCode #406
 *  https://leetcode.com/problems/queue-reconstruction-by-height/
 *  Stage 8 · Pattern 88 · Greedy with Sorting
 *  Run:  java M02_QueueReconstruction.java
 * ============================================================================
 *
 *  PROBLEM
 *    people[i] = [h, k]: k = number of people in front with height >= h. Reconstruct the queue.
 *      [[7,0],[4,4],[7,1],[5,0],[6,1],[5,2]] -> [[5,0],[7,0],[5,2],[6,1],[4,4],[7,1]]
 *
 *  HOW TO THINK ABOUT IT
 *    Shorter people are INVISIBLE to a taller person's k. So place the tallest first: process by height
 *    descending (k ascending for equal heights) and insert each person at index k. Everyone already in
 *    the list is >= them, so exactly k of them end up in front; people inserted later are shorter and
 *    don't change anyone's count.
 *
 *  APPROACH 1 · TRY ALL PERMUTATIONS, CHECK k            Time O(n! · n^2)
 *  APPROACH 2 · SORT (h desc, k asc) + INSERT AT k       Time O(n^2)   (list inserts)
 *  APPROACH 3 · SORT (h asc, k desc) + FENWICK "k-th empty slot"   Time O(n log^2 n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Tall people don't care about short ones. So I seat people from tallest to shortest; when someone
 *     arrives, all seated people are at least as tall, so inserting at index k makes their count exactly
 *     right, and later shorter arrivals can't break it."
 *
 *  EDGE CASES   equal heights (k asc order matters); single person.
 * ============================================================================
 */

import java.util.*;

public class M02_QueueReconstruction {

    static boolean valid(int[][] q) {
        for (int i = 0; i < q.length; i++) { int c = 0; for (int j = 0; j < i; j++) if (q[j][0] >= q[i][0]) c++; if (c != q[i][1]) return false; }
        return true;
    }
    static int[][] brute(int[][] p) { return perm(p, 0); }
    private static int[][] perm(int[][] p, int i) {
        if (i == p.length) return valid(p) ? Arrays.stream(p).map(int[]::clone).toArray(int[][]::new) : null;
        for (int j = i; j < p.length; j++) { int[] t = p[i]; p[i] = p[j]; p[j] = t; int[][] r = perm(p, i + 1); t = p[i]; p[i] = p[j]; p[j] = t; if (r != null) return r; }
        return null;
    }

    static int[][] reconstructQueue(int[][] people) {
        int[][] p = people.clone();
        Arrays.sort(p, (a, b) -> a[0] != b[0] ? b[0] - a[0] : a[1] - b[1]);
        List<int[]> q = new ArrayList<>();
        for (int[] x : p) q.add(x[1], x);
        return q.toArray(new int[0][]);
    }

    // Approach 3: shortest first; each person takes the (k+1)-th EMPTY slot among positions not yet
    // taken by shorter people (equal heights: larger k first so equals count correctly).
    static int[][] fenwick(int[][] people) {
        int n = people.length; int[][] p = people.clone();
        Arrays.sort(p, (a, b) -> a[0] != b[0] ? a[0] - b[0] : b[1] - a[1]);
        int[] bit = new int[n + 1];
        for (int i = 1; i <= n; i++) { bit[i]++; int j = i + (i & -i); if (j <= n) bit[j] += bit[i]; }   // all empty
        int[][] out = new int[n][];
        for (int[] x : p) {
            int lo = 1, hi = n;                                          // smallest pos with prefix-empty == k+1
            while (lo < hi) { int mid = (lo + hi) / 2; if (prefix(bit, mid) >= x[1] + 1) hi = mid; else lo = mid + 1; }
            out[lo - 1] = x;
            for (int i = lo; i <= n; i += i & -i) bit[i]--;
        }
        return out;
    }
    private static int prefix(int[] bit, int i) { int s = 0; for (; i > 0; i -= i & -i) s += bit[i]; return s; }

    public static void main(String[] args) {
        int[][] ex = {{7, 0}, {4, 4}, {7, 1}, {5, 0}, {6, 1}, {5, 2}};
        check("example 1", "[[5, 0], [7, 0], [5, 2], [6, 1], [4, 4], [7, 1]]", Arrays.deepToString(reconstructQueue(ex)));
        check("example 1 fenwick", "[[5, 0], [7, 0], [5, 2], [6, 1], [4, 4], [7, 1]]", Arrays.deepToString(fenwick(ex)));
        check("example 2", "[[4, 0], [5, 0], [2, 2], [3, 2], [1, 4], [6, 0]]",
              Arrays.deepToString(reconstructQueue(new int[][]{{6, 0}, {5, 0}, {4, 0}, {3, 2}, {2, 2}, {1, 4}})));
        Random r = new Random(399);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(6); int[][] q = new int[n][];
            for (int i = 0; i < n; i++) { int h = 1 + r.nextInt(5), c = 0; for (int j = 0; j < i; j++) if (q[j][0] >= h) c++; q[i] = new int[]{h, c}; }
            List<int[]> sh = new ArrayList<>(Arrays.asList(q)); Collections.shuffle(sh, r); int[][] in = sh.toArray(new int[0][]);
            String want = Arrays.deepToString(brute(in.clone()));               // the valid queue is unique
            same("greedy", want, Arrays.deepToString(reconstructQueue(in)));
            same("fenwick", want, Arrays.deepToString(fenwick(in)));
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
