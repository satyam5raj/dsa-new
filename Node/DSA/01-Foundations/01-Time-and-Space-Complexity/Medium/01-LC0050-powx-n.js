/**
 * LC 50 · Pow(x, n)                  Tier: Medium · Pattern: Time & Space Complexity
 * https://leetcode.com/problems/powx-n/
 *
 * ── PROBLEM ───────────────────────────────────────────────────────────────
 * Compute xⁿ. n can be negative and as large as 2³¹ - 1.
 *   x=2, n=10 → 1024      x=2, n=-2 → 0.25
 *
 * ── VISUALIZE ─────────────────────────────────────────────────────────────
 * Brute: multiply n times → 2³¹ multiplications. Too slow.
 * Fast power ("exponentiation by squaring") uses the BINARY form of n:
 *
 *   n = 13 = 1101₂  →  x¹³ = x⁸ · x⁴ · x¹
 *
 *   bit of n   base (x, x², x⁴, x⁸…)   result
 *      1           x                    x
 *      0           x²                   x          (bit 0 → skip)
 *      1           x⁴                   x·x⁴
 *      1           x⁸                   x·x⁴·x⁸ = x¹³
 *
 * Every step halves n → about log₂(n) ≈ 31 steps instead of 2 billion.
 *
 * ── STEPS TO SOLVE ────────────────────────────────────────────────────────
 * 1. Negative n: xⁿ = (1/x)^|n|.
 * 2. Brute: loop |n| times multiplying.
 * 3. Observe xⁿ = (x^(n/2))² — halve the problem each time.
 * 4. Iterative version: while n > 0: if n is odd multiply result by base;
 *    base *= base; n = floor(n / 2).
 *
 * ── WHY THE OPTIMIZED VERSION IS BETTER ───────────────────────────────────
 * O(n) → O(log n). For n = 2³¹ that is 2,147,483,647 vs 31 multiplications.
 * Same idea powers modular exponentiation (pattern 111) and matrix power.
 *
 * ── INTERVIEW TALK TRACK ──────────────────────────────────────────────────
 * "Multiplying n times is O(n) — n can be 2 billion, too slow. Since
 *  xⁿ = (x^(n/2))², I square the base and halve n each step, multiplying into
 *  the result when the current bit is 1. That's O(log n) time, O(1) space.
 *  I handle negative n by inverting x. In Java I'd use a long for |n| because
 *  -2³¹ overflows; in JS numbers are doubles so that's fine."
 */
const { check, fuzz, rand, summary } = require('../../../_helpers/test');

// Approach 1 — multiply |n| times.  O(n) time
function myPowBrute(x, n) {
  if (n < 0) { x = 1 / x; n = -n; }
  let r = 1;
  for (let i = 0; i < n; i++) r *= x;
  return r;
}

// Approach 2 — fast power (binary exponentiation).  O(log n) time, O(1) space
function myPow(x, n) {
  if (n < 0) { x = 1 / x; n = -n; }
  let result = 1, base = x;
  while (n > 0) {
    if (n % 2 === 1) result *= base; // current bit is 1
    base *= base;                    // x, x², x⁴, x⁸, …
    n = Math.floor(n / 2);           // shift to next bit (n can exceed 32-bit, avoid >>)
  }
  return result;
}

const close = (a, b) => Math.abs(a - b) <= 1e-9 * Math.max(1, Math.abs(b));
check('2^10', myPow(2, 10), 1024);
check('2.1^3', close(myPow(2.1, 3), 9.261), true);
check('2^-2', myPow(2, -2), 0.25);
check('x^0', myPow(5, 0), 1);
check('1^(2^31-1)', myPow(1, 2147483647), 1);
check('2^-2147483648', myPow(2, -2147483648), 0);
fuzz('brute vs fast', 300, () => [rand.int(-5, 5) / 2 || 1.5, rand.int(-10, 10)],
  myPowBrute, myPow, (v) => Number(v.toPrecision(10)));
summary(__filename);
