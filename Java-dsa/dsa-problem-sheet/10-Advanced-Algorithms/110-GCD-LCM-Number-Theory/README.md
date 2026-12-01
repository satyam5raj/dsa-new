# Pattern 110 · GCD, LCM and Number Theory

## 1. Understand the concept — what problem does this pattern solve?
These are questions about **divisibility, common structure and counting multiples**:
- `gcd(a, b)` by Euclid: `gcd(a, b) = gcd(b, a mod b)`, which takes O(log min) steps.
- `lcm(a, b) = a / gcd(a, b) * b`. Divide first to avoid overflow.
- **Bézout**: the integer combinations `x·a + y·b` are exactly the multiples of `gcd(a, b)`. This decides the water jugs and "good array" questions.
- **Counting multiples** of a or b that are ≤ X uses inclusion–exclusion: `X/a + X/b − X/lcm(a, b)`. Combined with **binary search on X** it finds the N-th such number.
- The gcd of a **growing** subarray only changes O(log V) times, because each change at least halves it. So the distinct gcds of the subarrays ending at i form a short list.
- Strings: `s + t == t + s` ⇔ both are repetitions of a common block of length `gcd(|s|, |t|)`.

## 2. Understand brute force
Try every candidate divisor, simulate the jug pours, or list the multiples one at a time up to N. That's O(value) or O(N).

## 3. Understand optimisation — why the new approach is better
Euclid is logarithmic. Bézout turns a state-space search into one gcd. Inclusion–exclusion plus binary search finds the N-th magical/ugly number in O(log(N·min)) instead of O(N).

## Template
```java
static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }
static long lcm(long a, long b) { return a / gcd(a, b) * b; }
long lo = 1, hi = (long) n * Math.min(a, b);      // N-th number divisible by a or b
while (lo < hi) { long mid = (lo + hi) / 2; if (mid / a + mid / b - mid / lcm(a, b) >= n) hi = mid; else lo = mid + 1; }
```

## Interview talk
> "Everything here comes down to the gcd. Euclid computes it in log time. Bézout says the sums you can form are exactly its multiples. For the N-th multiple of a or b, I count multiples up to X with inclusion–exclusion and binary-search X."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1979 Find GCD of Array](Easy/E01_GcdOfArray.java) | try divisors → Euclid on min/max |
| Easy | [E02 · LC 2413 Smallest Even Multiple](Easy/E02_SmallestEvenMultiple.java) | scan multiples → lcm(n, 2) |
| Easy | [E03 · LC 1071 GCD of Strings](Easy/E03_GcdOfStrings.java) | try every prefix → s+t == t+s and the gcd length |
| Medium | [M01 · LC 914 X of a Kind in a Deck of Cards](Medium/M01_XOfAKind.java) | try every group size → gcd of counts |
| Medium | [M02 · LC 365 Water and Jug Problem](Medium/M02_WaterAndJug.java) | BFS over (a, b) states → Bézout |
| Medium | [M03 · LC 2447 Number of Subarrays With GCD Equal to K](Medium/M03_SubarraysGcdK.java) | O(n²) with early stop → distinct gcds per end |
| Hard | [H01 · LC 878 Nth Magical Number](Hard/H01_NthMagicalNumber.java) | merge multiples → binary search + inclusion–exclusion |
| Hard | [H02 · LC 1201 Ugly Number III](Hard/H02_UglyNumberIII.java) | iterate → binary search + 3-set inclusion–exclusion |
| Hard | [H03 · LC 1250 Check If It Is a Good Array](Hard/H03_GoodArray.java) | search coefficients → gcd of all == 1 |
