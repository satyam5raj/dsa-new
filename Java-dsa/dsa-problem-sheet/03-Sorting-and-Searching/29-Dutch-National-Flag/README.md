# Pattern 29 · Dutch National Flag (3-way partitioning)

## 1. Understand the concept — what problem does this pattern solve?
Split an array into **three groups in one pass, in place**: `< pivot | == pivot | > pivot`, or `0s | 1s | 2s`, or `small | medium | large`. It's the partition step of 3-way quicksort and quickselect (patterns 25–26), named after the three-coloured Dutch flag (Dijkstra).

Three pointers, four regions:
```
[ 0 0 0 | 1 1 | ? ? ? ? | 2 2 ]
          ↑       ↑       ↑
         low     mid     high

a[mid] == 0 → swap(low, mid); low++; mid++     (a 1 or the scanned 0 comes back: safe to advance)
a[mid] == 1 → mid++
a[mid] == 2 → swap(mid, high); high--          (DON'T advance mid: the value swapped in is unchecked)
stop when mid > high
```
Invariants: `[0, low)` are 0s, `[low, mid)` are 1s, `(high, n-1]` are 2s, `[mid, high]` unknown. Each step shrinks the unknown region by one: O(n), O(1).

With only two groups, the same idea is a 2-way partition (Move Zeroes, Sort by Parity).

## 2. Understand brute force
Sort (O(n log n)), or count each group and overwrite (two passes, only works when elements are plain values with no other data attached).

## 3. Understand optimisation — why the new approach is better
One pass, in place, no counting, and it **moves the actual elements** (works when elements carry extra data, e.g. objects keyed by colour). Sorting would be overkill: we only need three buckets, not a total order.

## Interview talk
> "I keep three regions: zeros before low, twos after high, ones between low and mid. Scanning with mid, a 0 is swapped to low, a 2 is swapped to high (and I re-examine what came back), a 1 is skipped. Each step shrinks the unknown region, so it's one pass, O(n) time, O(1) space."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 283 Move Zeroes](Easy/E01_MoveZeroes.java) | (repeat) 2-way partition view |
| Easy | [E02 · LC 905 Sort Array By Parity](Easy/E02_SortArrayByParity.java) | (repeat) 2-way partition view |
| Medium | [M01 · LC 75 Sort Colors](Medium/M01_SortColors.java) | sort → count & overwrite (2 passes) → Dutch flag (1 pass) — **deep dive** |
| Medium | [M02 · LC 2161 Partition Array According to Given Pivot](Medium/M02_PartitionArrayByPivot.java) | (repeat) why in-place DNF isn't stable → stable fill |
| Hard | [H01 · LC 324 Wiggle Sort II](Hard/H01_WiggleSortII.java) | (repeat) DNF over virtual indexes |
| Hard | [H02 · GFG Sort a linked list of 0s, 1s and 2s](Hard/H02_SortLinkedList012.java) | count + overwrite values → three sub-lists spliced by pointers |
