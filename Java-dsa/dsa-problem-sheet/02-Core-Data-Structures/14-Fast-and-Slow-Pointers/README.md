# Pattern 14 · Fast and Slow Pointers (Floyd's Tortoise and Hare)

## 1. Understand the concept — what problem does this pattern solve?
Two pointers move through a sequence at **different speeds** (slow: 1 step, fast: 2 steps):
- **Cycle detection**: if there's a loop, fast eventually laps slow and they meet. If fast reaches `null`, there's no loop.
- **Finding the cycle start**: after they meet, reset one pointer to the head; moving both one step at a time, they meet at the cycle entrance.
- **Middle of a list**: when fast reaches the end, slow is in the middle.
- **Any "next" function** forms an implicit linked list: `n → sumOfSquares(n)` (happy numbers), `i → nums[i]` (find the duplicate), `i → i + nums[i]` (circular array loop).

```
1 → 2 → 3 → 4 → 5
        ↑         ↓
        8 ← 7 ← 6

slow: 1,2,3,4,5,6,7,...      fast: 1,3,5,7,3,5,...   → they meet inside the loop
```

**Why does the cycle-start trick work?** Let a = distance head→entrance, c = cycle length. When they meet, fast has walked twice as far as slow, so slow's distance is a multiple of c. Therefore walking a more steps from the meeting point lands exactly on the entrance, the same as walking a steps from the head.

## 2. Understand brute force
Remember every visited node/value in a **HashSet**; a repeat means a cycle (and the first repeat is the cycle start). For the middle: count the length, then walk half. O(n) extra space, or two passes.

## 3. Understand optimisation — why the new approach is better
Floyd's algorithm uses **O(1) memory**: the relative speed of the two pointers does the "remembering". The middle-finding version needs one pass instead of two. On implicit lists (LC 287) it gives O(1) space *without modifying the array*, which a HashSet or sorting can't.

## Template
```java
ListNode slow = head, fast = head;
while (fast != null && fast.next != null) {
    slow = slow.next;
    fast = fast.next.next;
    if (slow == fast) {                  // cycle found
        slow = head;                     // phase 2: find the entrance
        while (slow != fast) { slow = slow.next; fast = fast.next; }
        return slow;
    }
}
return null;                             // fast hit the end: no cycle
```

## Interview talk
> "A HashSet of visited nodes works in O(n) space. To get O(1), I run a slow and a fast pointer: in a cycle the fast one gains one step per move, so it must catch the slow one. If fast reaches null there's no cycle."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 141 Linked List Cycle](Easy/E01_LinkedListCycle.java) | HashSet of nodes → Floyd O(1) |
| Easy | [E02 · LC 876 Middle of the Linked List](Easy/E02_MiddleOfLinkedList.java) | array of nodes → count then walk → slow/fast one pass |
| Easy | [E03 · LC 202 Happy Number](Easy/E03_HappyNumber.java) | HashSet of seen numbers → Floyd on n → f(n) |
| Medium | [M01 · LC 142 Linked List Cycle II](Medium/M01_LinkedListCycleII.java) | HashSet first repeat → Floyd + reset to head |
| Medium | [M02 · LC 2095 Delete the Middle Node](Medium/M02_DeleteMiddleNode.java) | count then walk → fast starts two ahead, one pass |
| Medium | [M03 · LC 287 Find the Duplicate Number](Medium/M03_FindDuplicateNumber.java) | sort / set → binary search on count → Floyd on i → nums[i] |
| Hard | [H01 · LC 457 Circular Array Loop](Hard/H01_CircularArrayLoop.java) | walk from each start with a set O(n²) → Floyd + marking O(n) |
| Hard | [H02 · LC 234 Palindrome Linked List](Hard/H02_PalindromeLinkedList.java) | copy to array → stack → middle + reverse half O(1) |
