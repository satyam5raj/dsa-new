# LLD Design Sheet — concepts → patterns → interview problems

A checklist for low-level design interviews. Work top to bottom: the concepts in Part 1 are the vocabulary, and the problems in Part 2 are where you use it.

| Tier | Goal | How to use it |
|---|---|---|
| 🟢 Easy | Build familiarity | Few entities, one or two patterns. Get the 4-step interview flow automatic. |
| 🟡 Medium | Learn variations | State machines, concurrency, several interacting services. |
| 🔴 Hard | Design without hints | Many entities, scaling the model, several patterns together. Don't look at the "Patterns" column until after your attempt. |

✅ = a solution already exists in this repo ([Java-dsa/LLD](Java-dsa/LLD/README.md) or [Node/Design](Node/Design)). Tick `[ ]` → `[x]` as you go.

**Totals:** 9 OOP · 10 principles · 5 UML · 22 design patterns · 49 interview problems (7 easy · 25 medium · 17 hard)

## Contents
- [Part 1 — Foundations](#part-1--foundations)
  - [1. Object-Oriented Programming](#1-object-oriented-programming)
  - [2. Design Principles](#2-design-principles)
  - [3. UML](#3-uml)
  - [4. Creational Patterns](#4-creational-patterns)
  - [5. Structural Patterns](#5-structural-patterns)
  - [6. Behavioral Patterns](#6-behavioral-patterns)
  - [7. The LLD Interview Framework](#7-the-lld-interview-framework)
- [Part 2 — Interview Problems](#part-2--interview-problems)
- [Part 3 — Suggested study order](#part-3--suggested-study-order)

---

# Part 1 — Foundations

## 1. Object-Oriented Programming

| ✓ | Concept | What to be able to say | Practice |
|---|---|---|---|
| [ ] | Classes & Objects | A class is the blueprint (state + behaviour); an object is one instance with its own state. | Model `Book` and three book objects. |
| [ ] | Interfaces | A contract with no implementation; lets callers depend on *what*, not *how*. | `PaymentMethod` with `Card`, `UPI`, `Wallet`. |
| [ ] | Inheritance | "is-a" reuse. Use sparingly; deep hierarchies are brittle. | `Vehicle → Car, Bike, Truck`. |
| [ ] | Polymorphism | One call, many behaviours: overriding (runtime) and overloading (compile time). | `shape.area()` over a list of shapes. |
| [ ] | Abstraction | Expose only what's needed; hide the mechanics. | Abstract `Notification.send()`. |
| [ ] | Encapsulation | Private state, guarded by methods that keep invariants true. | `BankAccount` that can't go negative. |
| [ ] | Association | Two objects know about each other; neither owns the other. | `Teacher ↔ Student`. |
| [ ] | Aggregation | "has-a", parts can live without the whole (weak ownership). | `Team` has `Player`s. |
| [ ] | Composition | "owns-a", parts die with the whole (strong ownership). | `House` owns `Room`s. |

**Interview signal:** prefer *composition over inheritance*. Say it, and show it.

## 2. Design Principles

| ✓ | Principle | One-line rule | Smell it fixes |
|---|---|---|---|
| [ ] | DRY — Don't Repeat Yourself | One source of truth for each piece of knowledge. | Same fee logic copied in 3 classes. |
| [ ] | KISS — Keep It Simple | Simplest design that meets the requirements. | A factory of factories for 2 types. |
| [ ] | YAGNI — You Aren't Gonna Need It | Don't build for imagined requirements. | Plugin system nobody asked for. |
| [ ] | Law of Demeter | Talk only to your direct friends: no `a.getB().getC().do()`. | Train-wreck call chains. |
| [ ] | S — Single Responsibility | A class has one reason to change. | `Order` that also emails and prints invoices. |
| [ ] | O — Open/Closed | Open to extension, closed to modification. | Growing `if/else` on type. |
| [ ] | L — Liskov Substitution | Subclasses must work wherever the parent works. | `Penguin extends Bird` with `fly()` throwing. |
| [ ] | I — Interface Segregation | Many small interfaces beat one fat one. | `Printer` forced to implement `fax()`. |
| [ ] | D — Dependency Inversion | Depend on abstractions; inject concrete classes. | `new MySQLRepo()` inside business logic. |
| [ ] | SOLID — summary | Be able to explain all five with one example system (e.g. a payment service). | — |

## 3. UML

| ✓ | Diagram | When you draw it in an interview |
|---|---|---|
| [ ] | Class Diagram | Always. Classes, fields, methods, and relationships (association, aggregation ◇, composition ◆, inheritance ▷, implements ⇢). |
| [ ] | Use Case Diagram | Clarifying requirements: actors and what they can do. |
| [ ] | Sequence Diagram | Walking through one flow (e.g. "user books a seat") across objects. |
| [ ] | Activity Diagram | A process with branches (checkout, refund). |
| [ ] | State Machine Diagram | Anything with states: vending machine, elevator, order, ticket. |

## 4. Creational Patterns

| ✓ | Pattern | Use it when | Classic example |
|---|---|---|---|
| [ ] | Singleton | Exactly one shared instance (and you can justify it). Know thread-safe versions. | Logger, config, the parking lot itself. |
| [ ] | Factory Method | The caller shouldn't know which concrete class to create. | `VehicleFactory.create(type)`. |
| [ ] | Abstract Factory | Families of related objects that must match. | Light vs dark UI widget sets. |
| [ ] | Builder | Many optional parameters or step-by-step construction. | `Pizza`, `HttpRequest`, `Query`. |
| [ ] | Prototype | Creating by copying is cheaper than building. | Cloning game pieces or document templates. |

## 5. Structural Patterns

| ✓ | Pattern | Use it when | Classic example |
|---|---|---|---|
| [ ] | Adapter | Make an incompatible interface fit the one you expect. | Wrapping a third-party payment SDK. |
| [ ] | Facade | One simple entry point over a messy subsystem. | `OrderService.placeOrder()` hiding inventory, payment and shipping. |
| [ ] | Decorator | Add behaviour at runtime without subclass explosion. | Coffee + milk + sugar pricing. |
| [ ] | Composite | Tree of parts and wholes treated uniformly. | File system (file/folder), menus. |
| [ ] | Proxy | Control access: caching, lazy loading, auth, rate limiting. | Caching proxy in front of a slow service. |
| [ ] | Bridge | Two dimensions that vary independently. | `Shape × Renderer`, `Remote × Device`. |
| [ ] | Flyweight | Share intrinsic state across huge numbers of objects. | Characters in a text editor, trees in a game. |

## 6. Behavioral Patterns

| ✓ | Pattern | Use it when | Classic example |
|---|---|---|---|
| [ ] | Iterator | Walk a collection without exposing its internals. | Playlist, custom tree traversal. |
| [ ] | Observer | Many listeners react to one subject's change. | Notifications, stock price alerts, pub-sub. |
| [ ] | Strategy | Swap an algorithm at runtime. | Pricing, payment, elevator scheduling, parking-spot selection. |
| [ ] | Command | Requests as objects: queue, log, undo. | Text-editor undo, remote control, job queue. |
| [ ] | State | Behaviour depends on the current state; replace `switch(state)`. | Vending machine, ATM, order lifecycle. |
| [ ] | Template Method | Fixed skeleton, customisable steps. | Report generation, game turn loop. |
| [ ] | Visitor | New operations over a fixed class hierarchy. | Tax/export over shopping items, AST walkers. |
| [ ] | Mediator | Objects talk through a hub instead of to each other. | Chat room, air-traffic control. |
| [ ] | Memento | Save and restore state without breaking encapsulation. | Undo/snapshots, game save. |
| [ ] | Chain of Responsibility | Pass a request along handlers until one handles it. | Logger levels, ATM cash dispensing, approval workflows. |

## 7. The LLD Interview Framework

- [ ] **How to answer an LLD interview question.** Practise these four stages, in order, on every problem in Part 2:

| Stage | Time (45 min) | What you produce | Common mistakes |
|---|---|---|---|
| 1. Requirements | ~5 min | Functional requirements (what the system does), non-functional ones (concurrency, extensibility), and what's **out of scope**. | Designing before asking; trying to build everything. |
| 2. Entities | ~5 min | Nouns → candidate classes; one line each on its responsibility. | God classes; missing the "manager/service" layer. |
| 3. Class design | ~15 min | Classes, interfaces, fields, methods, enums, states, relationships; name the patterns and *why* they fit. | Patterns for show; inheritance where composition fits. |
| 4. Implementation | ~20 min | Working core code + a demo `main` driving one or two flows; handle concurrency where shared state is mutated. | No runnable flow; ignoring thread safety on shared resources. |

**Checklist to say out loud:** enums for fixed types · interfaces at extension points · single responsibility per class · thread-safety on shared state (locks / atomic / concurrent maps) · how you'd extend it (new vehicle type, new payment method) without editing existing code.

---

# Part 2 — Interview Problems

Columns: **Core entities** to identify · **Patterns** that usually fit · **The hard part** (what the interviewer is really testing).

### 🎮 Games & Puzzles

| ✓ | Problem | Tier | Core entities | Patterns | The hard part |
|---|---|---|---|---|---|
| [ ] | Tic Tac Toe | 🟢 | Game, Board, Player, Move | Strategy (win check / AI), Factory | O(1) win detection with row/col/diagonal counters. |
| [ ] | Snake and Ladder | 🟢 | Game, Board, Dice, Player, Snake, Ladder | Strategy (dice), Factory | Clean turn loop; configurable board. |
| [ ] | Chess | 🔴 | Game, Board, Cell, Piece (×6), Player, Move | Strategy / polymorphism per piece, Command (undo), State | Move validation, check/checkmate, castling and en passant without giant `if`s. |

### 🧱 Data Structures & Search

| ✓ | Problem | Tier | Core entities | Patterns | The hard part |
|---|---|---|---|---|---|
| [ ] | LRU Cache ✅ | 🟢 | Cache, Node, DoublyLinkedList | Strategy (eviction policy) | O(1) get/put; extend to LFU; thread safety. |
| [ ] | Search Autocomplete | 🟢 | Trie, TrieNode, AutocompleteService | Strategy (ranking) | Top-k suggestions per prefix; updating frequencies. |
| [ ] | Key-Value Store ✅ | 🟡 | Store, Entry, TTL, Transaction | Command, Memento (snapshots) | Expiry, transactions/rollback, concurrency. |
| [ ] | Simple Search Engine | 🟡 | Document, Indexer, InvertedIndex, Query, Ranker | Strategy (ranking), Builder (query) | Inverted index design; multi-word queries. |

### 🔁 Managing States

| ✓ | Problem | Tier | Core entities | Patterns | The hard part |
|---|---|---|---|---|---|
| [ ] | ATM ✅ | 🟡 | ATM, Card, Account, Bank, CashDispenser, Transaction | State, Chain of Responsibility (note dispensing) | State transitions (idle → card → PIN → txn); atomic withdrawals. |
| [ ] | Vending Machine ✅ | 🟡 | Machine, Product, Inventory, Coin/Note, State | State, Singleton | Insert → select → dispense → refund with invalid-action handling. |
| [ ] | Elevator System ✅ | 🟡 | ElevatorController, Elevator, Request, Floor, Direction | Strategy (scheduling), State, Observer | Scheduling (SCAN/LOOK), several elevators, concurrent requests. |
| [ ] | Traffic Signal Control | 🟡 | Intersection, Signal, Light, Phase, Controller | State, Observer | Timed phase cycles; emergency override. |
| [ ] | Coffee Vending Machine | 🔴 | Machine, Beverage, Recipe, Ingredient, Inventory, Payment | Decorator (add-ons), State, Factory | Recipes against shared inventory; concurrent orders. |

### 🏢 Management Systems

| ✓ | Problem | Tier | Core entities | Patterns | The hard part |
|---|---|---|---|---|---|
| [ ] | Parking Lot ✅ | 🟢 | ParkingLot, Level, Spot, Vehicle, Ticket, FeeStrategy | Singleton, Strategy (spot/fee), Factory | Spot allocation by size; concurrent entry/exit. |
| [ ] | Task Management | 🟢 | Task, User, Project, Status, Comment | Observer (assignee alerts), Builder | Status transitions, assignment, filtering/search. |
| [ ] | Inventory Management | 🟡 | Product, Warehouse, StockItem, Order, Supplier | Observer (low stock), Strategy (replenishment) | Reserve vs commit stock; multiple warehouses. |
| [ ] | Library Management ✅ | 🟡 | Library, Book, BookCopy, Member, Loan, Fine | Observer (reservations), Strategy (fines) | Copies vs titles; holds queue; due-date fines. |
| [ ] | Hotel Management | 🟡 | Hotel, Room, RoomType, Guest, Booking, Payment | Strategy (pricing), State (room), Factory | Date-range availability without double booking. |
| [ ] | Restaurant Management | 🔴 | Restaurant, Table, Menu, Order, Kitchen, Bill, Staff | Command (orders to kitchen), Observer, State | Order lifecycle across waiter → kitchen → billing; reservations. |

### 💬 Social & Content Platforms

| ✓ | Problem | Tier | Core entities | Patterns | The hard part |
|---|---|---|---|---|---|
| [ ] | Stack Overflow | 🟡 | User, Question, Answer, Comment, Vote, Tag, Reputation | Observer, Strategy (reputation rules) | Voting and reputation consistency; accepted answers. |
| [ ] | Social Network (Facebook-like) | 🟡 | User, Profile, Post, Comment, Like, FriendRequest, Feed | Observer, Strategy (feed ranking) | Friend graph; news-feed generation. |
| [ ] | Learning Platform | 🟡 | Course, Module, Lesson, Instructor, Student, Enrollment, Progress | Composite (course tree), Observer | Progress tracking across nested content. |
| [ ] | Course Registration | 🔴 | Course, Section, Student, Schedule, Prerequisite, Waitlist | Observer (waitlist), Strategy (eligibility) | Seat limits under concurrency; prerequisites; clashes. |
| [ ] | CricInfo | 🔴 | Match, Team, Player, Innings, Over, Ball, Scorecard | Observer (live updates), Strategy (formats) | Ball-by-ball model that derives every stat; T20/ODI/Test variants. |
| [ ] | LinkedIn | 🔴 | User, Profile, Connection, Post, Job, Application, Message | Observer, Strategy (search/recommend) | Connection degrees; job search; notifications. |
| [ ] | Spotify | 🔴 | User, Song, Album, Artist, Playlist, Player, Subscription | Iterator, Strategy (shuffle/recommend), State (player), Observer | Playback state; playlists; free vs premium rules. |

### 📨 Communication & Messaging

| ✓ | Problem | Tier | Core entities | Patterns | The hard part |
|---|---|---|---|---|---|
| [ ] | Notification System ✅ | 🟢 | Notification, Channel (Email/SMS/Push), Template, User preferences | Strategy / Factory (channel), Observer, Decorator | Pluggable channels; retries; user preferences. |
| [ ] | Pub Sub System | 🟡 | Broker, Topic, Publisher, Subscriber, Message | Observer, Mediator | Concurrent delivery; ordering; offsets/acks. |
| [ ] | Chat Application ✅ | 🟡 | User, Chat (1:1/group), Message, Status, Server | Mediator, Observer | Delivery/read receipts; group fan-out; online status. |

### 💳 Financial & Payment Systems

| ✓ | Problem | Tier | Core entities | Patterns | The hard part |
|---|---|---|---|---|---|
| [ ] | Splitwise ✅ | 🟡 | User, Group, Expense, Split (Equal/Exact/Percent), Balance | Strategy (split type), Factory | Balance sheet updates; simplifying debts. |
| [ ] | Payment Gateway | 🟡 | Merchant, Payment, PaymentMethod, Processor, Transaction, Refund | Strategy / Adapter (providers), State, Chain of Responsibility | Idempotency; payment state machine; retries. |
| [ ] | Digital Wallet ✅ | 🟡 | User, Wallet, Transaction, PaymentMethod, Ledger | Strategy, Observer, Command | Atomic transfers (lock ordering to avoid deadlock). |
| [ ] | Online Stock Exchange ✅ | 🔴 | Exchange, OrderBook, Order (Market/Limit), Trade, Account | Strategy (matching), Observer (price feed) | Price-time priority matching with heaps; partial fills; concurrency. |

### 🛒 E-commerce & Booking Systems

| ✓ | Problem | Tier | Core entities | Patterns | The hard part |
|---|---|---|---|---|---|
| [ ] | Shopping Cart | 🟡 | Cart, CartItem, Product, Discount, Checkout | Strategy (discounts), Decorator | Stacking discounts/coupons; price recalculation. |
| [ ] | Amazon Locker | 🟡 | Locker, LockerLocation, Package, Code, Size | Strategy (locker assignment), State | Size-based allocation; codes expiring. |
| [ ] | Car Rental | 🟡 | Branch, Car, Customer, Reservation, Payment | Strategy (pricing), State (car), Factory | Availability by date range and branch. |
| [ ] | Airline Management | 🟡 | Flight, Aircraft, Seat, Passenger, Booking, Crew | Strategy (pricing), Observer | Seat inventory per flight instance; cancellations. |
| [ ] | Concert Ticket Booking | 🟡 | Event, Venue, Seat, Booking, Payment | State (seat hold), Strategy | Temporary seat holds that expire; no double booking. |
| [ ] | Movie Ticket Booking ✅ | 🔴 | Cinema, Screen, Show, Seat, Booking, Payment | State, Strategy, Observer | Concurrent seat selection (locking/holds). |
| [ ] | Online Auction | 🔴 | Auction, Item, Bid, Bidder, Seller | Observer (outbid alerts), State (auction), Strategy | Concurrent bids; auction close timing. |
| [ ] | Online Food Delivery ✅ | 🔴 | Restaurant, Menu, Order, Customer, DeliveryAgent, Payment | Strategy (assignment), State (order), Observer | Agent assignment; order lifecycle across three parties. |
| [ ] | Ride-Hailing (Uber-like) ✅ | 🔴 | Rider, Driver, Ride, Location, Fare, Matching | Strategy (matching/pricing), State (ride), Observer | Nearest-driver matching; surge pricing; ride states. |
| [ ] | Meeting Scheduler | 🔴 | Meeting, Room, User, Calendar, Interval, Invite | Strategy (room choice), Observer | Interval conflicts across users and rooms. |
| [ ] | Amazon (e-commerce) | 🔴 | User, Product, Catalog, Cart, Order, Payment, Shipment, Review | Facade (checkout), Strategy, Observer, State | Many subsystems wired cleanly; inventory consistency. |

### 🛠 Developer Tools & Infrastructure

| ✓ | Problem | Tier | Core entities | Patterns | The hard part |
|---|---|---|---|---|---|
| [ ] | Logging Framework ✅ | 🟡 | Logger, LogLevel, Appender (Console/File), Formatter | Singleton, Chain of Responsibility, Strategy | Level filtering; multiple sinks; async logging. |
| [ ] | URL Shortener ✅ | 🟡 | ShortURL, Encoder, Repository, Analytics | Strategy (encoding) | Collision-free ID generation (base62); expiry. |
| [ ] | Rate Limiter ✅ | 🟡 | RateLimiter, Algorithm (Token Bucket / Sliding Window), Client | Strategy, Proxy | Correct algorithm under concurrency; per-user limits. |
| [ ] | In-Memory File System | 🔴 | FileSystem, Directory, File, Path | Composite, Iterator | `mkdir -p`, `ls`, move; path parsing. |
| [ ] | Version Control (Git-like) | 🔴 | Repository, Commit, Branch, Blob/Tree, Diff | Memento, Command, Composite | Commit graph; branching and merging; snapshots. |
| [ ] | Task Scheduler ✅ | 🔴 | Scheduler, Job, Trigger (one-off/cron), Worker pool | Command, Strategy, Observer | Delayed/recurring jobs with a priority queue + thread pool. |

> ✅ links: Parking Lot, Elevator, Library, Rate Limiter, URL Shortener, LRU/LFU Cache, Movie Booking, Ride Sharing, Splitwise, Food Delivery, Vending Machine, ATM, Task Scheduler (Job Scheduler), Chat, Notification, Logging, Key-Value Store, Digital Wallet (Payment Wallet), Stock Exchange (Order Matching Engine) → all in [Java-dsa/LLD](Java-dsa/LLD/README.md). Parking Lot and Payment Management also exist in [Node/Design](Node/Design).

---

# Part 3 — Suggested study order

| Week | Focus | Do |
|---|---|---|
| 1 | OOP + principles | Every row of sections 1–2; write a tiny example for each SOLID principle. |
| 2 | UML + creational + structural | Sections 3–5; draw a class diagram for Parking Lot. |
| 3 | Behavioral + framework | Section 6–7; then all 🟢 problems with the 4-stage flow. |
| 4–5 | State-heavy and service designs | 🟡 problems: State Machines first (ATM, Vending, Elevator), then Payments and Booking. |
| 6–7 | Full systems | 🔴 problems; time-box 45 min, then compare with a reference and note what you missed. |
| Ongoing | Mock interviews | Re-do 3 problems a week out loud, scoring yourself per stage (requirements · entities · class design · code) out of 10. |
