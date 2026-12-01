/*
 * ============================================================================
 *  MEDIUM 02 : SEAT RESERVATION MANAGER                       LeetCode #1845
 *  https://leetcode.com/problems/seat-reservation-manager/
 *  Stage 6 · Pattern 52 · Min Heap and Max Heap
 *  Run:  java M02_SeatReservationManager.java
 * ============================================================================
 *
 *  PROBLEM
 *    Seats 1..n. reserve() takes and returns the SMALLEST unreserved seat; unreserve(s)
 *    frees seat s. Up to 10^5 calls.
 *
 *  HOW TO THINK ABOUT IT
 *    "Smallest available, while seats come and go" -> min heap of free seats.
 *    Better: seats are handed out in order 1, 2, 3... until some are returned. Keep a
 *    pointer `next` (smallest never-used seat) plus a min heap of RETURNED seats only:
 *        reserve: heap non-empty ? heap.poll() : next++
 *    (Every returned seat is < next, so the heap's minimum is always the overall minimum.)
 *    The heap stays small and the constructor is O(1) instead of O(n).
 *
 *  APPROACH 1 · BOOLEAN ARRAY, SCAN FOR THE FIRST FREE    reserve O(n)      init O(n)
 *  APPROACH 2 · MIN HEAP OF ALL FREE SEATS                reserve O(log n)  init O(n)
 *  APPROACH 3 · POINTER + HEAP OF RETURNED SEATS (best)   reserve O(log r)  init O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan:    "Mark seats; reserve scans for the first free one."
 *    Heap:    "Put all seats in a min heap; reserve polls; unreserve offers."
 *    Pointer: "Seats never used are exactly next, next+1, …; only returned seats need a heap, and
 *              they're all smaller than next, so check the heap first."
 *
 *  EDGE CASES   unreserve then reserve returns the same seat; heap empty.
 * ============================================================================
 */

import java.util.*;

public class M02_SeatReservationManager {

    interface Seats { int reserve(); void unreserve(int s); }

    static class Scan implements Seats {
        final boolean[] taken;
        Scan(int n) { taken = new boolean[n + 1]; }
        public int reserve() { for (int s = 1; ; s++) if (!taken[s]) { taken[s] = true; return s; } }
        public void unreserve(int s) { taken[s] = false; }
    }

    static class HeapAll implements Seats {
        final PriorityQueue<Integer> pq = new PriorityQueue<>();
        HeapAll(int n) { for (int s = 1; s <= n; s++) pq.offer(s); }
        public int reserve() { return pq.poll(); }
        public void unreserve(int s) { pq.offer(s); }
    }

    static class SeatManager implements Seats {
        private int next = 1;
        private final PriorityQueue<Integer> returned = new PriorityQueue<>();
        SeatManager(int n) { }
        public int reserve() { return returned.isEmpty() ? next++ : returned.poll(); }
        public void unreserve(int seatNumber) { returned.offer(seatNumber); }
    }

    public static void main(String[] args) {
        SeatManager m = new SeatManager(5);
        List<Integer> got = new ArrayList<>();
        got.add(m.reserve()); got.add(m.reserve()); m.unreserve(2);
        got.add(m.reserve()); got.add(m.reserve()); got.add(m.reserve()); got.add(m.reserve()); m.unreserve(5);
        check("example", List.of(1, 2, 2, 3, 4, 5), got);
        Random r = new Random(144);
        for (int t = 0; t < 100; t++) {
            int n = 1 + r.nextInt(30);
            Seats a = new Scan(n), b = new HeapAll(n), c = new SeatManager(n);
            TreeSet<Integer> held = new TreeSet<>();
            for (int op = 0; op < 60; op++) {
                if (held.size() < n && (held.isEmpty() || r.nextBoolean())) {
                    int x = a.reserve(); held.add(x);
                    same("heap", x, b.reserve()); same("pointer", x, c.reserve());
                } else {
                    List<Integer> h = new ArrayList<>(held);
                    int s = h.get(r.nextInt(h.size())); held.remove(s);
                    a.unreserve(s); b.unreserve(s); c.unreserve(s);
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
