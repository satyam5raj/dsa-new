# Pattern 84 · Interval Scheduling

## 1. Understand the concept — what problem does this pattern solve?
Harder relatives of activity selection:
- **covering**: fewest clips or taps to cover [0, T]. Greedy **farthest reach**, like Jump Game II;
- **weighted** intervals (jobs with profit): greedy breaks, so use **sort by end + DP + binary search**;
- **deadlines with durations** (Course Schedule III): sort by deadline and keep a **max-heap of durations**, dropping the longest when over time;
- **unit jobs with deadlines and profits** (Job Sequencing): take the most profitable first and give each the **latest free slot** before its deadline.

```
covering [0,10] with clips: from 'reach' 0, among clips starting ≤ 0 take the farthest end → reach 4,
among clips starting ≤ 4 take the farthest end → … count the jumps
```

## 2. Understand brute force
Subsets of clips or jobs (2ⁿ), or DP over positions without the right ordering (O(n·T)).

## 3. Understand optimisation — why the new approach is better
| Variant | Technique | Cost |
|---|---|---|
| covering | farthest-reach greedy | O(n log n) or O(n + T) |
| weighted, non-overlapping | sort by end, dp[i] = max(dp[i−1], profit_i + dp[last compatible]) | O(n log n) |
| at most k events, weighted | dp[i][k] with binary search | O(n·k·log n) |
| deadlines + durations | heap of durations, swap out the longest | O(n log n) |
| unit jobs + deadlines | sort by profit, DSU "latest free slot" | O(n log n) |

## Template (weighted job scheduling)
```java
sort jobs by end;
dp[0] = 0;
for i in 1..n: j = last job with end ≤ start_i (binary search);
               dp[i] = max(dp[i-1], profit_i + dp[j]);
```

## Interview talk
> "Once intervals carry different values, picking by end time alone isn't optimal, so I sort by end and use DP: either skip job i, or take it plus the best answer among jobs ending before it starts, found by binary search. For pure coverage I use the farthest-reach greedy instead."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · GFG Job Sequencing](Easy/E01_JobSequencing.java) | subsets → profit-first + latest free slot → DSU slots |
| Medium | [M01 · LC 1024 Video Stitching](Medium/M01_VideoStitching.java) | DP over time → farthest-reach greedy |
| Medium | [M02 · LC 1326 Min Taps to Water a Garden](Medium/M02_MinTaps.java) | DP → convert to intervals + farthest reach |
| Medium | [M03 · LC 2008 Maximum Earnings From Taxi](Medium/M03_TaxiEarnings.java) | subsets → DP over points |
| Hard | [H01 · LC 1235 Maximum Profit in Job Scheduling](Hard/H01_JobScheduling.java) | subsets → sort by end + DP + binary search |
| Hard | [H02 · LC 630 Course Schedule III](Hard/H02_CourseScheduleIII.java) | subsets/DP → sort by deadline + max-heap |
| Hard | [H03 · LC 1751 Max Events Attended II](Hard/H03_MaxEventsII.java) | subsets → DP[i][k] with binary search |
