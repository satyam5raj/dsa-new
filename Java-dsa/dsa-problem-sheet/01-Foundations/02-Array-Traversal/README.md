# Pattern 02 · Array Traversal

## 1. Understand the concept — what problem does this pattern solve?
Many array problems need **one careful walk** over the data while you keep a few running values: a sum, a count, a "best so far", a flag. Others need you to visit cells in a **specific order**: a spiral, a rotation, a layer at a time.

Recognise it when:
- The answer at index i depends on what came **before** it (running sum, current streak).
- You must check a property of **every adjacent pair** (monotonic, sorted).
- A 2D problem says "spiral", "rotate", "transpose", or "layer".
- Something must be done **in place** with O(1) extra space.

```
one pass with state:      [ 1 | 1 | 0 | 1 | 1 | 1 ]
                            streak: 1 2 0 1 2 3   best = 3

order-of-visit (spiral):   → → → ↓
                           ↑ → ↓ ↓
                           ↑ ← ← ↓
                           ← ← ← ←
```

## 2. Understand brute force
The brute force usually **recomputes from scratch at every index**: re-summing the whole prefix, recounting a streak, or copying into a new array/matrix. It's correct but repeats work (often O(n²)) or wastes memory (O(n) copies).

## 3. Understand optimisation — why the new approach is better
- **Carry state forward**: the running sum at i is the sum at i-1 plus nums[i], so O(n²) → O(n).
- **Precompute from both sides**: "everything except me" = (left part) × (right part). Two passes, no division.
- **Index math instead of copying**: rotate by reversing segments, rotate a matrix by transpose + reverse rows → O(1) extra space.
- **Encode two states in one cell** for in-place updates (Game of Life).

## Template
```java
int state = 0, best = 0;
for (int i = 0; i < n; i++) {
    state = update(state, nums[i]);   // carry information forward
    best = Math.max(best, state);
}
```

## Interview talk
> "Recomputing for each index is O(n²). But the value at i only depends on the value at i-1, so I carry it forward in one pass: O(n) time, O(1) space."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1480 Running Sum of 1d Array](Easy/E01_RunningSum.java) | O(n²) re-sum → O(n) carry → O(1) space in place |
| Easy | [E02 · LC 485 Max Consecutive Ones](Easy/E02_MaxConsecutiveOnes.java) | O(n²) every start → O(n) streak counter |
| Easy | [E03 · LC 896 Monotonic Array](Easy/E03_MonotonicArray.java) | two sorted copies O(n log n) → two passes → one pass with two flags |
| Medium | [M01 · LC 54 Spiral Matrix](Medium/M01_SpiralMatrix.java) | visited[][] + direction turns → four shrinking boundaries |
| Medium | [M02 · LC 48 Rotate Image](Medium/M02_RotateImage.java) | copy matrix O(n²) space → transpose + reverse → 4-way cycle swap |
| Medium | [M03 · LC 189 Rotate Array](Medium/M03_RotateArray.java) | k single shifts O(n·k) → extra array O(n) → three reversals O(1) space |
| Hard | [H01 · LC 238 Product of Array Except Self](Hard/H01_ProductExceptSelf.java) | O(n²) → prefix/suffix arrays → O(1) extra space |
| Hard | [H02 · LC 289 Game of Life](Hard/H02_GameOfLife.java) | copy the board → in-place 2-bit encoding |
