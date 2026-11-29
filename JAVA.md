Here's the full breakdown across each area.

**Core Java**
- Syntax fundamentals, data types, operators, control flow (fast for you)
- Collections Framework: List/Set/Map implementations (ArrayList vs LinkedList, HashMap internals — buckets, treeification, load factor, resize — TreeMap, LinkedHashMap, ConcurrentHashMap)
- Generics, wildcards, bounded types
- Exception handling: checked vs unchecked, custom exceptions, try-with-resources
- Java 8+ features: Streams API, lambdas, functional interfaces, Optional, method references
- String pool, immutability, StringBuilder vs StringBuffer
- Java I/O and NIO basics
- Records, sealed classes, pattern matching (Java 17+, since senior roles increasingly expect modern Java)
- Serialization basics

**OOP**
- Four pillars: encapsulation, abstraction, inheritance, polymorphism — with the ability to explain *why*, not just define
- Composition vs inheritance, and when to prefer each
- Interfaces vs abstract classes (including Java 8+ default/static methods on interfaces)
- SOLID principles — deeply, since this is a constant interview topic at senior level
- Design patterns: Singleton, Factory, Builder, Strategy, Observer, Decorator, Adapter, Template Method — know when to use each, not just implement them
- Object equality: equals/hashCode contract, immutability design

**Multithreading & Concurrency**
- Thread lifecycle, creation (Thread vs Runnable vs Callable)
- synchronized, locks (ReentrantLock, ReadWriteLock), volatile
- Java Memory Model: happens-before, visibility, reordering
- Executor framework: ExecutorService, thread pools, ThreadPoolExecutor tuning
- Concurrent collections: ConcurrentHashMap, CopyOnWriteArrayList, BlockingQueue
- CompletableFuture, Future, async patterns
- Deadlocks, race conditions, livelocks — causes and prevention
- CountDownLatch, Semaphore, CyclicBarrier
- Fork/Join framework basics

**JVM Internals**
- Memory model: heap (young/old gen), stack, metaspace, method area
- Garbage collection: GC algorithms (Serial, Parallel, G1, ZGC), tuning flags, when GC pauses matter
- Class loading: classloader hierarchy, linking, initialization
- JIT compilation basics: interpreter vs compiled code, HotSpot
- Memory leaks: common causes, how to diagnose (heap dumps, profilers)
- JVM tuning flags relevant to production (-Xmx, -Xms, GC logging)

