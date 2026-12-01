/*
 * ============================================================================
 *  MEDIUM 01 : LRU CACHE                                      LeetCode #146
 *  https://leetcode.com/problems/lru-cache/
 *  Stage 6 · Pattern 60 · LRU Cache
 *  Run:  java M01_LRUCache.java
 * ============================================================================
 *
 *  PROBLEM
 *    LRUCache(capacity); get(key) -> value or -1; put(key, value). When inserting beyond
 *    capacity, evict the LEAST RECENTLY USED key. get and put both count as "use". O(1) each.
 *      cap 2: put(1,1) put(2,2) get(1)=1 put(3,3)[evicts 2] get(2)=-1 put(4,4)[evicts 1]
 *      get(1)=-1 get(3)=3 get(4)=4
 *
 *  HOW TO THINK ABOUT IT
 *    Need: find by key (HashMap) + know/modify recency order in O(1) (doubly linked list).
 *        map: key -> node
 *        list: head (most recent) ... tail (least recent), with sentinels
 *    get: node = map.get; move it to the front.
 *    put: if present update + move to front; else create at front; if size > cap, remove
 *         tail.prev from the list AND the map (node stores its key for this).
 *
 *        put 1, put 2:  head ⇄ 2 ⇄ 1 ⇄ tail
 *        get 1:         head ⇄ 1 ⇄ 2 ⇄ tail
 *        put 3 (full):  evict 2 -> head ⇄ 3 ⇄ 1 ⇄ tail
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. List of (key, value, lastUsed); scan on get and on eviction -> O(n).
 *    2. HashMap + doubly linked list -> O(1).
 *    3. Mention LinkedHashMap(cap, 0.75f, true) + removeEldestEntry — same structure built in.
 *
 *  APPROACH 1 · LIST WITH TIMESTAMPS                     O(n) per op
 *  APPROACH 2 · HASHMAP + DOUBLY LINKED LIST (best)      O(1) per op
 *  APPROACH 3 · LinkedHashMap IN ACCESS ORDER            O(1) per op (library)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The map removes the search; the DLL removes the reordering cost because a node can be
 *    unlinked using its own prev/next pointers.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List: "Store a last-used time per key; on eviction scan for the smallest."
 *    DLL:  "Hashmap from key to node; the list is ordered by recency with dummy head and tail. Every
 *           access moves the node to the front. On overflow, drop the node before the tail and its
 *           key from the map."
 *    LHM:  "LinkedHashMap with accessOrder = true keeps exactly this order; override
 *           removeEldestEntry to cap the size."
 *
 *  EDGE CASES   capacity 1; put on an existing key (no eviction, but refresh recency).
 * ============================================================================
 */

import java.util.*;

public class M01_LRUCache {

    interface Cache { int get(int k); void put(int k, int v); }

    static class Timestamps implements Cache {
        final int cap; long clock = 0;
        final List<long[]> l = new ArrayList<>();                     // {key, value, lastUsed}
        Timestamps(int cap) { this.cap = cap; }
        public int get(int k) { for (long[] e : l) if (e[0] == k) { e[2] = ++clock; return (int) e[1]; } return -1; }
        public void put(int k, int v) {
            for (long[] e : l) if (e[0] == k) { e[1] = v; e[2] = ++clock; return; }
            if (l.size() == cap) { long[] old = l.get(0); for (long[] e : l) if (e[2] < old[2]) old = e; l.remove(old); }
            l.add(new long[]{k, v, ++clock});
        }
    }

    static class LRUCache implements Cache {
        static class Node { int key, val; Node prev, next; Node(int k, int v) { key = k; val = v; } }
        private final int capacity;
        private final Map<Integer, Node> map = new HashMap<>();
        private final Node head = new Node(0, 0), tail = new Node(0, 0);
        LRUCache(int capacity) { this.capacity = capacity; head.next = tail; tail.prev = head; }
        private void unlink(Node n) { n.prev.next = n.next; n.next.prev = n.prev; }
        private void addFront(Node n) { n.next = head.next; n.prev = head; head.next.prev = n; head.next = n; }
        public int get(int key) {
            Node n = map.get(key);
            if (n == null) return -1;
            unlink(n); addFront(n);
            return n.val;
        }
        public void put(int key, int value) {
            Node n = map.get(key);
            if (n != null) { n.val = value; unlink(n); addFront(n); return; }
            n = new Node(key, value);
            map.put(key, n); addFront(n);
            if (map.size() > capacity) { Node lru = tail.prev; unlink(lru); map.remove(lru.key); }
        }
    }

    static class Library implements Cache {
        final LinkedHashMap<Integer, Integer> m;
        Library(int cap) { m = new LinkedHashMap<>(16, 0.75f, true) { protected boolean removeEldestEntry(Map.Entry<Integer, Integer> e) { return size() > cap; } }; }
        public int get(int k) { return m.getOrDefault(k, -1); }
        public void put(int k, int v) { m.put(k, v); }
    }

    public static void main(String[] args) {
        LRUCache c = new LRUCache(2);
        List<Integer> got = new ArrayList<>();
        c.put(1, 1); c.put(2, 2); got.add(c.get(1)); c.put(3, 3); got.add(c.get(2)); c.put(4, 4);
        got.add(c.get(1)); got.add(c.get(3)); got.add(c.get(4));
        check("example", List.of(1, -1, -1, 3, 4), got);
        Random r = new Random(201);
        for (int t = 0; t < 100; t++) {
            int cap = 1 + r.nextInt(5);
            Cache a = new Timestamps(cap), b = new LRUCache(cap), d = new Library(cap);
            for (int op = 0; op < 60; op++) {
                int k = r.nextInt(8);
                if (r.nextBoolean()) { int v = r.nextInt(100); a.put(k, v); b.put(k, v); d.put(k, v); }
                else { int w = a.get(k); same("dll", w, b.get(k)); same("lhm", w, d.get(k)); }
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
