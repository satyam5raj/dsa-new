/*
 * ============================================================================
 *  HARD 03 : STICKERS TO SPELL WORD                           LeetCode #691
 *  https://leetcode.com/problems/stickers-to-spell-word/
 *  Stage 4 · Pattern 39 · Pruning
 *  Run:  java H03_StickersToSpellWord.java
 * ============================================================================
 *
 *  PROBLEM
 *    Unlimited copies of each sticker (a word); cut out letters and rearrange them to
 *    spell target. Minimum number of stickers, or -1.  n ≤ 50 stickers, target ≤ 15.
 *      stickers ["with","example","science"], target "thehat" -> 3
 *      stickers ["notice","possible"], target "basicbasic" -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    State = the letters still missing. Using a sticker removes the letters it has.
 *    Answer(state) = 1 + min over stickers of Answer(state minus sticker).
 *
 *    Prunes:
 *      1. ORDER DOESN'T MATTER -> force a canonical order: the FIRST missing letter
 *         must be covered by some sticker eventually, so only try stickers that
 *         contain it. Huge branching cut, no lost answers.
 *      2. MEMO the missing-letter multiset (sorted string) -> each state solved once.
 *      3. Drop stickers dominated by another (optional) and letters that no sticker
 *         has -> -1 immediately.
 *
 *      "thehat" missing {a,e,h,h,t,t}; first missing letter 'a' -> only "example"
 *      contains 'a' -> missing {h,h,t,t} -> 'h' -> "with" -> {h,t} -> "with" -> {} : 3
 *
 *    Bitmask DP (better): target positions as bits; dp[mask] = min stickers to cover
 *    the positions in mask. From each reachable mask, apply each sticker greedily to
 *    uncovered positions. 2^15 states x 50 stickers x 15.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. DFS trying every sticker on every state (no memo).
 *    2. Memo on the sorted remaining letters + "first missing letter" rule.
 *    3. Bitmask BFS/DP over covered positions.
 *
 *  APPROACH 1 · DFS OVER ALL STICKERS, BOUNDED DEPTH       exponential
 *  APPROACH 2 · MEMO + FIRST-MISSING-LETTER PRUNE (best)   Time O(states · S · 26)
 *  APPROACH 3 · BITMASK DP OVER TARGET POSITIONS           Time O(2^T · S · T)  Space O(2^T)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Without the rule, the same set of stickers is tried in every order (k! orders);
 *    requiring the first missing letter be covered picks one canonical order. The memo
 *    merges the many paths that reach the same leftover letters.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Recursively try every sticker that helps, take 1 + the best of the rest."
 *    Memo:  "The state is the multiset of letters still needed, as a sorted string. I only try
 *            stickers containing the first needed letter — someone has to supply it, so trying
 *            others first just reorders the same solution. Memoise each state."
 *    Mask:  "dp over bitmasks of covered target positions; for each mask and sticker, greedily
 *            fill uncovered positions the sticker has letters for."
 *
 *  EDGE CASES   a letter of target in no sticker -> -1; target already a sticker -> 1.
 * ============================================================================
 */

import java.util.*;

public class H03_StickersToSpellWord {

    static int[][] counts(String[] stickers) {
        int[][] c = new int[stickers.length][26];
        for (int i = 0; i < stickers.length; i++) for (char ch : stickers[i].toCharArray()) c[i][ch - 'a']++;
        return c;
    }

