# Pattern 32 · Recursion Fundamentals

## 1. Understand the concept — what problem does this pattern solve?
A problem is recursive when it can be expressed in terms of **a smaller instance of itself**: f(n) from f(n−1) or f(n/2), a string from its inner part, a nested structure from its sub-structures (brackets, chemical formulas, trees).

Every recursive function has three parts:
1. **Base case**: the smallest input you can answer directly (stops the recursion).
2. **Recursive case**: call yourself on a strictly smaller input.
3. **Combine**: build your answer from the sub-answer(s).

```
fib(4)                         call stack (grows down, unwinds up)
├── fib(3)                     ┌──────────┐
│   ├── fib(2)                 │ fib(1)   │ ← base case returns 1
│   │   ├── fib(1) = 1         │ fib(2)   │
│   │   └── fib(0) = 0         │ fib(3)   │
│   └── fib(1) = 1             │ fib(4)   │
└── fib(2) = 1                 └──────────┘
```

**Trust the function** ("leap of faith"): when writing f(n), assume f(n−1) already works and only think about how to use it.

Costs: **time** = number of calls × work per call; **space** = maximum depth of the call stack (Java's default stack overflows around 10⁴–10⁵ frames).

## 2. Understand brute force
Naive recursion that recomputes the same sub-problems (fib(30) makes 1.6 million calls) or that reduces the problem too slowly (n → n−1 when n → n/2 is possible).

## 3. Understand optimisation — why the new approach is better
- **Shrink faster**: halve instead of decrement (pow, k-th symbol) → O(log n) depth.
- **Memoize** overlapping calls → each sub-problem once (bridge to DP).
- **Convert tail recursion to a loop** to remove O(n) stack space.
- **Recursive descent parsing**: a function per grammar rule handles nesting naturally (decode string, number of atoms).

## Template
```java
Result solve(Input x) {
    if (isSmallest(x)) return baseAnswer(x);     // 1. base case
    Result sub = solve(smaller(x));              // 2. leap of faith
    return combine(x, sub);                      // 3. build the answer
}
```

## Interview talk
> "The answer for n depends on the answer for n/2: the k-th symbol in row n is the same as, or the flip of, a symbol in row n−1. The base case is row 1. Each call halves the search, so it's O(n) calls deep and O(n) time."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 509 Fibonacci Number](Easy/E01_FibonacciNumber.java) | (repeat) naive recursion → memo → iterative |
| Easy | [E02 · LC 231 Power of Two](Easy/E02_PowerOfTwo.java) | divide by 2 recursively → loop → bit trick n & (n−1) |
| Easy | [E03 · LC 344 Reverse String](Easy/E03_ReverseString.java) | (repeat) recursive swap → two pointers |
| Medium | [M01 · LC 50 Pow(x, n)](Medium/M01_PowXN.java) | (repeat) recursion n−1 → recursion n/2 |
| Medium | [M02 · LC 779 K-th Symbol in Grammar](Medium/M02_KthSymbolInGrammar.java) | build every row → recurse on the parent → popcount |
| Medium | [M03 · LC 24 Swap Nodes in Pairs](Medium/M03_SwapNodesInPairs.java) | (repeat) recursive pair swap → iterative |
| Medium | [M04 · LC 1922 Count Good Numbers](Medium/M04_CountGoodNumbers.java) | multiply n times → recursive fast power mod 1e9+7 |
| Hard | [H01 · LC 726 Number of Atoms](Hard/H01_NumberOfAtoms.java) | recursive descent parser → stack of maps → right-to-left multiplier stack |
| Hard | [H02 · LC 394 Decode String](Hard/H02_DecodeString.java) | (repeat) recursive descent vs explicit stacks |
