# Pattern 111 · Modular Arithmetic

## 1. Understand the concept — what problem does this pattern solve?
Answers or intermediate values are **too large to store** (counts mod 1e9+7, huge powers, numbers with a thousand digits). Working modulo m keeps everything small, because `+`, `−` and `×` commute with taking the remainder:
```
(a + b) mod m = ((a mod m) + (b mod m)) mod m
(a · b) mod m = ((a mod m) · (b mod m)) mod m        ← cast to long before multiplying
(a − b) mod m = ((a − b) mod m + m) mod m            ← keep it non-negative
```
Main tools:
- **fast power** `a^b mod m` by squaring, in O(log b);
- **Fermat**: for a prime p, `a^(p−1) ≡ 1`, so exponents reduce mod (p − 1) and `a⁻¹ = a^(p−2)`;
- **pigeonhole** on remainders: a sequence of remainders mod k repeats within k steps;
- **remainder pairing**: x + y ≡ 0 (mod k) ⇔ r(x) + r(y) ∈ {0, k};
- **combinatorics mod p** with precomputed factorials or Pascal's triangle.

## 2. Understand brute force
Use BigInteger, multiply a by itself b times, or build the actual huge number. That's slow (O(b), or O(digits²) per operation) or overflows.

## 3. Understand optimisation — why the new approach is better
Reducing at every step keeps numbers below m², so a `long` is enough. Squaring makes exponentiation logarithmic. Exponent reduction (Fermat, or digit-by-digit for a digit-array exponent) handles towers like `a^(b^c)` and exponents given as digit arrays.

## Template
```java
static long pow(long a, long e, long m) {
    long r = 1; a %= m;
    for (; e > 0; e >>= 1, a = a * a % m) if ((e & 1) == 1) r = r * a % m;
    return r;
}
```

## Interview talk
> "I'll keep every intermediate value reduced mod m. Products go through long, and I add m before taking the remainder of a difference. Powers use binary exponentiation. With a prime modulus, Fermat lets me reduce exponents mod p − 1 and compute inverses as a^(p−2)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1018 Binary Prefix Divisible By 5](Easy/E01_PrefixDivisibleBy5.java) | BigInteger prefixes → running value mod 5 |
| Easy | [E02 · CSES 1095 Exponentiation](Easy/E02_Exponentiation.java) | multiply b times → fast power |
| Medium | [M01 · LC 1922 Count Good Numbers](Medium/M01_CountGoodNumbers.java) *(revisited)* | 5^even · 4^odd with fast power |
| Medium | [M02 · LC 372 Super Pow](Medium/M02_SuperPow.java) | BigInteger → digit-by-digit exponent → Euler φ(1337) |
| Medium | [M03 · LC 1015 Smallest Integer Divisible by K](Medium/M03_SmallestRepunitDivByK.java) | BigInteger repunits → remainders, pigeonhole |
| Medium | [M04 · LC 1497 Check If Array Pairs Are Divisible by k](Medium/M04_PairsDivisibleByK.java) | try all pairings → remainder counts |
| Hard | [H01 · CSES 1712 Exponentiation II](Hard/H01_ExponentiationII.java) | BigInteger tower → Fermat: exponent mod (p−1) |
| Hard | [H02 · LC 1569 Ways to Reorder Array to Get Same BST](Hard/H02_ReorderSameBST.java) | all permutations → recursive C(l+r, l) mod p |
