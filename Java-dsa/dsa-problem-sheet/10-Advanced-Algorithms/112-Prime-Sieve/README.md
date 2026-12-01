# Pattern 112 · Prime Sieve

## 1. Understand the concept — what problem does this pattern solve?
You need prime facts about **many numbers up to some limit N** (≤ 10⁶ or 10⁷): which are prime, each number's smallest prime factor, its divisor count, or how many of its multiples are present. Precompute once with a sieve:
- **Sieve of Eratosthenes**: for each prime p, cross out p², p²+p, …, in O(N log log N).
- **Smallest prime factor (SPF) sieve**: spf[x] for every x, which factorises any x ≤ N in O(log x).
- **Divisor-count / "multiples" sieve**: for d = 1..N, visit d, 2d, 3d, …. That's Σ N/d = O(N log N) total.

## 2. Understand brute force
Trial division per number: O(√x) each, so O(N√N) for everything. Or compare every pair of numbers to find gcds: O(n²).

## 3. Understand optimisation — why the new approach is better
The sieve shares work between numbers. Each composite is crossed out by its prime factors only. The harmonic sum makes "for each d, walk its multiples" O(N log N), which beats n² pairs whenever values are bounded. Factorising through SPF turns "share a prime factor" questions into union-find over primes.

## Template
```java
boolean[] composite = new boolean[N + 1];
for (int p = 2; (long) p * p <= N; p++)
    if (!composite[p]) for (int q = p * p; q <= N; q += p) composite[q] = true;

int[] spf = new int[N + 1];
for (int i = 2; i <= N; i++) if (spf[i] == 0) for (int j = i; j <= N; j += i) if (spf[j] == 0) spf[j] = i;
```

## Interview talk
> "With many queries up to 10⁶ I'll precompute. A sieve marks the composites in O(N log log N). The smallest-prime-factor version lets me factorise any number in log time. Questions about common divisors become 'for each d, count its multiples', which is O(N log N) by the harmonic series."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 204 Count Primes](Easy/E01_CountPrimes.java) | trial division → sieve from p² → odd-only sieve |
| Easy | [E02 · LC 762 Prime Number of Set Bits](Easy/E02_PrimeSetBits.java) | trial division on popcounts → constant prime mask |
| Medium | [M01 · LC 2523 Closest Prime Numbers in Range](Medium/M01_ClosestPrimes.java) | trial division scan → sieve + adjacent primes |
| Medium | [M02 · LC 2601 Prime Subtraction Operation](Medium/M02_PrimeSubtraction.java) | try every prime per index → greedy with sieve |
| Medium | [M03 · CSES 1713 Counting Divisors](Medium/M03_CountingDivisors.java) | trial up to √x → divisor-count sieve / SPF factorisation |
| Hard | [H01 · LC 952 Largest Component Size by Common Factor](Hard/H01_LargestComponentFactor.java) *(revisited)* | pairwise gcd → SPF factorisation + DSU over primes |
| Hard | [H02 · CSES 1081 Common Divisors](Hard/H02_CommonDivisors.java) | all pairs gcd → count multiples of each d |
