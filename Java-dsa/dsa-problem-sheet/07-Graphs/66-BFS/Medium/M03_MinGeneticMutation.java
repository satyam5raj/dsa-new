/*
 * ============================================================================
 *  MEDIUM 03 : MINIMUM GENETIC MUTATION                       LeetCode #433
 *  https://leetcode.com/problems/minimum-genetic-mutation/
 *  Stage 7 · Pattern 66 · BFS
 *  Run:  java M03_MinGeneticMutation.java
 * ============================================================================
 *
 *  PROBLEM
 *    Genes are 8-char strings over A, C, G, T. One mutation changes one character, and every
 *    intermediate gene must be in `bank`. Minimum mutations start -> end, or -1.
 *      start "AACCGGTT", end "AAACGGTA", bank ["AACCGGTA","AACCGCTA","AAACGGTA"] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Word-ladder in miniature: nodes = genes in the bank (+ start), edges = differ in exactly one
 *    position. BFS from start.
 *    Neighbour generation: (a) compare with every bank gene (O(B · 8)), or (b) try all 8 · 3
 *    single-letter changes and look them up in a set (O(24) per gene) — better when the bank is
 *    large.
 *
 *  APPROACH 1 · BFS, NEIGHBOURS BY COMPARING TO THE BANK   Time O(B^2 · 8)
 *  APPROACH 2 · BFS, NEIGHBOURS BY LETTER SUBSTITUTION     Time O(B · 24 · 8)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Compare: "For each gene in the queue, scan the bank for unvisited genes one letter away."
 *    Subst:   "Generate the 24 one-letter variants and keep those in the bank set."
 *
 *  EDGE CASES   end not in bank -> -1; start == end -> 0; start may be outside the bank.
 * ============================================================================
 */

import java.util.*;

public class M03_MinGeneticMutation {

    static int diff(String a, String b) { int d = 0; for (int i = 0; i < a.length(); i++) if (a.charAt(i) != b.charAt(i)) d++; return d; }

    static int viaCompare(String start, String end, String[] bank) {
        boolean[] used = new boolean[bank.length];
        Deque<String> q = new ArrayDeque<>(List.of(start));
        for (int d = 0; !q.isEmpty(); d++)
            for (int k = q.size(); k > 0; k--) {
                String s = q.poll();
                if (s.equals(end)) return d;
                for (int i = 0; i < bank.length; i++) if (!used[i] && diff(s, bank[i]) == 1) { used[i] = true; q.add(bank[i]); }
            }
        return -1;
    }

    static int minMutation(String startGene, String endGene, String[] bank) {
        Set<String> inBank = new HashSet<>(Arrays.asList(bank));
        if (startGene.equals(endGene)) return 0;
        if (!inBank.contains(endGene)) return -1;
        Set<String> seen = new HashSet<>(List.of(startGene));
        Deque<String> q = new ArrayDeque<>(List.of(startGene));
        char[] letters = {'A', 'C', 'G', 'T'};
        for (int d = 0; !q.isEmpty(); d++)
            for (int k = q.size(); k > 0; k--) {
                String s = q.poll();
                if (s.equals(endGene)) return d;
                char[] c = s.toCharArray();
                for (int i = 0; i < c.length; i++) {
                    char o = c[i];
                    for (char x : letters) {
                        if (x == o) continue;
                        c[i] = x;
                        String nx = new String(c);
                        if (inBank.contains(nx) && seen.add(nx)) q.add(nx);
                    }
                    c[i] = o;
                }
            }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 1, minMutation("AACCGGTT", "AACCGGTA", new String[]{"AACCGGTA"}));
        check("example 2", 2, minMutation("AACCGGTT", "AAACGGTA", new String[]{"AACCGGTA", "AACCGCTA", "AAACGGTA"}));
        Random r = new Random(255);
        for (int t = 0; t < 300; t++) {
            String start = randString(r, 4, "ACGT");
            Set<String> b = new LinkedHashSet<>();
            for (int i = 0; i < r.nextInt(25); i++) b.add(randString(r, 4, "ACGT"));
            String end = r.nextBoolean() && !b.isEmpty() ? new ArrayList<>(b).get(r.nextInt(b.size())) : randString(r, 4, "ACGT");
            String[] bank = b.toArray(new String[0]);
            int want = viaCompare(start, end, bank);
            if (!b.contains(end) && !start.equals(end)) want = -1;
            same("random", want, minMutation(start, end, bank));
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
