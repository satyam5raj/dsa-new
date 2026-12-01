/*
 * ============================================================================
 *  EASY 01 : SLIDING WINDOW MAXIMUM                           LeetCode #239
 *  https://leetcode.com/problems/sliding-window-maximum/
 *  Stage 2 · Pattern 19 · Monotonic Queue     (LeetCode: Hard — the pattern's base case)
 *  Run:  java E01_SlidingWindowMaximum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the max of every window of size k.
 *      [1,3,-1,-3,5,3,6,7], k=3 -> [3,3,5,5,6,7]
 *
 *  HOW TO THINK ABOUT IT
 *    When a bigger element arrives, every smaller element before it is useless for
 *    the rest of its life (it leaves the window sooner and is smaller). Keep only
 *    "potential maxima" in a deque, decreasing from front to back:
 *
 *      window [1 3 -1]   deque values [3, -1]      max 3
 *      add -3            [3, -1, -3]               max 3
 *      add 5             pop -3, -1, 3 -> [5]      max 5
 *
 *    Alternative O(n) without a deque: split into blocks of size k; precompute
 *    prefix maxima within each block (left→right) and suffix maxima (right→left).
 *    A window [i, i+k-1] spans at most two blocks: max(suffix[i], prefix[i+k-1]).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: max over each window -> O(n·k).
 *    2. Max-heap of (value, index); pop expired tops lazily -> O(n log n).
 *    3. Monotonic deque -> O(n).
 *    4. (Bonus) block prefix/suffix maxima -> O(n), no deque.
 *
 *  APPROACH 1 · BRUTE FORCE — scan each window            Time O(n·k)      Space O(1)
 *  APPROACH 2 · MAX-HEAP WITH LAZY DELETION               Time O(n log n)  Space O(n)
 *  APPROACH 3 · MONOTONIC DEQUE (best)                    Time O(n)        Space O(k)
 *  APPROACH 4 · BLOCK PREFIX / SUFFIX MAXIMA              Time O(n)        Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The deque discards dominated elements immediately; each index is pushed and
 *    popped once. The heap keeps them around and pays log n per operation.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Compute the max of each window from scratch: O(n·k)."
 *    Heap:  "Push (value, index); the top is the max once I pop entries that slid out."
 *    Deque: "Indexes with decreasing values. New element: pop smaller ones from the back.
 *            Front out of the window: pop it. The front is the window max. O(n)."
 *    Blocks:"Within fixed blocks of size k, a window is a suffix of one block plus a prefix
 *            of the next, so max(suffixMax[i], prefixMax[i+k−1])."
 *
 *  EDGE CASES   k = 1 (the array itself); k = n (single max); duplicates (pop with <=).
 * ============================================================================
 */

import java.util.*;

public class E01_SlidingWindowMaximum {

    static int[] maxBrute(int[] a, int k) {
        int[] out = new int[a.length - k + 1];
        for (int i = 0; i + k <= a.length; i++) {
            int m = Integer.MIN_VALUE;
            for (int j = i; j < i + k; j++) m = Math.max(m, a[j]);
            out[i] = m;
        }
        return out;
    }

    static int[] maxHeap(int[] a, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> y[0] != x[0] ? Integer.compare(y[0], x[0]) : Integer.compare(y[1], x[1]));
        int[] out = new int[a.length - k + 1];
        for (int i = 0; i < a.length; i++) {
            pq.offer(new int[]{a[i], i});
            if (i >= k - 1) {
                while (pq.peek()[1] <= i - k) pq.poll();     // lazy deletion of expired maxima
                out[i - k + 1] = pq.peek()[0];
            }
        }
        return out;
    }

    static int[] maxSlidingWindow(int[] a, int k) {
        int n = a.length;
        int[] out = new int[n - k + 1], dq = new int[n];
        int head = 0, tail = 0;                              // deque as an array: dq[head..tail)
        for (int i = 0; i < n; i++) {
            while (tail > head && a[dq[tail - 1]] <= a[i]) tail--;   // dominated by a[i]
            dq[tail++] = i;
            if (dq[head] <= i - k) head++;                   // slid out of the window
            if (i >= k - 1) out[i - k + 1] = a[dq[head]];
        }
        return out;
    }

    static int[] maxBlocks(int[] a, int k) {
        int n = a.length;
        int[] pre = new int[n], suf = new int[n], out = new int[n - k + 1];
        for (int i = 0; i < n; i++) pre[i] = i % k == 0 ? a[i] : Math.max(pre[i - 1], a[i]);
        for (int i = n - 1; i >= 0; i--) suf[i] = (i == n - 1 || (i + 1) % k == 0) ? a[i] : Math.max(suf[i + 1], a[i]);
        for (int i = 0; i + k <= n; i++) out[i] = Math.max(suf[i], pre[i + k - 1]);
        return out;
    }

    public static void main(String[] args) {
        check("example", new int[]{3, 3, 5, 5, 6, 7}, maxSlidingWindow(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3));
        check("[1] k=1", new int[]{1}, maxSlidingWindow(new int[]{1}, 1));
        check("k = n", new int[]{9}, maxSlidingWindow(new int[]{4, 9, 2}, 3));
        Random r = new Random(1);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), -5, 5);
            int k = 1 + r.nextInt(a.length);
            int[] want = maxBrute(a, k);
            same("heap", want, maxHeap(a, k));
            same("deque " + Arrays.toString(a) + " k=" + k, want, maxSlidingWindow(a, k));
            same("blocks", want, maxBlocks(a, k));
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