**Spring / Spring Boot**
- IoC and Dependency Injection — bean lifecycle, scopes (singleton, prototype, request)
- Spring Boot auto-configuration, starters, application properties/profiles
- Spring MVC: controllers, request mapping, exception handling (@ControllerAdvice)
- Spring Data JPA: repositories, entity mapping, query methods, N+1 problem, lazy vs eager loading
- Transactions: @Transactional, propagation, isolation levels
- Spring Security: authentication/authorization, filters, JWT integration (you already know this conceptually from Node — map it to Spring's filter chain)
- AOP: aspects, proxies, common use cases (logging, transactions)
- Spring Boot Actuator, health checks, metrics
- Testing: JUnit 5, Mockito, @SpringBootTest, MockMvc
- Microservices with Spring Cloud (config server, service discovery) — useful given your existing microservices background

**DSA Topics & Patterns**
- Arrays & Strings: two pointers, sliding window, prefix sums
- Hashing: hash maps/sets for O(1) lookups, frequency counting
- Linked Lists: reversal, cycle detection (Floyd's), merge operations
- Stacks & Queues: monotonic stack, queue-based BFS
- Trees: traversals (in/pre/post-order), BST operations, height/balance problems, LCA
- Graphs: BFS/DFS, topological sort, Union-Find, Dijkstra, shortest path problems
- Heaps/Priority Queues: k-th largest/smallest, merge k lists
- Recursion & Backtracking: permutations, combinations, subsets, N-Queens style problems
- Dynamic Programming: 1D/2D DP, knapsack variants, longest common subsequence, DP on strings/arrays
- Greedy algorithms: interval scheduling, activity selection
- Binary Search: on arrays and on answer space
- Sorting algorithms: know merge sort/quick sort deeply (implementation + complexity), not just usage
- Bit manipulation basics
- Time/space complexity analysis — fluent, not memorized

**System Design**
*Low-Level Design (LLD)* — this leans on your existing strengths:
- Class design from requirements, applying SOLID and design patterns
- Common LLD problems: parking lot, rate limiter, elevator system, notification service (you've literally built one), library management
- Concurrency-safe design in class structures

Here's the core LLD problem set that shows up repeatedly at FAANG-tier and similarly-leveled companies (Uber, Amazon, Google, Atlassian, Flipkart, etc.) for senior backend roles:

## Tier 1 — Almost guaranteed to come up
- **Parking Lot System** — classic OOP entry point; tests class hierarchy, strategy pattern for pricing, factory for vehicle types
- **Elevator System** — concurrency + scheduling algorithm (SCAN/LOOK), state machine design
- **Library Management System** — basic CRUD + relationships, often a warm-up round
- **Rate Limiter** — token bucket/sliding window, very relevant to your gRPC/API Gateway background
- **URL Shortener (design + LLD split)** — base62 encoding, collision handling
- **Cache with Eviction (LRU/LFU)** — data structure + generic design, frequently asked standalone

## Tier 2 — Common at senior level (concurrency/extensibility focus)
- **Booking Systems** — Movie Ticket Booking (BookMyShow), Hotel Booking, Airline Reservation — heavy on concurrency (seat locking), state transitions, and strategy/observer patterns
- **Ride-Sharing System (Uber/Ola)** — matching algorithm, real-time state, strategy pattern for pricing
- **Splitwise / Expense Sharing** — graph-based debt simplification, a favorite for testing algorithmic + OOP combo
- **Food Delivery System (Swiggy/Zomato)** — multi-actor state machine (restaurant, delivery agent, order)
- **Vending Machine** — state pattern textbook example
- **ATM System** — state pattern + transaction consistency

## Tier 3 — Senior/staff-level differentiators
- **Distributed Task Scheduler / Job Scheduler** — plays to your AWS Lambda/RabbitMQ background, tests idempotency and retry design
- **Chat Application (WhatsApp-like)** — real-time delivery, message ordering, group chat fan-out
- **Notification System** — observer pattern, multi-channel (email/SMS/push) strategy design
- **Logging Framework (Log4j-style)** — extensibility, builder pattern, appenders
- **In-Memory Key-Value Store** — thread safety, expiry, pluggable eviction — good with your Node.js/TS async model contrast
- **Payment Gateway / Wallet System** — relevant to FIS Global domain, tests idempotency, double-entry ledger correctness, strategy for payment methods
- **Stock Exchange / Order Matching Engine** — heavier, more common at trading-adjacent companies

## Recurring patterns to nail across all of these
Strategy, Factory/Abstract Factory, Observer, State, Decorator, Singleton (and why it's often an anti-pattern in interviews), Builder — plus SOLID principles applied concretely, not just recited.

**Suggested practice order:** Parking Lot → Elevator → Rate Limiter → LRU Cache → Splitwise → Booking system of your choice → Payment/Wallet (leans into your FIS domain experience) → Chat App or Job Scheduler for the concurrency-heavy finish.

*High-Level Design (HLD)*:
- Requirements gathering → capacity estimation → high-level architecture → deep dive → tradeoffs (structured answer format)
- Scalability: horizontal vs vertical scaling, load balancing
- Database: SQL vs NoSQL tradeoffs, sharding, replication, indexing (you have real dual-write migration experience — use it)
- Caching: cache-aside, write-through, Redis patterns, cache invalidation
- Message queues: pub-sub vs point-to-point, at-least-once vs exactly-once (your RabbitMQ background maps directly)
- CAP theorem, consistency models
- API design: rate limiting, pagination, idempotency
- Common HLD problems: URL shortener, chat system, news feed, ride-sharing, distributed cache, notification system




Java Backend Engineer 2 / SDE II Interview Preparation
Target level: Senior-level roles | Experience: 4–6 years | Focus: Product-based companies

A topic-wise interview question bank covering DSA, Java, Spring Boot, distributed systems, AWS, and senior-level project discussions.
Questions are representative preparation prompts, not a verified company-wise question dump or a guarantee of interview coverage.

Original document credit: @LOWKEY.UNHANDLED
Dsa — Topic-Wise Coding Questions
Arrays & Matrices
- Two Sum
- 3Sum
- 4Sum
- pair with target sum
- Maximum subarray sum
- maximum product subarray
- best time to buy and sell stock
- Move zeroes
- rotate array
- product of array except self
- Merge sorted arrays
- remove duplicates in-place
- sort 0s, 1s and 2s
- Find missing number
- find duplicate number
- find all disappeared numbers
- Subarray sum equals K
- longest subarray with given sum
- maximum sum of fixed-size window
- Set matrix zeroes
- rotate matrix by 90 degrees
- spiral matrix traversal
- Merge intervals
- insert interval
- non-overlapping intervals
Strings & Sliding Window
- Reverse words in a string
- reverse vowels
- valid palindrome
  Longest substring without repeating characters
- Longest repeating character replacement
- minimum window substring
- Group anagrams
- valid anagram
- find all anagram indices
- Longest palindromic substring
- palindromic substrings count
- String compression
- implement atoi
- longest common prefix
- Minimum characters to add to make a string palindrome
- check string rotation
HashMap, HashSet & Prefix Sum
- Two Sum using HashMap
- first unique character
- frequency of elements
- Find duplicates
- intersection of two arrays
- longest consecutive sequence
- Subarray sum equals K
- count zero-sum subarrays
- prefix sum range queries
- Find majority element
- elements appearing more than n/3 times
- Design LRU cache
- design LFU cache
- explain HashMap-based implementation
Two Pointers & Binary Search
- Container with most water
- trapping rain water
- 3Sum
- Remove duplicates from sorted array
- pair with target in sorted array
- Binary search
- first and last position
- search in rotated sorted array
- Find minimum in rotated sorted array
- find peak element
- Search a 2D matrix
- median of two sorted arrays
- Allocate books / ship packages within D days
- square root using binary search
Linked List
- Reverse linked list iteratively and recursively
- reverse in groups of K
- Detect cycle
- find cycle starting node
- find middle node
- Merge two sorted lists
- remove Nth node from end
- Add two numbers represented by linked lists
- check palindrome linked list
- Intersection of two linked lists
- sort a linked list
- flatten a multilevel list
Stack, Queue & Monotonic Stack
- Valid parentheses
- implement min stack
- implement queue using stacks
- Next greater element
- next smaller element
- daily temperatures
- Largest rectangle in histogram
- maximal rectangle in binary matrix
- Sliding window maximum
- stock span problem
- Evaluate Reverse Polish Notation
- simplify Unix path
Trees, BST & Heap
- Inorder, preorder and postorder traversal
- level-order traversal
- Maximum depth
- diameter
- balanced binary tree
- invert binary tree
- Lowest common ancestor
- validate BST
- kth smallest in BST
- Path sum
- maximum path sum
- serialize and deserialize a binary tree
- Top K frequent elements
- Kth largest element
- merge K sorted lists
- Find median from data stream
- connect nodes at the same level
Recursion, Backtracking & Greedy
- Generate subsets
- permutations
- combination sum
- Generate balanced parentheses
- letter combinations of phone number
- Word search
- N-Queens
- palindrome partitioning
- Activity selection
- jump game
- gas station
- minimum number of platforms
- Meeting rooms
- job sequencing
- fractional knapsack
Graphs & Dynamic Programming — selective senior-round coverage
- BFS and DFS
- number of islands
- clone graph
- course schedule / cycle detection
- Shortest path in an unweighted graph
- Dijkstra basics
- topological sorting
- Climbing stairs
- house robber
- coin change
- longest increasing subsequence
- Longest common subsequence
- edit distance
- 0/1 knapsack basics
Java Streams & Collections — Coding + Concepts
Stream coding problems
- Given Employee list, find highest, second-highest and Nth-highest salary
- Find highest-paid employee in each department
- Group employees by department
- count employees in each department
- Calculate average salary department-wise
- sum salaries by department
- Partition employees by salary / age threshold
- Sort employees by salary descending and name ascending
- Find duplicate numbers / strings and their frequency using Streams
- Find first non-repeating character and first repeated character
- Find frequency of each character / word in a string
- Flatten List<List<Integer>> and transform nested objects using flatMap
- Find common elements between two lists
- remove duplicates while preserving order
- Convert List to Map
- handle duplicate keys with a merge function
- Find top 3 highest-paid employees
- top N elements using sorted and limit
- Join names with delimiter
- convert list of strings to uppercase
- Separate even and odd numbers
- find sum, average, min and max
- Find the longest string
- strings beginning with a given prefix
Stream API concepts
- map() vs flatMap()
- filter() vs map()
- findFirst() vs findAny()
- Intermediate vs terminal operations
- lazy evaluation
- short-circuiting
- How does a Stream pipeline execute? Can a stream be reused?
- Collectors.toMap(): what happens when duplicate keys exist?
- groupingBy() vs partitioningBy()
- reducing() vs summingInt()
- How do you preserve encounter order? ordered vs unordered streams
- Stream vs parallelStream
- common ForkJoinPool and thread-safety risks
- How do you handle checked exceptions inside lambda expressions?
  Primitive streams: IntStream, LongStream, DoubleStream and boxing overhead
- When should you prefer a loop over Streams?
Collections & Generics
- ArrayList vs LinkedList
- HashSet vs TreeSet vs LinkedHashSet
  HashMap vs Hashtable vs ConcurrentHashMap
- How does HashMap work internally? Collision handling, resizing and treeification
- equals() and hashCode() contract
- mutable keys in HashMap
- Comparable vs Comparator
- fail-fast vs fail-safe iterators
- How does ConcurrentHashMap provide thread safety?
- Collection vs Collections
- List vs Set vs Map
  Generics, wildcards, extends vs super, type erasure
Core Java — Java 8 To Java 21
Java language & version features
Java 8: lambdas, functional interfaces, default/static methods, Optional, Streams, Date-Time API
Java 9: modules, JShell, factory methods, private interface methods
- Java 10: local variable type inference (var)
- limitations of var
  Java 11: HttpClient, String utility methods, single-file source execution
- Java 14: switch expressions and yield
- Java 15: text blocks
  Java 16: records and pattern matching for instanceof
- Java 17: sealed classes, records, pattern matching for instanceof
- LTS changes
  Java 21: virtual threads, record patterns, pattern matching for switch, sequenced collections
- Which Java 17/21 features have you used in production? What problem did they solve?
OOP, language fundamentals & JVM
- Explain abstraction, encapsulation, inheritance and polymorphism with backend examples
- Overloading vs overriding
- compile-time vs runtime polymorphism
- Interface vs abstract class
- composition vs inheritance
- Immutable class design
- String immutability and String pool
- == vs equals()
- final vs finally vs finalize()
- static keyword
- Checked vs unchecked exceptions
- custom exception design
- try-with-resources
- Shallow copy vs deep copy
- cloning
- serialization basics
- JVM memory areas
- heap vs stack
- metaspace
- class loading process
- JIT compiler
- garbage collection
- G1 vs ZGC basics
- How do you investigate memory leak, high CPU, high GC or OutOfMemoryError?
Multithreading & concurrency
- Process vs thread
- thread lifecycle
- Runnable vs Callable
- synchronized vs volatile
- intrinsic lock vs ReentrantLock
- AtomicInteger and CAS
- race condition
- deadlock and livelock
- wait(), notify(), notifyAll()
- sleep() vs wait()
- ExecutorService
- thread pool sizing
- rejection policies
- graceful shutdown
- Future vs CompletableFuture
- thenApply vs thenCompose
- allOf vs anyOf
- ConcurrentHashMap internals
- BlockingQueue
- producer-consumer problem
  CountDownLatch vs CyclicBarrier vs Semaphore
  ThreadLocal use cases and memory-leak risks
- Virtual threads vs platform threads
- when not to use virtual threads
Spring & Spring Boot
Spring core & Boot internals
- What problem does Spring solve? Explain IoC and Dependency Injection
- BeanFactory vs ApplicationContext
- bean lifecycle and lifecycle callbacks
  @Component vs @Service vs @Repository vs @Controller
- @Bean vs @Component
- @Configuration and proxyBeanMethods
- Constructor vs setter vs field injection
- why is constructor injection preferred?
  Singleton, prototype, request and session bean scopes
- @Primary vs @Qualifier
- @Lazy
- circular dependency resolution
- How does Spring Boot auto-configuration work? @Conditional annotations
- Spring Boot starters
- embedded server
- application startup lifecycle
- How do profiles and externalized configuration work?
Spring MVC, REST & validation
- Explain request flow from DispatcherServlet to controller and response
- Filter vs HandlerInterceptor vs AOP
- execution order and use cases
- @Controller vs @RestController
- @RequestParam vs @PathVariable vs @RequestBody
- POST vs PUT vs PATCH
- idempotency
- safe and idempotent HTTP methods
- How do you design pagination, sorting, filtering and API versioning?
  Global exception handling using @ControllerAdvice and @ExceptionHandler
- Bean Validation: @Valid vs @Validated
- custom validators
- How do you secure REST APIs? JWT, OAuth2, authentication and authorization
- CORS vs CSRF
- Spring Security filter chain
- How do you implement API rate limiting and request correlation IDs?
Transactions, JPA & testing
- How does @Transactional work internally? Proxy-based behavior and self-invocation
  Propagation: REQUIRED, REQUIRES_NEW, SUPPORTS, MANDATORY, NOT_SUPPORTED
- Isolation levels
- dirty read, non-repeatable read and phantom read
- Rollback rules
- checked vs unchecked exception behavior
- Optimistic vs pessimistic locking
- @Version and lost updates
- Entity lifecycle
- persistence context
- dirty checking and flush vs commit
- Lazy vs eager loading
- N+1 problem
- fetch join and entity graphs
- Cascade types vs orphanRemoval
- owning side of relationships
  JPQL vs native SQL vs derived queries vs JPA Specification
- How do you test controllers, services and repositories? JUnit, Mockito, MockMvc, Testcontainers
Microservices & Distributed Systems
Architecture & communication
- Monolith vs microservices
- when should a monolith not be split?
- How do you identify service boundaries? Domain-driven design basics
- Database per service
- why avoid shared databases?
- REST vs gRPC vs messaging
- synchronous vs asynchronous communication
  API Gateway, service discovery, load balancing and centralized configuration
- How do you handle service-to-service authentication and authorization?
- How do you maintain backward compatibility during API changes?
Reliability, consistency & patterns
- Timeout vs retry vs circuit breaker vs bulkhead
- how do they work together?
- Retry with exponential backoff and jitter
- when can retries make an outage worse?
- Fallback strategies
- rate limiting
- load shedding
- Saga pattern: choreography vs orchestration
- compensating transactions
- 2-phase commit vs Saga
- why distributed transactions are difficult
- How do you achieve idempotency? Idempotency keys and deduplication
  At-most-once vs at-least-once vs effectively-once processing
- Outbox pattern
- CDC
- solving the dual-write problem
- CAP theorem
- eventual consistency
- strong consistency
- quorum basics
  Distributed locks, leader election, clock skew and split-brain scenarios
Kafka, Redis & production scenarios
Kafka topics, partitions, offsets, brokers, replication and ISR
- Consumer groups
- partition assignment
- rebalancing
- ordering guarantees
- Kafka delivery semantics
- idempotent producer
- transactions and exactly-once caveats
- Retry topic vs DLQ
- poison messages
- offset commit strategies
- How do you handle duplicate events and out-of-order events?
- How do you monitor consumer lag and troubleshoot a growing backlog?
- Redis cache-aside vs write-through
- TTL and invalidation
  Cache stampede, cache penetration, hot keys and distributed caching
- Production: one downstream service is slow—how do you prevent cascading failure?
- Production: API latency, error rate or Kafka lag suddenly increases—how do you investigate?
Aws — Java Backend Engineer
Compute, containers & deployment
- EC2 vs ECS vs EKS vs Lambda
- when would you choose each?
- How does AWS Lambda work? Cold starts, concurrency, timeout and memory settings
- Lambda synchronous vs asynchronous invocation
- retries and DLQ / destinations
- How do you deploy a Spring Boot service on EC2, ECS or EKS?
  Docker image layers, multi-stage builds, health checks and container resource limits
- How does Kubernetes manage pods, deployments, services, ingress and autoscaling?
- Blue-green vs canary vs rolling deployment
- rollback strategy
Storage, databases & messaging
S3 storage classes, versioning, lifecycle policies, encryption and pre-signed URLs
- S3 event notifications
- avoiding duplicate event processing
- RDS vs DynamoDB
- relational vs NoSQL data modeling
  DynamoDB partition key, sort key, GSI, LSI, hot partitions and capacity modes
  DynamoDB conditional writes, transactions, TTL and optimistic locking
- SQS Standard vs FIFO
- visibility timeout, long polling, DLQ and redrive
- SNS vs SQS
- fan-out pattern
- SNS to SQS subscription
- EventBridge vs SNS vs SQS
- event-driven architecture use cases
- Kinesis vs Kafka
- shards, ordering and consumer scaling
Security, networking, observability & operations
- IAM users, roles, policies and least-privilege access
- role assumption
  Secrets Manager vs SSM Parameter Store vs KMS
- How does envelope encryption work? Encrypting data in S3 and RDS
  VPC, public/private subnets, route tables, NAT Gateway and Security Groups
- ALB vs NLB
- health checks and target groups
- CloudWatch Logs, Metrics, Alarms and dashboards
- custom application metrics
- CloudTrail vs CloudWatch
- tracing with X-Ray / OpenTelemetry
- How do you troubleshoot Lambda timeout, throttling, out-of-memory and permission errors?
- How do you design a highly available and fault-tolerant backend on AWS?
- How do you manage infrastructure using CloudFormation or CDK and deploy through CI/CD?
Quick Senior-Level Project Discussion
- Walk through one backend service you owned: APIs, data model, traffic and dependencies
- Describe a production incident you resolved. What was the root cause and permanent fix?
- What performance improvement did you deliver? How did you measure before and after?
- How did you handle database schema changes without downtime?
- Explain a design decision you changed after discovering a scaling or reliability issue
- How do you review code, mentor engineers and ensure quality across multiple services?