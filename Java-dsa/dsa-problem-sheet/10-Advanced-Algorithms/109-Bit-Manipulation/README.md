# Pattern 109 · Bit Manipulation

## 1. Understand the concept — what problem does this pattern solve?
Integers are 32 or 64 independent bits. Many problems become easy if you **look at one bit position at a time**, or use the algebra of the bitwise operators:

| Trick | Why it works |
|---|---|
| `x ^ x = 0`, `x ^ 0 = x`, XOR is commutative | pairs cancel → XOR everything to find the odd one out |
| `x & (x − 1)` | clears the lowest set bit (popcount loop, power-of-two test) |
| `x & −x` | isolates the lowest set bit (splits numbers into two groups; Fenwick trees) |
| count of 1s at each bit position, mod k | finds the element appearing once when the others appear k times |
| `a + b = (a ^ b) + ((a & b) << 1)` | addition without `+` |
| prefix XOR: `xor(l..r) = P[r+1] ^ P[l]` | range XOR in O(1), like prefix sums |
| AND/OR over a range only changes ≤ 32 times | as the range grows, bits can only turn off (AND) or on (OR) |
| binary trie over bits | maximum XOR pair: greedily take the opposite bit, from the top |

## 2. Understand brute force
Hash maps to count occurrences, loops over every number in a range, or comparing every pair for XOR. These cost O(n) extra space, O(range) time or O(n²).

## 3. Understand optimisation — why the new approach is better
These tricks treat each bit independently, so the cost becomes **O(n · 32)** or O(n) with O(1) extra space. Problems like "Single Number II" become small **state machines per bit**. Max-XOR queries drop from O(n) per query to O(32) with a trie.

## Template
```java
int x = 0; for (int v : nums) x ^= v;                     // pairs cancel
for (int b = 0; b < 32; b++) { int cnt = 0; for (int v : nums) cnt += v >> b & 1; ... }   // per-bit counting
int low = x & -x;                                           // lowest set bit
```

## Interview talk
> "I'll think about each bit separately. XOR cancels pairs, the bits of the answer can be counted per position, and x & −x picks out a distinguishing bit. That gets O(n) time with constant extra space instead of a hash map."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 136 Single Number](Easy/E01_SingleNumber.java) | hash count → XOR all |
| Easy | [E02 · LC 191 Number of 1 Bits](Easy/E02_NumberOf1Bits.java) | test 32 bits → n & (n−1) loop → SWAR popcount |
| Easy | [E03 · LC 461 Hamming Distance](Easy/E03_HammingDistance.java) | compare bit by bit → popcount(x ^ y) |
| Easy | [E04 · LC 190 Reverse Bits](Easy/E04_ReverseBits.java) | string reverse → shift loop → swap halves (divide and conquer) |
| Medium | [M01 · LC 137 Single Number II](Medium/M01_SingleNumberII.java) | hash → count bits mod 3 → ones/twos state machine |
| Medium | [M02 · LC 260 Single Number III](Medium/M02_SingleNumberIII.java) | hash → XOR + lowest set bit split |
| Medium | [M03 · LC 371 Sum of Two Integers](Medium/M03_SumOfTwoIntegers.java) | ripple bit adder → XOR + carry loop |
| Medium | [M04 · LC 201 Bitwise AND of Numbers Range](Medium/M04_RangeBitwiseAnd.java) | AND every number → common prefix |
| Medium | [M05 · LC 1310 XOR Queries of a Subarray](Medium/M05_XorQueries.java) | XOR each range → prefix XOR |
| Hard | [H01 · LC 2411 Smallest Subarrays With Maximum Bitwise OR](Hard/H01_SmallestSubarraysMaxOr.java) | all subarrays → last position of each bit |
| Hard | [H02 · LC 1707 Maximum XOR With an Element From Array](Hard/H02_MaxXorWithLimit.java) *(revisited)* | scan per query → offline sort + binary trie |
