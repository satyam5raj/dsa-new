# Pattern 106 · Digit DP

## 1. Understand the concept — what problem does this pattern solve?
"**Count the integers in [0, N] (or [L, R]) whose digits satisfy a property**": unique digits, no two adjacent equal digits, no consecutive 1-bits, digit sum in a range, how many 1s appear. N can be 10¹⁸, so you can't loop over the numbers. Instead, build the number **digit by digit from the most significant digit**, carrying:
- `pos`: which digit you're placing;
- `tight`: whether the prefix so far equals N's prefix. If so, the next digit is capped at N's digit; otherwise it can be 0–9.
- `started`: whether a non-zero digit has appeared yet (leading zeros don't count as digits);
- the **property state**: the mask of used digits, the previous digit, the digit sum so far, the count of 1s so far.
```
count(N): f(pos, tight, started, state) = Σ over d in [0, tight ? N[pos] : 9] f(pos+1, tight && d == N[pos], started || d > 0, next(state, d))
answer for [L, R] = count(R) − count(L − 1)
```

## 2. Understand brute force
Loop from 1 to N and test each number. That's O(N·digits), hopeless for N = 10⁹ or more.

## 3. Understand optimisation — why the new approach is better
There are digits × 2 × 2 × |state| states with 10 transitions each. For a 10-digit N with a 2¹⁰ digit mask that's about 400K. Only the non-tight states need memoising, because tight is true along just one path. Some problems also have a combinatorial shortcut. Unique digits use falling factorials (9·9·8·7…), and "no consecutive ones" is Fibonacci over the bits.

## Template
```java
long count(String N) { memo = new Long[N.length()][STATE]; return f(N, 0, true, false, 0); }
long f(String N, int pos, boolean tight, boolean started, int st) {
    if (pos == N.length()) return started && valid(st) ? 1 : 0;
    if (!tight && started && memo[pos][st] != null) return memo[pos][st];
    long res = 0; int hi = tight ? N.charAt(pos) - '0' : 9;
    for (int d = 0; d <= hi; d++) {
        boolean ns = started || d != 0;
        if (ns && !allowed(st, d)) continue;
        res += f(N, pos + 1, tight && d == hi, ns, ns ? next(st, d) : st);
    }
    if (!tight && started) memo[pos][st] = res;
    return res;
}
```

## Interview talk
> "I can't iterate up to N, so I count by building numbers digit by digit. 'tight' tracks whether I'm still equal to N's prefix. 'started' skips leading zeros. The extra state is whatever the property needs, like a mask of used digits. A range [L, R] is count(R) − count(L − 1)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 357 Count Numbers with Unique Digits](Easy/E01_UniqueDigits.java) | loop all → falling factorial count |
| Medium | [M01 · LC 902 Numbers At Most N Given Digit Set](Medium/M01_AtMostNGivenDigitSet.java) | generate all → shorter lengths + tight walk |
| Medium | [M02 · LC 2376 Count Special Integers](Medium/M02_CountSpecialIntegers.java) | loop all → digit DP with a used-digit mask |
| Hard | [H01 · LC 233 Number of Digit One](Hard/H01_NumberOfDigitOne.java) | count each number → digit DP → per-position formula |
| Hard | [H02 · LC 1012 Numbers With Repeated Digits](Hard/H02_RepeatedDigits.java) | loop all → N − count of special integers |
| Hard | [H03 · LC 600 Non-negative Integers without Consecutive Ones](Hard/H03_NoConsecutiveOnes.java) | loop all → bit-level digit DP / Fibonacci |
| Hard | [H04 · LC 2719 Count of Integers](Hard/H04_CountOfIntegers.java) | loop the range → digit DP on (pos, sum) with huge strings |
| Hard | [H05 · CSES 2220 Counting Numbers](Hard/H05_CountingNumbers.java) | loop the range → digit DP on the previous digit |
