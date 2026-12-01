/*
 * ============================================================================
 *  MEDIUM 03 : INSERT DELETE GETRANDOM O(1)                   LeetCode #380
 *  https://leetcode.com/problems/insert-delete-getrandom-o1/
 *  Stage 1 · Pattern 04 · Hash Map and Hash Set
 *  Run:  java M03_RandomizedSet.java
 * ============================================================================
 *
 *  PROBLEM
 *    Design a set with insert(val), remove(val) (both return whether they
 *    changed the set) and getRandom() (uniform), all in average O(1).
 *
 *  HOW TO THINK ABOUT IT
 *    - A HashSet gives O(1) insert/remove, but no O(1) random pick (no index).
 *    - An ArrayList gives O(1) random pick, but removing from the middle is O(n).
 *    Combine them: the list stores values, the map stores value -> its index.
 *    To remove in O(1), SWAP the victim with the last element, then pop the end:
 *
 *      list [10, 20, 30, 40]   map {10:0, 20:1, 30:2, 40:3}
 *      remove 20:  move 40 into slot 1 -> [10, 40, 30, 40]  map 40:1
 *                  pop last            -> [10, 40, 30]      delete 20
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Say why neither structure alone is enough.
 *    2. Brute: ArrayList only (contains/remove are O(n)).
 *    3. Map + list with swap-with-last removal. Update the moved element's index!
 *
 *  APPROACH 1 · BRUTE FORCE — ArrayList only          insert/remove O(n), random O(1)
 *  APPROACH 2 · HASHMAP + ARRAYLIST (best)            all O(1) average
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The map removes the O(n) search; swap-with-last removes the O(n) shift.
 *    Order inside the list doesn't matter for a set, so swapping is allowed.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "A plain list makes getRandom trivial but contains/remove O(n)."
 *    Best:  "I keep values in an ArrayList for random indexing and a HashMap from
 *            value to index for O(1) lookup. To delete, I move the last element into
 *            the deleted slot, update its index in the map, and remove the tail. All
 *            operations are O(1) average."
 *
 *  EDGE CASES   remove the last element itself; remove a missing value; one element.
 * ============================================================================
 */

import java.util.*;

public class M03_RandomizedSet {

    // APPROACH 1: ArrayList only
    static class RandomizedSetBrute {
        final List<Integer> list = new ArrayList<>();
        final Random rnd = new Random(0);
        boolean insert(int v) { if (list.contains(v)) return false; list.add(v); return true; }   // O(n)
        boolean remove(int v) { return list.remove(Integer.valueOf(v)); }                         // O(n)
        int getRandom() { return list.get(rnd.nextInt(list.size())); }
    }

    // APPROACH 2: HashMap(value -> index) + ArrayList
    static class RandomizedSet {
        final Map<Integer, Integer> index = new HashMap<>();
        final List<Integer> list = new ArrayList<>();
        final Random rnd = new Random(0);

        boolean insert(int v) {
            if (index.containsKey(v)) return false;
            index.put(v, list.size());
            list.add(v);
            return true;
        }

        boolean remove(int v) {
            Integer i = index.remove(v);
            if (i == null) return false;
            int last = list.remove(list.size() - 1);   // pop the tail
            if (i < list.size()) {                     // victim wasn't the tail: move tail into its slot
                list.set(i, last);
                index.put(last, i);
            }
            return true;
        }

        int getRandom() { return list.get(rnd.nextInt(list.size())); }
    }

    public static void main(String[] args) {
        RandomizedSet s = new RandomizedSet();
        check("insert 1", true, s.insert(1));
        check("remove 2 (missing)", false, s.remove(2));
        check("insert 2", true, s.insert(2));
        int x = s.getRandom();
        check("getRandom in {1,2}", true, x == 1 || x == 2);
        check("remove 1", true, s.remove(1));
        check("insert 2 again", false, s.insert(2));
        check("getRandom == 2", 2, s.getRandom());
        // uniformity sanity check: 3 values, 30,000 picks, each about 1/3
        RandomizedSet u = new RandomizedSet();
        u.insert(7); u.insert(8); u.insert(9);
        Map<Integer, Integer> freq = new HashMap<>();
        for (int i = 0; i < 30000; i++) freq.merge(u.getRandom(), 1, Integer::sum);
        check("roughly uniform", true, freq.values().stream().allMatch(c -> c > 9000 && c < 11000));
        Random r = new Random(6);
        for (int t = 0; t < 200; t++) {
            RandomizedSetBrute b = new RandomizedSetBrute();
            RandomizedSet f = new RandomizedSet();
            for (int op = 0; op < 30; op++) {
                int v = r.nextInt(6);
                if (r.nextBoolean()) same("insert " + v, b.insert(v), f.insert(v));
                else same("remove " + v, b.remove(v), f.remove(v));
            }
            List<Integer> bl = new ArrayList<>(b.list), fl = new ArrayList<>(f.list);
            Collections.sort(bl); Collections.sort(fl);
            same("same contents", bl, fl);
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
