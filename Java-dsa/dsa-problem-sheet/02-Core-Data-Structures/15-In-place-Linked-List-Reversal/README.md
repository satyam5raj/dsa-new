# Pattern 15 · In-place Linked List Reversal

## 1. Understand the concept — what problem does this pattern solve?
Reverse a whole list, a **segment** of it, or **groups** of k nodes, by flipping `next` pointers in place. It's also a step inside bigger problems: palindrome checks, reorder list, twin sums, add numbers stored forward.

The three-pointer dance (memorise it):

```
prev   cur   nxt
null   [1] → [2] → [3] → null

nxt = cur.next;      // 1. save the rest
cur.next = prev;     // 2. flip the arrow
prev = cur;          // 3. advance prev
cur = nxt;           // 4. advance cur

after all steps:  null ← [1] ← [2] ← [3]     prev is the new head
```

For a **segment** [left, right]: walk to the node before `left` (dummy head!), reverse the segment, reconnect both ends. The "insert at front" variant moves each next node to just after `before` (head insertion), which avoids a separate reconnect step.

## 2. Understand brute force
Copy values (or node references) into an array or stack, reverse there, and write back / relink. O(n) extra space.

## 3. Understand optimisation — why the new approach is better
Pointer flipping uses **O(1) extra space** and one pass. Recursion is elegant but costs O(n) stack (can overflow on 10⁵ nodes). For k-groups, reverse each full group in place and stitch: O(n) time, O(1) space.

## Templates
```java
// whole list
ListNode prev = null, cur = head;
while (cur != null) { ListNode nxt = cur.next; cur.next = prev; prev = cur; cur = nxt; }
return prev;

// segment [left, right] by head insertion
ListNode dummy = new ListNode(0); dummy.next = head;
ListNode before = dummy;
for (int i = 1; i < left; i++) before = before.next;
ListNode cur = before.next;
for (int i = 0; i < right - left; i++) {     // move cur.next to the front of the segment
    ListNode move = cur.next;
    cur.next = move.next;
    move.next = before.next;
    before.next = move;
}
return dummy.next;
```

## Interview talk
> "I'll reverse in place with three pointers: save next, point current back to previous, then advance both. One pass, O(1) space. For a sub-range I use a dummy head so reversing from position 1 needs no special case."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 206 Reverse Linked List](Easy/E01_ReverseLinkedList.java) | stack / array → recursive → iterative O(1) |
| Easy | [E02 · LC 2130 Maximum Twin Sum](Easy/E02_MaximumTwinSum.java) | array + two pointers → middle + reverse second half |
| Medium | [M01 · LC 92 Reverse Linked List II](Medium/M01_ReverseLinkedListII.java) | array of values → reverse segment + reconnect → head insertion one pass |
| Medium | [M02 · LC 24 Swap Nodes in Pairs](Medium/M02_SwapNodesInPairs.java) | swap values → recursive → iterative with dummy |
| Medium | [M03 · LC 143 Reorder List](Medium/M03_ReorderList.java) | array of nodes → middle + reverse + merge O(1) |
| Medium | [M04 · LC 61 Rotate List](Medium/M04_RotateList.java) | rotate one step k times → length + close ring + cut |
| Hard | [H01 · LC 25 Reverse Nodes in k-Group](Hard/H01_ReverseNodesInKGroup.java) | array of values → recursive per group → iterative O(1) |
