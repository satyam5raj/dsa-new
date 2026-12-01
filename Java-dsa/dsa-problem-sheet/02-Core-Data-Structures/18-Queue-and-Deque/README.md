# Pattern 18 · Queue and Deque

## 1. Understand the concept — what problem does this pattern solve?
A **queue** is first in, first out: process things **in arrival order** (requests in a time window, people in line, rounds of a game, BFS levels). A **deque** (double-ended queue) adds O(1) operations at both ends: useful for sliding windows, palindromes and "rotate the line" simulations.

```
queue:  enqueue → [ 1 | 2 | 3 ] → dequeue       (offer at the back, poll from the front)
deque:  ⇄ [ 1 | 2 | 3 ] ⇄                        (offerFirst/offerLast, pollFirst/pollLast)

ring buffer (fixed capacity k):
   index   0   1   2   3
          [ c | . | a | b ]        head = 2, size = 3 → elements a, b, c
          next write goes to (head + size) % k = 1
```

Java: `ArrayDeque` for both queue and deque (`offer/poll/peek` or `offerFirst/pollLast/...`). `LinkedList` works but is slower. Avoid `ArrayList.remove(0)`: it shifts every element (O(n)).

## 2. Understand brute force
Use an `ArrayList` and remove from the front (O(n) per removal), or rescan the whole history on every query, or simulate step by step when a formula exists.

## 3. Understand optimisation — why the new approach is better
- A real queue/deque makes both ends O(1).
- A **ring buffer** (array + head index + size) gives O(1) operations with no allocation per element.
- **Two stacks = one queue**, with amortized O(1) per operation (each element moves at most once).
- Many queue simulations have a **closed form** or recurrence (ticket times, Josephus problem).

## Interview talk
> "Requests arrive in time order and old ones expire from the front, so a queue fits: add to the back, drop from the front while too old. Each element is added and removed once, so every call is amortized O(1)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 933 Number of Recent Calls](Easy/E01_NumberOfRecentCalls.java) | rescan all pings → queue with expiry |
| Easy | [E02 · LC 232 Implement Queue using Stacks](Easy/E02_QueueUsingStacks.java) | move everything on each pop O(n) → two stacks amortized O(1) |
| Easy | [E03 · LC 2073 Time Needed to Buy Tickets](Easy/E03_TimeToBuyTickets.java) | queue simulation O(Σtickets) → one-pass formula O(n) |
| Medium | [M01 · LC 622 Design Circular Queue](Medium/M01_DesignCircularQueue.java) | ArrayList remove(0) → ring buffer O(1) |
| Medium | [M02 · LC 641 Design Circular Deque](Medium/M02_DesignCircularDeque.java) | ArrayList both ends → ring buffer with head/size |
| Medium | [M03 · LC 649 Dota2 Senate](Medium/M03_Dota2Senate.java) | list simulation O(n²) → two index queues O(n) |
| Medium | [M04 · LC 950 Reveal Cards In Increasing Order](Medium/M04_RevealCardsIncreasingOrder.java) | try all orders → simulate with an index queue → reverse simulation |
| Hard | [H01 · LC 1670 Design Front Middle Back Queue](Hard/H01_FrontMiddleBackQueue.java) | ArrayList O(n) → two balanced deques O(1) |
| Hard | [H02 · LC 1823 Find the Winner of the Circular Game](Hard/H02_WinnerOfCircularGame.java) | queue rotation O(n·k) → list removal O(n²) worst → Josephus recurrence O(n), O(1) |
