/*
 * ============================================================================
 *  MEDIUM 04 : FIND ALL POSSIBLE RECIPES FROM GIVEN SUPPLIES   LeetCode #2115
 *  https://leetcode.com/problems/find-all-possible-recipes-from-given-supplies/
 *  Stage 7 · Pattern 71 · Topological Sort
 *  Run:  java M04_FindAllRecipes.java
 * ============================================================================
 *
 *  PROBLEM
 *    recipes[i] needs ingredients[i]; an ingredient may itself be a recipe. Infinite `supplies`.
 *    Return all recipes you can make (any order). Recipes may depend on each other cyclically.
 *      recipes [bread, sandwich], ingredients [[yeast,flour],[bread,meat]], supplies [yeast,flour,meat]
 *      -> [bread, sandwich]
 *
 *  HOW TO THINK ABOUT IT
 *    Edge ingredient -> recipe. in-degree(recipe) = number of ingredients. Kahn starting from all
 *    SUPPLIES: making an item releases the recipes that need it; a recipe whose in-degree hits 0
 *    becomes makeable and is itself an "item" now. Recipes stuck in cycles or needing missing
 *    items never reach 0.
 *    Brute: repeatedly sweep all recipes, making any whose ingredients are all available, until a
 *    sweep makes nothing new -> O(R^2 · I).
 *
 *  APPROACH 1 · REPEATED SWEEPS UNTIL STABLE             Time O(R · Σ|ingredients|)
 *  APPROACH 2 · KAHN FROM THE SUPPLIES (best)            Time O(Σ|ingredients| + supplies)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sweep: "Keep making whatever is makeable until nothing changes."
 *    Kahn:  "Each recipe waits on its ingredient count. Starting from supplies, every available item
 *            decrements the recipes that use it; recipes that reach zero are made and become items."
 *
 *  EDGE CASES   cyclic recipes are never made; duplicate needs are not present per LC.
 * ============================================================================
 */

import java.util.*;

public class M04_FindAllRecipes {

    static Set<String> sweeps(String[] recipes, List<List<String>> ing, String[] supplies) {
        Set<String> have = new HashSet<>(Arrays.asList(supplies)), made = new TreeSet<>();
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i < recipes.length; i++) if (!made.contains(recipes[i]) && have.containsAll(ing.get(i))) { made.add(recipes[i]); have.add(recipes[i]); changed = true; }
        }
        return made;
    }

    static List<String> findAllRecipes(String[] recipes, List<List<String>> ingredients, String[] supplies) {
        Map<String, List<String>> usedBy = new HashMap<>();
        Map<String, Integer> need = new HashMap<>();
        for (int i = 0; i < recipes.length; i++) {
            need.put(recipes[i], ingredients.get(i).size());
            for (String x : ingredients.get(i)) usedBy.computeIfAbsent(x, k -> new ArrayList<>()).add(recipes[i]);
        }
        Deque<String> q = new ArrayDeque<>(Arrays.asList(supplies));
        List<String> res = new ArrayList<>();
        while (!q.isEmpty()) {
            String item = q.poll();
            for (String rcp : usedBy.getOrDefault(item, List.of()))
                if (need.merge(rcp, -1, Integer::sum) == 0) { res.add(rcp); q.add(rcp); }
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of("bread"), findAllRecipes(new String[]{"bread"}, List.of(List.of("yeast", "flour")), new String[]{"yeast", "flour", "corn"}));
        check("example 2", List.of("bread", "sandwich"), findAllRecipes(new String[]{"bread", "sandwich"}, List.of(List.of("yeast", "flour"), List.of("bread", "meat")), new String[]{"yeast", "flour", "meat"}));
        check("example 3", new TreeSet<>(List.of("bread", "sandwich", "burger")),
              new TreeSet<>(findAllRecipes(new String[]{"bread", "sandwich", "burger"}, List.of(List.of("yeast", "flour"), List.of("bread", "meat"), List.of("sandwich", "meat", "bread")), new String[]{"yeast", "flour", "meat"})));
        Random r = new Random(295);
        String[] items = {"a", "b", "c", "d", "e", "f"};
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(5);
            String[] recipes = new String[R]; for (int i = 0; i < R; i++) recipes[i] = "r" + i;
            List<String> pool = new ArrayList<>(Arrays.asList(items)); pool.addAll(Arrays.asList(recipes));
            List<List<String>> ing = new ArrayList<>();
            for (int i = 0; i < R; i++) { Set<String> s = new LinkedHashSet<>(); for (int k = 1 + r.nextInt(3); k > 0; k--) { String x = pool.get(r.nextInt(pool.size())); if (!x.equals(recipes[i])) s.add(x); } if (s.isEmpty()) s.add("a"); ing.add(new ArrayList<>(s)); }
            String[] sup = Arrays.stream(items).filter(x -> r.nextBoolean()).toArray(String[]::new);
            same("random", sweeps(recipes, ing, sup), new TreeSet<>(findAllRecipes(recipes, ing, sup)));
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
