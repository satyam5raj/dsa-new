/**
 * LC 128 · Longest Consecutive Sequence   Tier: Medium · Pattern: Time & Space Complexity
 * https://leetcode.com/problems/longest-consecutive-sequence/
 *
 * ── PROBLEM ───────────────────────────────────────────────────────────────
 * Unsorted nums. Return the length of the longest run of consecutive integers
 * (values, not positions). Must run in O(n).
 *   [100, 4, 200, 1, 3, 2] → 4   (1,2,3,4)
 *
 * ── VISUALIZE ─────────────────────────────────────────────────────────────
 * Put the values on a number line:
 *
 *    1  2  3  4  .  .  …  100  …  200
 *    ●──●──●──●            ●        ●
 *    └─ run of 4 ─┘
 *
 * Key trick: only START counting at a number whose left neighbour (x-1) is
 * missing — that's the left end of a run. Then walk right while x+1 exists.
 *   1: 0 missing → start, walk 2,3,4 → length 4
 *   2: 1 exists → skip (it's in the middle of a run)
 *   100: 99 missing → start → length 1
 *
 * ── STEPS TO SOLVE ────────────────────────────────────────────────────────
 * 1. Brute: for every x, walk x+1, x+2… searching the array linearly each
 *    time → O(n³) worst case (O(n) lookups × O(n) run × n starts).
 * 2. Sort, then count runs (skip equal neighbours) → O(n log n).
 * 3. Set for O(1) lookups + only start at run beginnings → O(n): every
 *    number is visited by at most one walk.
 *
 * ── WHY THE OPTIMIZED VERSION IS BETTER ───────────────────────────────────
 * The "only start at the left end" rule is what makes it O(n): without it,
 * starting a walk from every element would be O(n²) even with the set.
 * This is AMORTIZED analysis: the inner while loop runs n times in TOTAL.
 *
 * ── INTERVIEW TALK TRACK ──────────────────────────────────────────────────
 * "Sorting gives O(n log n), but they ask for O(n). I put everything in a
 *  set. For each number, if x-1 isn't in the set it's the start of a run, so
 *  I count forward. Each number is counted in exactly one run, so the total
 *  work across all walks is O(n). O(n) time, O(n) space."
 *
 * Edge cases: empty array → 0, duplicates [1,2,0,1] → 3, negatives.
 */
const { check, fuzz, rand, summary } = require('../../../_helpers/test');

// Approach 1 — brute: linear search for each next value.  O(n³) worst
function longestConsecutiveBrute(nums) {
  let best = 0;
  for (const x of nums) {
    let len = 1;
    while (nums.includes(x + len)) len++; // includes() is O(n)
    best = Math.max(best, len);
  }
  return best;
}

// Approach 2 — sort then scan runs.  O(n log n)
function longestConsecutiveSort(nums) {
  if (!nums.length) return 0;
  const a = [...nums].sort((x, y) => x - y);
  let best = 1, len = 1;
  for (let i = 1; i < a.length; i++) {
    if (a[i] === a[i - 1]) continue;              // duplicate: run unchanged
    len = a[i] === a[i - 1] + 1 ? len + 1 : 1;
    best = Math.max(best, len);
  }
  return best;
}

// Approach 3 — hash set + start only at run beginnings.  O(n)
function longestConsecutive(nums) {
  const set = new Set(nums);
  let best = 0;
  for (const x of set) {
    if (set.has(x - 1)) continue;      // not a run start
    let len = 1;
    while (set.has(x + len)) len++;
    best = Math.max(best, len);
  }
  return best;
}

check('ex1', longestConsecutive([100, 4, 200, 1, 3, 2]), 4);
check('ex2', longestConsecutive([0, 3, 7, 2, 5, 8, 4, 6, 0, 1]), 9);
check('dups', longestConsecutive([1, 2, 0, 1]), 3);
check('empty', longestConsecutive([]), 0);
const gen = () => [rand.array(rand.int(0, 12), -6, 6)];
fuzz('brute vs set', 300, gen, longestConsecutiveBrute, longestConsecutive);
fuzz('brute vs sort', 300, gen, longestConsecutiveBrute, longestConsecutiveSort);
summary(__filename);
