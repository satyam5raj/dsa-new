/*
 * ============================================================================
 *  MEDIUM 01 : GROUP ANAGRAMS                                 LeetCode #49
 *  https://leetcode.com/problems/group-anagrams/
 *  Stage 1 · Pattern 04 · Hash Map and Hash Set
 *  Run:  java M01_GroupAnagrams.java
 * ============================================================================
 *
 *  PROBLEM
 *    Group words that are anagrams of each other.
 *      ["eat","tea","tan","ate","nat","bat"] -> [["eat","tea","ate"],["tan","nat"],["bat"]]
 *
 *  HOW TO THINK ABOUT IT
 *    Anagrams share a SIGNATURE that doesn't depend on letter order. Use it as
 *    the map key and the group as the value:
 *
 *       word   sorted key   count key (a..z)
 *       eat    "aet"        "1,0,0,0,1,...,1,..."
 *       tea    "aet"        same
 *       tan    "ant"        ...
 *
 *       map:  "aet" -> [eat, tea, ate]   "ant" -> [tan, nat]   "abt" -> [bat]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: compare every word with every group representative using an
 *       anagram check -> O(n^2 * k).
 *    2. Key = sorted letters -> O(n * k log k).
 *    3. Key = 26 letter counts -> O(n * k) (better for long words).
 *    Note: the key must be a String/List, not a char[] or int[] (identity hash).
 *
 *  APPROACH 1 · BRUTE FORCE — compare with each group     Time O(n^2 · k)    Space O(nk)
 *  APPROACH 2 · SORTED-STRING KEY                         Time O(n · k log k) Space O(nk)
 *  APPROACH 3 · LETTER-COUNT KEY (best for long words)    Time O(n · k)      Space O(nk)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The map replaces "find my group" (scan all groups) with one O(1) lookup.
 *    The count key avoids sorting each word.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each word, find an existing group whose first word is an anagram
 *            of it: O(n^2·k)."
 *    Sorted:"Anagrams have the same sorted letters, so that's my HashMap key:
 *            O(n·k log k)."
 *    Count: "Even cheaper: a 26-count signature built in O(k), turned into a
 *            string key. O(n·k) total."
 *
 *  EDGE CASES   empty string ""; single word; all distinct.
 * ============================================================================
 */

import java.util.*;

public class M01_GroupAnagrams {

    // APPROACH 1: compare each word with each group's first word
    static List<List<String>> groupBrute(String[] strs) {
        List<List<String>> groups = new ArrayList<>();
        for (String w : strs) {
            List<String> home = null;
            for (List<String> g : groups) if (isAnagram(g.get(0), w)) { home = g; break; }
            if (home == null) groups.add(home = new ArrayList<>());
            home.add(w);
        }
        return groups;
    }
    private static boolean isAnagram(String a, String b) {
        if (a.length() != b.length()) return false;
        int[] c = new int[26];
        for (int i = 0; i < a.length(); i++) { c[a.charAt(i) - 'a']++; c[b.charAt(i) - 'a']--; }
        for (int x : c) if (x != 0) return false;
        return true;
    }

    // APPROACH 2: sorted letters as the key
    static List<List<String>> groupSorted(String[] strs) {
        Map<String, List<String>> map = new HashMap<>();
        for (String w : strs) {
            char[] c = w.toCharArray();
            Arrays.sort(c);
            map.computeIfAbsent(new String(c), k -> new ArrayList<>()).add(w);
        }
        return new ArrayList<>(map.values());
    }

    // APPROACH 3: letter counts as the key
    static List<List<String>> groupAnagrams(String[] strs) {
        Map<String, List<String>> map = new HashMap<>();
        for (String w : strs) {
            int[] cnt = new int[26];
            for (char ch : w.toCharArray()) cnt[ch - 'a']++;
            String key = Arrays.toString(cnt);                 // e.g. "[1, 0, 0, ...]"
            map.computeIfAbsent(key, k -> new ArrayList<>()).add(w);
        }
        return new ArrayList<>(map.values());
    }

    /** Groups come back in any order: sort words in each group, then the groups. */
    static List<List<String>> canon(List<List<String>> g) {
        List<List<String>> out = new ArrayList<>();
        for (List<String> x : g) { List<String> c = new ArrayList<>(x); Collections.sort(c); out.add(c); }
        out.sort(Comparator.comparing(Object::toString));
        return out;
    }

    public static void main(String[] args) {
        String[] ex = {"eat", "tea", "tan", "ate", "nat", "bat"};
        check("example", canon(List.of(List.of("ate", "eat", "tea"), List.of("nat", "tan"), List.of("bat"))), canon(groupAnagrams(ex)));
        check("[\"\"]", List.of(List.of("")), canon(groupAnagrams(new String[]{""})));
        check("sorted key", canon(groupBrute(ex)), canon(groupSorted(ex)));
        Random r = new Random(4);
        for (int t = 0; t < 300; t++) {
            String[] a = new String[1 + r.nextInt(8)];
            for (int i = 0; i < a.length; i++) a[i] = randString(r, r.nextInt(4), "abc");
            List<List<String>> want = canon(groupBrute(a));
            same("sorted " + Arrays.toString(a), want, canon(groupSorted(a)));
            same("count " + Arrays.toString(a), want, canon(groupAnagrams(a)));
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
