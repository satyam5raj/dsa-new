# Pattern 13 · Linked List

## 1. Understand the concept — what problem does this pattern solve?
Problems on a chain of nodes where you can only move forward (`next`) and there's **no random access**. The work is almost always **rewiring pointers**: merge, delete, insert, reverse, reorder, copy.

```
head → [1] → [2] → [3] → null

delete 2:     prev.next = prev.next.next
              [1] ───────→ [3]
                   [2] (unreachable, garbage collected)
```

Core tools:
- **Dummy (sentinel) head**: `ListNode dummy = new ListNode(0); dummy.next = head;` removes every "what if I delete/insert at the head?" special case. Return `dummy.next`.
- **prev / cur / next** pointers: save `next` **before** you overwrite `cur.next`.
- **Two pointers with a gap** (k-th from the end), **slow/fast** (middle, cycles — pattern 14).
- **Draw it**. Write the three-line pointer changes on paper before coding; most bugs are lost references or wrong order.

## 2. Understand brute force
Copy the values into an `ArrayList`, solve the problem with indices, then rebuild a list (or write values back). It's O(n) extra space and often not what the interviewer wants ("do it in place").

## 3. Understand optimisation — why the new approach is better
Rewiring pointers in place gives **O(1) extra space** and often a **single pass**:
- Two-pass "count the length, then walk" → one pass with a **gap** between two pointers.
- Copy with a HashMap old→new → **interleave** copies inside the original list (O(1) extra space).
- Sort via array → **merge sort on the list** (split with slow/fast, merge by relinking).

## Template
```java
ListNode dummy = new ListNode(0), prev = dummy;
dummy.next = head;
while (prev.next != null) {
    if (shouldDelete(prev.next)) prev.next = prev.next.next;   // skip the node
    else prev = prev.next;                                     // move on
}
return dummy.next;
```

## Interview talk
> "I'll use a dummy head so deleting the first node isn't a special case. I keep a pointer to the node before the one I'm examining, so removal is one pointer change. One pass, O(n) time, O(1) extra space."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 21 Merge Two Sorted Lists](Easy/E01_MergeTwoSortedLists.java) | collect + sort + rebuild → recursive merge → iterative splice O(1) |
| Easy | [E02 · LC 83 Remove Duplicates from Sorted List](Easy/E02_RemoveDuplicatesSortedList.java) | set + rebuild → in-place skip |
| Easy | [E03 · LC 203 Remove Linked List Elements](Easy/E03_RemoveLinkedListElements.java) | rebuild new list → head special-case → dummy head |
| Medium | [M01 · LC 2 Add Two Numbers](Medium/M01_AddTwoNumbers.java) | convert to BigInteger → digit-by-digit with carry |
| Medium | [M02 · LC 19 Remove Nth Node From End](Medium/M02_RemoveNthFromEnd.java) | array of nodes → two passes (length) → one pass with an n-gap |
| Medium | [M03 · LC 707 Design Linked List](Medium/M03_DesignLinkedList.java) | ArrayList-backed → singly linked with dummy + size → doubly linked |
| Medium | [M04 · LC 138 Copy List with Random Pointer](Medium/M04_CopyListRandomPointer.java) | HashMap old→new → interleaving O(1) space |
| Hard | [H01 · LC 430 Flatten a Multilevel Doubly Linked List](Hard/H01_FlattenMultilevelList.java) | collect in DFS order + relink → stack → in-place splice |
| Hard | [H02 · LC 148 Sort List](Hard/H02_SortList.java) | array sort → top-down merge sort O(log n) stack → bottom-up merge sort O(1) |
