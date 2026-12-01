# Pattern 62 · Min Stack

## 1. Understand the concept — what problem does this pattern solve?
A stack (or queue) needs an **extra query in O(1)**: the current min, the current max, a pending increment, a span. A stack only changes at its top, so the answer for "everything below and including this element" never changes while the element is there. Store that answer **with each entry**:
```
push 5 → [(5, min 5)]
push 3 → [(5,5), (3, min 3)]
push 7 → [(5,5), (3,3), (7, min 3)]
pop    → back to (3,3): the min is restored for free
```
Variants:
- **lazy increments**: `inc[i]` added to the bottom i elements, handed down on pop;
- **monotonic "span" stacks**;
- **max stack with popMax**: a stack + a sorted structure, or lazy deletion.

## 2. Understand brute force
Scan the whole stack for the min/max (O(n)), apply increments to k elements immediately (O(k)), or remove an element from the middle of a list (O(n)).

## 3. Understand optimisation — why the new approach is better
Every query reads a stored value at the top, so it costs O(1). Work is pushed **down** lazily only when it matters, at pop time. Two stacks make a queue in amortised O(1).

## Template
```java
Deque<int[]> st = new ArrayDeque<>();          // {value, minSoFar}
void push(int x) { st.push(new int[]{x, st.isEmpty() ? x : Math.min(x, st.peek()[1])}); }
int getMin() { return st.peek()[1]; }
```

## Interview talk
> "The minimum below any stack position doesn't change until that position is popped, so I store it with each element. getMin reads the top's stored value, push is O(1), and pop restores the previous minimum automatically."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 155 Min Stack](Easy/E01_MinStack.java) | scan for min O(n) → (value, min) pairs → second min-stack |
| Easy | [E02 · LC 232 Queue using Stacks](Easy/E02_QueueUsingStacks.java) *(revisited)* | two stacks, lazy transfer |
| Medium | [M01 · LC 1381 Stack With Increment](Medium/M01_CustomStack.java) | increment k elements O(k) → lazy inc array O(1) |
| Medium | [M02 · LC 901 Online Stock Span](Medium/M02_StockSpanner.java) *(revisited)* | stack entries augmented with their span |
| Medium | [M03 · LC 716 Max Stack](Medium/M03_MaxStack.java) | list scans O(n) → (value, max) stack + buffer → TreeMap + DLL O(log n) |
| Hard | [H01 · LC 895 Maximum Frequency Stack](Hard/H01_FreqStack.java) *(revisited)* | stack per frequency = augmented stacks |
