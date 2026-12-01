/*
 * ============================================================================
 *  MIXED 07 : REWARD TOP K STUDENTS                           LeetCode #2512
 *  https://leetcode.com/problems/reward-top-k-students/
 *  Stage 3 · Mixed Test   ->  PATTERN: Sorting with a custom comparator / top-k heap
 *  Run:  java X07_RewardTopKStudents.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each positive word in a report gives +3 points, each negative word -1. report[i]
 *    belongs to student_id[i]. Return the top k students by points DESC, ties by id ASC.
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Score each item, then "top k by (score desc, id asc)": a custom-key sort, or a
 *    size-k heap when k is small compared to n.
 *
 *  HOW TO THINK ABOUT IT
 *    Put positive/negative words in HashSets so scoring a word is O(1). Score every
 *    report once; then order (points, id) pairs.
 *
 *      positive {smart, brilliant, studious}   negative {not}
 *      "this student is studious" -> +3        "the student is smart" -> +3
 *      ids 1 and 2 tie at 3 -> smaller id first -> [1, 2]
 *
 *  APPROACH 1 · BRUTE FORCE — list.contains per word, full sort   Time O(W · P + n log n)
 *  APPROACH 2 · HASHSETS + FULL SORT                              Time O(W + n log n)
 *  APPROACH 3 · HASHSETS + MIN-HEAP OF SIZE k (best for small k)  Time O(W + n log k)
 *       (W = total words in reports, P = size of the feedback lists)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Score each word by searching the feedback lists, then sort all students."
 *    Sets:  "Put the feedback words in HashSets for O(1) lookups, score each report, and sort
 *            students by points descending, id ascending."
 *    Heap:  "Keep a min-heap of size k whose top is the worst of the current best k (lowest
 *            points, or same points and larger id); then pop and reverse."
 *
 *  EDGE CASES   all zero scores (order by id); negative totals.
 * ============================================================================
 */

import java.util.*;

public class X07_RewardTopKStudents {

    static int[] scores(String[] pos, String[] neg, String[] report, boolean useSets) {
        Set<String> P = new HashSet<>(Arrays.asList(pos)), N = new HashSet<>(Arrays.asList(neg));
        List<String> PL = Arrays.asList(pos), NL = Arrays.asList(neg);
        int[] s = new int[report.length];
        for (int i = 0; i < report.length; i++)
            for (String w : report[i].split(" ")) {
                boolean p = useSets ? P.contains(w) : PL.contains(w), n = useSets ? N.contains(w) : NL.contains(w);
                if (p) s[i] += 3; else if (n) s[i] -= 1;
            }
        return s;
    }

    static List<Integer> topStudentsSort(String[] pos, String[] neg, String[] report, int[] id, int k, boolean sets) {
        int[] s = scores(pos, neg, report, sets);
        Integer[] idx = new Integer[id.length];
        for (int i = 0; i < id.length; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> s[a] != s[b] ? s[b] - s[a] : id[a] - id[b]);
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < k; i++) out.add(id[idx[i]]);
        return out;
    }

    static List<Integer> topStudents(String[] pos, String[] neg, String[] report, int[] id, int k) {
        int[] s = scores(pos, neg, report, true);
        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> s[a] != s[b] ? s[a] - s[b] : id[b] - id[a]);   // worst on top
        for (int i = 0; i < id.length; i++) { pq.offer(i); if (pq.size() > k) pq.poll(); }
        LinkedList<Integer> out = new LinkedList<>();
        while (!pq.isEmpty()) out.addFirst(id[pq.poll()]);
        return out;
    }

    public static void main(String[] args) {
        String[] pos = {"smart", "brilliant", "studious"}, neg = {"not"};
        check("example 1", List.of(1, 2), topStudents(pos, neg, new String[]{"this student is studious", "the student is smart"}, new int[]{1, 2}, 2));
        check("example 2", List.of(2, 1), topStudents(pos, neg, new String[]{"this student is not studious", "the student is smart"}, new int[]{1, 2}, 2));
        Random r = new Random(7);
        String[] vocab = {"good", "bad", "ok", "great", "poor", "fine"};
        for (int t = 0; t < 300; t++) {
            String[] P = {"good", "great"}, N = {"bad", "poor"};
            int n = 1 + r.nextInt(6);
            String[] rep = new String[n];
            List<Integer> ids = new ArrayList<>();
            for (int i = 1; i <= 20; i++) ids.add(i);
            Collections.shuffle(ids, r);
            int[] id = new int[n];
            for (int i = 0; i < n; i++) {
                StringBuilder sb = new StringBuilder();
                for (int w = 1 + r.nextInt(4); w > 0; w--) sb.append(sb.length() > 0 ? " " : "").append(vocab[r.nextInt(vocab.length)]);
                rep[i] = sb.toString();
                id[i] = ids.get(i);
            }
            int k = 1 + r.nextInt(n);
            List<Integer> want = topStudentsSort(P, N, rep, id, k, false);
            same("sets+sort", want, topStudentsSort(P, N, rep, id, k, true));
            same("heap", want, topStudents(P, N, rep, id, k));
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
