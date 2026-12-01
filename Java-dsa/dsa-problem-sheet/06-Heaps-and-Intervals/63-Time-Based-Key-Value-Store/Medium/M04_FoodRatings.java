/*
 * ============================================================================
 *  MEDIUM 04 : DESIGN A FOOD RATING SYSTEM                    LeetCode #2353
 *  https://leetcode.com/problems/design-a-food-rating-system/
 *  Stage 6 · Pattern 63 · Time-Based Key-Value Store
 *  Run:  java M04_FoodRatings.java
 * ============================================================================
 *
 *  PROBLEM
 *    FoodRatings(foods, cuisines, ratings); changeRating(food, newRating);
 *    highestRated(cuisine) = the food with the highest rating in that cuisine, ties ->
 *    lexicographically smallest name. Up to 2·10^4 foods and calls.
 *
 *  HOW TO THINK ABOUT IT
 *    "Best item per group, items change" -> a sorted set per group:
 *      rating: food -> rating;  cuisineOf: food -> cuisine
 *      byCuisine: cuisine -> TreeSet ordered by (rating desc, name asc)
 *    changeRating: REMOVE the food from its TreeSet using its OLD rating (the comparator needs
 *    the old key!), update the rating, re-insert. highestRated = first().
 *    (Alternative: heap per cuisine with lazy deletion of stale (rating, food) entries.)
 *
 *  APPROACH 1 · SCAN THE CUISINE'S FOODS ON QUERY         query O(n)
 *  APPROACH 2 · TreeSet PER CUISINE (best)                update/query O(log n)
 *  APPROACH 3 · HEAP PER CUISINE + LAZY DELETION          amortised O(log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "Store ratings; on query check every food of that cuisine."
 *    Tree: "Each cuisine keeps its foods in a sorted set by (−rating, name). Updating removes the
 *           entry while it still has the old rating, then reinserts with the new one."
 *    Heap: "Push (rating, name) on every change and ignore heap tops whose rating is outdated."
 *
 *  EDGE CASES   rating ties broken by name; changing to the same rating.
 * ============================================================================
 */

import java.util.*;

public class M04_FoodRatings {

    interface FR { void changeRating(String f, int r); String highestRated(String c); }

    static class Scan implements FR {
        final Map<String, Integer> rating = new HashMap<>(); final Map<String, String> cuisineOf = new HashMap<>();
        Scan(String[] f, String[] c, int[] r) { for (int i = 0; i < f.length; i++) { rating.put(f[i], r[i]); cuisineOf.put(f[i], c[i]); } }
        public void changeRating(String f, int r) { rating.put(f, r); }
        public String highestRated(String c) {
            String best = null;
            for (String f : rating.keySet()) if (cuisineOf.get(f).equals(c) && (best == null || rating.get(f) > rating.get(best) || (rating.get(f).equals(rating.get(best)) && f.compareTo(best) < 0))) best = f;
            return best;
        }
    }

    static class FoodRatings implements FR {
        private final Map<String, Integer> rating = new HashMap<>();
        private final Map<String, String> cuisineOf = new HashMap<>();
        private final Map<String, TreeSet<String>> byCuisine = new HashMap<>();
        FoodRatings(String[] foods, String[] cuisines, int[] ratings) {
            for (int i = 0; i < foods.length; i++) {
                rating.put(foods[i], ratings[i]);
                cuisineOf.put(foods[i], cuisines[i]);
                byCuisine.computeIfAbsent(cuisines[i], c -> new TreeSet<>((a, b) -> {
                    int ra = rating.get(a), rb = rating.get(b);
                    return ra != rb ? Integer.compare(rb, ra) : a.compareTo(b);
                })).add(foods[i]);
            }
        }
        public void changeRating(String food, int newRating) {
            TreeSet<String> set = byCuisine.get(cuisineOf.get(food));
            set.remove(food);                                           // must happen with the OLD rating
            rating.put(food, newRating);
            set.add(food);
        }
        public String highestRated(String cuisine) { return byCuisine.get(cuisine).first(); }
    }

    public static void main(String[] args) {
        FoodRatings fr = new FoodRatings(new String[]{"kimchi", "miso", "sushi", "moussaka", "ramen", "bulgogi"},
                new String[]{"korean", "japanese", "japanese", "greek", "japanese", "korean"}, new int[]{9, 12, 8, 15, 14, 7});
        List<String> got = new ArrayList<>(List.of(fr.highestRated("korean"), fr.highestRated("japanese")));
        fr.changeRating("sushi", 16); got.add(fr.highestRated("japanese"));
        fr.changeRating("ramen", 16); got.add(fr.highestRated("japanese"));
        check("example", List.of("kimchi", "ramen", "sushi", "ramen"), got);
        Random r = new Random(221);
        for (int t = 0; t < 100; t++) {
            int n = 1 + r.nextInt(8);
            String[] f = new String[n], c = new String[n]; int[] rt = new int[n];
            for (int i = 0; i < n; i++) { f[i] = "f" + i + (char) ('a' + r.nextInt(3)); c[i] = "c" + r.nextInt(3); rt[i] = r.nextInt(5); }
            FR a = new Scan(f, c, rt), b = new FoodRatings(f, c, rt);
            for (int op = 0; op < 40; op++) {
                if (r.nextBoolean()) { String food = f[r.nextInt(n)]; int nr = r.nextInt(5); a.changeRating(food, nr); b.changeRating(food, nr); }
                else { String cu = c[r.nextInt(n)]; same("highest", a.highestRated(cu), b.highestRated(cu)); }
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
