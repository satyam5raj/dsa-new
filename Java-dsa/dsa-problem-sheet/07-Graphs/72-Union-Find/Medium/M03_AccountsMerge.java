/*
 * ============================================================================
 *  MEDIUM 03 : ACCOUNTS MERGE                                 LeetCode #721
 *  https://leetcode.com/problems/accounts-merge/
 *  Stage 7 · Pattern 72 · Union Find
 *  Run:  java M03_AccountsMerge.java
 * ============================================================================
 *
 *  PROBLEM
 *    accounts[i] = [name, email1, email2, ...]. Two accounts belong to the same person if they share
 *    ANY email (transitively). Merge: [name, sorted unique emails...] per person (any account order).
 *      [["John","a@m","b@m"],["John","b@m","c@m"],["Mary","m@m"],["John","x@m"]]
 *      -> [["John","a@m","b@m","c@m"],["Mary","m@m"],["John","x@m"]]
 *
 *  HOW TO THINK ABOUT IT
 *    Accounts are nodes; sharing an email connects them. Instead of comparing all pairs, map each
 *    email to the FIRST account index that had it; when another account has the same email, union
 *    the two accounts. Then group emails by the root account, sort, prepend the name.
 *    Brute: repeatedly merge any two accounts sharing an email until nothing changes -> O(n^2 · L)
 *    per round.
 *
 *  APPROACH 1 · REPEATED PAIRWISE MERGES                 Time O(n^3 · L) worst
 *  APPROACH 2 · EMAIL GRAPH + DFS                        Time O(E log E)
 *  APPROACH 3 · DSU OVER ACCOUNTS VIA email -> owner (best)   Time O(E α + E log E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Keep merging accounts with an email in common until stable."
 *    DSU:   "A map from email to the first account seen with it lets me union accounts that share it.
 *            Then I collect each root's emails into a sorted set and add the name."
 *
 *  EDGE CASES   same name, different people (no shared email) stay separate; duplicate emails in one account.
 * ============================================================================
 */

import java.util.*;

public class M03_AccountsMerge {

    static List<List<String>> brute(List<List<String>> accounts) {
        List<String> names = new ArrayList<>(); List<Set<String>> sets = new ArrayList<>();
        for (List<String> a : accounts) { names.add(a.get(0)); sets.add(new TreeSet<>(a.subList(1, a.size()))); }
        boolean changed = true;
        while (changed) {
            changed = false;
            outer:
            for (int i = 0; i < sets.size(); i++) for (int j = i + 1; j < sets.size(); j++)
                if (!Collections.disjoint(sets.get(i), sets.get(j))) { sets.get(i).addAll(sets.remove(j)); names.remove(j); changed = true; break outer; }
        }
        List<List<String>> res = new ArrayList<>();
        for (int i = 0; i < sets.size(); i++) { List<String> l = new ArrayList<>(); l.add(names.get(i)); l.addAll(sets.get(i)); res.add(l); }
        return canon(res);
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static List<List<String>> accountsMerge(List<List<String>> accounts) {
        int n = accounts.size();
        parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        Map<String, Integer> owner = new HashMap<>();
        for (int i = 0; i < n; i++)
            for (int k = 1; k < accounts.get(i).size(); k++) {
                Integer prev = owner.putIfAbsent(accounts.get(i).get(k), i);
                if (prev != null) parent[find(i)] = find(prev);          // shared email -> same person
            }
        Map<Integer, TreeSet<String>> emails = new HashMap<>();
        for (Map.Entry<String, Integer> e : owner.entrySet()) emails.computeIfAbsent(find(e.getValue()), x -> new TreeSet<>()).add(e.getKey());
        List<List<String>> res = new ArrayList<>();
        for (Map.Entry<Integer, TreeSet<String>> e : emails.entrySet()) { List<String> l = new ArrayList<>(); l.add(accounts.get(e.getKey()).get(0)); l.addAll(e.getValue()); res.add(l); }
        return canon(res);
    }

    static List<List<String>> canon(List<List<String>> x) { List<List<String>> c = new ArrayList<>(x); c.sort(Comparator.comparing(Object::toString)); return c; }

    public static void main(String[] args) {
        List<List<String>> ex = List.of(List.of("John", "johnsmith@mail.com", "john_newyork@mail.com"), List.of("John", "johnsmith@mail.com", "john00@mail.com"), List.of("Mary", "mary@mail.com"), List.of("John", "johnnybravo@mail.com"));
        check("example 1", canon(List.of(List.of("John", "john00@mail.com", "john_newyork@mail.com", "johnsmith@mail.com"), List.of("Mary", "mary@mail.com"), List.of("John", "johnnybravo@mail.com"))), accountsMerge(ex));
        Random r = new Random(303);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(6);
            String[] owners = new String[8];                              // each email belongs to one name
            for (int i = 0; i < 8; i++) owners[i] = r.nextBoolean() ? "A" : "B";
            List<List<String>> acc = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                String name = r.nextBoolean() ? "A" : "B";
                List<Integer> mine = new ArrayList<>(); for (int e = 0; e < 8; e++) if (owners[e].equals(name)) mine.add(e);
                if (mine.isEmpty()) continue;
                List<String> l = new ArrayList<>(List.of(name));
                for (int k = 1 + r.nextInt(2); k > 0; k--) l.add("e" + mine.get(r.nextInt(mine.size())) + "@x");
                acc.add(l);
            }
            if (acc.isEmpty()) continue;
            same("random", brute(acc), accountsMerge(acc));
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
