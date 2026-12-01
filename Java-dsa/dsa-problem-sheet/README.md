# DSA Problem Sheet — Java solutions

Every problem from [dsa-problem-sheet.md](../../dsa-problem-sheet.md), solved in Java, organised as

```
<Stage>/<Pattern>/{Easy,Medium,Hard}/<Problem>.java
```

## The process for every pattern
Each pattern folder has a `README.md` that walks through:
1. **Understand the concept** — what problem does this pattern solve?
2. **Understand brute force** — how you'd solve it without optimisation.
3. **Understand optimisation** — why the new approach is better.

## What's inside each problem file
Every `.java` file is self-contained (`java E01_TwoSum.java`) and has, in its header comment:
- **Problem** — restated with examples.
- **How to think about it** — the observation that unlocks it.
- **How to approach it in an interview** — the steps, in order.
- **Approach 1 · Brute force** → **Approach 2 · Optimized (the pattern)** → **Approach 3 · Even better / alternative** (when one exists).
- **Why the optimization is better**, a **dry run**, and **edge cases**.
- **How to explain each solution in the interview** — a short talk track per approach.

The code implements every approach, and `main` runs the examples plus random tests that check the optimized answer against the brute force.

## Run
```bash
java 01-Foundations/01-Time-and-Space-Complexity/Easy/E01_TwoSum.java   # one file
./run-all.sh                                                           # everything
./run-all.sh 01-Foundations                                            # one stage
```

## Progress
| Stage | Patterns | Status |
|---|---|---|
| [1 — Foundations](01-Foundations/) | 1–12 | ✅ 97 problems + 10 mixed-test |
| [2 — Core data structures](02-Core-Data-Structures/) | 13–23 | ✅ 95 problems + 10 mixed-test |
| [3 — Sorting and searching](03-Sorting-and-Searching/) | 24–31 | ✅ 59 problem files + 8 mixed-test |
| [4 — Recursion and backtracking](04-Recursion-and-Backtracking/) | 32–39 | ✅ 64 problem files + 8 mixed-test |
| [5 — Trees and BST](05-Trees-and-BST/) | 40–51 | ✅ 93 problem files + 10 mixed-test |
| [6 — Heaps and intervals](06-Heaps-and-Intervals/) | 52–63 | ✅ 86 problem files + 9 mixed-test |
| [7 — Graphs](07-Graphs/) | 64–81 | ✅ 118 problem files + 10 mixed-test |
| [8 — Greedy](08-Greedy/) | 82–89 | ✅ 53 problem files + 9 mixed-test |
| [9 — Dynamic Programming](09-Dynamic-Programming/) | 90–108 | ✅ 146 problem files + 11 mixed-test |
| [10 — Advanced algorithms](10-Advanced-Algorithms/) | 109–123 | ✅ 113 problem files + 10 mixed-test |