    // APPROACH 1: plain DFS, every helpful sticker at every state, iterative deepening on the count
    static int brute(String[] stickers, String target) {
        int[][] c = counts(stickers);
        int[] need = new int[26];
        for (char ch : target.toCharArray()) need[ch - 'a']++;
        for (int ch = 0; ch < 26; ch++) {
            if (need[ch] == 0) continue;
            boolean any = false;
            for (int[] s : c) if (s[ch] > 0) any = true;
            if (!any) return -1;
        }
        for (int depth = 1; depth <= target.length(); depth++) if (canDo(c, need, depth)) return depth;
        return -1;
    }
    private static boolean canDo(int[][] c, int[] need, int depth) {
        boolean done = true;
        for (int x : need) if (x > 0) { done = false; break; }
        if (done) return true;
        if (depth == 0) return false;
        for (int[] s : c) {
            boolean helps = false;
            for (int ch = 0; ch < 26; ch++) if (need[ch] > 0 && s[ch] > 0) helps = true;
            if (!helps) continue;
            int[] next = need.clone();
            for (int ch = 0; ch < 26; ch++) next[ch] = Math.max(0, next[ch] - s[ch]);
            if (canDo(c, next, depth - 1)) return true;
        }
        return false;
    }

    // APPROACH 2: memo on remaining letters + first-missing-letter rule
    static int minStickers(String[] stickers, String target) {
        int[][] c = counts(stickers);
        char[] t = target.toCharArray();
        Arrays.sort(t);
        Map<String, Integer> memo = new HashMap<>();
        memo.put("", 0);
        int ans = solve(c, new String(t), memo);
        return ans >= 1_000_000 ? -1 : ans;
    }
    private static int solve(int[][] c, String rest, Map<String, Integer> memo) {
        Integer hit = memo.get(rest);
        if (hit != null) return hit;
        int[] need = new int[26];
        for (char ch : rest.toCharArray()) need[ch - 'a']++;
        int first = rest.charAt(0) - 'a', best = 1_000_000;
        for (int[] s : c) {
            if (s[first] == 0) continue;                           // ✂ must contain the first missing letter
            StringBuilder sb = new StringBuilder();
            for (int ch = 0; ch < 26; ch++) for (int k = Math.max(0, need[ch] - s[ch]); k > 0; k--) sb.append((char) ('a' + ch));
            best = Math.min(best, 1 + solve(c, sb.toString(), memo));
        }
        memo.put(rest, best);
        return best;
    }

    // APPROACH 3: bitmask DP over covered target positions
    static int minStickersMask(String[] stickers, String target) {
        int[][] c = counts(stickers);
        int T = target.length(), full = (1 << T) - 1;
        int[] dp = new int[1 << T];
        Arrays.fill(dp, -1);
        dp[0] = 0;
        for (int mask = 0; mask <= full; mask++) {
            if (dp[mask] < 0) continue;
            int firstMissing = Integer.numberOfTrailingZeros(~mask);
            for (int[] s : c) {
                if (firstMissing >= T || s[target.charAt(firstMissing) - 'a'] == 0) continue;   // same canonical prune
                int[] left = s.clone();
                int next = mask;
                for (int p = 0; p < T; p++)
                    if ((next >> p & 1) == 0 && left[target.charAt(p) - 'a'] > 0) { left[target.charAt(p) - 'a']--; next |= 1 << p; }
                if (dp[next] < 0 || dp[next] > dp[mask] + 1) dp[next] = dp[mask] + 1;
            }
        }
        return dp[full];
    }

    public static void main(String[] args) {
        check("thehat", 3, minStickers(new String[]{"with", "example", "science"}, "thehat"));
        check("basicbasic", -1, minStickers(new String[]{"notice", "possible"}, "basicbasic"));
        check("mask thehat", 3, minStickersMask(new String[]{"with", "example", "science"}, "thehat"));
        check("mask basicbasic", -1, minStickersMask(new String[]{"notice", "possible"}, "basicbasic"));
        Random r = new Random(15);
        for (int t = 0; t < 250; t++) {
            String[] st = new String[1 + r.nextInt(4)];
            for (int i = 0; i < st.length; i++) st[i] = randString(r, 1 + r.nextInt(4), "abcde");
            String target = randString(r, 1 + r.nextInt(7), "abcdef");
            int want = brute(st, target);
            same("memo " + Arrays.toString(st) + " " + target, want, minStickers(st, target));
            same("mask", want, minStickersMask(st, target));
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
