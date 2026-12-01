/*
 * ============================================================================
 *  MIXED 07 : DESIGN AUTHENTICATION MANAGER                   LeetCode #1797
 *  https://leetcode.com/problems/design-authentication-manager/
 *  Stage 6 · Mixed Test   ->  PATTERN: Time-based map with expiry
 *  Run:  java X07_AuthenticationManager.java
 * ============================================================================
 *
 *  PROBLEM
 *    AuthenticationManager(timeToLive). generate(id, t): token expires at t + ttl.
 *    renew(id, t): if the token exists and hasn't expired (expiry > t), set expiry = t + ttl.
 *    countUnexpiredTokens(t): tokens with expiry > t. Times strictly increase across calls.
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Key-value store where entries EXPIRE at a time -> map id -> expiry, plus an ordered view
 *    by expiry so expired entries can be evicted from the front.
 *
 *  HOW TO THINK ABOUT IT
 *    (a) Map id -> expiry; count scans the map -> O(n).
 *    (b) Because every new/renewed expiry is "now + ttl" and now only increases, expiries are
 *        issued in non-decreasing order. A LinkedHashMap re-inserted on renew keeps entries in
 *        expiry order -> evict expired ones from the front; count = size. Amortised O(1).
 *
 *  APPROACH 1 · MAP + SCAN ON COUNT                      count O(n)
 *  APPROACH 2 · LinkedHashMap IN EXPIRY ORDER (best)     amortised O(1) everything
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "Store expiry per token; count the ones still alive."
 *    LHM:  "New expiries are always the latest, so if I move a token to the back on renew, the map
 *           is sorted by expiry. Before each operation I drop expired tokens from the front."
 *
 *  EDGE CASES   renew at exactly the expiry time fails (expired); renew of an unknown token;
 *               LinkedHashMap.put on an EXISTING key keeps its old position — remove first.
 * ============================================================================
 */

import java.util.*;

public class X07_AuthenticationManager {

    interface AM { void generate(String id, int t); void renew(String id, int t); int countUnexpiredTokens(int t); }

    static class Scan implements AM {
        final int ttl; final Map<String, Integer> exp = new HashMap<>();
        Scan(int ttl) { this.ttl = ttl; }
        public void generate(String id, int t) { exp.put(id, t + ttl); }
        public void renew(String id, int t) { Integer e = exp.get(id); if (e != null && e > t) exp.put(id, t + ttl); }
        public int countUnexpiredTokens(int t) { int c = 0; for (int e : exp.values()) if (e > t) c++; return c; }
    }

    static class AuthenticationManager implements AM {
        private final int ttl;
        private final LinkedHashMap<String, Integer> exp = new LinkedHashMap<>();   // in expiry order
        AuthenticationManager(int timeToLive) { ttl = timeToLive; }
        private void evict(int now) {
            Iterator<Map.Entry<String, Integer>> it = exp.entrySet().iterator();
            while (it.hasNext()) { if (it.next().getValue() <= now) it.remove(); else break; }
        }
        public void generate(String tokenId, int currentTime) {
            evict(currentTime);
            exp.remove(tokenId);                                       // (LC ids are unique; re-put keeps expiry order anyway)
            exp.put(tokenId, currentTime + ttl);
        }
        public void renew(String tokenId, int currentTime) {
            evict(currentTime);
            if (exp.remove(tokenId) != null) exp.put(tokenId, currentTime + ttl);   // move to the back
        }
        public int countUnexpiredTokens(int currentTime) { evict(currentTime); return exp.size(); }
    }

    public static void main(String[] args) {
        AuthenticationManager a = new AuthenticationManager(5);
        a.renew("aaa", 1); a.generate("aaa", 2);
        List<Integer> got = new ArrayList<>(List.of(a.countUnexpiredTokens(6)));
        a.generate("bbb", 7); a.renew("aaa", 8); a.renew("bbb", 10);
        got.add(a.countUnexpiredTokens(15));
        check("example", List.of(1, 0), got);
        Random r = new Random(231);
        for (int t = 0; t < 100; t++) {
            int ttl = 1 + r.nextInt(8);
            AM x = new Scan(ttl), y = new AuthenticationManager(ttl);
            int time = 0;
            for (int op = 0; op < 60; op++) {
                time += 1 + r.nextInt(3);
                String id = "t" + r.nextInt(5);
                switch (r.nextInt(3)) {
                    case 0 -> { x.generate(id, time); y.generate(id, time); }
                    case 1 -> { x.renew(id, time); y.renew(id, time); }
                    default -> same("count", x.countUnexpiredTokens(time), y.countUnexpiredTokens(time));
                }
            }
        }
        summary();
    }

    // ─────────────────────────── tiny test helper ───────────────────────────
    static int passed = 0, total = 0;

    static void check(String label, Object expected, Object actual) {
        String e = fmt(expected), a = fmt(actual);
        total++; if (e.equals(a)) passed++;
        System.out.printf("   %s  %-44s -> %s%s%n", e.equals(a) ? "PASS" : "FAIL", label, a,
                e.equals(a) ? "" : "   (expected " + e + ")");
    }

    /** Silent check used by random tests: prints only when something is wrong. */
    static void same(String label, Object expected, Object actual) {
        String e = fmt(expected), a = fmt(actual);
        total++; if (e.equals(a)) passed++;
        else System.out.printf("   FAIL  %s -> %s   (expected %s)%n", label, a, e);
    }

    static String fmt(Object o) {
        if (o instanceof int[] x) return Arrays.toString(x);
        if (o instanceof long[] x) return Arrays.toString(x);
        if (o instanceof double[] x) return Arrays.toString(x);
        if (o instanceof boolean[] x) return Arrays.toString(x);
        if (o instanceof char[] x) return new String(x);
        if (o instanceof Object[] x) return Arrays.deepToString(x);
        if (o instanceof Double d) return String.format("%.5f", d);
        if (o instanceof Collection<?> c) { StringJoiner j = new StringJoiner(", ", "[", "]"); for (Object x : c) j.add(fmt(x)); return j.toString(); }
        return String.valueOf(o);
    }

    static int[] randArray(Random r, int n, int lo, int hi) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = lo + r.nextInt(hi - lo + 1);
        return a;
    }

    static String randString(Random r, int n, String alphabet) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(alphabet.charAt(r.nextInt(alphabet.length())));
        return sb.toString();
    }

    static void summary() {
        System.out.println("   " + passed + "/" + total + " checks passed");
        if (passed != total) System.exit(1);
    }
}
