/**
 * LC 509 · Fibonacci Number          Tier: Easy · Pattern: Time & Space Complexity
 * https://leetcode.com/problems/fibonacci-number/
 *
 * ── PROBLEM ───────────────────────────────────────────────────────────────
 * F(0)=0, F(1)=1, F(n)=F(n-1)+F(n-2). Return F(n), 0 ≤ n ≤ 30.
 *
 * ── VISUALIZE ─────────────────────────────────────────────────────────────
 * Naive recursion recomputes the same values over and over:
 *
 *                     F(5)
 *                /            \
 *            F(4)              F(3)          ← F(3) computed twice
 *           /    \            /    \
 *        F(3)    F(2)      F(2)    F(1)      ← F(2) computed three times
 *       /   \    /  \      /  \
 *     F(2) F(1) F(1)F(0) F(1) F(0)
 *
 * The tree roughly doubles each level → ~2ⁿ calls (precisely ~1.618ⁿ).
 * But there are only n+1 DIFFERENT values: F(0..n). Compute each once:
 *
 *     prev  cur        n=5:  (0,1) → (1,1) → (1,2) → (2,3) → (3,5)  → 5
 *
 * ── STEPS TO SOLVE ────────────────────────────────────────────────────────
 * 1. Write the recurrence directly (brute force).
 * 2. Draw the call tree → notice repeated sub-problems.
 * 3. Cache results (memo) → O(n) time, O(n) space (map + call stack).
 * 4. Each value only needs the previous two → keep two variables → O(1) space.
 *
 * ── WHY THE OPTIMIZED VERSION IS BETTER ───────────────────────────────────
 * n=40: naive ≈ 330 million calls; iterative = 40 additions.
 * Recursion SPACE = depth of the call stack, which is O(n) even for naive.
 * Iterative removes both the repeated work and the stack.
 *
 * ── INTERVIEW TALK TRACK ──────────────────────────────────────────────────
 * "The direct recursion branches twice per call, so it's exponential, O(2ⁿ),
 *  with O(n) stack depth. The calls repeat — F(3) appears several times — so
 *  I memoize: O(n) time and space. Since F(n) only needs the last two values,
 *  I can roll two variables for O(n) time and O(1) space."
 */
const { check, fuzz, rand, summary } = require('../../../_helpers/test');

// Approach 1 — naive recursion.  O(2ⁿ) time, O(n) stack
function fibBrute(n) {
  if (n < 2) return n;
  return fibBrute(n - 1) + fibBrute(n - 2);
}

// Approach 2 — memoized recursion.  O(n) time, O(n) space
function fibMemo(n, memo = new Map()) {
  if (n < 2) return n;
  if (memo.has(n)) return memo.get(n);
  const v = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
  memo.set(n, v);
  return v;
}

// Approach 3 — iterative, two variables.  O(n) time, O(1) space
function fib(n) {
  let prev = 0, cur = 1;
  if (n === 0) return 0;
  for (let i = 2; i <= n; i++) [prev, cur] = [cur, prev + cur];
  return cur;
}

check('F(0)', fib(0), 0);
check('F(1)', fib(1), 1);
check('F(2)', fib(2), 1);
check('F(4)', fib(4), 3);
check('F(30)', fib(30), 832040);
check('memo F(30)', fibMemo(30), 832040);
fuzz('brute vs iterative', 25, () => [rand.int(0, 20)], fibBrute, fib);
summary(__filename);
