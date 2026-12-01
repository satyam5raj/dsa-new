/*
 * ============================================================================
 *  HARD 03 : SMALLEST SUFFICIENT TEAM                         LeetCode #1125
 *  https://leetcode.com/problems/smallest-sufficient-team/
 *  Stage 9 · Pattern 105 · Bitmask DP
 *  Run:  java H03_SmallestSufficientTeam.java
 * ============================================================================
 *
 *  PROBLEM
 *    req_skills (<= 16 skills), people (<= 60) each with a skill list. Return the indices of a smallest team
 *    covering every required skill (any one if tied; a solution exists).
 *      req ["java","nodejs","reactjs"], people [["java"],["nodejs"],["nodejs","reactjs"]] -> [0,2]
 *
 *  HOW TO THINK ABOUT IT
 *    60 people -> 2^60 teams, impossible. But only 16 SKILLS -> mask over skills:
 *        size[mask] = fewest people whose combined skills are exactly mask
 *        for each person p (skill mask sp), for each reachable mask: size[mask | sp] = min(size[mask] + 1)
 *    Store the size and a parent pointer (previous mask, person) to rebuild the team.
 *
 *  APPROACH 1 · TRY TEAMS BY INCREASING SIZE (subsets of people)   Time O(C(60, k)) — only tiny inputs
 *  APPROACH 2 · DP OVER SKILL MASKS (best)                         Time O(people · 2^skills)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The bitmask goes over the small dimension — skills — not people. dp[mask] is the fewest people
 *     achieving skill set mask; adding a person ORs in their skills. Parent pointers recover the team."
 *
 *  EDGE CASES   people with no required skills (skip); one person covering everything.
 * ============================================================================
 */

import java.util.*;

public class H03_SmallestSufficientTeam {

    static int bruteSize(String[] req, List<List<String>> people) {
        Map<String, Integer> id = new HashMap<>(); for (int i = 0; i < req.length; i++) id.put(req[i], i);
        int n = people.size(), full = (1 << req.length) - 1; int[] sk = new int[n];
        for (int p = 0; p < n; p++) for (String s : people.get(p)) if (id.containsKey(s)) sk[p] |= 1 << id.get(s);
        int best = Integer.MAX_VALUE;
        for (int m = 0; m < 1 << n; m++) { int cov = 0; for (int p = 0; p < n; p++) if ((m >> p & 1) == 1) cov |= sk[p]; if (cov == full) best = Math.min(best, Integer.bitCount(m)); }
        return best;
    }

    static int[] smallestSufficientTeam(String[] req_skills, List<List<String>> people) {
        int m = req_skills.length, full = (1 << m) - 1, n = people.size();
        Map<String, Integer> id = new HashMap<>(); for (int i = 0; i < m; i++) id.put(req_skills[i], i);
        int[] skill = new int[n];
        for (int p = 0; p < n; p++) for (String s : people.get(p)) if (id.containsKey(s)) skill[p] |= 1 << id.get(s);
        int[] size = new int[1 << m], prevMask = new int[1 << m], who = new int[1 << m];
        Arrays.fill(size, Integer.MAX_VALUE); size[0] = 0;
        for (int p = 0; p < n; p++) {
            if (skill[p] == 0) continue;
            for (int mask = full; mask >= 0; mask--) {                 // downward: mask | sp >= mask was already visited, so p is added at most once per pass
                if (size[mask] == Integer.MAX_VALUE) continue;
                int nm = mask | skill[p];
                if (size[mask] + 1 < size[nm]) { size[nm] = size[mask] + 1; prevMask[nm] = mask; who[nm] = p; }
            }
        }
        int[] team = new int[size[full]]; int k = 0;
        for (int mask = full; mask != 0; mask = prevMask[mask]) team[k++] = who[mask];
        return team;
    }

    static boolean covers(String[] req, List<List<String>> people, int[] team) { Set<String> s = new HashSet<>(); for (int p : team) s.addAll(people.get(p)); return s.containsAll(Arrays.asList(req)); }

    public static void main(String[] args) {
        String[] r1 = {"java", "nodejs", "reactjs"}; List<List<String>> p1 = List.of(List.of("java"), List.of("nodejs"), List.of("nodejs", "reactjs"));
        int[] t1 = smallestSufficientTeam(r1, p1); Arrays.sort(t1);
        check("example 1", "[0, 2]", Arrays.toString(t1));
        String[] r2 = {"algorithms", "math", "java", "reactjs", "csharp", "aws"};
        List<List<String>> p2 = List.of(List.of("algorithms", "math", "java"), List.of("algorithms", "math", "reactjs"), List.of("java", "csharp", "aws"), List.of("reactjs", "csharp"), List.of("csharp", "math"), List.of("aws", "java"));
        int[] t2 = smallestSufficientTeam(r2, p2); Arrays.sort(t2);
        check("example 2", "[1, 2]", Arrays.toString(t2));
        Random r = new Random(528); String[] pool = {"a", "b", "c", "d", "e"};
        for (int t = 0; t < 300; t++) {
            int m = 1 + r.nextInt(5); String[] req = Arrays.copyOf(pool, m);
            List<List<String>> people = new ArrayList<>(); int n = 1 + r.nextInt(8);
            for (int p = 0; p < n; p++) { List<String> s = new ArrayList<>(); for (String x : req) if (r.nextInt(3) == 0) s.add(x); people.add(s); }
            people.add(new ArrayList<>(Arrays.asList(req.clone())).subList(0, m));       // make sure a solution exists
            int[] team = smallestSufficientTeam(req, people);
            same("covers", true, covers(req, people, team)); same("smallest", bruteSize(req, people), team.length);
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
