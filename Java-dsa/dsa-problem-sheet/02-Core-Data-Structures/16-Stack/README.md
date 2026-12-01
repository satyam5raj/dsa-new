# Pattern 16 · Stack

## 1. Understand the concept — what problem does this pattern solve?
A stack is **last in, first out**. Use it when the most recent unfinished thing must be resolved first:
- **Matching / nesting**: brackets, tags, parentheses depth.
- **Undo / backspace**: the last action is the first one cancelled.
- **Evaluation**: postfix (RPN) expressions, calculators with parentheses (save state when you see `(`, restore at `)`).
- **Collisions / cancellation**: asteroids, adjacent duplicates.
- **Paths**: `..` pops the last directory.

```
"{[()]}"         push {   push [   push (   ')' pops ( ✓   ']' pops [ ✓   '}' pops { ✓   empty → valid

decode "3[a2[c]]":   push(3, "")  push(2, "a")  … at ']' pop and expand: "acc" ×3 = "accaccacc"
```

Java: use `Deque<T> st = new ArrayDeque<>()` with `push / pop / peek`, **not** the legacy synchronized `Stack` class. For ints, an `int[]` with a top index is fastest.

## 2. Understand brute force
Repeatedly scan and simplify the whole input: remove `"()"` pairs until nothing changes, find the first operator and collapse it, re-simulate collisions until stable. Each scan is O(n) and you may need O(n) scans: **O(n²)**.

## 3. Understand optimisation — why the new approach is better
A stack keeps exactly the "still open" items in order, so each element is **pushed once and popped once**: **O(n)**. Sometimes you can go further and replace the stack with a counter or two pointers (O(1) space) when only the *count* of open items matters (balanced parentheses with one bracket type, backspace compare).

## Template
```java
Deque<Character> st = new ArrayDeque<>();
for (char c : s.toCharArray()) {
    if (isOpen(c)) st.push(c);
    else if (st.isEmpty() || !matches(st.pop(), c)) return false;
}
return st.isEmpty();
```

## Interview talk
> "Each closing bracket must match the most recent unmatched opening one: that's LIFO, so a stack. Every character is pushed and popped at most once, so O(n) time and O(n) space."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 20 Valid Parentheses](Easy/E01_ValidParentheses.java) | repeatedly delete pairs O(n²) → stack O(n) |
| Easy | [E02 · LC 682 Baseball Game](Easy/E02_BaseballGame.java) | ArrayList with index math → stack → int array as stack |
| Easy | [E03 · LC 844 Backspace String Compare](Easy/E03_BackspaceStringCompare.java) | build both with stacks O(n) space → two pointers from the end O(1) |
| Medium | [M01 · LC 150 Evaluate Reverse Polish Notation](Medium/M01_EvaluateRPN.java) | collapse first operator repeatedly O(n²) → stack O(n) |
| Medium | [M02 · LC 394 Decode String](Medium/M02_DecodeString.java) | expand innermost bracket repeatedly → two stacks → recursive descent |
| Medium | [M03 · LC 71 Simplify Path](Medium/M03_SimplifyPath.java) | split + list → Deque → single scan |
| Medium | [M04 · LC 735 Asteroid Collision](Medium/M04_AsteroidCollision.java) | re-simulate until stable O(n²) → stack O(n) |
| Medium | [M05 · LC 1249 Minimum Remove to Make Valid Parentheses](Medium/M05_MinRemoveValidParentheses.java) | BFS over removals → index stack → two-pass counters |
| Hard | [H01 · LC 224 Basic Calculator](Hard/H01_BasicCalculator.java) | recursive descent parser → sign stack O(n) |
| Hard | [H02 · LC 32 Longest Valid Parentheses](Hard/H02_LongestValidParentheses.java) | all substrings O(n³) → DP O(n) → index stack → two counters O(1) |
