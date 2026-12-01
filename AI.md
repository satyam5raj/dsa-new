# Artificial Intelligence Algorithms & Patterns — the complete roadmap

AI is a much bigger field than Machine Learning. ML is **one way** to build intelligent systems. AI also includes search, reasoning, planning, knowledge representation, constraint solving, optimisation, agents, symbolic systems and modern generative AI.

This is the third roadmap after [dsa.md](dsa.md) and [ml-algo.md](ml-algo.md). The goal is an **AI algorithm map**: what each algorithm does, which problem it solves, how the families connect, and what to learn first.

As with DSA and ML, **you don't memorise hundreds of algorithms. You learn the patterns, recognise which one a problem needs, and combine them.**

| Real problem | Pattern(s) |
|---|---|
| Shortest route for a delivery van | Informed Search (A\*) |
| Solve a Sudoku / build a timetable | Constraint Satisfaction |
| Play chess or Go | Adversarial Search (Alpha-Beta, MCTS) |
| Decide if a config/rule set is consistent | Logical Reasoning (SAT/SMT) |
| Diagnose a fault from uncertain symptoms | Probabilistic Reasoning (Bayesian Networks) |
| Track a moving robot from noisy sensors | Kalman / Particle Filter |
| Sequence warehouse tasks to reach a goal | Planning (STRIPS/PDDL, HTN) |
| Tune 20 parameters of a black-box simulator | Evolutionary Algorithms (CMA-ES) |
| Answer questions over company documents | LLMs + RAG |
| Automate a multi-step workflow with tools | AI Agents (ReAct, Planner-Executor) |
| Learn a control policy by trial and error | ★ MDPs + Reinforcement Learning |
| Stop an agent leaking data via a poisoned web page | AI Security (prompt injection defence) |

> **Legend:** ★ marks an item I added because it was missing from the original list and is worth knowing (interviews or real projects).

---

## Contents

