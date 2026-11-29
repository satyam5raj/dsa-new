/**
 * LC 69 · Sqrt(x)                    Tier: Medium · Pattern: Time & Space Complexity
 * https://leetcode.com/problems/sqrtx/
 *
 * ── PROBLEM ───────────────────────────────────────────────────────────────
 * Return floor(√x) for 0 ≤ x ≤ 2³¹-1 without Math.sqrt / pow.
 *   x=8 → 2  (√8 ≈ 2.83)
 *
 * ── VISUALIZE ─────────────────────────────────────────────────────────────
 * We want the LAST k with k·k ≤ x. The condition is monotone:
 *
 *   k     0  1  2  3  4  5 …
 *   k²≤8  T  T  T  F  F  F         answer = last T = 2
 *
 * Linear scan walks left→right (√x steps ≈ 46,341 for max x).
 * Binary search jumps to the middle and throws half away each time:
 *
 *   lo=0 hi=8 mid=4 16>8 → hi=3
 *   lo=0 hi=3 mid=2  4≤8 → ans=2, lo=3     (wait — mid computed as floor)
 *   lo=3 hi=3 mid=3  9>8 → hi=2  → stop, ans=2
 *
 * ── STEPS TO SOLVE ────────────────────────────────────────────────────────
 * 1. Brute: k = 0,1,2… while (k+1)² ≤ x.
 * 2. Notice "k² ≤ x" is TTT…FFF → binary search the boundary.
 * 3. Keep `ans` = best mid that satisfied the condition.
 *
 * ── WHY THE OPTIMIZED VERSION IS BETTER ───────────────────────────────────
 * O(√x) → O(log x): 46,341 steps → 31 steps. Any monotone yes/no question over
 * a range of integers can be binary searched (that's pattern 21).
 *
 * ── INTERVIEW TALK TRACK ──────────────────────────────────────────────────
 * "Linear search for the largest k with k² ≤ x is O(√x). The predicate k² ≤ x
 *  is monotone, so I binary search k in [0, x], keeping the last k that
 *  passes. O(log x) time, O(1) space. In Java I'd compare mid ≤ x / mid to
 *  avoid overflow."
 */
const { check, fuzz, rand, summary } = require('../../../_helpers/test');

// Approach 1 — linear scan.  O(√x)
function mySqrtBrute(x) {
  let k = 0;
  while ((k + 1) * (k + 1) <= x) k++;
  return k;
}

// Approach 2 — binary search on k.  O(log x)
function mySqrt(x) {
  let lo = 0, hi = x, ans = 0;
  while (lo <= hi) {
    const mid = Math.floor((lo + hi) / 2);
    if (mid * mid <= x) { ans = mid; lo = mid + 1; } // mid works — try bigger
    else hi = mid - 1;                                // too big
  }
  return ans;
}

check('4', mySqrt(4), 2);
check('8', mySqrt(8), 2);
check('0', mySqrt(0), 0);
check('1', mySqrt(1), 1);
check('max', mySqrt(2147483647), 46340);
fuzz('brute vs binary search', 500, () => [rand.int(0, 100000)], mySqrtBrute, mySqrt);
summary(__filename);
