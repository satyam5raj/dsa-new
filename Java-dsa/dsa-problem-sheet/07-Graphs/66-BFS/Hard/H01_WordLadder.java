/*
 * ============================================================================
 *  HARD 01 : WORD LADDER                                      LeetCode #127
 *  https://leetcode.com/problems/word-ladder/
 *  Stage 7 · Pattern 66 · BFS
 *  Run:  java H01_WordLadder.java
 * ============================================================================
 *
 *  PROBLEM
 *    Transform beginWord to endWord changing one letter at a time; every intermediate word must
 *    be in wordList. Return the number of WORDS in the shortest sequence, or 0.
 *    Up to 5000 words of length ≤ 10.
 *      hit -> cog with [hot,dot,dog,lot,log,cog] -> 5 (hit hot dot dog cog)
 *
 *  HOW TO THINK ABOUT IT
 *    Implicit graph, unweighted -> BFS. The cost is in finding neighbours:
 *      (a) compare the word with every word in the list: O(N · L) per word -> O(N^2 · L)
 *      (b) generate all L · 25 one-letter variants and look them up in a hash set: O(L · 26 · L)
 *      (c) bidirectional BFS on top of (b): expand the smaller frontier, stop when frontiers meet.
 *
 *  APPROACH 1 · BFS, PAIRWISE COMPARISON                 Time O(N^2 · L)
 *  APPROACH 2 · BFS, LETTER SUBSTITUTION (pattern)       Time O(N · 26 · L^2)
 *  APPROACH 3 · BIDIRECTIONAL BFS                        roughly square root of the explored states
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Pairs: "BFS where neighbours are the unvisited words differing in exactly one letter."
 *    Subst: "Instead of scanning the list, change each position to each letter and check a set;
 *            remove words from the set when visited."
 *    Bidi:  "Search from both ends, always growing the smaller side; when a generated word is in the
 *            other side's frontier, the ladder is complete."
 *
 *  EDGE CASES   endWord not in the list -> 0; beginWord need not be in the list.
 * ============================================================================
 */

import java.util.*;

public class H01_WordLadder {

    static boolean oneApart(String a, String b) { int d = 0; for (int i = 0; i < a.length() && d < 2; i++) if (a.charAt(i) != b.charAt(i)) d++; return d == 1; }

    static int viaPairs(String begin, String end, List<String> words) {
        boolean[] used = new boolean[words.size()];
        Deque<String> q = new ArrayDeque<>(List.of(begin));
        for (int len = 1; !q.isEmpty(); len++)
            for (int k = q.size(); k > 0; k--) {
                String w = q.poll();
                if (w.equals(end)) return len;
                for (int i = 0; i < words.size(); i++) if (!used[i] && oneApart(w, words.get(i))) { used[i] = true; q.add(words.get(i)); }
            }
        return 0;
    }

    static int ladderLength(String beginWord, String endWord, List<String> wordList) {
        Set<String> dict = new HashSet<>(wordList);
        if (!dict.contains(endWord)) return 0;
        Deque<String> q = new ArrayDeque<>(List.of(beginWord));
        dict.remove(beginWord);
        for (int len = 1; !q.isEmpty(); len++)
            for (int k = q.size(); k > 0; k--) {
                String w = q.poll();
                if (w.equals(endWord)) return len;
                char[] c = w.toCharArray();
                for (int i = 0; i < c.length; i++) {
                    char o = c[i];
                    for (char x = 'a'; x <= 'z'; x++) {
                        if (x == o) continue;
                        c[i] = x;
                        String nx = new String(c);
                        if (dict.remove(nx)) q.add(nx);                // remove = mark visited
                    }
                    c[i] = o;
                }
            }
        return 0;
    }

    static int bidirectional(String begin, String end, List<String> words) {
        Set<String> dict = new HashSet<>(words);
        if (!dict.contains(end)) return 0;
        Set<String> a = new HashSet<>(List.of(begin)), b = new HashSet<>(List.of(end));
        dict.remove(begin); dict.remove(end);
        if (begin.equals(end)) return 1;
        for (int len = 2; !a.isEmpty() && !b.isEmpty(); len++) {
            if (a.size() > b.size()) { Set<String> t = a; a = b; b = t; }
            Set<String> next = new HashSet<>();
            for (String w : a) {
                char[] c = w.toCharArray();
                for (int i = 0; i < c.length; i++) {
                    char o = c[i];
                    for (char x = 'a'; x <= 'z'; x++) {
                        if (x == o) continue;
                        c[i] = x;
                        String nx = new String(c);
                        if (b.contains(nx)) return len;
                        if (dict.remove(nx)) next.add(nx);
                    }
                    c[i] = o;
                }
            }
            a = next;
        }
        return 0;
    }

    public static void main(String[] args) {
        check("example 1", 5, ladderLength("hit", "cog", List.of("hot", "dot", "dog", "lot", "log", "cog")));
        check("example 2", 0, ladderLength("hit", "cog", List.of("hot", "dot", "dog", "lot", "log")));
        Random r = new Random(257);
        for (int t = 0; t < 300; t++) {
            Set<String> s = new LinkedHashSet<>();
            for (int i = 0; i < r.nextInt(30); i++) s.add(randString(r, 3, "abcd"));
            String begin = randString(r, 3, "abcd"), end = r.nextBoolean() && !s.isEmpty() ? new ArrayList<>(s).get(r.nextInt(s.size())) : randString(r, 3, "abcd");
            if (begin.equals(end)) continue;
            List<String> words = new ArrayList<>(s);
            int want = s.contains(end) ? viaPairs(begin, end, words) : 0;
            same("subst", want, ladderLength(begin, end, words));
            same("bidi", want, bidirectional(begin, end, words));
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
