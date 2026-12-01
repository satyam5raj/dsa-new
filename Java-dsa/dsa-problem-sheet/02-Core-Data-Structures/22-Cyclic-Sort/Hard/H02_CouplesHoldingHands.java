/*
 * ============================================================================
 *  HARD 02 : COUPLES HOLDING HANDS                            LeetCode #765
 *  https://leetcode.com/problems/couples-holding-hands/
 *  Stage 2 · Pattern 22 · Cyclic Sort
 *  Run:  java H02_CouplesHoldingHands.java
 * ============================================================================
 *
 *  PROBLEM
 *    2n seats; person row[i] sits in seat i. Couples are (0,1), (2,3), (4,5)...
 *    A swap exchanges any two people. Minimum swaps so every couple sits side by side
 *    (seats 2k and 2k+1).
 *      [0,2,1,3] -> 1       [3,2,0,1] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Partner of x is x ^ 1 (flips the last bit: 4<->5, 6<->7).
 *    Greedy, like cyclic sort: walk the seat pairs; if seat 2k+1 doesn't hold the
 *    partner of the person in seat 2k, swap the partner INTO seat 2k+1. Each swap
 *    fixes one couple for good, and it's never wrong (proved via cycles below).
 *    A position map pos[person] makes finding the partner O(1).
 *
 *      [0 2 | 1 3]   seat 0 has 0, partner 1 is at seat 2 -> swap seats 1 and 2
 *      [0 1 | 2 3]   done, 1 swap
 *
 *    Graph view: make couches nodes; each couch with two people from different
 *    couples links those couples' couches. The graph is a set of cycles, and a cycle
 *    of c couches needs exactly c - 1 swaps. Answer = n - (number of cycles).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: BFS over seatings, each edge one swap -> exponential (tiny n only).
 *    2. Greedy with linear search for the partner -> O(n^2).
 *    3. Greedy with a position array -> O(n).
 *    4. Union-find on couples, count components (cycles) -> O(n α(n)).
 *
 *  APPROACH 1 · BRUTE FORCE — BFS over seatings           Time exponential
 *  APPROACH 2 · GREEDY + LINEAR PARTNER SEARCH            Time O(n^2)  Space O(1)
 *  APPROACH 3 · GREEDY + POSITION INDEX (best)            Time O(n)    Space O(n)
 *  APPROACH 4 · UNION-FIND: n - #cycles                   Time O(n α(n)) Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The cycle structure proves the greedy is optimal, so there's no search over
 *    swap orders; the position index removes the inner scan.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS:   "Search over seatings with one swap per edge for the minimum: exponential."
 *    Greedy:"For each couch, if the second seat doesn't hold the first person's partner
 *            (x ^ 1), swap the partner in. Each swap completes a couple, and it's optimal
 *            because the mismatched couches form cycles needing size−1 swaps each. A
 *            pos[] array finds partners in O(1), so O(n)."
 *    UF:    "Union the two couples on each couch; answer = couples − connected groups."
 *
 *  EDGE CASES   already seated; one couple; partners in reversed order (1,0) are fine.
 * ============================================================================
 */

import java.util.*;

public class H02_CouplesHoldingHands {

    static boolean done(int[] row) { for (int i = 0; i < row.length; i += 2) if ((row[i] ^ 1) != row[i + 1]) return false; return true; }

    static int minSwapsBFS(int[] row) {
        Map<String, Integer> dist = new HashMap<>();
        Deque<int[]> q = new ArrayDeque<>();
        dist.put(Arrays.toString(row), 0);
        q.add(row.clone());
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            int d = dist.get(Arrays.toString(cur));
            if (done(cur)) return d;
            for (int i = 0; i < cur.length; i++)
                for (int j = i + 1; j < cur.length; j++) {
                    int[] nx = cur.clone();
                    int t = nx[i]; nx[i] = nx[j]; nx[j] = t;
                    if (dist.putIfAbsent(Arrays.toString(nx), d + 1) == null) q.add(nx);
                }
        }
        return -1;
    }

    static int minSwapsLinear(int[] row) {
        int[] a = row.clone();
        int swaps = 0;
        for (int i = 0; i < a.length; i += 2) {
            int partner = a[i] ^ 1;
            if (a[i + 1] == partner) continue;
            int j = i + 2;
            while (a[j] != partner) j++;                       // linear search
            a[j] = a[i + 1]; a[i + 1] = partner;
            swaps++;
        }
        return swaps;
    }

    static int minSwapsCouples(int[] row) {
        int[] a = row.clone(), pos = new int[a.length];
        for (int i = 0; i < a.length; i++) pos[a[i]] = i;
        int swaps = 0;
        for (int i = 0; i < a.length; i += 2) {
            int partner = a[i] ^ 1;
            if (a[i + 1] == partner) continue;
            int j = pos[partner], displaced = a[i + 1];
            a[i + 1] = partner; pos[partner] = i + 1;          // partner sits next to a[i]
            a[j] = displaced; pos[displaced] = j;              // displaced person takes the free seat
            swaps++;
        }
        return swaps;
    }

    static int[] parent;
    static int find(int x) { return parent[x] == x ? x : (parent[x] = find(parent[x])); }
    static int minSwapsUnionFind(int[] row) {
        int couples = row.length / 2, groups = couples;
        parent = new int[couples];
        for (int i = 0; i < couples; i++) parent[i] = i;
        for (int i = 0; i < row.length; i += 2) {
            int a = find(row[i] / 2), b = find(row[i + 1] / 2);
            if (a != b) { parent[a] = b; groups--; }
        }
        return couples - groups;                              // each cycle of c couches costs c - 1
    }

    public static void main(String[] args) {
        check("[0,2,1,3]", 1, minSwapsCouples(new int[]{0, 2, 1, 3}));
        check("[3,2,0,1]", 0, minSwapsCouples(new int[]{3, 2, 0, 1}));
        check("[5,4,2,6,3,1,0,7]", 2, minSwapsCouples(new int[]{5, 4, 2, 6, 3, 1, 0, 7}));
        Random r = new Random(7);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(4);
            List<Integer> p = new ArrayList<>();
            for (int i = 0; i < 2 * n; i++) p.add(i);
            Collections.shuffle(p, r);
            int[] row = p.stream().mapToInt(Integer::intValue).toArray();
            int want = minSwapsBFS(row);
            same("linear " + Arrays.toString(row), want, minSwapsLinear(row));
            same("pos index", want, minSwapsCouples(row));
            same("union find", want, minSwapsUnionFind(row));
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
