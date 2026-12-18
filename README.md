# Java Daily Practice

One Java exercise every day — problem, clean solution, and a self-checking `main` (no dependencies, plain `javac`/`java`).

Part of a deliberate path to deep Java expertise: data structures, algorithms, concurrency, and JVM internals, practised in small daily reps.

## Structure

Each day gets its own folder:

```
day-001-two-sum/
  TwoSum.java   — the solution, with checks in main()
  NOTES.md      — problem, approach, complexity, takeaways
```

## Run any day's exercise

```bash
cd day-001-two-sum
javac TwoSum.java
java TwoSum
```

## Progress

| Day | Topic | Focus |
|-----|-------|-------|
| 001 | Two Sum | HashMap, single-pass lookup, O(n) |
| 002 | Maximum Subarray | Arrays, Kadane's algorithm, O(n) |
| 003 | Trapping Rain Water | Two pointers, left/right maxima, O(n) time O(1) space |
| 004 | Minimum Window Substring | Sliding window, frequency counts, O(n) time |
| 005 | Largest Rectangle in Histogram | Monotonic stack, previous/next smaller boundaries, O(n) time |
| 006 | Median of Two Sorted Arrays | Binary search on partition, O(log(min(m, n))) |
| 007 | Reverse Nodes in k-Group | Linked list, in-place group reversal, O(n) time O(1) space |
| 008 | Binary Tree Maximum Path Sum | Binary tree, post-order DFS, downward gain vs bend-through best, O(n) time |
| 009 | Swim in Rising Water | Graph traversal, minimax Dijkstra, bottleneck path, O(n² log n) time |
| 010 | Burst Balloons | Recursion & memoised DP, interval DP, last-burst decomposition, O(n^3) time |
| 011 | Count of Smaller Numbers After Self | Sorting & binary search, merge-sort counting + Fenwick oracle, O(n log n) time |
| 012 | Word Ladder II | Graphs & strings, BFS parent DAG + DFS enumeration, O(N · L · 26) time |
| 013 | Multithreaded Web Crawler | Java concurrency, ForkJoin work-stealing, atomic visited claim, exactly-once parallel fetch, O(V + E) time |
| 014 | LFU Cache | Collections internals, HashMap + per-frequency doubly linked lists, minFreq tracking, O(1) get/put |
| 015 | Shortest Palindrome | Arrays & strings, KMP prefix function, longest palindromic prefix, O(n) time |
| 016 | Max Points on a Line | HashMap patterns, reduced slope canonicalisation (gcd + sign), exact integer geometry, O(n^2) time |
| 017 | K-th Smallest Pair Distance | Two pointers, binary search on answer + monotone pair counting, O(n log n + n log W) time |
| 018 | Sliding Window Median | Sliding window, two ordered multisets (TreeMap split at median), O(n log k) time |
| 019 | Shortest Subarray with Sum at Least K | Stack/queue, monotonic deque over prefix sums, O(n) time |
| 020 | Merge k Sorted Lists | Linked list, divide-and-conquer pairwise merging, O(N log k) time |
| 021 | Binary Tree Cameras | Binary tree, greedy post-order DFS (needs-cover / has-camera / covered states), brute-force oracle cross-check, O(n) time |
| 022 | Critical Connections in a Network | Graph traversal, Tarjan bridges, DFS low-link (disc/low), brute-force oracle cross-check, O(V + E) time |
| 023 | Regular Expression Matching | Recursion & memoised DP, suffix-state (i, j) recurrence, star zero/one-consume branch, bottom-up oracle cross-check, O(n · m) time |
| 024 | Split Array Largest Sum | Sorting & binary search, binary search on answer + greedy feasibility, DP oracle cross-check, O(n log S) time |
| 025 | Building H2O | Java concurrency, semaphore admission caps (2H + 1O) + CyclicBarrier rendezvous, reusable molecule synchroniser, deadlock-detecting checks, O(1) sync state |
| 026 | All O(1) Data Structure | Collections internals, count-bucketed doubly linked list + HashMap key->bucket, sentinel head/tail, O(1) inc/dec/getMax/getMin |
| 027 | Text Justification | Arrays & strings, greedy line packing + exact space distribution (extras left), O(output) time |
| 028 | Random Pick with Blacklist | HashMap/HashSet patterns, virtual remapping of blacklisted draws to tail values, O(B) space O(1) pick |
| 029 | Alien Dictionary | Graph traversal, topological sort (Kahn + min-heap), first-difference edges + prefix contradiction, brute-force oracle cross-check, O(C + V + E) time |
| 030 | Remove Boxes | Recursion & memoised DP, interval DP with attached-group state (l, r, k), brute-force oracle cross-check, O(n^4) time |
| 031 | Word Search II | Trie + backtracking DFS, in-place visited marking, found-word erasure + leaf pruning, oracle cross-check, O(W · L + m · n · 4^L) time |
| 032 | Falling Squares | Segment tree, coordinate compression + lazy range chmax, half-open interval overlap, oracle cross-check, O(n log n) time |
| 033 | Trapping Rain Water II | Graph traversal, min-heap boundary BFS (Dijkstra-style water level), oracle cross-check, O(mn log mn) time |
| 034 | Super Egg Drop | Recursion & memoised DP, moves-flip DP (floors per move), oracle cross-check, O(k · m) time |
| 035 | Maximum Frequency Stack | Stack/queue, per-frequency stacks + HashMap freq, maxFreq tracking, oracle cross-check, O(1) amortised time |
| 036 | Count of Range Sum | Sorting & binary search, prefix sums + merge-sort pair counting, O(n log n) time |
| 037 | Basic Calculator | Stack/queue, single-scan expression evaluation with scope stack (push on `(`, fold on `)`), unary minus as sign state, O(n) time O(d) space |
| 038 | Longest Increasing Path in a Matrix | Recursion & memoised DP, DFS over the implicit smaller→larger DAG, brute-force oracle cross-check, O(mn) time |
| 039 | Shortest Path Visiting All Nodes | Graph traversal, multi-source BFS over (node, visited-mask) state, permutation + Floyd-Warshall oracle, O(n^2 * 2^n) time |
| 040 | Serialize and Deserialize Binary Tree | Binary tree, preorder codec with `#` null markers + shared-queue scan, level-order cross-check, malformed-input rejection, O(n) time |
| 041 | Dining Philosophers | Java concurrency basics, waiter semaphore (N-1 permits) breaks circular wait + ReentrantLock forks, ownership + deadlock harness, O(1) per meal |
| 042 | Design Skiplist | Collections internals, layered linked lists + geometric node heights, update[] predecessor splice, TreeMap oracle cross-check, expected O(log n) add/search/erase |
| 043 | Substring with Concatenation of All Words | Arrays & strings, residue-class sliding windows over equal-length tokens + multiplicity maps, oracle cross-check, O(n) time |
| 044 | Subarrays with K Different Integers | HashMap/HashSet patterns, exactly(k) = atMost(k) − atMost(k−1) sliding windows + frequency map, oracle cross-check, O(n) time |
| 045 | Minimum Window Subsequence | Two pointers / DP, latest-start-per-prefix state + right-to-left in-place update, oracle cross-check, O(\|s\| · \|t\|) time |
| 046 | Maximum Number of Robots Within Budget | Sliding window, monotonic deque window-max + running sum, positivity-licensed two pointers, oracle cross-check, O(n) time |
| 047 | Sum of Total Strength of Wizards | Stack/queue, monotonic-stack designated-minimum contribution + prefix-of-prefix sums, asymmetric tie-break, oracle cross-check, O(n) time |
