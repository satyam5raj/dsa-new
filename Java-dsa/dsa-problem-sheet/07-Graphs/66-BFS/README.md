# Pattern 66 · BFS

## 1. Understand the concept — what problem does this pattern solve?
**Breadth-first search** explores in rings of increasing distance from the start. In an **unweighted** graph (every move costs 1), the first time BFS reaches a node is along a **shortest path**. "Nodes" can be anything you can hash: cells, lock combinations, words, board configurations, (cell, obstacles-left) pairs.

```
start S, distance rings:          0: S
                                  1: neighbours of S
                                  2: their unvisited neighbours …
first time the target appears → its ring number is the shortest distance
```
The state design is the real work: **what defines a position?** For example, (row, col, eliminations left) or the board as a string.

## 2. Understand brute force
DFS over all simple paths and keep the shortest (exponential), or a DFS that returns the first path found (not shortest).

## 3. Understand optimisation — why the new approach is better
- BFS visits each state once → O(states × moves).
- **Mark visited when you enqueue**, not when you dequeue, so a state is never enqueued twice.
- **Bidirectional BFS** (from start and goal, always expanding the smaller frontier) cuts b^d to about 2·b^(d/2).
- **Pre-group neighbours** (wildcard patterns like `h*t` for Word Ladder, routes per stop for Bus Routes) so neighbour generation is cheap.
- Store **parents** to rebuild the actual path.

## Template
```java
Deque<State> q = new ArrayDeque<>(List.of(start));
Set<State> seen = new HashSet<>(List.of(start));
for (int dist = 0; !q.isEmpty(); dist++)
    for (int k = q.size(); k > 0; k--) {
        State s = q.poll();
        if (s.isGoal()) return dist;
        for (State nx : s.next()) if (seen.add(nx)) q.add(nx);   // mark on enqueue
    }
return -1;
```

## Interview talk
> "Every move has the same cost, so BFS gives the shortest path: it explores states in increasing distance. I'll define the state, generate its neighbours, and mark states visited when I enqueue them. Complexity is the number of states times the number of moves per state."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1971 Find if Path Exists](Easy/E01_ValidPath.java) *(revisited)* | BFS with distance + parent path |
| Easy | [E02 · CSES 1193 Labyrinth](Easy/E02_Labyrinth.java) | DFS all paths → BFS with parent directions |
| Medium | [M01 · LC 1091 Shortest Path in Binary Matrix](Medium/M01_ShortestPathBinaryMatrix.java) | DFS all paths → 8-direction BFS |
| Medium | [M02 · LC 752 Open the Lock](Medium/M02_OpenTheLock.java) | BFS over 10⁴ states → bidirectional BFS |
| Medium | [M03 · LC 433 Minimum Genetic Mutation](Medium/M03_MinGeneticMutation.java) | compare every pair → BFS with one-letter changes |
| Medium | [M04 · LC 909 Snakes and Ladders](Medium/M04_SnakesAndLadders.java) | DFS → BFS over squares with boustrophedon mapping |
| Hard | [H01 · LC 127 Word Ladder](Hard/H01_WordLadder.java) | compare all word pairs → letter substitution BFS → bidirectional |
| Hard | [H02 · LC 815 Bus Routes](Hard/H02_BusRoutes.java) | BFS over stops (huge) → BFS over routes via stop→routes map |
| Hard | [H03 · LC 1293 Grid Obstacles Elimination](Hard/H03_ShortestPathObstacles.java) | DFS → BFS on (r, c, k) states → best-k pruning |
| Hard | [H04 · LC 773 Sliding Puzzle](Hard/H04_SlidingPuzzle.java) | DFS with depth limit → BFS over 720 board strings |
