/*
 * ============================================================================
 *  MEDIUM 05 : MAXIMUM XOR OF TWO NUMBERS IN AN ARRAY         LeetCode #421
 *  https://leetcode.com/problems/maximum-xor-of-two-numbers-in-an-array/
 *  Stage 5 · Pattern 51 · Trie
 *  Run:  java M05_MaxXorTwoNumbers.java
 * ============================================================================
 *
 *  PROBLEM
 *    max(nums[i] XOR nums[j]) over all pairs. n up to 2·10^5, values < 2^31.
 *      [3,10,5,25,2,8] -> 28  (5 XOR 25)
 *
 *  HOW TO THINK ABOUT IT
 *    XOR is maximised by winning the HIGHEST bits first. Store numbers in a BINARY TRIE
 *    from bit 30 down to bit 0. For a number x, walk down choosing the OPPOSITE bit
 *    whenever that child exists (that bit of the XOR becomes 1); otherwise follow the
 *    same bit.
 *        x = 5  = 00101, best partner path picks 1,1,0,1,0 where possible -> 25 = 11001
 *        5 ^ 25 = 11100 = 28
 *
 *    Prefix-set alternative: build the answer bit by bit. Assume the next bit can be 1
 *    (candidate = ans | bit); with the set of all numbers' prefixes, check whether any two
 *    prefixes a, b satisfy a ^ b = candidate  <=>  (candidate ^ a) is in the set.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. All pairs O(n^2).
 *    2. Binary trie, greedy opposite bit -> O(31 · n).
 *    3. Prefix hash set per bit -> O(31 · n), no trie nodes.
 *
 *  APPROACH 1 · ALL PAIRS                                Time O(n^2)    Space O(1)
 *  APPROACH 2 · BINARY TRIE GREEDY (best)                Time O(31 · n) Space O(31 · n)
 *  APPROACH 3 · PREFIX SET, BIT BY BIT                   Time O(31 · n) Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    A higher bit outweighs all lower bits together, so a greedy choice per bit is
 *    optimal, and the trie answers "is there a number with this prefix?" in O(1) per bit.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Pairs: "Try every pair."
 *    Trie:  "Insert each number's bits from the top. For each number, walk the trie preferring the
 *            opposite bit; every time I can, that bit of the XOR is 1. Insert-then-query handles
 *            all pairs."
 *    Set:   "Decide the answer from the top bit down: try setting the bit and check with a hash set
 *            of prefixes whether two prefixes XOR to that candidate."
 *
 *  EDGE CASES   single number -> 0; all equal -> 0.
 * ============================================================================
 */

import java.util.*;

public class M05_MaxXorTwoNumbers {

    static int brute(int[] a) { int best = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) best = Math.max(best, a[i] ^ a[j]); return best; }

    static int findMaximumXOR(int[] nums) {
        int[][] child = new int[nums.length * 31 + 2][2];               // node pool; 0 = missing
        int size = 1, best = 0;
        for (int x : nums) {
            int n = 0;                                                  // insert x
            for (int b = 30; b >= 0; b--) {
                int bit = x >> b & 1;
                if (child[n][bit] == 0) child[n][bit] = size++;
                n = child[n][bit];
            }
            int m = 0, xor = 0;                                         // query best partner
            for (int b = 30; b >= 0; b--) {
                int want = (x >> b & 1) ^ 1;
                if (child[m][want] != 0) { xor |= 1 << b; m = child[m][want]; }
                else m = child[m][want ^ 1];
            }
            best = Math.max(best, xor);
        }
        return best;
    }

    static int viaPrefixSet(int[] nums) {
        int ans = 0, mask = 0;
        for (int b = 30; b >= 0; b--) {
            mask |= 1 << b;
            Set<Integer> prefixes = new HashSet<>();
            for (int x : nums) prefixes.add(x & mask);
            int candidate = ans | 1 << b;
            for (int p : prefixes) if (prefixes.contains(candidate ^ p)) { ans = candidate; break; }
        }
        return ans;
    }

    public static void main(String[] args) {
        check("example 1", 28, findMaximumXOR(new int[]{3, 10, 5, 25, 2, 8}));
        check("example 2", 127, findMaximumXOR(new int[]{14, 70, 53, 83, 49, 91, 36, 80, 92, 51, 66, 70}));
        check("single", 0, findMaximumXOR(new int[]{7}));
        Random r = new Random(126);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(30), 0, r.nextBoolean() ? 64 : Integer.MAX_VALUE - 1);
            int want = brute(a);
            same("trie", want, findMaximumXOR(a));
            same("prefix set", want, viaPrefixSet(a));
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
