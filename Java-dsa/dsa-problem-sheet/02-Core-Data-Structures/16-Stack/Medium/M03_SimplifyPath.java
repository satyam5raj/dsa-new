/*
 * ============================================================================
 *  MEDIUM 03 : SIMPLIFY PATH                                  LeetCode #71
 *  https://leetcode.com/problems/simplify-path/
 *  Stage 2 · Pattern 16 · Stack
 *  Run:  java M03_SimplifyPath.java
 * ============================================================================
 *
 *  PROBLEM
 *    Convert an absolute Unix path to canonical form: single slashes, no trailing
 *    slash, "." = stay, ".." = up one level (not above root), other names (even
 *    "...") are directories.
 *      "/home/" -> "/home"     "/a/./b/../../c/" -> "/c"     "/../" -> "/"     "/.../a" -> "/.../a"
 *
 *  HOW TO THINK ABOUT IT
 *    ".." undoes the MOST RECENT directory -> stack of directory names.
 *
 *      "/a/./b/../../c/"
 *      tokens: a  .  b  ..  ..  c
 *      stack:  [a] [a] [a,b] [a] [] [c]    -> "/c"
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Ask about "..." and multiple slashes.
 *    2. split("/") + ArrayList (remove last on "..") -> works.
 *    3. Deque as a stack; join from the bottom.
 *    4. Single manual scan without split (no regex, no empty tokens).
 *
 *  APPROACH 1 · SPLIT + ARRAYLIST                         Time O(n)  Space O(n)
 *  APPROACH 2 · SPLIT + DEQUE STACK                       Time O(n)  Space O(n)
 *  APPROACH 3 · SINGLE SCAN, NO SPLIT (best constants)    Time O(n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    All are linear; the stack is the right abstraction for "go up one level", and the
 *    manual scan avoids regex and empty tokens from "//".
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I split by '/' and process names left to right with a stack: skip empty and '.', pop
 *     on '..' if the stack isn't empty, push anything else. Then join with '/' and prefix
 *     '/'. O(n). To avoid split I can scan, collecting each name between slashes."
 *
 *  EDGE CASES   "/" ; "/../" ; "//a//b" ; "/..." is a name ; trailing slash.
 * ============================================================================
 */

import java.util.*;

public class M03_SimplifyPath {

    static String simplifyList(String path) {
        List<String> dirs = new ArrayList<>();
        for (String p : path.split("/")) {
            if (p.isEmpty() || p.equals(".")) continue;
            if (p.equals("..")) { if (!dirs.isEmpty()) dirs.remove(dirs.size() - 1); }
            else dirs.add(p);
        }
        return "/" + String.join("/", dirs);
    }

    static String simplifyDeque(String path) {
        Deque<String> st = new ArrayDeque<>();
        for (String p : path.split("/")) {
            if (p.isEmpty() || p.equals(".")) continue;
            if (p.equals("..")) { if (!st.isEmpty()) st.pop(); }
            else st.push(p);
        }
        StringBuilder sb = new StringBuilder();
        while (!st.isEmpty()) sb.append('/').append(st.pollLast());   // bottom of the stack first
        return sb.length() == 0 ? "/" : sb.toString();
    }

    static String simplifyPath(String path) {
        Deque<String> st = new ArrayDeque<>();
        int n = path.length(), i = 0;
        while (i < n) {
            while (i < n && path.charAt(i) == '/') i++;               // skip slashes
            int start = i;
            while (i < n && path.charAt(i) != '/') i++;
            String name = path.substring(start, i);
            if (name.isEmpty() || name.equals(".")) continue;
            if (name.equals("..")) { if (!st.isEmpty()) st.pop(); }
            else st.push(name);
        }
        StringBuilder sb = new StringBuilder();
        while (!st.isEmpty()) sb.append('/').append(st.pollLast());
        return sb.length() == 0 ? "/" : sb.toString();
    }

    public static void main(String[] args) {
        check("/home/", "/home", simplifyPath("/home/"));
        check("/home//foo/", "/home/foo", simplifyPath("/home//foo/"));
        check("/a/./b/../../c/", "/c", simplifyPath("/a/./b/../../c/"));
        check("/../", "/", simplifyPath("/../"));
        check("/.../a/../b/c/../d/./", "/.../b/d", simplifyPath("/.../a/../b/c/../d/./"));
        Random r = new Random(6);
        String[] parts = {"a", "b", ".", "..", "...", "", "c"};
        for (int t = 0; t < 600; t++) {
            StringBuilder sb = new StringBuilder();
            for (int k = r.nextInt(7); k >= 0; k--) sb.append('/').append(parts[r.nextInt(parts.length)]);
            String p = sb.toString();
            String want = simplifyList(p);
            same("deque " + p, want, simplifyDeque(p));
            same("scan " + p, want, simplifyPath(p));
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
