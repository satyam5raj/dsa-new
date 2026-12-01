/*
 * ============================================================================
 *  HARD 01 : INSERT DELETE GETRANDOM O(1) - DUPLICATES ALLOWED   LeetCode #381
 *  https://leetcode.com/problems/insert-delete-getrandom-o1-duplicates-allowed/
 *  Stage 1 · Pattern 04 · Hash Map and Hash Set
 *  Run:  java H01_RandomizedCollection.java
 * ============================================================================
 *
 *  PROBLEM
 *    A multiset: insert(val) returns true if val was NOT present before;
 *    remove(val) removes ONE copy and returns whether one existed;
 *    getRandom() returns an element with probability proportional to its count.
 *    All in average O(1).
 *
 *  HOW TO THINK ABOUT IT
 *    Same trick as LC 380, but a value can sit at several indexes, so the map
 *    stores value -> SET of indexes:
 *
 *      list  [5, 7, 5, 9]          map {5:{0,2}, 7:{1}, 9:{3}}
 *      remove 5:  take any index of 5, say 0; tail is 9 at index 3
 *                 list[0] = 9  -> [9, 7, 5, 9]; map 9: {3} -> {0}
 *                 pop tail     -> [9, 7, 5];     map 5: {2}
 *
 *    getRandom stays a uniform pick over the list, and a value appearing twice
 *    is twice as likely: exactly what "proportional to count" means.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Start from LC 380 and say what breaks: one value, many indexes.
 *    2. Brute: list only, O(n) removal.
 *    3. Map value -> LinkedHashSet<Integer> of positions; swap-with-last.
 *    4. Watch the subtle case: the victim index IS the last index (or the tail
 *       has the same value as the victim) — remove before adding.
 *
 *  APPROACH 1 · BRUTE FORCE — ArrayList only           insert O(n)*, remove O(n), random O(1)
 *       (*insert must report whether val existed: contains() is O(n))
 *  APPROACH 2 · MAP OF INDEX SETS + ARRAYLIST (best)   all O(1) average
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The index set finds a copy in O(1) and updates the moved tail in O(1), so
 *    removal never shifts or searches.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "A list handles duplicates and random picks, but remove is O(n)."
 *    Best:  "Like the no-duplicates version, but the map holds a set of positions
 *            per value. To remove, I take any position of the value, move the tail
 *            element there, fix the tail's position set, then pop the tail. I remove
 *            the old position before adding the new one so the 'victim is the tail'
 *            case works. Everything is O(1) average."
 *
 *  EDGE CASES   remove when the victim is the tail; tail has the same value;
 *               removing the last copy deletes the map entry.
 * ============================================================================
 */

import java.util.*;

public class H01_RandomizedCollection {

    // APPROACH 1: ArrayList only
    static class RandomizedCollectionBrute {
        final List<Integer> list = new ArrayList<>();
        final Random rnd = new Random(0);
        boolean insert(int v) { boolean fresh = !list.contains(v); list.add(v); return fresh; }
        boolean remove(int v) { return list.remove(Integer.valueOf(v)); }
        int getRandom() { return list.get(rnd.nextInt(list.size())); }
    }

    // APPROACH 2: value -> set of indexes, plus the list
    static class RandomizedCollection {
        final Map<Integer, Set<Integer>> pos = new HashMap<>();
        final List<Integer> list = new ArrayList<>();
        final Random rnd = new Random(0);

        boolean insert(int v) {
            Set<Integer> s = pos.computeIfAbsent(v, k -> new LinkedHashSet<>());
            s.add(list.size());
            list.add(v);
            return s.size() == 1;                      // first copy?
        }

        boolean remove(int v) {
            Set<Integer> s = pos.get(v);
            if (s == null) return false;
            int i = s.iterator().next();               // any copy
            s.remove(i);
            int lastIdx = list.size() - 1, lastVal = list.get(lastIdx);
            if (i != lastIdx) {                        // move the tail into slot i
                list.set(i, lastVal);
                Set<Integer> t = pos.get(lastVal);
                t.remove(lastIdx);                     // remove BEFORE add (same-value case)
                t.add(i);
            }
            list.remove(lastIdx);
            if (s.isEmpty()) pos.remove(v);
            return true;
        }

        int getRandom() { return list.get(rnd.nextInt(list.size())); }
    }

    public static void main(String[] args) {
        RandomizedCollection c = new RandomizedCollection();
        check("insert 1 (new)", true, c.insert(1));
        check("insert 1 (duplicate)", false, c.insert(1));
        check("insert 2 (new)", true, c.insert(2));
        Map<Integer, Integer> freq = new HashMap<>();
        for (int i = 0; i < 30000; i++) freq.merge(c.getRandom(), 1, Integer::sum);
        check("1 is ~2x as likely as 2", true, freq.get(1) > 18000 && freq.get(1) < 22000);
        check("remove 1", true, c.remove(1));
        check("remove 3 (missing)", false, c.remove(3));
        Random r = new Random(7);
        for (int t = 0; t < 300; t++) {
            RandomizedCollectionBrute b = new RandomizedCollectionBrute();
            RandomizedCollection f = new RandomizedCollection();
            for (int op = 0; op < 40; op++) {
                int v = r.nextInt(4);
                if (r.nextInt(3) > 0) same("insert " + v, b.insert(v), f.insert(v));
                else same("remove " + v, b.remove(v), f.remove(v));
            }
            List<Integer> bl = new ArrayList<>(b.list), fl = new ArrayList<>(f.list);
            Collections.sort(bl); Collections.sort(fl);
            same("same multiset", bl, fl);
            boolean consistent = true;                 // every recorded position really holds that value
            for (var e : f.pos.entrySet()) for (int i : e.getValue()) consistent &= f.list.get(i).equals(e.getKey());
            same("index sets consistent", true, consistent);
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
