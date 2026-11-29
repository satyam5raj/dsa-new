/**
 * LC 1 · Two Sum                     Tier: Easy · Pattern: Time & Space Complexity
 * https://leetcode.com/problems/two-sum/
 *
 * ── PROBLEM ───────────────────────────────────────────────────────────────
 * Given nums and target, return indices [i, j] (i < j) with nums[i] + nums[j] === target.
 * Exactly one answer exists. You may not use the same element twice.
 *   nums = [2, 7, 11, 15], target = 9  →  [0, 1]   (2 + 7 = 9)
 *
 * ── VISUALIZE ─────────────────────────────────────────────────────────────
 * Brute force tries every pair (the upper triangle of an n×n grid):
 *
 *          j→  0   1   2   3
 *      i=0     .  2+7 2+11 2+15
 *      i=1     .   .  7+11 7+15        n(n-1)/2 pairs  →  O(n²)
 *      i=2     .   .   .  11+15
 *
 * Hash map: walk once; for each x ask "have I already seen target - x?"
 *
 *   i  x   need = 9-x   seen (value → index)    action
 *   0  2   7            {}                      store 2→0
 *   1  7   2            {2:0}                   2 is seen! → [0, 1]
 *
 * ── STEPS TO SOLVE ────────────────────────────────────────────────────────
 * 1. Clarify: one answer guaranteed? negatives? return indices, not values.
 * 2. Brute force: two loops, check every pair.  O(n²) time, O(1) space.
 * 3. Bottleneck: the inner loop is a *search* for (target - x).
 * 4. Make the search O(1): remember previous values in a Map value → index.
 * 5. Check BEFORE inserting, so an element never pairs with itself.
 *
 * ── WHY THE OPTIMIZED VERSION IS BETTER ───────────────────────────────────
 * n = 10⁴ → brute ≈ 5·10⁷ pair checks; map version ≈ 10⁴ lookups.
 * We trade O(n) extra memory for removing a whole factor of n from the time.
 * (Sorting + two pointers is O(n log n) but loses the original indices.)
 *
 * ── INTERVIEW TALK TRACK ──────────────────────────────────────────────────
 * "Brute force checks all pairs — O(n²) time, O(1) space. The inner loop is
 *  really searching for the complement target - nums[i]. A hash map makes that
 *  search O(1), so I do one pass: for each number, check if its complement is
 *  in the map, otherwise store it. O(n) time, O(n) space. I check before
 *  inserting so [3,3] with target 6 works and I never reuse one index."
 *
 * Edge cases: duplicates ([3,3], 6), negatives, answer at the very end.
 */
const { check, fuzz, rand, summary } = require('../../../_helpers/test');

// Approach 1 — brute force: every pair.  Time O(n²), Space O(1)
function twoSumBrute(nums, target) {
  for (let i = 0; i < nums.length; i++)
    for (let j = i + 1; j < nums.length; j++)
      if (nums[i] + nums[j] === target) return [i, j];
  return [];
}

// Approach 2 — one-pass hash map.  Time O(n), Space O(n)
function twoSum(nums, target) {
  const seen = new Map(); // value → index
  for (let i = 0; i < nums.length; i++) {
    const need = target - nums[i];
    if (seen.has(need)) return [seen.get(need), i];
    seen.set(nums[i], i);
  }
  return [];
}

check('example 1', twoSum([2, 7, 11, 15], 9), [0, 1]);
check('example 2', twoSum([3, 2, 4], 6), [1, 2]);
check('duplicates', twoSum([3, 3], 6), [0, 1]);
check('negatives', twoSum([-3, 4, 3, 90], 0), [0, 2]);
// Random: both must return a valid pair (indices may differ if several answers exist).
const valid = (r) => r; // compare sums instead of exact indices
fuzz('brute vs map (pair sums)', 300, () => {
  const nums = rand.array(rand.int(2, 12), -10, 10);
  const i = rand.int(0, nums.length - 2), j = rand.int(i + 1, nums.length - 1);
  return [nums, nums[i] + nums[j]];
}, (n, t) => { const [a, b] = twoSumBrute(n, t); return n[a] + n[b] === t && a < b; },
   (n, t) => { const [a, b] = twoSum(n, t); return n[a] + n[b] === t && a < b; }, valid);
summary(__filename);
