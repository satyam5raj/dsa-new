/*
 * ============================================================================
 *  MEDIUM 02 : OPEN THE LOCK                                  LeetCode #752
 *  https://leetcode.com/problems/open-the-lock/
 *  Stage 7 · Pattern 66 · BFS
 *  Run:  java M02_OpenTheLock.java
 * ============================================================================
 *
 *  PROBLEM
 *    A 4-wheel lock starts at "0000". One move turns one wheel by one (9 <-> 0 wraps). Some
 *    combinations are deadends (the lock jams). Minimum moves to reach target, or -1.
 *      deadends ["0201","0101","0102","1212","2002"], target "0202" -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    State graph: 10^4 combinations, each with 8 neighbours. Unweighted -> BFS from "0000",
 *    skipping deadends (treat them as already visited). Check "0000" itself isn't a deadend.
 *    Bidirectional BFS: grow from both "0000" and target, always expanding the smaller
 *    frontier; stop when they meet.
 *
 *  APPROACH 1 · BFS OVER COMBINATIONS (pattern)          Time O(10^4 · 8)
 *  APPROACH 2 · BIDIRECTIONAL BFS                        far fewer states in practice
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS:  "Each combination is a node with 8 neighbours. BFS from 0000 avoiding deadends; the level
 *           at which the target appears is the answer."
 *    Bidi: "Expand alternately from both ends (smaller frontier first); when a new neighbour is in the
 *           other frontier, the two levels add up to the answer."
 *
 *  EDGE CASES   "0000" in deadends -> -1; target == "0000" -> 0.
 * ============================================================================
 */

import java.util.*;

public class M02_OpenTheLock {

    static List<String> neighbours(String s) {
        List<String> res = new ArrayList<>(8);
        char[] c = s.toCharArray();
        for (int i = 0; i < 4; i++) {
            char o = c[i];
            c[i] = (char) ((o - '0' + 1) % 10 + '0'); res.add(new String(c));
            c[i] = (char) ((o - '0' + 9) % 10 + '0'); res.add(new String(c));
            c[i] = o;
        }
        return res;
    }

    static int openLock(String[] deadends, String target) {
        Set<String> seen = new HashSet<>(Arrays.asList(deadends));
        if (seen.contains("0000")) return -1;
        Deque<String> q = new ArrayDeque<>(List.of("0000")); seen.add("0000");
        for (int d = 0; !q.isEmpty(); d++)
            for (int k = q.size(); k > 0; k--) {
                String s = q.poll();
                if (s.equals(target)) return d;
                for (String nx : neighbours(s)) if (seen.add(nx)) q.add(nx);
            }
        return -1;
    }

    static int bidirectional(String[] deadends, String target) {
        Set<String> dead = new HashSet<>(Arrays.asList(deadends));
        if (dead.contains("0000") || dead.contains(target)) return -1;
        if (target.equals("0000")) return 0;
        Set<String> a = new HashSet<>(List.of("0000")), b = new HashSet<>(List.of(target)), seen = new HashSet<>(List.of("0000", target));
        for (int d = 1; !a.isEmpty() && !b.isEmpty(); d++) {
            if (a.size() > b.size()) { Set<String> t = a; a = b; b = t; }
            Set<String> next = new HashSet<>();
            for (String s : a)
                for (String nx : neighbours(s)) {
                    if (b.contains(nx)) return d;
                    if (!dead.contains(nx) && seen.add(nx)) next.add(nx);
                }
            a = next;
        }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 6, openLock(new String[]{"0201", "0101", "0102", "1212", "2002"}, "0202"));
        check("example 2", 1, openLock(new String[]{"8888"}, "0009"));
        check("example 3", -1, openLock(new String[]{"8887", "8889", "8878", "8898", "8788", "8988", "7888", "9888"}, "8888"));
        check("start dead", -1, openLock(new String[]{"0000"}, "8888"));
        Random r = new Random(254);
        for (int t = 0; t < 60; t++) {
            String[] dead = new String[r.nextInt(30)];
            for (int i = 0; i < dead.length; i++) dead[i] = String.format("%04d", r.nextInt(10000));
            String target = String.format("%04d", r.nextInt(10000));
            same("bidirectional", openLock(dead, target), bidirectional(dead, target));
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
