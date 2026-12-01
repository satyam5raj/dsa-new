# Pattern 72 · Union Find

## 1. Understand the concept — what problem does this pattern solve?
**Dynamic connectivity**: items get merged into groups over time, and you need to ask "are x and y in the same group?" quickly. A **disjoint-set union (DSU)** keeps each group as a tree with a representative root:
- `find(x)` walks to the root, **compressing the path** so later finds are almost O(1);
- `union(a, b)` attaches the smaller tree under the larger (**union by size/rank**).

With both, operations cost O(α(n)), which is effectively constant.
```
union(1,2) union(3,4) union(2,4):     1          find(4) → 3 → 1
                                     / \         after compression 4 → 1 directly
                                    2   3
                                        |
                                        4
```
Typical uses: count groups, detect a redundant edge, merge accounts by shared emails, group positions that can be swapped, process constraints (== before !=), connect numbers through shared prime factors.

## 2. Understand brute force
Re-run BFS/DFS for every query or after every merge (O(V + E) per operation), or relabel a whole group on every merge (O(n) per union).

## 3. Understand optimisation — why the new approach is better
Near-constant `find`/`union` means the whole problem costs O((n + m)·α). Patterns:
- **process equalities first**, then check inequalities;
- **map values to DSU indices** (emails → account ids, prime factor → first index holding it);
- **two DSUs** when different edge types serve different users (Alice/Bob);
- **group then sort**: union swappable positions, sort the characters within each group.

## Template
```java
int[] parent, size;
int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
boolean union(int a, int b) {
    a = find(a); b = find(b);
    if (a == b) return false;
    if (size[a] < size[b]) { int t = a; a = b; b = t; }
    parent[b] = a; size[a] += size[b];
    return true;
}
```

## Interview talk
> "Groups only ever merge, and I need fast 'same group?' queries, so I'll use union-find with path compression and union by size. That makes each operation nearly constant, so the whole thing is about linear in the number of operations."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1971 Find if Path Exists](Easy/E01_ValidPath.java) *(revisited)* | naive DSU (no compression) vs full DSU |
| Easy | [E02 · LC 547 Number of Provinces](Easy/E02_NumberOfProvinces.java) *(revisited)* | DSU counting components |
| Medium | [M01 · LC 684 Redundant Connection](Medium/M01_RedundantConnection.java) *(revisited)* | union returns false = redundant |
| Medium | [M02 · LC 990 Satisfiability of Equality Equations](Medium/M02_EqualityEquations.java) | try assignments → graph + DFS → DSU (equalities first) |
| Medium | [M03 · LC 721 Accounts Merge](Medium/M03_AccountsMerge.java) | pairwise merging until stable → email graph DFS → DSU on emails |
| Medium | [M04 · LC 1202 Smallest String With Swaps](Medium/M04_SmallestStringWithSwaps.java) | bubble swaps until stable → DSU groups + sort each |
| Hard | [H01 · LC 1579 Remove Max Edges (Alice and Bob)](Hard/H01_RemoveMaxEdges.java) | try subsets → two DSUs, shared edges first |
| Hard | [H02 · LC 952 Largest Component by Common Factor](Hard/H02_LargestComponentFactor.java) | gcd for all pairs O(n²) → union through prime factors |
| Hard | [H03 · LC 839 Similar String Groups](Hard/H03_SimilarStringGroups.java) | pairwise similarity + DSU (+ early skip of already-joined pairs) |
