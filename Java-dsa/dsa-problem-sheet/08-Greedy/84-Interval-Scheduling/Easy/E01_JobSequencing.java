/*
 * ============================================================================
 *  EASY 01 : JOB SEQUENCING PROBLEM                           GeeksforGeeks
 *  https://www.geeksforgeeks.org/problems/job-sequencing-problem-1587115620/1
 *  Stage 8 · Pattern 84 · Interval Scheduling
 *  Run:  java E01_JobSequencing.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n jobs, each takes 1 unit of time, has a deadline d (must be done in some slot 1..d) and a profit.
 *    One job per slot. Return [number of jobs done, maximum total profit].
 *      deadlines [4,1,1,1], profits [20,10,40,30] -> [2, 60]
 *
 *  HOW TO THINK ABOUT IT
 *    Most profitable first; put each job in the LATEST free slot <= its deadline (keeps earlier slots
 *    for jobs with tighter deadlines). If no slot is free, skip it.
 *    Finding "latest free slot <= d" by scanning is O(d); a DSU where parent[s] points to the next
 *    free slot at or below s makes it near O(1): after using slot s, union s with s - 1.
 *
 *  APPROACH 1 · ALL SUBSETS + FEASIBILITY (tiny)         Time O(2^n · n log n)
 *  APPROACH 2 · PROFIT-FIRST + SCAN FOR A SLOT           Time O(n log n + n · D)
 *  APPROACH 3 · PROFIT-FIRST + DSU OF FREE SLOTS (best)  Time O(n log n + n α)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Take jobs by decreasing profit; each goes as late as possible before its deadline so it blocks the
 *     fewest other jobs. A union-find over slots jumps straight to the latest free one."
 *
 *  EDGE CASES   many jobs with deadline 1; deadlines larger than n.
 * ============================================================================
 */

import java.util.*;

public class E01_JobSequencing {

    static int[] brute(int[] d, int[] p) {
        int n = d.length, bestCnt = 0, bestProfit = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            List<Integer> dl = new ArrayList<>(); int prof = 0;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { dl.add(d[i]); prof += p[i]; }
            Collections.sort(dl);
            boolean ok = true; for (int k = 0; k < dl.size(); k++) if (dl.get(k) < k + 1) { ok = false; break; }   // EDF feasibility
            if (ok && (prof > bestProfit || (prof == bestProfit && dl.size() > bestCnt))) { bestProfit = prof; bestCnt = dl.size(); }
        }
        return new int[]{bestCnt, bestProfit};
    }

    static int[] scanSlots(int[] d, int[] p) {
        int n = d.length; Integer[] idx = new Integer[n]; for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> p[b] - p[a]);
        int maxD = 0; for (int x : d) maxD = Math.max(maxD, x);
        boolean[] used = new boolean[maxD + 1]; int cnt = 0, prof = 0;
        for (int i : idx) for (int s = d[i]; s >= 1; s--) if (!used[s]) { used[s] = true; cnt++; prof += p[i]; break; }
        return new int[]{cnt, prof};
    }

    static int[] slot;
    static int free(int s) { while (slot[s] != s) { slot[s] = slot[slot[s]]; s = slot[s]; } return s; }
    static int[] jobSequencing(int[] deadline, int[] profit) {
        int n = deadline.length; Integer[] idx = new Integer[n]; for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> profit[b] - profit[a]);
        int maxD = 0; for (int x : deadline) maxD = Math.max(maxD, x);
        slot = new int[maxD + 1]; for (int s = 0; s <= maxD; s++) slot[s] = s;   // slot 0 = "none left"
        int cnt = 0, total = 0;
        for (int i : idx) {
            int s = free(Math.min(deadline[i], maxD));
            if (s == 0) continue;
            slot[s] = s - 1;                                          // used: point to the next lower slot
            cnt++; total += profit[i];
        }
        return new int[]{cnt, total};
    }

    public static void main(String[] args) {
        check("example 1", new int[]{2, 60}, jobSequencing(new int[]{4, 1, 1, 1}, new int[]{20, 10, 40, 30}));
        check("example 2", new int[]{2, 127}, jobSequencing(new int[]{2, 1, 2, 1, 1}, new int[]{100, 19, 27, 25, 15}));
        Random r = new Random(375);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8); int[] d = randArray(r, n, 1, 5), p = randArray(r, n, 1, 30);
            int[] want = brute(d, p);
            same("profit (scan)", want[1], scanSlots(d, p)[1]);
            same("profit (dsu)", want[1], jobSequencing(d, p)[1]);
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
