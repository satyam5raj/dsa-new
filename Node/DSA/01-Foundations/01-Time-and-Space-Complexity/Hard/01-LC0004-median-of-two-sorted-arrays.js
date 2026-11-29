/**
 * LC 4 · Median of Two Sorted Arrays      Tier: Hard · Pattern: Time & Space Complexity
 * https://leetcode.com/problems/median-of-two-sorted-arrays/
 *
 * ── PROBLEM ───────────────────────────────────────────────────────────────
 * Two sorted arrays A (m) and B (n). Return the median of all m+n values in
 * O(log(m+n)).   A=[1,3], B=[2] → 2      A=[1,2], B=[3,4] → 2.5
 *
 * ── VISUALIZE ─────────────────────────────────────────────────────────────
 * The median splits the merged array into a LEFT half and a RIGHT half.
 * Instead of merging, cut A at i and B at j so that i + j = half:
 *
 *        A:  1   3 │ 8   9          i = 2 elements from A on the left
 *        B:  2   4   5 │ 7  10      j = 3 elements from B on the left
 *               LEFT   │   RIGHT
 *
 * The cut is correct when everything left ≤ everything right:
 *     A[i-1] ≤ B[j]   and   B[j-1] ≤ A[i]          (3 ≤ 7 ✓, 5 ≤ 8 ✓)
 * Then median = max(left side)  (odd total)
 *            or (max(left) + min(right)) / 2  (even total).
 *
 * Choosing i fixes j = half - i, so we only binary search i in the SMALLER
 * array. If A[i-1] > B[j] we took too many from A → move left; else right.
 *
 * ── STEPS TO SOLVE ────────────────────────────────────────────────────────
 * 1. Brute: merge both (two pointers) → read the middle. O(m+n) time & space.
 * 2. Better brute: walk the merge only to the middle, O(1) space.
 * 3. Optimal: binary search the partition in the smaller array.
 *    Use -Infinity / +Infinity for cuts at the edges.
 *
 * ── WHY THE OPTIMIZED VERSION IS BETTER ───────────────────────────────────
 * Merging touches every element; the partition search touches log(min(m,n))
 * cut positions. The insight: you don't need the merged ORDER, only a valid
 * SPLIT — and a split is described by a single number i.
 *
 * ── INTERVIEW TALK TRACK ──────────────────────────────────────────────────
 * "Merging gives O(m+n). For log time I think of the median as a partition:
 *  take i from A and half-i from B for the left side. The partition is valid
 *  when maxLeftA ≤ minRightB and maxLeftB ≤ minRightA. That condition is
 *  monotone in i, so I binary search i over the smaller array — O(log min(m,n))
 *  time, O(1) space. Infinities handle empty sides."
 */
const { check, fuzz, rand, summary } = require('../../../_helpers/test');

// Approach 1 — merge fully.  O(m+n) time and space
function findMedianBrute(A, B) {
  const merged = [];
  let i = 0, j = 0;
  while (i < A.length || j < B.length) {
    if (j >= B.length || (i < A.length && A[i] <= B[j])) merged.push(A[i++]);
    else merged.push(B[j++]);
  }
  const k = merged.length;
  return k % 2 ? merged[(k - 1) / 2] : (merged[k / 2 - 1] + merged[k / 2]) / 2;
}

// Approach 2 — binary search the partition.  O(log min(m,n)) time, O(1) space
function findMedianSortedArrays(A, B) {
  if (A.length > B.length) [A, B] = [B, A]; // search the smaller one
  const m = A.length, n = B.length, half = Math.floor((m + n + 1) / 2);
  let lo = 0, hi = m;
  while (lo <= hi) {
    const i = Math.floor((lo + hi) / 2); // taken from A
    const j = half - i;                  // taken from B
    const aLeft = i > 0 ? A[i - 1] : -Infinity, aRight = i < m ? A[i] : Infinity;
    const bLeft = j > 0 ? B[j - 1] : -Infinity, bRight = j < n ? B[j] : Infinity;
    if (aLeft <= bRight && bLeft <= aRight) {
      const leftMax = Math.max(aLeft, bLeft);
      if ((m + n) % 2) return leftMax;
      return (leftMax + Math.min(aRight, bRight)) / 2;
    }
    if (aLeft > bRight) hi = i - 1; // too many from A
    else lo = i + 1;                // too few from A
  }
  throw new Error('inputs not sorted');
}

check('ex1', findMedianSortedArrays([1, 3], [2]), 2);
check('ex2', findMedianSortedArrays([1, 2], [3, 4]), 2.5);
check('one empty', findMedianSortedArrays([], [1]), 1);
check('all in A first', findMedianSortedArrays([1, 2, 3], [4, 5, 6, 7]), 4);
fuzz('merge vs partition', 500, () => {
  const s = (n) => rand.array(n, -20, 20).sort((a, b) => a - b);
  let m = rand.int(0, 8), n = rand.int(0, 8);
  if (m + n === 0) n = 1;
  return [s(m), s(n)];
}, findMedianBrute, findMedianSortedArrays);
summary(__filename);
