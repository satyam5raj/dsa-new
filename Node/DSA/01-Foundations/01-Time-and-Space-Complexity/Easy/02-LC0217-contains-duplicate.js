/**
 * LC 217 · Contains Duplicate        Tier: Easy · Pattern: Time & Space Complexity
 * https://leetcode.com/problems/contains-duplicate/
 *
 * ── PROBLEM ───────────────────────────────────────────────────────────────
 * Return true if any value appears at least twice in nums.
 *   [1,2,3,1] → true      [1,2,3,4] → false
 *
 * ── VISUALIZE ─────────────────────────────────────────────────────────────
 * Three ways, three complexities — this problem is the classic trade-off demo:
 *
 *   all pairs      [1,2,3,1]   compare 1-2,1-3,1-1 ✓          O(n²) time  O(1) space
 *   sort first     [1,1,2,3]   equal neighbours? 1==1 ✓        O(n log n)  O(1)* space
 *   hash set       {1,2,3} + 1 → already inside ✓              O(n) time   O(n) space
 *
 * ── STEPS TO SOLVE ────────────────────────────────────────────────────────
 * 1. Brute: compare every pair.
 * 2. Observation: after sorting, duplicates sit next to each other → one scan.
 * 3. Better: a Set answers "seen before?" in O(1). Stop at the first repeat.
 *
 * ── WHY THE OPTIMIZED VERSION IS BETTER ───────────────────────────────────
 * Each step removes work: n² → n log n (sorting groups equal values) → n
 * (hashing gives O(1) membership). The Set costs O(n) memory; if memory is
 * restricted, the sort version is the right answer — say that out loud.
 * (*sorting in place mutates the input; JS sort itself may use O(log n)–O(n).)
 *
 * ── INTERVIEW TALK TRACK ──────────────────────────────────────────────────
 * "Brute force is O(n²). Sorting puts duplicates side by side: O(n log n) time,
 *  O(1) extra space if I can mutate the input. A hash set gives O(n) time with
 *  O(n) space and can exit early. I'd pick the set unless memory is tight."
 */
const { check, fuzz, rand, summary } = require('../../../_helpers/test');

// Approach 1 — all pairs.  O(n²) time, O(1) space
function containsDuplicateBrute(nums) {
  for (let i = 0; i < nums.length; i++)
    for (let j = i + 1; j < nums.length; j++) if (nums[i] === nums[j]) return true;
  return false;
}

// Approach 2 — sort, compare neighbours.  O(n log n) time
function containsDuplicateSort(nums) {
  const a = [...nums].sort((x, y) => x - y); // numeric comparator! default sort is lexicographic
  for (let i = 1; i < a.length; i++) if (a[i] === a[i - 1]) return true;
  return false;
}

// Approach 3 — hash set.  O(n) time, O(n) space
function containsDuplicate(nums) {
  const seen = new Set();
  for (const x of nums) {
    if (seen.has(x)) return true;
    seen.add(x);
  }
  return false;
}

check('ex1', containsDuplicate([1, 2, 3, 1]), true);
check('ex2', containsDuplicate([1, 2, 3, 4]), false);
check('ex3', containsDuplicate([1, 1, 1, 3, 3, 4, 3, 2, 4, 2]), true);
check('single', containsDuplicate([7]), false);
check('sort ex', containsDuplicateSort([10, 9, 100, 10]), true);
const gen = () => [rand.array(rand.int(1, 10), 0, 15)];
fuzz('brute vs set', 300, gen, containsDuplicateBrute, containsDuplicate);
fuzz('brute vs sort', 300, gen, containsDuplicateBrute, containsDuplicateSort);
summary(__filename);
