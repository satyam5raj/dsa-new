/**
 * LC 41 · First Missing Positive     Tier: Hard · Pattern: Time & Space Complexity
 * https://leetcode.com/problems/first-missing-positive/
 *
 * ── PROBLEM ───────────────────────────────────────────────────────────────
 * Return the smallest positive integer NOT in nums. Must be O(n) time and
 * O(1) extra space.   [1,2,0] → 3     [3,4,-1,1] → 2     [7,8,9] → 1
 *
 * ── VISUALIZE ─────────────────────────────────────────────────────────────
 * Key fact: with n numbers, the answer is in 1..n+1 (pigeonhole).
 * So the array itself can be the "hash set": value v belongs at index v-1.
 *
 *   start      [ 3,  4, -1,  1]
 *   swap 3→i2  [-1,  4,  3,  1]
 *   swap 4→i3  [-1,  1,  3,  4]
 *   swap 1→i0  [ 1, -1,  3,  4]     (-1 can't be placed, leave it)
 *   scan:       i0=1 ✓  i1=-1 ✗ → answer 2
 *
 * ── STEPS TO SOLVE ────────────────────────────────────────────────────────
 * 1. Brute: try k = 1, 2, 3… checking membership by scanning → O(n²).
 * 2. Set: put all values in a Set, then k=1.. until missing → O(n) time,
 *    O(n) space. Violates the space limit.
 * 3. Observe the answer ≤ n+1 → only values 1..n matter.
 * 4. Cyclic sort: swap each value v into index v-1 (if 1≤v≤n and not already
 *    there). Then the first index i with nums[i] ≠ i+1 gives i+1.
 *
 * ── WHY THE OPTIMIZED VERSION IS BETTER ───────────────────────────────────
 * Same O(n) time as the Set but O(1) space: we reuse the input as the table.
 * Each swap puts one value in its final place, so ≤ n swaps total → O(n),
 * even though there's a while loop inside a for loop (amortized).
 *
 * ── INTERVIEW TALK TRACK ──────────────────────────────────────────────────
 * "A hash set solves it in O(n) time and O(n) space. To get O(1) space I use
 *  the fact that the answer is in [1, n+1], so the array can act as its own
 *  set: I cyclic-sort each value v into index v-1, ignoring out-of-range
 *  values and duplicates. Then I scan for the first index where nums[i] ≠ i+1.
 *  Each swap fixes one element permanently, so it's O(n) overall. This
 *  mutates the input — I'd confirm that's allowed."
 */
const { check, fuzz, rand, summary } = require('../../../_helpers/test');

// Approach 1 — brute: test k = 1,2,… with linear membership.  O(n²)
function firstMissingPositiveBrute(nums) {
  for (let k = 1; ; k++) if (!nums.includes(k)) return k;
}

// Approach 2 — hash set.  O(n) time, O(n) space
function firstMissingPositiveSet(nums) {
  const s = new Set(nums);
  let k = 1;
  while (s.has(k)) k++;
  return k;
}

// Approach 3 — cyclic sort in place.  O(n) time, O(1) space
function firstMissingPositive(nums) {
  const n = nums.length;
  for (let i = 0; i < n; i++) {
    // keep swapping nums[i] into its home index nums[i]-1
    while (nums[i] >= 1 && nums[i] <= n && nums[nums[i] - 1] !== nums[i]) {
      const home = nums[i] - 1;
      [nums[i], nums[home]] = [nums[home], nums[i]];
    }
  }
  for (let i = 0; i < n; i++) if (nums[i] !== i + 1) return i + 1;
  return n + 1;
}

check('ex1', firstMissingPositive([1, 2, 0]), 3);
check('ex2', firstMissingPositive([3, 4, -1, 1]), 2);
check('ex3', firstMissingPositive([7, 8, 9, 11, 12]), 1);
check('dups', firstMissingPositive([1, 1]), 2);
check('perfect', firstMissingPositive([2, 1, 3]), 4);
const gen = () => [rand.array(rand.int(1, 10), -3, 10)];
fuzz('brute vs cyclic', 500, gen, firstMissingPositiveBrute, firstMissingPositive);
fuzz('brute vs set', 300, gen, firstMissingPositiveBrute, firstMissingPositiveSet);
summary(__filename);
