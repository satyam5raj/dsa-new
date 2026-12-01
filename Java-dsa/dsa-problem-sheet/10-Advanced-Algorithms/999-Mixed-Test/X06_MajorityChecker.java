/*
 * ============================================================================
 *  MIXED 06 : ONLINE MAJORITY ELEMENT IN SUBARRAY             LeetCode #1157
 *  https://leetcode.com/problems/online-majority-element-in-subarray/
 *  Stage 10 · Mixed Test   ->  PATTERN: segment tree with a Boyer–Moore merge (+ binary search to verify)
 *  Run:  java X06_MajorityChecker.java
 * ============================================================================
 *
 *  PROBLEM
 *    MajorityChecker(arr) (n <= 2·10^4); query(left, right, threshold) returns an element occurring at least
 *    threshold times in arr[left..right], where 2·threshold > right − left + 1 (so it's a strict majority),
 *    or -1. Up to 10^4 queries.
 *      [1,1,2,2,1,1]: query(0,5,4) -> 1; query(0,3,3) -> -1; query(2,3,2) -> 2
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Boyer–Moore voting state (candidate, count) MERGES associatively: equal candidates add counts, different
 *    ones cancel (keep the bigger, count = difference). So a segment tree of vote states yields the only
 *    POSSIBLE majority of any range in O(log n). Then VERIFY its real frequency with binary search in that
 *    value's sorted position list. (Randomised alternative: sample ~20 random positions.)
 *
 *  APPROACH 1 · COUNT FREQUENCIES IN THE RANGE PER QUERY Time O(n) per query
 *  APPROACH 2 · BOYER–MOORE SEGMENT TREE + POSITION LISTS (pattern)   Time O(log n) per query
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Majority voting can be combined across segments, so a segment tree gives me a candidate for any range.
 *     A candidate isn't guaranteed, so I count its occurrences in the range with two binary searches over
 *     its sorted index list and compare with the threshold."
 *
 *  EDGE CASES   no majority -> -1; the candidate from voting exists but falls below threshold.
 * ============================================================================
 */

import java.util.*;

public class X06_MajorityChecker {

    static int brute(int[] a, int l, int r, int th) { Map<Integer, Integer> c = new HashMap<>(); for (int i = l; i <= r; i++) if (c.merge(a[i], 1, Integer::sum) >= th) return a[i]; return -1; }

    static final class MajorityChecker {
        final int n; final int[] cand, cnt; final Map<Integer, List<Integer>> pos = new HashMap<>();
        MajorityChecker(int[] arr) {
            n = arr.length; cand = new int[4 * n]; cnt = new int[4 * n];
            for (int i = 0; i < n; i++) pos.computeIfAbsent(arr[i], k -> new ArrayList<>()).add(i);
            build(1, 0, n - 1, arr);
        }
        private void build(int node, int l, int r, int[] a) { if (l == r) { cand[node] = a[l]; cnt[node] = 1; return; } int m = (l + r) / 2; build(2 * node, l, m, a); build(2 * node + 1, m + 1, r, a); int[] mg = merge(cand[2 * node], cnt[2 * node], cand[2 * node + 1], cnt[2 * node + 1]); cand[node] = mg[0]; cnt[node] = mg[1]; }
        private static int[] merge(int c1, int k1, int c2, int k2) { if (c1 == c2) return new int[]{c1, k1 + k2}; return k1 >= k2 ? new int[]{c1, k1 - k2} : new int[]{c2, k2 - k1}; }
        private int[] query(int node, int l, int r, int ql, int qr) {
            if (qr < l || r < ql) return new int[]{0, 0};
            if (ql <= l && r <= qr) return new int[]{cand[node], cnt[node]};
            int m = (l + r) / 2; int[] a = query(2 * node, l, m, ql, qr), b = query(2 * node + 1, m + 1, r, ql, qr);
            return merge(a[0], a[1], b[0], b[1]);
        }
        int query(int left, int right, int threshold) {
            int c = query(1, 0, n - 1, left, right)[0];
            List<Integer> p = pos.get(c); if (p == null) return -1;
            int occ = upper(p, right) - lower(p, left);
            return occ >= threshold ? c : -1;
        }
        private static int lower(List<Integer> l, int v) { int lo = 0, hi = l.size(); while (lo < hi) { int m = (lo + hi) >>> 1; if (l.get(m) < v) lo = m + 1; else hi = m; } return lo; }
        private static int upper(List<Integer> l, int v) { int lo = 0, hi = l.size(); while (lo < hi) { int m = (lo + hi) >>> 1; if (l.get(m) <= v) lo = m + 1; else hi = m; } return lo; }
    }

    public static void main(String[] args) {
        int[] a = {1, 1, 2, 2, 1, 1}; MajorityChecker mc = new MajorityChecker(a);
        check("query(0,5,4)", 1, mc.query(0, 5, 4)); check("query(0,3,3)", -1, mc.query(0, 3, 3)); check("query(2,3,2)", 2, mc.query(2, 3, 2));
        Random r = new Random(680);
        for (int t = 0; t < 200; t++) {
            int[] arr = randArray(r, 1 + r.nextInt(20), 1, 3); MajorityChecker m = new MajorityChecker(arr);
            for (int q = 0; q < 8; q++) { int l = r.nextInt(arr.length), rr = l + r.nextInt(arr.length - l), len = rr - l + 1, th = len / 2 + 1 + r.nextInt(len - len / 2); same("random", brute(arr, l, rr, th), m.query(l, rr, th)); }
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
