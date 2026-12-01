# Stage 6 — Heaps and intervals

| # | Pattern | Easy | Medium | Hard | One-line idea |
|---|---|---|---|---|---|
| 52 | [Min Heap and Max Heap](52-Min-Heap-and-Max-Heap/) | 3 | 3 | 2 | repeatedly need the current min/max → heap; lazy greedy choices |
| 53 | [Top K Elements](53-Top-K-Elements/) | 2 | 4 | 3 | heap of size k with the worst-of-the-best on top; sort + heap for sum × min |
| 54 | [Two Heaps](54-Two-Heaps/) | 1 | 2 | 3 | split at a boundary (median, rank i) or two pools (free/busy) |
| 55 | [K-way Merge (heap)](55-K-way-Merge-Heap/) | 2 | 3 | 3 | heap of k heads; many problems hide k sorted lists |
| 56 | [Merge Intervals](56-Merge-Intervals/) | 2 | 4 | 2 | sort by start, extend or start a new block; two pointers for intersections |
| 57 | [Insert Intervals](57-Insert-Intervals/) | 1 | 2 | 2 | sorted input: before / overlap / after; TreeMap for streams of ranges |
| 58 | [Overlapping Intervals](58-Overlapping-Intervals/) | 2 | 5 | 2 | greedy by earliest end; sweep line for overlap depth |
| 59 | [Meeting Rooms](59-Meeting-Rooms/) | 2 | 3 | 2 | min heap of end times; free/busy heaps for assignment |
| 60 | [LRU Cache](60-LRU-Cache/) | 2 | 2 | 2 | HashMap + doubly linked list = O(1) lookup and reorder |
| 61 | [LFU Cache](61-LFU-Cache/) | 1 | 2 | 2 | frequency buckets (each an LRU list) + min/max pointer |
| 62 | [Min Stack](62-Min-Stack/) | 2 | 3 | 1 | store the answer with each stack entry; lazy increments |
| 63 | [Time-Based Key-Value Store](63-Time-Based-Key-Value-Store/) | 2 | 5 | 2 | append in time order + binary search; queues/rings for windows |
| 99 | [Mixed Test](99-Mixed-Test/) | 9 unlabeled problems | | | identify the pattern yourself |

Several problems repeat across patterns (Kth Largest in a Stream, LFU, All O`one, Snapshot Array, Car Pooling…). The repeat files are short and show that pattern's view; they link to the full write-up.

Run the whole stage: `../run-all.sh 06-Heaps-and-Intervals`
