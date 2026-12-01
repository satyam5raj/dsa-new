/*
 * ============================================================================
 *  EASY 01 : RANSOM NOTE                                      LeetCode #383
 *  https://leetcode.com/problems/ransom-note/
 *  Stage 1 · Pattern 05 · Frequency Counting
 *  Run:  java E01_RansomNote.java
 * ============================================================================
 *
 *  PROBLEM
 *    Can ransomNote be built from the letters of magazine (each letter used once)?
 *      "aa", "aab" -> true        "aa", "ab" -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Order is irrelevant; only "how many of each letter" matters.
 *
 *      magazine "aab"   ->  a:2 b:1     (supply)
 *      note     "aa"    ->  a:2         (demand)
 *      demand <= supply for every letter -> true
 *
 *    Count the magazine, then "spend" letters for the note; going negative = fail.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each note letter, find and delete it from a list of magazine letters.
 *    2. Count with a HashMap, decrement for the note.
 *    3. Lowercase only -> int[26]. Quick reject if note is longer than magazine.
 *
 *  APPROACH 1 · BRUTE FORCE — find & delete in a list    Time O(n·m)  Space O(m)
 *  APPROACH 2 · HASHMAP COUNTS                           Time O(n+m)  Space O(k)
 *  APPROACH 3 · int[26] COUNTS (best)                    Time O(n+m)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The list search is O(m) per letter. The count table answers "is there an
 *    'a' left?" in O(1).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Put magazine letters in a list; for each note letter remove one
 *            occurrence or fail: O(n·m)."
 *    Map:   "Count magazine letters, then decrement for each note letter; if any
 *            count would go below zero, return false. O(n+m)."
 *    Array: "Only lowercase letters, so an int[26] replaces the map: O(1) space."
 *
 *  EDGE CASES   note longer than magazine; empty note -> true.
 * ============================================================================
 */

import java.util.*;

public class E01_RansomNote {

    // APPROACH 1: find and delete in a list
    static boolean canConstructBrute(String note, String magazine) {
        List<Character> letters = new ArrayList<>();
        for (char c : magazine.toCharArray()) letters.add(c);
        for (char c : note.toCharArray()) if (!letters.remove(Character.valueOf(c))) return false;
        return true;
    }

    // APPROACH 2: HashMap counts
    static boolean canConstructMap(String note, String magazine) {
        Map<Character, Integer> cnt = new HashMap<>();
        for (char c : magazine.toCharArray()) cnt.merge(c, 1, Integer::sum);
        for (char c : note.toCharArray()) {
            int left = cnt.getOrDefault(c, 0);
            if (left == 0) return false;
            cnt.put(c, left - 1);
        }
        return true;
    }

    // APPROACH 3: int[26]
    static boolean canConstruct(String note, String magazine) {
        if (note.length() > magazine.length()) return false;   // quick reject
        int[] cnt = new int[26];
        for (int i = 0; i < magazine.length(); i++) cnt[magazine.charAt(i) - 'a']++;
        for (int i = 0; i < note.length(); i++) if (--cnt[note.charAt(i) - 'a'] < 0) return false;
        return true;
    }

    public static void main(String[] args) {
        check("a / b", false, canConstruct("a", "b"));
        check("aa / ab", false, canConstruct("aa", "ab"));
        check("aa / aab", true, canConstruct("aa", "aab"));
        check("empty note", true, canConstruct("", "xyz"));
        Random r = new Random(1);
        for (int t = 0; t < 500; t++) {
            String note = randString(r, r.nextInt(6), "abc"), mag = randString(r, r.nextInt(8), "abc");
            boolean want = canConstructBrute(note, mag);
            same("map " + note + "/" + mag, want, canConstructMap(note, mag));
            same("array " + note + "/" + mag, want, canConstruct(note, mag));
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