1. [The AI landscape](#1-the-ai-landscape)
2. [Core pattern families (1–23)](#2-core-pattern-families)
3. [Additional pattern families (24–28) ★](#3-additional-pattern-families-)
4. [Specialised fields beyond the ML roadmap](#4-specialised-fields-beyond-the-ml-roadmap)
5. [Recommended learning sequence](#5-recommended-learning-sequence)
6. [How to recognise which pattern to use](#6-how-to-recognise-which-pattern-to-use)
7. [How DSA, ML and AI fit together](#7-how-dsa-ml-and-ai-fit-together)
8. [What to prioritise](#8-what-to-prioritise)
9. [Three projects that connect everything](#9-three-projects-that-connect-everything)
10. [Where to practise in this repo](#10-where-to-practise-in-this-repo)
11. [Progress checklist](#11-progress-checklist)

---

## 1. The AI landscape

**Artificial Intelligence:** systems that perceive, reason, learn, plan and act.

| Area | Representative algorithms | Core question |
|---|---|---|
| **Search & Planning** | BFS, A\*, Minimax, STRIPS | Which sequence of states/actions reaches the goal? |
| **Knowledge & Reasoning** | Logic, resolution, Bayesian networks | What follows from what I know? |
| **Optimisation** | Genetic algorithms, CSP, local search | Which configuration is best or valid? |
| **Machine Learning** | Regression, trees, neural nets | What patterns are in the data? |
| **Deep Learning** | CNN, RNN, Transformers | Can I learn the features too? |
| **Generative AI** | LLMs, diffusion, GANs | Can I create new content? |
| **Intelligent Agents** | Tools, memory, planning, multi-agent | Can the system act towards a goal? |
| **Robotics & Perception** | SLAM, localisation, control | Where am I and how do I move? |

Two historic traditions run through all of this:

| Symbolic AI ("GOFAI") | Statistical / Connectionist AI |
|---|---|
| Hand-written knowledge, rules, logic | Knowledge learned from data |
| Explainable, exact, brittle | Robust, approximate, opaque |
| Search, CSP, planning, theorem proving | ML, deep learning, LLMs |

Modern systems combine both: an LLM agent (connectionist) calls a SQL engine, a solver or a planner (symbolic). See Pattern 20 (Neuro-Symbolic AI).

ML and Deep Learning overlap with [ml-algo.md](ml-algo.md). Here they appear as parts of the wider AI ecosystem.

---

## 2. Core pattern families

### Pattern 1 — Uninformed (Blind) Search

Searching for a solution without knowing how close a state is to the goal. Everything starts with **problem formulation**: states, initial state, actions, transition model, goal test, path cost.

| Algorithm | What it does | Complete? | Optimal? | Time / Space |
|---|---|---|---|---|
| Breadth-First Search (BFS) | Explores level by level (FIFO queue) | Yes | Yes (unit costs) | O(b^d) / O(b^d) |
| Depth-First Search (DFS) | Goes deep before backtracking (stack) | No (infinite paths) | No | O(b^m) / O(bm) |
| Uniform Cost Search (UCS) | Expands the lowest path cost g(n) (priority queue) | Yes | Yes | ≈ O(b^(1+C\*/ε)) |
| Depth-Limited Search | DFS with a depth cutoff L | No | No | O(b^L) / O(bL) |
| Iterative Deepening DFS (IDDFS) | DFS with L = 0, 1, 2, … | Yes | Yes (unit costs) | O(b^d) / O(bd) |
| Bidirectional Search | Searches from start and goal, meets in the middle | Yes | Yes (with BFS/UCS) | O(b^(d/2)) |
| Tree Search | Doesn't remember visited states (may repeat) | — | — | — |
| Graph Search | Keeps an explored set; never re-expands a state | — | — | — |

*b = branching factor, d = depth of shallowest goal, m = max depth, C\* = optimal cost.*

★ **UCS is Dijkstra's algorithm** stopped at the goal. IDDFS gets BFS's optimality with DFS's memory, which is why it's the default blind search for big spaces.

Applications: pathfinding, maze solving, state-space exploration, puzzle solving (8-puzzle, water jugs, missionaries and cannibals).

---

### Pattern 2 — Informed (Heuristic) Search and Local Search

A heuristic h(n) estimates the cost from n to the goal and guides the search.

#### A. Best-first family (keeps a frontier, finds paths)

| Algorithm | What it does |
|---|---|
| Best-First Search | Expands the most promising frontier node by an evaluation f(n) |
| Greedy Best-First Search | f(n) = h(n): goes for whatever looks closest (fast, not optimal) |
| A\* Search | f(n) = g(n) + h(n): optimal if h is admissible (tree) / consistent (graph) |
| Weighted A\* | f = g + w·h (w > 1): faster, cost within factor w of optimal |
| IDA\* | Iterative deepening on f-cost; memory O(d) |
| RBFS | Recursive Best-First Search: linear memory, remembers best alternative |
| SMA\* | Simplified Memory-Bounded A\*: drops worst nodes when memory is full |
| Beam Search | Keeps only the k best candidates per level (incomplete, used in NLP decoding) |
| ★ Admissible / consistent heuristics | h never overestimates / h(n) ≤ c(n,n') + h(n'): the A\* guarantees |
| ★ Heuristic design | Relaxed problems, pattern databases, Manhattan/Euclidean/octile distance |
| ★ Jump Point Search | A\* speed-up for uniform-cost grids (games) |
| ★ Anytime A\* / ARA\* | Returns a quick solution, then improves it as time allows |

#### B. Local search (keeps one or a few states, finds a good configuration)

| Algorithm | What it does |
|---|---|
| Hill Climbing | Moves to the best neighbour; stops at local optima, ridges, plateaus |
| ★ Stochastic / First-Choice Hill Climbing | Picks a random or first improving neighbour |
| ★ Random-Restart Hill Climbing | Restarts from random states; surprisingly strong |
| Simulated Annealing | Accepts worse moves with probability e^(−Δ/T); T cools over time |
| Tabu Search | Bans recently visited solutions to escape cycles and local optima |
| ★ Local Beam Search | k states in parallel, sharing the best successors |
| ★ Large Neighbourhood Search (LNS) | Destroys and repairs part of a solution (scheduling, routing) |

Applications: navigation, route optimisation, game AI pathfinding, scheduling, search in large solution spaces (TSP, VRP).

---

### Pattern 3 — Adversarial Search and Game Theory

For multiple agents with competing objectives.

| Algorithm | What it does |
|---|---|
| Minimax | Maximises your worst-case outcome against an optimal opponent |
| Negamax | Minimax using max(a, b) = −min(−a, −b); one code path |
| Alpha-Beta Pruning | Skips branches that can't change the decision; best case O(b^(d/2)) |
| ★ Move Ordering (killer moves, history heuristic, iterative deepening) | Makes alpha-beta prune far more |
| Principal Variation Search (NegaScout) | Null-window searches assuming the first move is best |
| Quiescence Search | Extends "noisy" positions (captures) to avoid the horizon effect |
| Transposition Tables | Hash table (★ Zobrist hashing) of already evaluated positions |
| Expectimax | Chance nodes average over outcomes (dice, card draws) |
| Monte Carlo Tree Search (MCTS) | Select → Expand → Simulate → Backpropagate |
| UCT | UCB1 applied to trees: balances exploration and exploitation in MCTS |
| Proof-Number Search | Searches for forced wins/losses |
| ★ AlphaZero-style search | MCTS guided by a policy/value neural network trained by self-play |
| ★ Nash Equilibrium | No player gains by changing strategy alone |
| ★ Zero-sum vs general-sum, normal vs extensive form | Basic game-theory vocabulary |
| ★ Counterfactual Regret Minimisation (CFR) | Solves imperfect-information games (poker) |

Applications: chess, Go, checkers, poker, strategic games, competitive decision-making, auctions and pricing.

---

### Pattern 4 — Constraint Satisfaction Problems (CSP)

A problem defined by **variables**, **domains** and **constraints**. You want an assignment that satisfies every constraint (or the best one, for optimisation).

| Algorithm / Technique | What it does |
|---|---|
| Backtracking Search | Assigns variables one at a time; undoes on a violation |
| Forward Checking | After each assignment, removes inconsistent values from neighbours |
| Constraint Propagation | Repeatedly shrinks domains using constraints |
| Node Consistency | Every value satisfies the variable's unary constraints |
| Arc Consistency (AC-3) | Every value has a compatible value in each neighbour; O(ed³) |
| ★ Path / k-Consistency | Stronger consistency over 3+ variables |
| MRV (Minimum Remaining Values) | Pick the variable with the fewest legal values ("fail first") |
| Degree Heuristic | Tie-break: pick the variable in the most constraints |
| Least Constraining Value | Try the value that rules out the fewest neighbour options |
| ★ Conflict-Directed Backjumping | Jumps back to the variable that caused the conflict |
| Min-Conflicts | Local search: repair the variable with the most conflicts (n-queens in ~linear time) |
| Branch and Bound | Prunes partial solutions whose bound can't beat the best so far |
| Dancing Links (Algorithm X) | Efficient exact cover (Sudoku, pentominoes) |
| ★ Integer Linear Programming (ILP/MILP) | Linear objective + integer constraints (Gurobi, CBC, HiGHS) |
| ★ Constraint Programming solvers | OR-Tools CP-SAT, MiniZinc: the practical tools |

Applications: Sudoku, map colouring, timetabling, shift scheduling, resource allocation, product configuration.

---

### Pattern 5 — Knowledge Representation

Representing facts, objects, relationships and concepts so a machine can reason about them.

| Pattern | What it does |
|---|---|
| Propositional Logic | True/false statements joined by ∧ ∨ ¬ → ↔ |
| First-Order (Predicate) Logic | Objects, predicates, functions, quantifiers ∀ ∃ |
| Description Logic | Concepts, roles and hierarchies; the logic behind OWL |
| Semantic Networks | Concepts as nodes, relations as labelled edges |
| Frames | Objects with slots, default values and inheritance |
| Production Rules | IF condition THEN action |
| Conceptual Graphs | Graph-based logic representation |
| Knowledge Graphs | Entities + typed relationships at scale (subject–predicate–object) |
| Ontologies | Formal definitions of concepts and their relationships |
| ★ RDF / OWL / SPARQL | The standard stack for ontologies and querying them |
| ★ Property graphs (Neo4j, Cypher) | The practical knowledge-graph database |
| Event Calculus | Events and their effects over time |
| ★ Situation Calculus | States as situations produced by actions |
| Temporal Logic (LTL / CTL) | Truths over time: "always", "eventually", "until" |

*Predicate logic is usually just another name for first-order logic.*

---

### Pattern 6 — Logical Reasoning and Inference

Deriving new conclusions from existing knowledge.

| Algorithm / Pattern | What it does |
|---|---|
| Modus Ponens | P → Q and P, therefore Q |
| Modus Tollens | P → Q and ¬Q, therefore ¬P |
| Natural Deduction | Formal proof using introduction/elimination rules |
| Resolution | Refutation-complete proof: add ¬goal to the clauses, derive the empty clause |
| ★ CNF conversion | The clause form that resolution and SAT solvers need |
| Unification | Finds substitutions that make two expressions identical |
| Forward Chaining | Data-driven: fire rules from known facts until nothing new appears |
| Backward Chaining | Goal-driven: work back from the query (Prolog) |
| ★ Rete Algorithm | Efficient pattern matching for forward-chaining rule engines (Drools) |
| ★ Prolog / Datalog | Logic programming languages (Datalog is used in program analysis and policy engines) |
| SAT Solving | Is there an assignment that makes a Boolean formula true? (NP-complete) |
| DPLL | Backtracking + unit propagation + pure literal elimination |
| CDCL | Conflict-Driven Clause Learning; the basis of modern SAT solvers |
| SMT Solving | SAT plus theories: integers, arrays, bit-vectors (Z3, cvc5) |
| ★ Answer Set Programming | Declarative combinatorial search (clingo) |
| ★ Non-monotonic / Default Reasoning | Conclusions that new facts can withdraw ("birds fly … except penguins") |
| ★ Abductive Reasoning | Inference to the best explanation (diagnosis) |
| Theorem Proving | Automated (Vampire, E) and interactive (Lean, Coq/Rocq, Isabelle) |

Applications: expert systems, theorem proving, rule engines, formal verification, configuration and validation, access-policy evaluation.

---

### Pattern 7 — Probabilistic Reasoning

When information is uncertain or incomplete.

| Algorithm / Pattern | What it does |
|---|---|
| Bayesian Inference | P(H\|E) ∝ P(E\|H)·P(H): updates beliefs with evidence |
| Bayesian (Belief) Networks | DAG of conditional dependencies; compact joint distribution |
| ★ d-separation | Reads conditional independence from the graph |
| Markov Networks (MRFs) | Undirected graphical models with potentials |
| ★ Factor Graphs | Unified bipartite representation used by belief propagation |
| Hidden Markov Models | Hidden states emitting observations |
| ★ Forward / Forward-Backward | HMM filtering and smoothing |
| ★ Viterbi | Most likely hidden state sequence (dynamic programming) |
| ★ Baum-Welch | Learns HMM parameters (EM) |
| ★ Dynamic Bayesian Networks | Bayesian networks unrolled over time (HMMs and Kalman filters are special cases) |
| Kalman Filter | Optimal state estimation for linear-Gaussian systems (predict → update) |
| Extended Kalman Filter | Linearises nonlinear dynamics with Jacobians |
| Unscented Kalman Filter | Propagates sigma points; better for strong nonlinearity |
| Particle Filter | Represents beliefs with weighted samples (any distribution) |
| Variable Elimination | Exact inference by summing out variables in a good order |
| ★ Junction Tree | Exact inference by clustering into a tree |
| Belief Propagation | Message passing (exact on trees, "loopy" approximate otherwise) |
| ★ Rejection Sampling / Likelihood Weighting | Simple approximate inference in Bayesian networks |
| Monte Carlo Inference | Estimates by random sampling |
| Gibbs Sampling | MCMC: resample each variable given the others |
| Metropolis-Hastings | MCMC with proposal + accept/reject |
| ★ Variational Inference | Turns inference into optimisation (approximate the posterior with a simpler q) |

---

### Pattern 8 — Planning

Deciding which sequence of actions achieves a goal.

| Algorithm / Pattern | What it does |
|---|---|
| Classical Planning | Fully observable, deterministic, static world |
| STRIPS | Actions with preconditions, add-list and delete-list |
| ★ PDDL | The standard planning language (domain file + problem file) |
| Forward (Progression) State-Space Planning | Searches forward from the initial state |
| Backward (Regression) State-Space Planning | Searches back from the goal through relevant actions |
| ★ Relaxed-plan heuristics (h_add, h_max, FF) | Ignore delete lists to estimate distance; what makes forward planning fast |
| Partial-Order Planning | Commits to an order only where needed |
| GraphPlan | Builds a layered planning graph with mutex relations |
| SATPlan | Encodes "plan of length k" as SAT |
| Hierarchical Task Network (HTN) | Decomposes abstract tasks into methods/subtasks |
| Conditional (Contingency) Planning | Branches on observations |
| Temporal Planning | Actions with durations and concurrency |
| Multi-Agent Planning | Coordinated plans across agents |
| Task and Motion Planning (TAMP) | Symbolic task plan + geometric motion feasibility |
| ★ MDP Planning (Value / Policy Iteration) | Planning with probabilistic outcomes; see Pattern 24 |
| ★ POMDP Planning | Planning over belief states when the world is partially observable |
| ★ GOAP (Goal-Oriented Action Planning) | Lightweight STRIPS-style planning used in game AI |
| ★ LLM-based planning | LLM proposes plans; best with a validator or classical planner (LLM+P) |

Applications: autonomous agents, robotics, logistics, workflow automation, intelligent scheduling.

---

### Pattern 9 — Evolutionary Algorithms

Inspired by natural selection: a **population** of candidate solutions evolves through selection, variation and survival.

| Algorithm | What it does |
|---|---|
| Genetic Algorithm (GA) | Evolves encoded solutions (bit strings, permutations) |
| ★ Operators | Selection (tournament, roulette, rank), crossover (one-point, uniform, OX/PMX), mutation, elitism |
| Genetic Programming (GP) | Evolves programs/expression trees (symbolic regression) |
| Evolution Strategies (ES) | Real-valued vectors with mutation + selection, (μ, λ) / (μ + λ) |
| Differential Evolution (DE) | Mutation by scaled differences between population vectors |
| CMA-ES | Adapts a full covariance matrix; the go-to black-box continuous optimiser |
| Neuroevolution (★ NEAT) | Evolves network weights and/or topology |
| Multi-objective EAs | Find a Pareto front instead of a single best |
| NSGA-II | Non-dominated sorting + crowding distance |
| SPEA2 | Strength Pareto with an external archive |
| ★ Quality-Diversity (MAP-Elites, Novelty Search) | Find many diverse high-performing solutions |
| ★ Memetic Algorithms | GA + local search on each individual |

---

### Pattern 10 — Swarm Intelligence

Simple agents following local rules that together produce intelligent search.

| Algorithm | What it does |
|---|---|
| Particle Swarm Optimisation (PSO) | Particles move towards personal-best and global-best positions |
| Ant Colony Optimisation (ACO) | Pheromone trails reinforce good paths (TSP, routing) |
| Artificial Bee Colony | Employed, onlooker and scout bees explore food sources |
| Firefly Algorithm | Dimmer fireflies move towards brighter (better) ones |
| Grey Wolf Optimiser | Alpha/beta/delta wolves lead the search |
| Cuckoo Search | Lévy flights + replacing poor nests |
| Whale Optimisation Algorithm | Spiral "bubble-net" updates around the best |
| Bat Algorithm | Echolocation-inspired frequency/loudness updates |
| Artificial Fish Swarm | Preying, swarming and following behaviours |
| ★ Boids | Separation, alignment, cohesion: flocking simulation |

> ★ **Caveat:** PSO and ACO are well established. Many newer metaphor-based algorithms (wolves, whales, bats …) have been criticised as minor variations of existing methods. Learn PSO and ACO properly; treat the rest as optional.

---

### Pattern 11 — Multi-Agent Systems

Multiple intelligent agents interacting to solve problems.

| Pattern | What it does |
|---|---|
| Cooperative Agents | Shared objective |
| Competitive Agents | Conflicting objectives |
| Distributed Problem Solving | Problem split across agents |
| ★ BDI Architecture | Beliefs–Desires–Intentions agent model |
| Contract Net Protocol | Manager announces a task, contractors bid, manager awards |
| Auction-Based Coordination | Task allocation through bidding |
| ★ Mechanism Design / VCG auctions | Designing rules so truthful behaviour is optimal |
| Consensus Algorithms | Reaching agreement (★ Paxos, Raft, Byzantine fault tolerance) |
| Agent Communication Protocols | FIPA-ACL, KQML (classical); ★ MCP, A2A (LLM agents) |
| Multi-Agent Reinforcement Learning | Policies learned together; the environment is non-stationary |
| Independent Q-Learning | Each agent learns separately, treating others as part of the environment |
| Centralised Training, Decentralised Execution (CTDE) | Shared info in training, local policies at run time |
| QMIX | Monotonic mixing of per-agent Q-values |
| MADDPG | Multi-agent actor-critic with centralised critics |
| ★ MAPPO | Multi-agent PPO; a strong simple baseline |
| ★ Emergent Communication / Self-Play | Agents invent protocols / improve by playing themselves |

---

### Pattern 12 — Natural Language Processing (NLP)

Understanding and generating human language.

| Algorithm / Pattern | What it does |
|---|---|
| Tokenisation | Splits text into tokens |
| Sentence Segmentation | Splits text into sentences |
| Stemming (Porter) | Chops words to stems |
| Lemmatisation | Maps words to dictionary forms |
| ★ Edit Distance (Levenshtein) | Spelling correction and fuzzy matching (DP) |
| Bag of Words | Word counts |
| TF-IDF | Term frequency × inverse document frequency |
| N-gram Language Models | Predict the next token from n−1 previous ones (★ smoothing: Laplace, Kneser-Ney) |
| Word2Vec | Skip-gram / CBOW embeddings |
| GloVe | Embeddings from global co-occurrence |
| FastText | Subword (character n-gram) embeddings |
| Hidden Markov Models | Classical sequence labelling |
| Conditional Random Fields | Discriminative structured sequence labelling |
| Part-of-Speech Tagging | Grammatical roles |
| Named Entity Recognition | People, places, organisations … |
| Dependency Parsing | Head–dependent relations |
| Constituency Parsing | Phrase-structure trees (★ CKY algorithm) |
| Topic Modelling / LDA | Probabilistic topics |
| Sentiment Analysis | Polarity / emotion |
| Text Classification | Categorises documents |
| Semantic Similarity | Meaning similarity (★ sentence embeddings + cosine) |
| Coreference Resolution | "She", "the CEO", "Ana" → same entity |
| ★ Entity Linking | Maps a mention to a knowledge-base entry |
| ★ Relation Extraction | (entity, relation, entity) triples |
| Information Extraction | Structured data from text |
| Machine Translation | ★ Seq2seq → Transformer → LLM |
| Text Summarisation | Extractive vs abstractive |
| Question Answering | Extractive, open-domain, generative |

---

### Pattern 13 — Deep Learning Architectures

#### A. Neural network fundamentals

| Pattern | What it does |
|---|---|
| Perceptron | Single linear threshold unit |
| Feedforward Network / MLP | Stacked layers with nonlinearities (universal approximator) |
| ★ Backpropagation | Chain rule through the computation graph |
| Residual Network | Skip connections make very deep nets trainable |
| Dense Network | Each layer receives all previous feature maps |
| Siamese Network | Twin networks with shared weights compare two inputs |
| Triplet Network | Anchor/positive/negative: learns relative similarity |
| Autoencoder | Compress to a bottleneck and reconstruct |
| Denoising Autoencoder | Reconstructs clean inputs from corrupted ones |
| Variational Autoencoder | Probabilistic latent space (reparameterisation trick) |
| ★ Normalisation | BatchNorm, LayerNorm, ★ RMSNorm (LLMs) |
| ★ Graph Neural Networks | GCN, GraphSAGE, GAT: message passing on graphs |

#### B. Convolutional neural networks

| Architecture | What it does |
|---|---|
| LeNet | Early digit-recognition CNN |
| AlexNet | Deep CNN + ReLU + GPUs (2012 breakthrough) |
| VGG | Stacks of 3×3 convolutions |
| Inception | Parallel multi-scale convolutions |
| ResNet | Residual learning |
| DenseNet | Dense feature connectivity |
| MobileNet | Depthwise-separable convs for mobile |
| EfficientNet | Compound scaling of depth/width/resolution |
| ★ ConvNeXt | CNN modernised with Transformer-era design choices |
| U-Net | Encoder–decoder with skips for segmentation (also the diffusion backbone) |
| Feature Pyramid Network | Multi-scale features for detection |
| Faster R-CNN | Two-stage detection (region proposals + classification) |
| Mask R-CNN | Faster R-CNN + instance masks |
| YOLO | One-stage real-time detection |
| SSD | Single-shot multi-scale detection |

#### C. Sequence and attention architectures

| Architecture | What it does |
|---|---|
| RNN | Hidden state carried across time steps |
| LSTM | Gates control memory: long-term dependencies |
| GRU | Simpler gated RNN |
| Bidirectional RNN | Reads both directions |
| Encoder-Decoder (Seq2seq) | Maps one sequence to another |
| Attention Mechanism | Weighted focus on relevant inputs |
| Bahdanau Attention | Additive attention |
| Luong Attention | Multiplicative (dot-product) attention |
| Self-Attention | Tokens attend to tokens in the same sequence |
| Cross-Attention | Queries from one sequence, keys/values from another |
| Multi-Head Attention | Several attention subspaces in parallel |

#### D. Transformer family

| Architecture | What it does |
|---|---|
| Transformer Encoder | Bidirectional contextual representations |
| Transformer Decoder | Causal (masked) autoregressive generation |
| Encoder-Decoder Transformer | Seq2seq (original 2017 Transformer, T5) |
| BERT | Encoder, masked language modelling |
| RoBERTa | BERT trained better (more data, no NSP) |
| DeBERTa | Disentangled content/position attention |
| GPT | Decoder-only autoregressive LM |
| T5 | Every task as text-to-text |
| Llama | Open decoder-only LLM family |
| ★ MQA / GQA | Shared key/value heads: smaller KV cache, faster inference |
| ★ SwiGLU, RoPE, RMSNorm | Standard building blocks in modern LLMs |
| Mixture of Experts (MoE) | A router sends each token to a few expert FFNs |
| Vision Transformer (ViT) | Image patches as tokens |
| Swin Transformer | Hierarchical shifted-window vision Transformer |
| Perceiver | Latent bottleneck attention for any modality |
| State Space Models (S4) | Linear-time long-sequence modelling |
| Mamba | Selective (input-dependent) state space model |
| ★ Hybrid SSM–Attention models | Interleave Mamba-style and attention layers |

---

### Pattern 14 — Generative AI

Creating new content: text, images, audio, video, code.

| Algorithm / Pattern | What it does |
|---|---|
| Autoregressive Generation | Generates the next token given previous ones |
| GAN | Generator vs discriminator minimax game |
| Conditional GAN | Generation conditioned on a label/input |
| Wasserstein GAN | Earth-mover distance for more stable training |
| ★ StyleGAN | Style-based generator, high-quality faces |
| Variational Autoencoder | Sample from a learned latent space |
| ★ VQ-VAE | Discrete latent codes: the tokenisers behind image/audio token models |
| Normalising Flows | Invertible transforms with exact likelihood |
| Diffusion Models | Learn to reverse a gradual noising process |
| DDPM | Denoising Diffusion Probabilistic Models |
| DDIM | Deterministic, faster diffusion sampling |
| Score-Based Generation | Learn ∇ log p(x); SDE view of diffusion |
| ★ Classifier-Free Guidance | Trades diversity for prompt adherence |
| Latent Diffusion | Diffusion in a compressed VAE latent space |
| Stable Diffusion | Open latent-diffusion model family |
| ★ Diffusion Transformers (DiT) | Transformer backbone instead of U-Net |
| Flow Matching / ★ Rectified Flow | Learn a velocity field from noise to data (straighter paths, fewer steps) |
| ★ Consistency Models / Distillation | One- or few-step generation |
| Autoregressive Image Generation | Images as token sequences |
| Video Diffusion | Spatio-temporal generation |
| Audio Diffusion | Waveform/spectrogram generation |
| Neural Codec Language Models | LMs over compressed audio tokens (EnCodec-style) |

---

### Pattern 15 — Large Language Models (LLMs)

Modern AI engineering is built largely on LLMs, so this gets its own family.

#### A. Tokenisation and representation

| Pattern | What it does |
|---|---|
| Byte Pair Encoding (BPE) | Merges the most frequent pairs (GPT family) |
| Byte-level BPE | BPE over bytes: no unknown tokens |
| WordPiece | Likelihood-based merges (BERT) |
| Unigram Tokenisation | Prunes a large vocabulary by likelihood |
| SentencePiece | Language-agnostic library (BPE/Unigram on raw text) |
| Character Tokenisation | One token per character |
| Positional Embeddings | Absolute learned/sinusoidal positions |
| Rotary Positional Embeddings (RoPE) | Rotates Q/K by position; relative and extendable |
| ALiBi | Linear distance bias on attention scores |
| ★ Context Extension (YaRN, NTK scaling) | Stretches RoPE to longer contexts |
| Word / Contextual / Sentence Embeddings | Static vectors → per-token context → per-text vectors |
| Instruction Embeddings | Embeddings conditioned on a task instruction |

#### B. Training patterns

| Pattern | What it does |
|---|---|
| Pretraining | Self-supervised learning on huge corpora |
| Causal Language Modelling | Predict the next token |
| Masked Language Modelling | Predict masked tokens |
| ★ Scaling Laws / Chinchilla | Balancing parameters, data and compute |
| Transfer Learning / Domain Adaptation | Reuse and specialise pretrained knowledge |
| Supervised Fine-Tuning (SFT) / Instruction Tuning | Learn to follow instructions from examples |
| PEFT | Parameter-efficient fine-tuning (umbrella term) |
| LoRA | Train low-rank update matrices ΔW = BA |
| QLoRA | LoRA on a 4-bit quantised base model |
| Prefix / Prompt / Adapter Tuning | Learned virtual tokens / soft prompts / small adapter layers |
| RLHF | Reward model from human preferences + PPO |
| ★ RLAIF / Constitutional AI | AI feedback guided by written principles |
| DPO | Optimise preferences directly; no reward model or RL loop |
| ORPO | SFT + odds-ratio preference loss in one stage |
| KTO | Preference learning from binary good/bad labels |
| ★ GRPO / RL from Verifiable Rewards | RL on checkable tasks (maths, code): the "reasoning model" recipe |
| ★ Synthetic Data / Rejection Sampling | Generate, filter, retrain |
| Knowledge Distillation | Teacher → smaller student |
| ★ Model Merging | Combine fine-tunes by weight averaging (task arithmetic, TIES) |

#### C. Inference patterns

| Pattern | What it does |
|---|---|
| Greedy Decoding | Always the most probable token |
| Beam Search | Keep the k best sequences (translation; rarely used for chat) |
| Temperature Sampling | Sharpen/flatten the distribution |
| Top-K Sampling | Sample from the k most likely tokens |
| Top-P / Nucleus Sampling | Sample from the smallest set with cumulative probability ≥ p |
| ★ Min-P Sampling | Keep tokens above a fraction of the top probability |
| Repetition Penalty | Down-weight already generated tokens |
| Contrastive Search | Balance likelihood with degeneration penalty |
| Constrained Decoding / Structured Output | Grammar/JSON-schema-guided token masking |
| Speculative Decoding | Small draft model proposes, large model verifies in one pass |
| ★ Prefill vs Decode | Compute-bound prompt processing vs memory-bound token generation |
| KV Caching | Reuse past keys/values instead of recomputing |
| Paged Attention | KV cache in pages (vLLM): little fragmentation |
| Prefix Caching | Reuse KV for shared prompt prefixes |
| Continuous Batching | Add/remove requests per decoding step |
| ★ Chunked Prefill | Splits long prompts so decoding isn't starved |
| FlashAttention | IO-aware exact attention (tiling, no N×N matrix in HBM) |
| Quantised Inference | INT8 / INT4 / FP8 (GPTQ, AWQ, GGUF) |
| Tensor / Pipeline Parallelism | Split a model across GPUs |
| Context Window Management | Truncation, summarisation, retrieval, ★ context engineering |

#### D. ★ Prompting patterns

| Pattern | What it does |
|---|---|
| Zero-shot / Few-shot | Instructions only / with examples |
| Chain-of-Thought | Reason step by step before answering |
| System Prompts and Roles | Persistent behaviour and constraints |
| Structured Prompts | Delimiters/XML tags, explicit output format |
| Prompt Chaining | Output of one call feeds the next |
| Self-Critique | Generate → critique → revise |

#### E. Retrieval-Augmented Generation (RAG)

| Pattern | What it does |
|---|---|
| Naive / Basic RAG | Embed query → retrieve top-k → stuff into prompt |
| Advanced RAG | Better pre-retrieval (query) and post-retrieval (context) steps |
| Modular RAG | Swappable retriever/reranker/generator components |
| ★ Chunking strategies | Fixed, recursive, semantic, document-structure-aware; overlap |
| ★ Contextual Retrieval | Prepend chunk-level context before embedding |
| Dense Retrieval | Embedding similarity (bi-encoder) |
| Sparse Retrieval / BM25 | Lexical matching (★ SPLADE: learned sparse) |
| Semantic Search | Retrieve by meaning |
| Hybrid Search | Dense + sparse together |
| Reciprocal Rank Fusion | Merge rankings by Σ 1/(k + rank) |
| ★ ANN Indexes | HNSW, IVF, product quantisation (pgvector, FAISS, Qdrant) |
| Metadata Filtering | Filter by tenant/date/type attributes |
| Query Rewriting / Expansion | Cleaner or alternative queries |
| Multi-Query Retrieval | Several query variants, merged results |
| HyDE | Embed a hypothetical answer instead of the question |
| Parent-Child Retrieval | Match small chunks, return their larger parent |
| Hierarchical Retrieval | Summary level → section level → chunk level |
| Reranking | Cross-encoder rescoring of top candidates (★ ColBERT: late interaction) |
| Contextual Compression | Trim retrieved context to the relevant parts |
| Corrective RAG | Grade retrieval; fall back (e.g. web search) when it's poor |
| Self-RAG | Model decides when to retrieve and critiques its own output |
| GraphRAG | Knowledge graph + community summaries for global questions |
| Multi-Hop RAG | Chained retrievals for multi-step questions |
| Agentic RAG | An agent decides what, when and where to retrieve |
| Adaptive RAG | Route by query complexity (no retrieval / single / multi-step) |
| Long-Context RAG | Retrieval combined with large context windows |

#### F. Evaluation

| Metric / Method | Measures |
|---|---|
| Perplexity | How well the LM predicts held-out text |
| Exact Match / F1 | Extractive QA correctness |
| BLEU / ROUGE | n-gram overlap (translation / summarisation) |
| BERTScore / Semantic Similarity | Embedding-based similarity |
| ★ pass@k | Code generation: any of k samples passes tests |
| Recall@K / Precision@K / MRR / NDCG | Retrieval quality |
| Faithfulness / Groundedness | Is the answer supported by the context? |
| Answer Relevance | Does it address the question? |
| Context Precision / Recall | Did retrieval bring the right chunks? (★ RAGAS) |
| Hallucination Detection | Unsupported or false claims |
| LLM-as-a-Judge | Model-graded rubrics (★ watch position/verbosity bias) |
| Pairwise Preference | A vs B comparisons (Elo-style) |
| Human Evaluation | Gold standard, expensive |
| Benchmark Evaluation | MMLU, GSM8K, HumanEval, SWE-bench … (★ beware contamination) |
| ★ Golden datasets + regression evals | Your own task-specific test set run on every change |

---

### Pattern 16 — AI Agent Architectures

An agent doesn't just generate text. It **observes** a task, **reasons**, **selects actions**, **uses tools**, **observes results** and **continues** towards a goal.

```
        ┌──────────── goal / user task ────────────┐
        ▼                                          │
   ┌─────────┐   think    ┌──────────┐  call   ┌───────┐
   │ Context │ ─────────► │   LLM    │ ──────► │ Tools │
   │ +memory │ ◄───────── │ (policy) │ ◄────── │  APIs │
   └─────────┘  observe   └──────────┘ result  └───────┘
        │                      │
        └── loop until done / budget / human approval
```

#### A. Agent reasoning patterns

| Pattern | What it does |
|---|---|
| Simple Reflex Agent | Condition → action rules |
| Model-Based Reflex Agent | Keeps an internal world state |
| Goal-Based Agent | Chooses actions that reach goals |
| Utility-Based Agent | Maximises a utility function |
| Learning Agent | Improves from experience |
| ReAct | Interleaves Thought → Action → Observation |
| Plan-and-Execute | Plan first, then execute steps (replan on failure) |
| ★ ReWOO | Plan all tool calls up front without intermediate observations (fewer tokens) |
| Reflection | Reviews and improves its own output |
| Reflexion | Verbal feedback stored as episodic memory for later attempts |
| Self-Consistency | Sample several reasoning paths, take the majority |
| Tree of Thoughts | Search (BFS/DFS) over reasoning branches |
| Graph of Thoughts | Reasoning steps as an arbitrary graph (merge, refine) |
| Least-to-Most Prompting | Solve simpler subproblems first |
| Decomposition | Break the task into subtasks |
| Self-Ask | Generate and answer follow-up questions |
| LATS | Language Agent Tree Search: MCTS over agent actions |
| Toolformer | Model learns when to call tools |
| Program-Aided LMs (PAL) | Write code to compute the answer |
| CodeAct | Code as the action space |
| ★ Reasoning models | Long internal chain of thought trained with RL |

#### B. Tool-calling patterns

| Pattern | Notes |
|---|---|
| Function Calling | Model emits structured calls against JSON schemas |
| API / Database / Retrieval Tools | Typed wrappers around external systems |
| Browser Automation / ★ Computer Use | Navigate UIs by DOM or screenshots |
| Code Execution / Shell / File System | Powerful: always sandboxed |
| ★ Model Context Protocol (MCP) | Standard protocol for exposing tools, resources and prompts to agents |
| Tool Selection / Routing | Choose among many tools (★ tool retrieval when there are hundreds) |
| Parallel vs Sequential Execution | Independent calls together; dependent calls in order |
| Tool Result Validation | Schema + sanity checks before trusting output |
| Tool Retry / Fallback Tools | Backoff, alternative providers |
| ★ Idempotent tools | Safe retries without double side effects |
| Human Approval Before Actions | Gate destructive or outward-facing actions |

#### C. Memory patterns

| Pattern | What it does |
|---|---|
| In-Context Memory | The current conversation window |
| Working Memory | Scratchpad for the active task |
| Episodic Memory | Past experiences and episodes |
| Semantic Memory | Facts about the world/user |
| Procedural Memory | How to do things (skills, prompts, code) |
| External Memory | Databases, files |
| Vector Memory | Semantic retrieval of memories |
| Summarisation Memory | Compress old context |
| Hierarchical Memory | Different levels/time scales (★ MemGPT-style paging) |
| Memory Consolidation | Merge, deduplicate, update, forget |

#### D. Workflow patterns

| Pattern | Shape |
|---|---|
| Sequential (Prompt Chain) | A → B → C |
| Parallel (Fan-out / Fan-in) | A → {B, C, D} → merge |
| Router | Classify input → specialised path |
| Supervisor-Worker / Orchestrator-Workers | Lead agent delegates subtasks |
| Hierarchical Agents | Supervisors of supervisors |
| Planner-Executor | Plan, then act |
| Generator-Critic / Evaluator-Optimizer | Produce → grade → revise loop |
| Human-in-the-Loop | Approval, correction, escalation points |
| Agent Handoffs | Transfer control + context to another agent |
| Blackboard Architecture | Agents read/write a shared workspace |
| Event-Driven Agents | Triggered by queue/webhook events |
| Stateful Workflows (graphs) | Explicit state machine (LangGraph-style) |
| Long-Running Agents | Hours/days of work across sessions |
| Checkpointing and Recovery | Resume after crashes (durable execution) |
| ★ Budgets and stop conditions | Max steps, tokens, cost and time |

> ★ Rule of thumb: **use the simplest workflow that works.** A deterministic chain beats an autonomous agent when the steps are known in advance.

#### E. Multi-agent communication

Message passing · shared memory · publish-subscribe · contract net · consensus · negotiation · task delegation · role-based agents · debate-based reasoning · collaborative planning · ★ Agent-to-Agent (A2A) protocol.

---

### Pattern 17 — Computer Vision

Understanding images and video.

| Task | What it does |
|---|---|
| Image Classification | One label per image |
| Object Detection | Boxes + labels (★ DETR: Transformer detection) |
| Object Tracking | Same object across frames (SORT, DeepSORT, ByteTrack) |
| Semantic Segmentation | Class per pixel |
| Instance Segmentation | Separate object instances |
| Panoptic Segmentation | Semantic + instance |
| Feature Detection / Matching | Keypoints and correspondences |
| Edge / Corner Detection | Boundaries / corners |
| Image Registration / Stitching | Align / combine images (homography) |
| Optical Flow | Per-pixel motion |
| Depth Estimation | Monocular or stereo depth |
| 3D Reconstruction | Structure from Motion, multi-view stereo, ★ NeRF, ★ Gaussian Splatting |
| Pose Estimation | Body/hand/object keypoints |
| Face Detection / Recognition | Locate / identify faces |
| OCR | Text from images (★ document AI / layout parsing) |
| Super-Resolution / Denoising / Inpainting | Image restoration |
| Visual Question Answering | Questions about images |
| Vision-Language Models | Joint image–text understanding |
| CLIP | Contrastive image–text embeddings (zero-shot classification) |
| SAM | Promptable "segment anything" |

**Traditional CV algorithms worth knowing:** convolution, Gaussian blur, median filtering, Sobel / Prewitt operators, Canny edge detection, Hough transform, Harris corners, FAST, SIFT, SURF, ORB, RANSAC, morphological operations, histogram equalisation, Otsu thresholding, watershed segmentation, ★ HOG + SVM (classic pedestrian detection), ★ camera calibration and epipolar geometry.

---

### Pattern 18 — Speech and Audio AI

| Task | What it does |
|---|---|
| Speech Recognition (ASR) | Speech → text (★ CTC, RNN-T, attention decoders) |
| Speech Synthesis (TTS) | Text → speech |
| Speaker Identification / Verification | Who is speaking? (x-vectors / embeddings) |
| Speaker Diarisation | Who spoke when |
| Voice Activity Detection | Is anyone speaking? |
| Keyword Spotting / Wake Word Detection | Detect specific phrases on-device |
| Speech Enhancement / Noise Suppression | Clean up audio |
| Source Separation | Split vocals, instruments and speakers |
| Audio Classification / Sound Event Detection | What sound, and when |
| Music Information Retrieval | Tempo, key, chords, similarity |
| Audio Captioning / Audio QA | Describe or answer questions about audio |
| Text-to-Audio Generation | Sound/music from text |
| Voice Conversion | Change voice identity, keep content |
| Speech Translation | Speech → other-language text/speech |
| Emotion Recognition | Vocal emotion |
| ★ Speech-to-Speech / Real-time Voice Agents | Low-latency conversational models |

**Key representations and models:** Fourier transform, STFT, Mel spectrogram, MFCC, WaveNet, Wav2Vec 2.0, HuBERT, Whisper, Conformer, Tacotron, FastSpeech, HiFi-GAN, Audio Spectrogram Transformer, neural audio codecs.

---

### Pattern 19 — Robotics and Autonomous Systems

Perception + reasoning + planning + physical action.

| Algorithm | What it does |
|---|---|
| Forward Kinematics | Joint angles → end-effector pose |
| Inverse Kinematics | Target pose → joint angles (analytic, Jacobian, optimisation) |
| Kalman / Extended Kalman Filtering | State estimation from noisy sensors |
| Particle Filter / Monte Carlo Localisation | "Where am I?" on a known map |
| SLAM | Simultaneous Localisation and Mapping (★ EKF-SLAM, FastSLAM, graph-based SLAM) |
| Visual SLAM / LiDAR SLAM | Camera-based (ORB-SLAM) / laser-based |
| ★ Occupancy Grid Mapping | Probabilistic grid map of free/occupied space |
| A\* / ★ Hybrid A\* Path Planning | Grid / kinematically feasible paths |
| D\* / D\* Lite | Fast replanning as the map changes |
| PRM | Probabilistic roadmap (multi-query) |
| RRT / RRT\* | Rapidly exploring random trees / asymptotically optimal variant |
| Potential Fields | Attractive goal + repulsive obstacles (local minima risk) |
| Motion Planning / Trajectory Optimisation | Smooth, feasible, low-cost trajectories |
| PID Control | Proportional–Integral–Derivative feedback |
| ★ LQR | Optimal linear-quadratic control |
| Model Predictive Control (MPC) | Optimise over a receding horizon |
| Pure Pursuit / Stanley Controller | Vehicle path tracking |
| Behaviour Trees | Modular, reactive robot/game behaviour |
| Grasp Planning | Choose stable grasps |
| Visual Servoing | Closed-loop control from camera feedback |
| ★ Imitation Learning / Behaviour Cloning | Learn policies from demonstrations |
| ★ Sim-to-Real / Domain Randomisation | Train in simulation, transfer to hardware |
| ★ Vision-Language-Action (VLA) models | Foundation models that output robot actions |

---

### Pattern 20 — Fuzzy Logic and Neuro-Symbolic AI

#### Fuzzy logic

| Pattern | What it does |
|---|---|
| Fuzzy Sets | Partial membership in [0, 1] |
| Membership Functions | Triangular, trapezoidal, Gaussian |
| Fuzzification | Crisp input → membership degrees |
| Fuzzy Inference | Apply IF-THEN rules (min/max operators) |
| Mamdani System | Fuzzy rule outputs (intuitive) |
| Sugeno (TSK) System | Function outputs (efficient, good for control) |
| Defuzzification | Fuzzy output → crisp value (centroid, mean of maxima) |
| ANFIS | Neural network tunes a fuzzy system |
| Fuzzy C-Means | Soft clustering (an ML technique that uses fuzzy membership) |

#### Neuro-symbolic AI

| Pattern | What it does |
|---|---|
| Neural-Symbolic Integration | Neural perception + symbolic reasoning |
| Differentiable Logic | Logic operators made trainable |
| Logic Tensor Networks | First-order logic grounded in tensors |
| Knowledge-Graph Embeddings | TransE, RotatE, ComplEx: entities/relations as vectors |
| Neural Theorem Proving | Learned proof search (★ LLMs + Lean) |
| Rule-Guided Learning | Logical constraints in the loss |
| Knowledge-Grounded Generation | Generation constrained by structured knowledge |
| ★ LLM + Solver / Tool pattern | LLM translates to code/SQL/SMT, a symbolic engine computes the answer |

---

### Pattern 21 — Explainable and Interpretable AI

| Technique | What it does |
|---|---|
| SHAP | Shapley-value feature contributions |
| LIME | Local surrogate around one prediction |
| Integrated Gradients | Path-integrated gradient attribution |
| Saliency Maps | Gradient of output w.r.t. input |
| Grad-CAM | Class-specific heatmaps for CNNs |
| Feature Ablation | Remove a feature, measure the impact |
| Permutation Importance | Shuffle a feature, measure the impact |
| Counterfactual Explanations | Smallest change that flips the prediction |
| Partial Dependence Plot | Average effect of a feature |
| Individual Conditional Expectation | Per-instance effect curves |
| Attention Visualisation | Inspect attention weights (★ not a faithful explanation by itself) |
| Concept Activation Vectors (TCAV) | Test human concepts inside a network |
| Surrogate Models | Simple model mimics a complex one |
| ★ Mechanistic Interpretability | Circuits, probing, activation patching, sparse autoencoders for features |

---

### Pattern 22 — AI Safety, Alignment and Security

Essential once AI systems touch users, tools, private data or external systems.

#### Alignment

Human feedback alignment · preference learning · reward modelling · RLHF · DPO · Constitutional AI · value alignment · instruction following · refusal training · safety fine-tuning · red teaming · behaviour evaluation · ★ scalable oversight · ★ reward hacking / specification gaming (what goes wrong).

#### Security

| Threat / Control | Notes |
|---|---|
| Prompt Injection (★ direct and indirect) | Instructions hidden in user input, web pages, documents, tool results |
| Jailbreak Detection | Attempts to bypass safety behaviour |
| Tool Permission Control / ★ Least Privilege | Agents get the minimum scopes they need |
| Sandboxed Code Execution | Containers/VMs, no ambient credentials |
| Input / Output Validation | Schemas, allow-lists, content filters |
| Data Leakage Prevention / Sensitive Info Detection | PII/secret detection and redaction |
| ★ Untrusted-data isolation (dual-LLM, CaMeL-style) | Privileged planner never reads untrusted content directly |
| Adversarial Training / Robustness | Resist crafted inputs |
| Model Extraction Defence | Rate limits, watermarking, monitoring |
| Membership Inference Defence | Differential privacy, regularisation |
| Data Poisoning Detection | Training and RAG-corpus integrity |
| Supply Chain Security | Model weights, pickles, dependencies, ★ MCP servers |
| Audit Logging | Who/what called which tool with which data |
| ★ OWASP Top 10 for LLM Applications | The standard checklist |

#### Reliable AI systems

Hallucination detection · grounded generation · citation verification · uncertainty estimation · confidence calibration · human-in-the-loop review · fail-safe execution · guardrails · policy enforcement · structured output validation.

---

### Pattern 23 — AI Infrastructure and Distributed Intelligence

Where AI meets large-scale software engineering and distributed systems.

| Pattern | What it does |
|---|---|
| Distributed Training | Train across GPUs/machines |
| Data Parallelism | Replicate the model, split batches |
| ★ ZeRO / FSDP | Shard optimiser state, gradients and parameters across data-parallel workers |
| Model Parallelism | Split the model |
| Tensor Parallelism | Split individual matrix multiplications |
| Pipeline Parallelism | Split layers into stages with micro-batches |
| ★ Sequence / Context Parallelism | Split long sequences across devices |
| Expert Parallelism | Distribute MoE experts |
| Federated Learning | Train without centralising raw data |
| Parameter Server | Central parameter store (older pattern) |
| Gradient Synchronisation / All-Reduce | Aggregate gradients (★ ring all-reduce, NCCL) |
| Checkpointing | Save/restore training state |
| ★ Activation (Gradient) Checkpointing | Recompute activations to save memory |
| Gradient Accumulation | Simulate larger batches |
| Mixed Precision Training | FP16/BF16 compute, FP32 master weights |
| Quantisation / Pruning / Distillation | Smaller, faster models |
| FlashAttention / Paged Attention | Efficient attention compute / KV memory |
| Continuous Batching / Prefix Caching / Speculative Decoding | Inference throughput and latency |
| ★ Disaggregated Prefill–Decode | Separate GPU pools for the two inference phases |
| ★ Multi-LoRA Serving | Many adapters on one base model |
| ★ LLM Gateways | Routing, fallbacks, rate limits, caching, cost tracking across providers |
| ★ Semantic Caching | Reuse answers for semantically similar queries |

---

## 3. Additional pattern families ★

These were missing from the original list and are core AI topics.

### Pattern 24 ★ — Decision-Making Under Uncertainty: MDPs and Reinforcement Learning

The bridge between search/planning and learning. Classical AI courses (Russell & Norvig, Berkeley CS188) teach this alongside search.

| Algorithm / Concept | What it does |
|---|---|
| Markov Decision Process (MDP) | States, actions, transition probabilities, rewards, discount γ |
| Bellman Equations | Recursive definition of value V(s) and Q(s, a) |
| Value Iteration | Repeated Bellman optimality updates (dynamic programming) |
| Policy Iteration | Evaluate the policy → improve it greedily → repeat |
| POMDP | Partially observable MDP; plan over belief states |
| Multi-Armed Bandits | ε-greedy, UCB1, Thompson Sampling |
| Monte Carlo Methods | Learn from complete episodes |
| Temporal-Difference Learning (TD(0), TD(λ)) | Bootstrap from the next estimate |
| Q-Learning | Off-policy TD control |
| SARSA | On-policy TD control |
| Deep Q-Network (DQN) | Q-learning + neural net + replay buffer + target network |
| Policy Gradients (REINFORCE) | Directly optimise the policy |
| Actor-Critic (A2C/A3C) | Policy (actor) + value baseline (critic) |
| PPO | Clipped policy updates: the workhorse (also used in RLHF) |
| SAC / TD3 | Continuous control |
| Model-Based RL (Dyna, MuZero) | Learn a world model and plan with it |
| Inverse RL / Imitation Learning | Learn rewards / policies from demonstrations |
| Offline RL | Learn from logged data without exploring |

### Pattern 25 ★ — Game AI (non-learning)

What ships in most real games and simulations.

| Pattern | What it does |
|---|---|
| Finite State Machines | States + transitions (patrol → chase → attack) |
| Behaviour Trees | Composable selector/sequence/decorator nodes |
| Utility AI | Score each action, pick the highest |
| GOAP | Planning-based NPC behaviour |
| Navigation Meshes + A\* | Pathfinding on walkable polygons |
| Steering Behaviours | Seek, flee, arrive, wander, flocking |
| Procedural Content Generation | Noise (Perlin), grammars, ★ Wave Function Collapse |

### Pattern 26 ★ — Causal Reasoning

| Concept | What it does |
|---|---|
| Structural Causal Models | Variables + causal mechanisms |
| Causal DAGs | Graph of cause → effect |
| do-calculus / Interventions | P(Y \| do(X)) vs P(Y \| X) |
| Backdoor / Frontdoor Criteria | Which variables to adjust for |
| Counterfactuals | "What would have happened if …?" |
| Causal Discovery (PC, GES, NOTEARS) | Learn the graph from data |

The ML side (uplift, double ML, treatment effects) is in [ml-algo.md](ml-algo.md#pattern-15--causal-ml).

### Pattern 27 ★ — Information Retrieval Foundations

The algorithms underneath RAG and search.

| Concept | What it does |
|---|---|
| Inverted Index | term → posting list of documents |
| TF-IDF / BM25 | Lexical ranking functions |
| Vector Space Model | Documents and queries as vectors |
| Approximate Nearest Neighbour | HNSW, IVF, LSH, product quantisation |
| Learning to Rank | Pointwise / pairwise / listwise (LambdaMART) |
| Bi-encoder vs Cross-encoder | Fast retrieval vs accurate reranking |
| Query Understanding | Spelling, synonyms, intent classification |

### Pattern 28 ★ — Program Synthesis and AI for Code

| Pattern | What it does |
|---|---|
| Enumerative Synthesis | Search over programs in a DSL |
| Inductive Synthesis / Programming by Example | Programs from input–output examples (FlashFill) |
| Deductive Synthesis | Programs derived from specifications |
| Neural Program Synthesis / Code LLMs | Generate code from natural language |
| Execution-Guided Generation | Run tests, feed failures back, retry |
| Repository-Level Agents | Navigate, edit, test across a codebase (SWE-bench-style) |

---

## 4. Specialised fields beyond the ML roadmap

You don't need all of these to be an AI engineer. They're here so the map is complete.

| Field | Important algorithms / concepts |
|---|---|
| Information Theory | Entropy, cross-entropy, KL divergence, mutual information |
| Formal Methods for AI | Model checking, invariant verification, temporal logic |
| Automated Reasoning | SAT, SMT, theorem proving |
| Automated Planning | PDDL, heuristic planning |
| Temporal Reasoning | Allen's interval algebra, temporal logic |
| Spatial Reasoning | Geometric reasoning, region connection calculus, spatial graphs |
| Information Extraction | Relation extraction, entity linking |
| Active Inference | Free-energy principle, belief updating |
| Neuromorphic Computing | Spiking neural networks, event-driven computation |
| Reservoir Computing | Echo State Networks, Liquid State Machines |
| Quantum Machine Learning | Quantum kernels, variational quantum circuits |
| Neural Architecture Search | Evolutionary NAS, differentiable NAS (DARTS) |
| Human-AI Collaboration | Mixed-initiative systems, human feedback, learning to defer |
| AI Evaluation Science | Benchmark design, adversarial evaluation, robustness |
| Synthetic Data Generation | Simulation, generative data augmentation |
| ★ World Models | Learned simulators of environments (Dreamer, video world models) |
| ★ Computational Learning Theory | PAC learning, VC dimension, no-free-lunch |
| ★ Computational Complexity of AI | NP-hardness of planning/SAT/CSP; why heuristics matter |

---

## 5. Recommended learning sequence

Don't follow the order of the families above; some depend on others. Each stage builds on the previous ones.

**Stage 1 — AI foundations (search)**
1. What is Artificial Intelligence?
2. Intelligent agents (PEAS, environment types)
3. Problem formulation
4. State-space representation
5. Uninformed search
6. BFS and DFS
7. Uniform Cost Search
8. Heuristic search
9. Greedy Best-First Search
10. A\* search
11. Hill climbing
12. Simulated annealing
    - ★ Iterative deepening and IDA\*
    - ★ Admissible/consistent heuristics and how to design one

**Stage 2 — Classical AI (CSP and games)**

13. Constraint Satisfaction Problems
14. Backtracking search
15. Forward checking
16. Constraint propagation (AC-3)
17. Minimax
18. Alpha-Beta pruning
19. Expectimax
20. Monte Carlo Tree Search
21. Game theory fundamentals
    - ★ MRV / degree / LCV heuristics
    - ★ Using a real solver (OR-Tools CP-SAT)

**Stage 3 — Knowledge and reasoning**

22. Propositional logic
23. First-order logic
24. Knowledge representation
25. Knowledge graphs
26. Forward chaining
27. Backward chaining
28. Resolution
29. Bayesian networks
30. Hidden Markov Models
31. SAT and SMT solving
    - ★ Viterbi and forward-backward
    - ★ Kalman and particle filters
    - ★ MDPs, value iteration and policy iteration (Pattern 24)
    - ★ Classical planning with STRIPS/PDDL

**Stage 4 — Machine learning** (full detail in [ml-algo.md](ml-algo.md))

32. Statistics and probability
33. Supervised learning
34. Unsupervised learning
35. Regression
36. Classification
37. Clustering
38. Decision trees
39. Random forest
40. Gradient boosting
41. Feature engineering
42. Model evaluation
43. Anomaly detection

**Stage 5 — Deep learning**

44. Neural networks
45. Backpropagation
46. Gradient descent
47. CNN
48. RNN
49. LSTM and GRU
50. Attention
51. Transformers
52. Autoencoders
53. Transfer learning
54. PyTorch

**Stage 6 — Modern generative AI**

55. Tokenisation
56. Embeddings
57. Transformer internals
58. LLM pretraining
59. Fine-tuning
60. LoRA and QLoRA
61. RLHF and DPO
62. LLM inference
63. Quantisation
64. Diffusion models
65. Multimodal AI
    - ★ KV cache, batching and speculative decoding
    - ★ Reasoning models and RL from verifiable rewards

**Stage 7 — AI engineering**

66. Prompt engineering
67. Function calling
68. Tool integration (★ MCP)
69. RAG
70. Vector databases
71. Hybrid search
72. Reranking
73. Agent architectures
74. Agent memory
75. Multi-agent systems
76. Agent evaluation
77. AI safety and guardrails
    - ★ Golden datasets and regression evals for every prompt/model change
    - ★ Prompt injection threat modelling for tool-using agents

**Stage 8 — Advanced AI**

78. Reinforcement learning
79. Planning algorithms
80. Evolutionary algorithms
81. Swarm intelligence
82. Causal AI
83. Graph neural networks
84. Robotics
85. Computer vision
86. Speech AI
87. Neuro-symbolic AI

**Stage 9 — Production AI systems**

88. Model serving
89. Inference optimisation
90. Distributed training
91. GPU fundamentals
92. Model monitoring
93. LLM observability
94. Distributed agent execution
95. AI security
96. Scalable AI infrastructure
97. Production evaluation
    - ★ LLM gateways, fallbacks and cost control
    - ★ Durable execution for long-running agents

---

## 6. How to recognise which pattern to use

The AI version of spotting a DSA pattern from the problem statement.

| Your problem | Pattern to consider |
|---|---|
| Shortest path, unit step costs | BFS |
| Shortest path, varying costs, no good estimate | UCS / Dijkstra |
| Shortest path with a distance estimate | A\* |
| Huge state space, little memory | IDDFS / IDA\* |
| Any decent solution fast, optimality not required | Greedy best-first, weighted A\*, beam search |
| Optimise a configuration, no path needed | Local search: hill climbing, simulated annealing, tabu |
| Variables + domains + "must / must not" rules | CSP (backtracking + propagation) or a CP-SAT solver |
| Linear objective + integer decisions | ★ ILP / MILP |
| Two-player, perfect information, small branching | Minimax + alpha-beta |
| Huge branching factor (Go) or no good evaluation function | MCTS (+ neural guidance) |
| Dice/randomness in the game | Expectimax |
| Hidden information (poker) | ★ CFR |
| Explicit rules, need exact explainable conclusions | Forward/backward chaining, rule engine |
| "Is this set of constraints satisfiable?" / verify a property | SAT / SMT |
| Uncertain cause → effect relationships | Bayesian network |
| Hidden state behind a sequence of observations | HMM (discrete) / Kalman filter (linear-Gaussian) / particle filter (anything) |
| Sequence of actions to reach a goal, deterministic world | Classical planning (PDDL/STRIPS, HTN) |
| Actions with probabilistic outcomes | ★ MDP (value/policy iteration) |
| Can't see the full state | ★ POMDP |
| Learn behaviour from trial and error | ★ Reinforcement learning |
| Pick among options online with feedback | ★ Multi-armed bandits |
| Black-box objective, no gradients, continuous | CMA-ES, differential evolution, PSO, ★ Bayesian optimisation |
| Several conflicting objectives | NSGA-II (Pareto front) |
| Routing on graphs with many ants/paths | ACO |
| Several autonomous parties allocating tasks | Contract net / auctions |
| Vague human terms ("warm", "fast") in control rules | Fuzzy logic |
| Learn patterns from labelled data | Machine learning ([ml-algo.md](ml-algo.md)) |
| Images, audio, raw text | Deep learning (CNN / Transformer) |
| Generate text, code or images | Generative AI (LLMs, diffusion) |
| Answer questions over private documents | RAG (hybrid search + reranking) |
| Multi-step task needing tools and decisions | AI agent (ReAct / plan-and-execute) |
| Steps known in advance | ★ Deterministic workflow (prompt chain), not an agent |
| LLM gets maths/logic/data wrong | ★ LLM + tool/solver (PAL, SQL, SMT) |
| Robot position from noisy sensors | Kalman / particle filter, SLAM |
| Robot path in continuous space | RRT / PRM, then MPC / pure pursuit to track it |
| "Why did the model decide this?" | SHAP, LIME, counterfactuals, Grad-CAM |
| Untrusted content reaches a tool-using model | Prompt-injection defences + least privilege + human approval |
| LLM too slow/expensive | Quantisation, caching, batching, speculative decoding, smaller distilled model |

---

## 7. How DSA, ML and AI fit together

The three roadmaps are layers of one subject, not three separate subjects.

```
                       Computer Science foundation
                                   │
                         DSA and Algorithms
       (data structures, complexity, searching, sorting, optimisation)
                                   │
                       Artificial Intelligence
        (search, reasoning, planning, knowledge representation, agents)
                ┌──────────────────┴──────────────────┐
           Symbolic AI                         Machine Learning
       (logic, reasoning)                     (learning from data)
                                                      │
                                     Deep Learning and Generative AI
                                (neural networks, Transformers, LLMs)
                └──────────────────┬──────────────────┘
                         AI Systems Engineering
           (RAG, agents, tools, deployment, infrastructure, monitoring)
```

This is a learning map, not a strict hierarchy. ML is a branch of AI, and deep learning is a branch of ML; real systems combine several branches.

**★ Your DSA knowledge maps directly onto AI algorithms:**

| DSA concept | Where it appears in AI |
|---|---|
| BFS / DFS / graphs | Uninformed search, knowledge graphs, planning graphs |
| Priority queue (heap) | UCS, A\*, best-first search, beam search |
| Dijkstra | UCS; robot path planning |
| Backtracking | CSP solving, DPLL, Prolog |
| Branch and bound / pruning | Alpha-beta, B&B in CSP and ILP |
| Dynamic programming | Viterbi, value iteration, edit distance, CKY parsing |
| Hashing | Transposition tables (Zobrist), semantic caches, deduplication (MinHash) |
| Tries | Tokenisers, constrained decoding, autocomplete |
| Union-Find | Clustering, connected components in segmentation |
| Trees | Decision trees, MCTS, parse trees, HNSW layers |
| Sliding window | Context-window management, streaming audio |
| Topological sort | Bayesian networks, DAG workflows, task plans |
| Greedy algorithms | Greedy decoding, greedy best-first, hill climbing |
| Divide and conquer | Task decomposition, hierarchical planning (HTN) |
| Queues / pub-sub | Event-driven and multi-agent systems |

---

## 8. What to prioritise

With a Node.js, NestJS, PostgreSQL, Redis, RabbitMQ and AWS background, don't aim for AI research first. Aim for **AI Systems Engineer / AI Backend Engineer**: your backend skills transfer directly to serving, retrieval, queues, workflows and monitoring.

**Must master (highest priority)**
- DSA and computer-science fundamentals
- Python
- Statistics and probability
- Classical machine learning
- Neural networks and Transformers
- LLM internals
- Embeddings and vector search
- RAG architectures
- AI agent architectures (★ including MCP and tool design)
- Model serving and inference
- AI evaluation and security
- Distributed AI systems
- ★ Classical search (BFS/UCS/A\*) and CSP basics: cheap to learn, common in interviews, useful in agents

**Specialise after the foundations**
- Reinforcement learning
- Graph neural networks
- Advanced NLP
- Multimodal AI
- Diffusion models
- Distributed GPU training
- Causal ML
- Advanced optimisation (★ OR-Tools, ILP)

**Optional research specialisations**
- Quantum ML
- Neuromorphic computing
- Neuro-symbolic AI
- Advanced theorem proving
- Neural architecture search

---

## 9. Three projects that connect everything

Don't study algorithms in isolation. Build projects that force you to combine them.

**Project 1 — Intelligent Energy Optimisation System**
*ML + AI + optimisation + backend engineering*
- Forecast demand (time-series ML) and flag anomalies
- Schedule loads under constraints (CSP / ILP) or learn a control policy (RL)
- ★ Compare against a simple rule-based baseline and measure savings properly

**Project 2 — Enterprise AI Knowledge Assistant**
*LLMs + retrieval + AI systems*
- Chunking, embeddings, hybrid search (BM25 + vectors in PostgreSQL/pgvector), reranking
- Tool calling, agent memory, citations
- ★ A golden evaluation set (retrieval recall@k, faithfulness) run in CI
- ★ Tenant isolation via metadata filtering, and prompt-injection tests

**Project 3 — Autonomous Multi-Agent Workflow Platform**
*Agentic AI + distributed systems + backend engineering*
- Planner, executor, reviewer and specialised agents
- State management, tool permissions, queues (RabbitMQ), retries, idempotency
- ★ Checkpointing for long-running jobs, human approval gates, per-run cost budgets
- Observability: traces of every LLM call and tool call

---

## 10. Where to practise in this repo

| Topic | Location |
|---|---|
| DSA patterns and problems | [dsa.md](dsa.md), [dsa-problem-sheet.md](dsa-problem-sheet.md), [Java-dsa/DSA](Java-dsa/DSA), [Java-dsa/dsa-problem-sheet](Java-dsa/dsa-problem-sheet) |
| Maths (linear algebra → attention) | [Java-dsa/Maths](Java-dsa/Maths) |
| ML algorithms roadmap | [ml-algo.md](ml-algo.md) |
| ML in Python (from scratch → LLM inference) | [ML/ML-Python](ML/ML-Python) |
| LLMs, RAG, evals, agents, MCP, guardrails, gateways | [Java-dsa/AI-Interviews](Java-dsa/AI-Interviews) |
| System design for AI backends | [hld-design.md](hld-design.md), [lld-design.md](lld-design.md), [Java-dsa/HLD](Java-dsa/HLD) |

Gaps this roadmap exposes (not yet covered by a course in this repo): classical search and CSP (Patterns 1–4), logic and SAT (5–6), probabilistic reasoning and filtering (7), planning (8) and evolutionary/swarm algorithms (9–10).

---

## 11. Progress checklist

Tick a family only when you understand its algorithms, can implement the core ones, and know when to use them.

- [ ] Uninformed Search
- [ ] Informed / Heuristic and Local Search
- [ ] Adversarial Search and Game Theory
- [ ] Constraint Satisfaction
- [ ] Knowledge Representation
- [ ] Logical Reasoning and Inference (incl. SAT/SMT)
- [ ] Probabilistic Reasoning
- [ ] Planning
- [ ] Evolutionary Algorithms
- [ ] Swarm Intelligence
- [ ] Multi-Agent Systems
- [ ] NLP
- [ ] Deep Learning Architectures
- [ ] Generative AI
- [ ] LLMs: tokenisation, training, inference
- [ ] RAG
- [ ] LLM Evaluation
- [ ] AI Agent Architectures
- [ ] Computer Vision
- [ ] Speech and Audio AI
- [ ] Robotics and Autonomous Systems
- [ ] Fuzzy Logic and Neuro-Symbolic AI
- [ ] Explainable AI
- [ ] AI Safety, Alignment and Security
- [ ] AI Infrastructure
- [ ] ★ MDPs and Reinforcement Learning
- [ ] ★ Game AI
- [ ] ★ Causal Reasoning
- [ ] ★ Information Retrieval Foundations
- [ ] ★ Program Synthesis and AI for Code

**Final advice:** treat the three roadmaps as your master computer-science catalogue:
1. **DSA:** how to solve computational problems efficiently.
2. **ML:** how machines discover patterns in data.
3. **AI:** how machines search, reason, plan, generate and act.

You don't need to master every algorithm listed. Master the foundations, go deep in one specialisation (AI systems engineering is the natural fit for you), and learn the other families when a real problem needs them.
