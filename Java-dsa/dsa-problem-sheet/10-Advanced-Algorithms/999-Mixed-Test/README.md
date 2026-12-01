# Stage 10 · Mixed Test — identify the pattern yourself

These 10 problems use patterns 109–123 and earlier stages. The pattern isn't named. *(The folder is `999-…` so it sorts after patterns 109–123.)* For each one:
1. Read the problem on LeetCode.
2. **Write down the pattern and the signal** that gave it away.
3. Write the brute force, then the optimized version.
4. Then open the solution file. Its header names the pattern and explains each approach.

| # | Problem | Your guess |
|---|---|---|
| 1 | [LC 1442 · Count Triplets That Can Form Two Arrays of Equal XOR](https://leetcode.com/problems/count-triplets-that-can-form-two-arrays-of-equal-xor/) | |
| 2 | [LC 1590 · Make Sum Divisible by P](https://leetcode.com/problems/make-sum-divisible-by-p/) | |
| 3 | [LC 2183 · Count Array Pairs Divisible by K](https://leetcode.com/problems/count-array-pairs-divisible-by-k/) | |
| 4 | [LC 2564 · Substring XOR Queries](https://leetcode.com/problems/substring-xor-queries/) | |
| 5 | [LC 2659 · Make Array Empty](https://leetcode.com/problems/make-array-empty/) | |
| 6 | [LC 1157 · Online Majority Element In Subarray](https://leetcode.com/problems/online-majority-element-in-subarray/) | |
| 7 | [LC 2213 · Longest Substring of One Repeating Character](https://leetcode.com/problems/longest-substring-of-one-repeating-character/) | |
| 8 | [LC 1977 · Number of Ways to Separate Numbers](https://leetcode.com/problems/number-of-ways-to-separate-numbers/) | |
| 9 | [LC 1782 · Count Pairs Of Nodes](https://leetcode.com/problems/count-pairs-of-nodes/) | |
| 10 | [LC 2949 · Count Beautiful Substrings II](https://leetcode.com/problems/count-beautiful-substrings-ii/) | |

<details><summary>Answer key (open after you've tried)</summary>

| # | Pattern | Signal |
|---|---|---|
| 1 | Prefix XOR + hashing | a == b ⇔ the XOR of arr[i..k] is 0 ⇔ two equal prefix XORs; every j in between works |
| 2 | Modular prefix sums + hash map | remove a subarray whose sum ≡ total (mod p): a prefix-remainder lookup |
| 3 | GCD counting | only gcd(x, k) matters; k has few divisors, so pair up the gcd classes |
| 4 | Bit manipulation + precomputed substrings | first ^ second is the target value, and it has ≤ 30 bits, so precompute every short substring's value |
| 5 | Fenwick tree over positions | remove in sorted order and count the elements still between the cursor and the next minimum |
| 6 | Segment tree with Boyer–Moore merge (or randomisation) | a majority candidate merges associatively; verify with binary search on positions |
| 7 | Segment tree with a custom merge | point updates + longest run: nodes keep (prefix run, suffix run, best) |
| 8 | String DP + LCP array | compare two adjacent equal-length numbers in O(1) with a longest-common-prefix table |
| 9 | Counting + two pointers (looks like graphs) | deg[a] + deg[b] − shared(a, b) > q: sorted degrees, then fix the multi-edge pairs |
| 10 | Number theory + prefix hashing | v·c ≡ 0 (mod k) with v = c means v must be a multiple of the smallest m with m² ≡ 0 (mod k) |

</details>

Solutions: `X01_…java` to `X10_…java` in this folder.
