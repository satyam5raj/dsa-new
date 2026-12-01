# Pattern 86 · Gas Station

## 1. Understand the concept — what problem does this pattern solve?
A **running balance** over a sequence: fuel gained minus fuel spent, or a prefix sum of steps. The questions:
- what is the lowest the balance ever gets? (minimum starting value)
- what is the highest point? (highest altitude)
- **from where can you start so the balance never drops below zero?** (Gas Station)

Key Gas Station insight: if you start at s and run dry at station i, **no station between s and i can work either**. Each of them would arrive at i with no more fuel than you had, because you reached them with balance ≥ 0. So restart just after i.
```
gain = gas − cost:  [ −2, −2, −2, 3, 3 ]
running from 0: −2 ✗ restart at 1: −2 ✗ restart 2 ✗ restart 3: 3, 6 → total ≥ 0 → answer 3
```

## 2. Understand brute force
Simulate from every start (O(n²)), or recompute prefix sums for each candidate.

## 3. Understand optimisation — why the new approach is better
One pass with a "reset on negative" rule: O(n), O(1). The same reset idea is **Kadane's** algorithm. For circular subarrays, combine max-subarray with total minus min-subarray. When refuelling stops are **optional and limited**, a heap retroactively picks the best ones (Pattern 52).

## Template
```java
int total = 0, tank = 0, start = 0;
for (int i = 0; i < n; i++) {
    total += gas[i] - cost[i];
    tank  += gas[i] - cost[i];
    if (tank < 0) { start = i + 1; tank = 0; }     // nobody in [start, i] can succeed
}
return total < 0 ? -1 : start;
```

## Interview talk
> "If the total gas is less than the total cost, it's impossible. Otherwise I sweep once with a running tank. When it goes negative at i, every start from the current candidate up to i fails too, so the next candidate is i + 1. The last candidate works because the total is non-negative."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1413 Min Value for Positive Step Sum](Easy/E01_MinStartValue.java) | try start values → 1 − min prefix sum |
| Easy | [E02 · LC 1732 Find the Highest Altitude](Easy/E02_HighestAltitude.java) *(revisited)* | running balance max |
| Medium | [M01 · LC 134 Gas Station](Medium/M01_GasStation.java) | simulate each start O(n²) → reset-on-negative O(n) |
| Medium | [M02 · LC 918 Max Circular Subarray](Medium/M02_MaxSumCircularSubarray.java) *(revisited)* | Kadane max + total − Kadane min |
| Hard | [H01 · LC 871 Min Refueling Stops](Hard/H01_MinRefuelingStops.java) *(revisited)* | running fuel + retroactive heap |
