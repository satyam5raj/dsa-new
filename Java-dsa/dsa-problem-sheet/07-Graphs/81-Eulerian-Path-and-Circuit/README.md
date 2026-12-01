# Pattern 81 · Eulerian Path and Circuit

## 1. Understand the concept — what problem does this pattern solve?
Use **every edge exactly once** (not every node, which would be Hamiltonian and NP-hard). It shows up as itineraries using all tickets, deliveries over all streets, chaining pairs end to end, and de Bruijn sequences (Cracking the Safe).

Existence is a **degree check** (plus: all edges in one connected piece):

| Graph | Circuit (start = end) | Path |
|---|---|---|
| Undirected | every degree even | exactly 0 or 2 odd-degree nodes (start at one) |
| Directed | in = out everywhere | one node out − in = 1 (start), one in − out = 1 (end), rest equal |

**Hierholzer's algorithm** builds it in O(E): walk unused edges until stuck, then **back off and append the stuck node to the answer**. The answer comes out reversed.
```
stack walk:  push start; while stack: u = top;
             if u has an unused edge → take it, push the neighbour
             else → pop u into the route
reverse route at the end
```

## 2. Understand brute force
Backtracking over edge orders: try each unused edge and undo on a dead end. That is exponential (E!).

## 3. Understand optimisation — why the new approach is better
Hierholzer never needs to undo anything. Getting stuck can only happen at the end of a cycle, and the post-order append splices the sub-cycles together correctly. It's O(E) (O(E log E) if neighbours must be taken in sorted order, e.g. lexicographically smallest itinerary).

## Template (directed)
```java
Deque<Integer> st = new ArrayDeque<>(List.of(start));
LinkedList<Integer> route = new LinkedList<>();
while (!st.isEmpty()) {
    int u = st.peek();
    if (ptr[u] < adj.get(u).size()) st.push(adj.get(u).get(ptr[u]++));   // use edge
    else route.addFirst(st.pop());                                        // stuck: emit
}
// route has E + 1 nodes iff all edges were used
```

## Interview talk
> "It needs every edge once, so it's an Eulerian path. First the degree conditions: in = out everywhere, except one start with one extra out-edge and one end with one extra in-edge. Then Hierholzer's algorithm: walk unused edges with a stack, and when a node has no edges left, pop it into the route. Reversed, that's the path, in O(E)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · CSES 1691 Mail Delivery](Easy/E01_MailDelivery.java) | backtracking over streets → degree check + Hierholzer (undirected) |
| Medium | [M01 · LC 332 Reconstruct Itinerary](Medium/M01_ReconstructItinerary.java) | sorted backtracking → Hierholzer with min-heaps |
| Medium | [M02 · CSES 1693 Teleporters Path](Medium/M02_TeleportersPath.java) | backtracking → directed degree check + Hierholzer |
| Hard | [H01 · LC 2097 Valid Arrangement of Pairs](Hard/H01_ValidArrangementOfPairs.java) | permutations → Euler path over values |
| Hard | [H02 · LC 753 Cracking the Safe](Hard/H02_CrackingTheSafe.java) | DFS with backtracking → de Bruijn via Euler circuit |
