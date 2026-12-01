# Pattern 26 · Quick Select

## 1. Understand the concept — what problem does this pattern solve?
**Find the k-th smallest/largest element** (or the k smallest/largest elements, in any order) **without sorting everything**: k-th largest, median, top-k frequent, k closest points.

Quick select = quicksort's partition, but recurse into **only the side that contains index k**:

```
find the 2nd largest (index 4 in ascending order) of [3 2 1 5 6 4]

partition around 3:   [2 1 | 3 | 5 6 4]       pivot lands at index 2 < 4 → search right
partition [5 6 4] around 5:  [4 | 5 | 6]      pivot lands at index 4 == k → answer 5
```

Expected work: n + n/2 + n/4 + … ≈ **2n → O(n)**. Worst case O(n²) with bad pivots, so **randomise the pivot** (or use median-of-medians for a guaranteed O(n), rarely needed).

Alternatives you should be able to compare:
| Method | Time | Space | Notes |
|---|---|---|---|
| Sort | O(n log n) | O(1)–O(n) | simplest |
| Min-heap of size k | O(n log k) | O(k) | works on streams |
| Quick select | O(n) expected | O(1) | modifies the array |
| Counting / bucket | O(n + range) | O(range) | small value range |

## 2. Understand brute force
Sort everything and index: O(n log n). We pay for ordering n elements when only one position matters.

## 3. Understand optimisation — why the new approach is better
After one partition the pivot is **in its final sorted position**, and everything we need is on one side. Discarding the other side every round gives expected linear time. A heap of size k is the right tool when data streams in or k is tiny.

## Template
```java
int quickSelect(int[] a, int k) {                // k-th smallest, 0-based
    int lo = 0, hi = a.length - 1;
    while (true) {
        int p = partition(a, lo, hi, lo + rnd.nextInt(hi - lo + 1));   // returns final pivot index
        if (p == k) return a[p];
        if (p < k) lo = p + 1; else hi = p - 1;
    }
}
```

## Interview talk
> "Sorting is O(n log n). A size-k min-heap gives O(n log k). Quick select partitions like quicksort but only recurses into the side containing position k, so the expected work is n + n/2 + … = O(n). I use a random pivot to avoid the O(n²) worst case."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 414 Third Maximum Number](Easy/E01_ThirdMaximumNumber.java) | sort distinct → TreeSet of size 3 → three variables O(n) |
| Easy | [E02 · LC 2099 Subsequence of Length K With the Largest Sum](Easy/E02_LargestSumSubsequenceK.java) | sort pairs → heap of k → quickselect threshold + order-preserving scan |
| Medium | [M01 · LC 215 Kth Largest Element in an Array](Medium/M01_KthLargestElement.java) | sort → min-heap of k → quickselect O(n) expected |
| Medium | [M02 · LC 973 K Closest Points to Origin](Medium/M02_KClosestPoints.java) | sort by distance → max-heap of k → quickselect |
| Medium | [M03 · LC 347 Top K Frequent Elements](Medium/M03_TopKFrequent.java) | sort by count → heap → quickselect on counts / bucket sort O(n) |
| Medium | [M04 · LC 462 Minimum Moves to Equal Array Elements II](Medium/M04_MinMovesToEqualII.java) | try every target → sort + median → quickselect median |
| Hard | [H01 · LC 1985 Find the Kth Largest Integer in the Array](Hard/H01_KthLargestIntegerString.java) | BigInteger sort → string comparator sort → quickselect with the comparator |
| Hard | [H02 · LC 324 Wiggle Sort II](Hard/H02_WiggleSortII.java) | (repeat) sort + interleave → quickselect median + 3-way virtual partition |
