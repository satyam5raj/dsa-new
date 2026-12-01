# Pattern 23 · In-place Array Marking

## 1. Understand the concept — what problem does this pattern solve?
You need to **remember extra information per position** (seen / not seen, old value + new value, "this row must become zero") but the problem demands **O(1) extra space**. So you hide the information **inside the input itself**:

| Trick | When | Example |
|---|---|---|
| **Negate** `nums[v-1]` to mark "v was seen" | values are positive and in 1..n | LC 448, 442, 41 |
| **Encode two numbers in one**: `a[i] += n * newValue`, read old = `a[i] % n`, new = `a[i] / n` | values in 0..n-1 | LC 1920 |
| **Spare bits**: bit 0 = current state, bit 1 = next state | small states (0/1) | LC 289 |
| **Use the first row/column as flags** | matrix flags | LC 73 |

```
nums = [4, 3, 2, 7, 8, 2, 3, 1]        mark index |v|-1 negative for every v

after marking:  [-4, -3, -2, -7, 8, 2, -3, -1]
                                  ↑  ↑
                        index 4 and 5 stayed positive → 5 and 6 never appeared
```

Unlike cyclic sort (pattern 22), marking **doesn't move elements**, so you can still read each original value (use `Math.abs`).

## 2. Understand brute force
Allocate a helper structure: a `boolean[] seen`, a `HashSet`, a copy of the matrix/board, or separate row/column flag arrays. O(n) (or O(m·n)) extra memory.

## 3. Understand optimisation — why the new approach is better
The input already has spare capacity: unused sign bits, unused high bits, an unused first row. Storing the flag there gives **O(1) extra space with the same O(n) time**. The cost: the input is modified (restore it if needed, e.g. take `abs` again or shift back).

## Interview talk
> "A boolean array would make this O(n) space. Since every value is between 1 and n and positive, I can mark 'value v seen' by making nums[v−1] negative; the sign is free storage. Reading uses Math.abs so the marks don't corrupt the values. O(n) time, O(1) extra space."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1920 Build Array from Permutation](Easy/E01_BuildArrayFromPermutation.java) | new array O(n) → encode new value as a[i] + n·new O(1) |
| Easy | [E02 · LC 448 Find All Numbers Disappeared](Easy/E02_FindDisappearedNumbers.java) | seen array → sign marking |
| Medium | [M01 · LC 442 Find All Duplicates](Medium/M01_FindAllDuplicates.java) | HashSet → sign marking (negative already = seen twice) |
| Medium | [M02 · LC 73 Set Matrix Zeroes](Medium/M02_SetMatrixZeroes.java) | copy O(mn) → row/col flags O(m+n) → first row/col as flags O(1) |
| Medium | [M03 · LC 289 Game of Life](Medium/M03_GameOfLife.java) | copy board → two-bit state encoding (see pattern 02) |
| Hard | [H01 · LC 41 First Missing Positive](Hard/H01_FirstMissingPositive.java) | HashSet → clean junk to n+1, then sign marking |
