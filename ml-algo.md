# Machine Learning Patterns — the complete roadmap

ML works like DSA in one important way. **You don't memorise hundreds of algorithms. You learn the underlying patterns, recognise when each one applies, and combine them to solve real problems.**

| Real problem | Pattern(s) |
|---|---|
| Predict house prices | Regression |
| Is this transaction fraudulent? | Classification + Anomaly Detection |
| Group customers by behaviour | Clustering |
| Recommend products | Recommendation Systems |
| Detect unusual energy consumption | Time-Series Anomaly Detection |
| Predict tomorrow's electricity demand | Time-Series Forecasting |
| Reduce electricity consumption | Optimisation + Reinforcement Learning |
| Did the new pricing *cause* churn? | Causal ML |
| Answer questions over company documents | LLMs + RAG + Ranking |

> **Legend:** ★ marks an item I added because it was missing from the original list and is worth knowing (interviews or real projects).

---

## Contents

1. [The ML landscape](#1-the-ml-landscape)
2. [Core pattern families (1–20)](#2-core-pattern-families)
3. [Additional pattern families (21–28) ★](#3-additional-pattern-families-)
4. [Specialised patterns you should not miss](#4-specialised-patterns-you-should-not-miss)
5. [Recommended learning sequence](#5-recommended-learning-sequence)
6. [How to recognise which pattern to use](#6-how-to-recognise-which-pattern-to-use)
7. [DSA vs ML: how your thinking changes](#7-dsa-vs-ml-how-your-thinking-changes)
8. [What to prioritise (career directions)](#8-what-to-prioritise)
9. [Progress checklist](#9-progress-checklist)

---

## 1. The ML landscape

| Family | Signal | Learns from |
|---|---|---|
| **Supervised** | you have inputs **and** correct answers | labelled pairs (x, y) |
| **Unsupervised** | you only have inputs | structure in x (groups, directions, rules) |
| **Semi-supervised** | a few labels, lots of unlabelled data | both |
| **Self-supervised** | no labels, but the data can label itself (mask/predict) | targets carved out of the data |
| **Reinforcement** | an agent acts and receives rewards | interaction with an environment |

Deep Learning, Probabilistic ML, Causal ML and Generative ML cut **across** these families. They are ways of building models, not separate kinds of data.

---

## 2. Core pattern families

### Pattern 1 — Supervised Learning

You have input data and known answers (labels). The model learns to predict the answer for new data.

#### A. Regression (continuous output)

| Algorithm / Pattern | What it does |
|---|---|
| Linear Regression | Models linear relationships (closed form or gradient descent) |
| Multiple Linear Regression | Uses multiple input features |
| Polynomial Regression | Models nonlinear relationships with polynomial features |
| Ridge Regression (L2) | Shrinks weights to control overfitting |
| Lasso Regression (L1) | Regularisation + feature selection (drives weights to 0) |
| Elastic Net | Combines L1 and L2 |
| Decision Tree Regression | Learns rule-based splits |
| Random Forest Regression | Averages many decorrelated trees |
| Gradient Boosting Regression | Each tree fits the previous trees' residuals |
| XGBoost | Regularised, optimised gradient boosting |
| LightGBM | Histogram-based, leaf-wise boosting (fast on large data) |
| CatBoost | Boosting with ordered target statistics for categoricals |
| Support Vector Regression | ε-insensitive, margin-based regression |
| KNN Regression | Averages neighbouring observations |
| Quantile Regression | Predicts conditional quantiles (P10/P50/P90) |
| ★ Huber / Robust Regression | Less sensitive to outliers than squared error |
| ★ Poisson / Gamma / Tweedie Regression (GLMs) | Counts, positive skewed targets, insurance claims |
| ★ Bayesian Ridge Regression | Regression with uncertainty over weights |
| ★ Isotonic Regression | Monotonic (non-decreasing) fit, also used for calibration |
| ★ Generalised Additive Models (GAMs) | Sum of smooth per-feature functions: accurate *and* interpretable |

Examples: electricity consumption, house prices, monthly revenue, server CPU utilisation.

#### B. Classification (categorical output)

| Algorithm / Pattern | What it does |
|---|---|
| Logistic Regression | Binary/multiclass via sigmoid/softmax |
| ★ Softmax (Multinomial) Regression | Logistic regression generalised to K classes |
| ★ Perceptron | Linear classifier with mistake-driven updates (historical base of neural nets) |
| KNN Classification | Majority vote of nearest neighbours |
| Naive Bayes | Probabilistic classifier assuming feature independence (Gaussian/Multinomial/Bernoulli) |
| Decision Tree Classifier | Rule-based splits (Gini / entropy) |
| Random Forest Classifier | Bagged trees with random feature subsets |
| ★ Extra Trees Classifier | Even more randomised splits; fast, low variance |
| Gradient Boosting Classifier | Sequential boosted trees |
| XGBoost / LightGBM / CatBoost | Strongest default for **tabular** data |
| Support Vector Machine (SVM) | Maximum-margin classifier; kernels for nonlinearity |
| Linear Discriminant Analysis | Class separation assuming shared covariance |
| Quadratic Discriminant Analysis | Per-class covariance → curved boundaries |
| Neural Network Classifier | Learns complex nonlinear relationships |
| Multiclass Classification | One of K classes (one-vs-rest, one-vs-one, softmax) |
| Multilabel Classification | Several labels at once (sigmoid per label) |
| Ordinal Classification | Ordered categories (ratings, severity) |
| Imbalanced Classification | Rare positive class (fraud, failures) |
| ★ Hierarchical Classification | Labels form a tree (category → sub-category) |
| ★ Probability Calibration | Make predicted probabilities trustworthy (Platt, isotonic) |

Examples: fraud, spam, churn, loan default, malicious API requests.

---

### Pattern 2 — Unsupervised Learning

No predefined answers. The model discovers hidden structure, relationships or groups.

#### A. Clustering

| Algorithm | What it does |
|---|---|
| K-Means | K centroids, minimise within-cluster distance |
| ★ K-Means++ initialisation | Smarter starting centroids (default in practice) |
| ★ Mini-Batch K-Means | K-Means for large data |
| K-Medoids (PAM) | Uses actual data points as centres (robust to outliers) |
| ★ K-Modes / K-Prototypes | Clustering categorical / mixed data |
| Hierarchical Clustering | Builds a tree of clusters (dendrogram) |
| Agglomerative Clustering | Bottom-up merges (single / complete / average / Ward linkage) |
| DBSCAN | Density-based; finds arbitrary shapes, labels noise |
| HDBSCAN | Hierarchical DBSCAN, no single density threshold |
| ★ OPTICS | Density ordering; handles varying densities |
| Mean Shift | Climbs to density peaks |
| Gaussian Mixture Models (GMM) | Soft, probabilistic clusters (fit with EM) |
| Spectral Clustering | Clusters via graph Laplacian eigenvectors |
| Fuzzy C-Means | Partial membership in several clusters |
| BIRCH | Scalable hierarchical clustering with a CF-tree |
| ★ Affinity Propagation | Picks exemplars by message passing; no K needed |
| ★ Cluster validation | Elbow, silhouette, Davies–Bouldin, Calinski–Harabasz |

Examples: customer segmentation, user behaviour groups, server utilisation profiles, energy consumption profiles.

#### B. Dimensionality Reduction

| Algorithm | What it does |
|---|---|
| PCA | Projects onto directions of maximum variance |
| Kernel PCA | Nonlinear PCA via kernels |
| SVD | Matrix factorisation behind PCA, LSA, recommenders |
| Truncated SVD | SVD for sparse matrices (TF-IDF, LSA) |
| t-SNE | 2-D/3-D visualisation preserving local neighbourhoods |
| UMAP | Faster nonlinear embedding; keeps more global structure |
| Factor Analysis | Latent factors with per-feature noise |
| ICA | Separates independent source signals (cocktail party) |
| Autoencoders | Neural compression to a bottleneck |
| NMF | Non-negative parts-based factorisation (topics, images) |
| ★ LDA (as dimensionality reduction) | Supervised projection maximising class separation |
| ★ Random Projection | Johnson–Lindenstrauss: fast, distance-preserving |
| ★ Isomap / LLE / MDS | Manifold learning (classical nonlinear embeddings) |

Examples: reducing thousands of features, visualising segments, compressing images, denoising.

#### C. Association Rule Mining

| Algorithm | What it does |
|---|---|
| Apriori | Frequent itemsets via candidate generation + pruning |
| FP-Growth | Frequent itemsets via a compressed FP-tree (no candidates) |
| Eclat | Vertical (item → transaction list) intersections |
| ★ Support / Confidence / Lift / Conviction | Metrics to judge a rule |
| ★ Sequential Pattern Mining (PrefixSpan, GSP) | Frequent ordered sequences of events |

Examples: market basket analysis, "frequently bought together", co-occurring alerts.

---

### Pattern 3 — Semi-supervised Learning

Small labelled set + large unlabelled set.

| Pattern | What it does |
|---|---|
| Self-training | Model labels unlabelled data, retrains on its confident guesses |
| Pseudo-labelling | Uses confident predictions as labels |
| Co-training | Two models on different feature views teach each other |
| Label Propagation | Spreads labels along a similarity graph |
| Label Spreading | Regularised (softer) label propagation |
| Consistency Regularisation | Same prediction under perturbations/augmentations |
| Mean Teacher | EMA teacher guides a student |
| ★ FixMatch / MixMatch | Strong modern recipes: weak/strong augmentation + thresholds |
| Semi-supervised GAN | Discriminator also classifies |

Examples: medical images with few annotations, fraud with few confirmed cases, document classification.

---

### Pattern 4 — Self-supervised Learning

The model creates its own targets from unlabelled data. This is the foundation of modern AI.

| Pattern | What it does |
|---|---|
| Masked Language Modelling (MLM) | Predict masked tokens (BERT) |
| Causal Language Modelling | Predict the next token (GPT) |
| Contrastive Learning | Pull related views together, push others apart (InfoNCE loss) |
| SimCLR | Contrastive learning with augmentations and large batches |
| MoCo | Contrastive learning with a momentum encoder and a queue |
| BYOL | Self-distillation without negatives |
| DINO | Self-distillation for vision transformers |
| ★ CLIP | Contrastive image–text alignment → zero-shot classification |
| Masked Autoencoders (MAE) | Reconstruct masked image patches |
| Autoregressive Learning | Predict future elements of a sequence |
| Denoising | Reconstruct clean data from corrupted input |
| Predictive Representation Learning (e.g. ★ JEPA) | Predict representations of missing/future parts |
| ★ wav2vec / HuBERT | Self-supervised speech representations |

Examples: training language models, image/speech representations, pretraining before fine-tuning.

---

### Pattern 5 — Ensemble Learning

Combine multiple models to beat any single one.

| Pattern | Algorithm / Technique |
|---|---|
| Bagging | Bootstrap aggregating → reduces **variance** |
| Random Subspace | Each model sees a feature subset |
| Random Forest | Bagging + random feature subsets per split |
| Extra Trees | Random split thresholds too |
| Boosting | Sequential error correction → reduces **bias** |
| AdaBoost | Reweights misclassified samples |
| Gradient Boosting | Fits the negative gradient of the loss |
| XGBoost / LightGBM / CatBoost | Production-grade boosting |
| Stacking | A meta-model learns how to combine base models (out-of-fold preds) |
| Blending | Stacking with a single holdout set |
| Voting | Hard/soft vote for classification |
| Averaging | Mean/weighted mean for regression |
| ★ Snapshot / Checkpoint Ensembles | Ensemble checkpoints from one training run |
| ★ Deep Ensembles | Several neural nets → better accuracy **and** uncertainty |

Remember: bagging ↓ variance · boosting ↓ bias · stacking learns the combination.

---

### Pattern 6 — Anomaly Detection

Find observations that differ from normal behaviour.

| Algorithm / Pattern | What it does |
|---|---|
| Z-Score | Points far from the mean in standard deviations |
| ★ Modified Z-Score (MAD) | Median-based, robust to the outliers themselves |
| IQR Method | Outside [Q1 − 1.5·IQR, Q3 + 1.5·IQR] |
| Isolation Forest | Anomalies are isolated in fewer random splits |
| Local Outlier Factor (LOF) | Lower local density than neighbours |
| One-Class SVM | Boundary around normal data |
| Elliptic Envelope | Robust Gaussian fit (Mahalanobis distance) |
| DBSCAN | Noise points = anomalies |
| ★ HBOS | Histogram-based, very fast |
| Autoencoder-based Detection | High reconstruction error = anomaly |
| Statistical Process Control | Control charts (Shewhart, CUSUM, EWMA) |
| Change Point Detection | Shifts in mean/variance/trend (PELT, BOCPD) |
| ★ Seasonal decomposition (STL) residuals | Anomalies after removing trend + seasonality |
| ★ Matrix Profile | Finds anomalous subsequences in time series |
| ★ Forecast-residual detection | Flag points far outside the forecast interval |

Examples: fraud, unusual API traffic, server resource spikes, abnormal electricity use, network intrusion.

---

### Pattern 7 — Recommendation Systems

Predict what a user will like or interact with.

| Pattern | Algorithm / Technique |
|---|---|
| Popularity-based | Recommend what's popular (strong baseline) |
| Content-based Filtering | Match item features to the user profile |
| User-based Collaborative Filtering | Similar users liked it |
| Item-based Collaborative Filtering | Similar items to what you liked |
| Matrix Factorisation | User/item latent vectors, dot product = score |
| SVD Recommendation | Matrix factorisation via (Funk) SVD |
| ALS | Alternating Least Squares (scales well, implicit feedback) |
| ★ BPR (Bayesian Personalised Ranking) | Pairwise loss for implicit feedback |
| ★ Factorization Machines / Field-aware FM | Feature-interaction models for sparse CTR data |
| ★ Wide & Deep / DeepFM / DLRM | Industrial deep CTR models |
| Neural Collaborative Filtering | Neural nets over user/item embeddings |
| Two-Tower Models | Separate user and item encoders → fast retrieval |
| Hybrid Recommendation | Combine several methods |
| Context-aware Recommendation | Time, location, device as inputs |
| Session-based Recommendation | Current session only (GRU4Rec) |
| Sequential Recommendation | Interaction sequences (SASRec, BERT4Rec) |
| Learning to Rank | Order the candidate list |
| ★ Multi-stage architecture | Candidate generation → ranking → re-ranking (diversity, business rules) |
| ★ Cold-start strategies | New users/items: content features, popularity, bandits |
| ★ Bandits for exploration | Balance showing known-good vs new items |
| ★ RecSys metrics | Precision@K, Recall@K, MAP, NDCG, MRR, hit rate, coverage, diversity |

Examples: Amazon products, Netflix movies, YouTube videos, e-commerce search ranking.

---

### Pattern 8 — Time-Series ML

Data with a time component: forecasting and operational optimisation.

| Pattern | Algorithm / Technique |
|---|---|
| Moving Average | Smooths the series |
| Exponential Smoothing | Exponentially weighted history |
| Simple Exponential Smoothing | Level only |
| Holt's Linear Trend | Level + trend |
| Holt-Winters | Level + trend + seasonality |
| ★ ETS (Error-Trend-Seasonal) framework | Statistical family behind exponential smoothing |
| AR | Regress on own past values |
| MA | Regress on past forecast errors |
| ARMA | AR + MA |
| ARIMA | Differencing + AR + MA |
| SARIMA | Seasonal ARIMA |
| SARIMAX | SARIMA + external regressors |
| VAR | Several series predicting each other |
| VECM | VAR for cointegrated series |
| ★ STL Decomposition | Trend + seasonal + remainder (robust) |
| ★ TBATS | Multiple/complex seasonalities |
| ★ Croston / TSB | Intermittent demand (many zeros) |
| Prophet | Trend + seasonality + holidays |
| ★ Gradient boosting on lag features | Often the strongest practical forecaster (LightGBM + lags) |
| Temporal Convolutional Networks | Dilated causal convolutions |
| LSTM | Long Short-Term Memory |
| GRU | Gated Recurrent Unit |
| ★ DeepAR | Probabilistic autoregressive RNN across many series |
| N-BEATS / ★ N-HiTS | Pure deep-learning forecasters |
| Temporal Fusion Transformer | Attention + interpretability, multi-horizon |
| PatchTST | Patch-based transformer forecasting |
| ★ Time-series foundation models | Pretrained zero-shot forecasters (Chronos, TimesFM, Moirai) |
| ★ Hierarchical forecasting | Reconcile forecasts across levels (store → region → country) |

Additional time-series patterns:
- Trend detection, seasonality detection
- Stationarity testing (★ ADF, KPSS), differencing
- Lag features, rolling statistics
- Autocorrelation (ACF), partial autocorrelation (PACF)
- Multi-step forecasting (★ recursive vs direct vs multi-output)
- Multivariate forecasting
- Probabilistic forecasting (★ prediction intervals, quantile loss, CRPS)
- Change point detection, time-series anomaly detection
- ★ Backtesting / walk-forward validation (never shuffle time)
- ★ Forecast metrics: MAE, RMSE, MAPE, sMAPE, MASE, WAPE

---

### Pattern 9 — Deep Learning

Multilayer neural networks.

#### A. Neural Network Fundamentals

| Pattern | What it does |
|---|---|
| Perceptron | Basic computational neuron |
| Feedforward Neural Network | Data flows through layers |
| Multilayer Perceptron (MLP) | Fully connected layers + nonlinearities |
| ★ Activation Functions | ReLU, Leaky ReLU, GELU, SiLU/Swish, sigmoid, tanh, softmax |
| ★ Weight Initialisation | Xavier/Glorot, He/Kaiming: keep signal scale stable |
| Backpropagation | Chain rule to compute gradients |
| ★ Computational graphs & autograd | How frameworks compute gradients |
| Gradient Descent | Optimises parameters |
| Stochastic Gradient Descent | One example per update |
| Mini-batch Gradient Descent | A batch per update (the default) |
| Adam | Adaptive moments |
| RMSprop | Adaptive learning rate |
| Learning Rate Scheduling | Step, cosine, ★ warmup, one-cycle |
| Batch Normalisation | Normalise activations over the batch |
| ★ Layer Normalisation / RMSNorm | Per-example normalisation (used in transformers) |
| ★ Residual (skip) connections | Make very deep nets trainable |
| Dropout | Randomly zero activations |
| Weight Decay | L2-style regularisation |
| Early Stopping | Stop when validation stops improving |
| ★ Gradient Clipping | Prevent exploding gradients |
| ★ Vanishing / Exploding Gradients | Why deep nets fail to train, and the fixes |
| ★ Mixed Precision (FP16/BF16) | Faster training, less memory |
| ★ Data Augmentation | Create varied training examples |

#### B. Convolutional Neural Networks (CNN)

| Pattern / Architecture | What it does |
|---|---|
| Convolution | Local feature extraction with shared weights |
| Pooling | Downsample (max/average) |
| Padding and Stride | Control output size |
| ★ Receptive field | How much input each output "sees" |
| ★ 1×1 and Depthwise-Separable Convolutions | Cheap channel mixing (MobileNet) |
| LeNet | Early CNN |
| AlexNet | Deep CNN that started the deep learning era |
| VGG | Stacks of 3×3 convolutions |
| ★ Inception (GoogLeNet) | Parallel multi-scale filters |
| ResNet | Residual connections |
| DenseNet | Dense connectivity |
| EfficientNet | Compound scaling of depth/width/resolution |
| MobileNet | Lightweight CNN for mobile |
| ★ ConvNeXt | Modernised CNN competitive with ViTs |
| U-Net | Image segmentation (encoder–decoder + skips) |
| Mask R-CNN | Detection + instance segmentation |
| Vision Transformer (ViT) | Transformer over image patches |
| ★ Swin Transformer | Hierarchical, windowed attention ViT |

#### C. Recurrent Neural Networks

| Pattern | What it does |
|---|---|
| RNN | Hidden state carried through a sequence |
| ★ Backpropagation Through Time (BPTT) | Training RNNs by unrolling |
| LSTM | Gates for long-term memory |
| GRU | Simpler gated recurrent unit |
| Bidirectional RNN | Reads both directions |
| Encoder-Decoder | Sequence-to-sequence |
| Attention | Focus on relevant positions |
| ★ Teacher Forcing / Beam Search | Training and decoding seq2seq models |
| ★ State-Space Models (S4, Mamba) | Linear-time alternatives to attention for long sequences |

#### D. Transformer Architecture

| Pattern | What it does |
|---|---|
| Self-Attention | softmax(QKᵀ/√d)·V: tokens attend to each other |
| Multi-Head Attention | Several attention patterns in parallel |
| Cross-Attention | Queries from one sequence, keys/values from another |
| Positional Encoding | Sinusoidal / learned positions |
| ★ RoPE / ALiBi | Relative position methods used by modern LLMs |
| Encoder-only Transformer | Representations (BERT) |
| Decoder-only Transformer | Autoregressive generation (GPT, Llama) |
| Encoder-Decoder Transformer | Seq2seq (T5, translation) |
| Causal Attention | Mask blocks future tokens |
| KV Cache | Reuse past keys/values when generating |
| ★ Multi-Query / Grouped-Query Attention (MQA/GQA) | Smaller KV cache, faster inference |
| ★ FlashAttention | IO-aware exact attention: faster, less memory |
| ★ Sparse / Sliding-window Attention | Long contexts at lower cost |
| ★ Pre-LN vs Post-LN, SwiGLU feed-forward | Modern block design choices |
| Mixture of Experts (MoE) | Router activates a few expert FFNs per token |

Examples: BERT, GPT, T5, Llama, ViT.

---

### Pattern 10 — Reinforcement Learning (RL)

An agent takes actions, receives rewards, and learns a policy.

| Pattern / Algorithm | What it does |
|---|---|
| Markov Decision Process (MDP) | States, actions, transitions, rewards, discount |
| Bellman Equation | Value = reward + discounted value of the next state |
| Dynamic Programming for RL | Value iteration / policy iteration on known MDPs |
| Monte Carlo Methods | Learn from complete episodes |
| Temporal Difference Learning | Bootstrap from current estimates (TD(0), ★ TD(λ)) |
| Q-Learning | Off-policy action values |
| SARSA | On-policy action values |
| ★ Exploration strategies | ε-greedy, softmax/Boltzmann, UCB, optimism |
| Deep Q-Network (DQN) | Q-learning + neural net + ★ replay buffer + ★ target network |
| Double DQN | Reduces overestimation |
| Dueling DQN | Separates state value and advantage |
| ★ Prioritised Experience Replay | Replay surprising transitions more |
| Policy Gradient | Optimise the policy directly |
| REINFORCE | Monte Carlo policy gradient (+ ★ baseline) |
| Actor-Critic | Policy (actor) + value function (critic) |
| A2C / A3C | Advantage actor-critic (sync / async) |
| ★ GAE | Generalised Advantage Estimation |
| PPO | Clipped policy updates (workhorse, also used in RLHF) |
| TRPO | Trust-region policy updates |
| DDPG | Deterministic continuous control |
| TD3 | Twin critics + delayed updates fix DDPG overestimation |
| SAC | Maximum-entropy actor-critic |
| Multi-Armed Bandits | ε-greedy, UCB, Thompson sampling |
| Contextual Bandits | Bandits with features (LinUCB) |
| Offline RL | Learn from logged data (CQL, IQL) |
| Model-Based RL | Learn/use a model of the environment (Dyna, MuZero) |
| Model-Free RL | No explicit environment model |
| ★ Imitation Learning | Behaviour cloning, DAgger, inverse RL |
| ★ Multi-Agent RL | Several agents learning together |
| ★ Reward shaping & sparse rewards | Making learning signals usable |

Applications: energy optimisation, dynamic pricing, robotics, traffic signals, resource allocation, ranking, ★ LLM alignment (RLHF).

---

### Pattern 11 — Generative ML

Generate new data rather than only predicting labels.

| Pattern | Algorithm / Architecture |
|---|---|
| Autoregressive Generation | GPT-style next-token generation |
| ★ Decoding strategies | Greedy, beam, temperature, top-k, top-p (nucleus) |
| Variational Autoencoder (VAE) | Latent-variable model trained with the ELBO |
| ★ VQ-VAE | Discrete latent codes (image/audio tokens) |
| Generative Adversarial Networks (GANs) | Generator vs discriminator |
| Conditional GAN | Generation conditioned on labels/inputs |
| ★ StyleGAN / CycleGAN / Pix2Pix | High-quality faces, unpaired & paired image translation |
| Diffusion Models | Learn to reverse gradual noising (DDPM, ★ DDIM) |
| ★ Classifier-free Guidance | Steer diffusion with conditioning strength |
| Latent Diffusion | Diffusion in a compressed latent space (Stable Diffusion) |
| ★ Diffusion Transformers (DiT) | Transformer backbones for diffusion |
| Normalising Flows | Invertible transforms → exact likelihood |
| Energy-Based Models | Learn an energy function over data |
| Autoregressive Image Models | Generate image tokens |
| Flow Matching | Learn continuous velocity fields (rectified flow) |
| Score-Based Models | Learn gradients of log-density |
| ★ Evaluation of generative models | FID, IS, CLIP score, perplexity, human evaluation |

Applications: images, text, synthetic training data, audio, video.

---

### Pattern 12 — Natural Language Processing (NLP)

| Pattern | Algorithm / Technique |
|---|---|
| Text Cleaning | Remove noise, normalise |
| Tokenisation | Words / ★ subwords (BPE, WordPiece, SentencePiece) |
| Stemming | Chop to stems |
| Lemmatization | Base dictionary forms |
| ★ N-grams & Language Models | Classical next-word probabilities, perplexity |
| Bag of Words | Count vectors |
| TF-IDF | Importance-weighted counts |
| Word2Vec | Skip-gram / CBOW embeddings |
| GloVe | Co-occurrence-based embeddings |
| FastText | Subword embeddings |
| ★ Contextual Embeddings | ELMo, BERT: meaning depends on context |
| Sentence Embeddings | Whole-sentence vectors (Sentence-BERT) |
| Named Entity Recognition | People, places, organisations |
| Part-of-Speech Tagging | Grammatical roles |
| ★ Dependency Parsing | Grammatical structure between words |
| Sentiment Analysis | Polarity / emotion |
| Text Classification | Topic, intent, spam |
| Semantic Similarity | Meaning closeness |
| Question Answering | Extractive / generative answers |
| Machine Translation | Translate languages |
| Text Summarisation | Extractive / abstractive |
| Topic Modelling | ★ LDA (Latent Dirichlet Allocation), NMF, BERTopic |
| Sequence Labelling | Per-token labels (★ CRF on top of encoders) |
| Information Extraction | Structured facts from text |
| ★ Coreference Resolution | "she" → which person? |
| ★ NLP metrics | BLEU, ROUGE, METEOR, BERTScore, exact match, F1 |

---

### Pattern 13 — Graph ML

Data made of nodes and relationships.

| Pattern | Algorithm / Technique |
|---|---|
| Node Classification | Predict node categories |
| Link Prediction | Predict missing/future edges |
| Graph Classification | Classify whole graphs (molecules) |
| ★ Classical graph features | Degree, PageRank, centrality, clustering coefficient, community detection (Louvain) |
| Node Embeddings | Nodes → vectors |
| DeepWalk | Random-walk embeddings |
| Node2Vec | Biased random walks (BFS/DFS mix) |
| Graph Convolutional Network (GCN) | Aggregate neighbour features |
| Graph Attention Network (GAT) | Attention-weighted neighbours |
| GraphSAGE | Inductive sampling + aggregation |
| ★ Graph Isomorphism Network (GIN) | Maximally expressive message passing |
| Graph Autoencoders | Learn embeddings by reconstructing edges |
| Message Passing Neural Networks | General framework for GNNs |
| Temporal Graph Networks | Evolving graphs |
| ★ Knowledge Graph Embeddings | TransE, RotatE for (head, relation, tail) facts |
| ★ Heterogeneous GNNs | Several node/edge types (users, items, merchants) |

Applications: fraud rings, social networks, recommendations, transaction networks, knowledge graphs, ★ drug discovery.

---

### Pattern 14 — Probabilistic ML

Reason about uncertainty.

| Pattern / Algorithm | What it does |
|---|---|
| Bayesian Inference | Prior × likelihood → posterior |
| ★ MLE vs MAP | Maximum likelihood vs maximum a posteriori (regularisation = prior) |
| ★ Conjugate Priors | Closed-form posteriors (Beta-Binomial, Normal-Normal) |
| Naive Bayes | Probabilistic classification |
| Bayesian Networks | Directed conditional dependencies |
| ★ Markov Random Fields / CRFs | Undirected graphical models |
| Hidden Markov Models | Hidden states over time (Viterbi, forward-backward, Baum-Welch) |
| Gaussian Processes | Distributions over functions |
| Bayesian Linear Regression | Uncertainty over weights |
| Bayesian Optimisation | Optimise expensive black-box functions |
| Monte Carlo Methods | Estimate by sampling |
| Markov Chain Monte Carlo | Metropolis-Hastings, Gibbs, ★ HMC/NUTS |
| Variational Inference | Optimise an approximate posterior (ELBO) |
| Expectation-Maximisation | Latent-variable models (GMMs, HMMs) |
| Kalman Filter | Linear-Gaussian state estimation |
| Particle Filter | Nonlinear / non-Gaussian state estimation |
| ★ Bayesian Neural Networks / MC Dropout | Uncertainty in deep models |
| ★ Probabilistic Programming | PyMC, Stan, NumPyro |

---

### Pattern 15 — Causal ML

Correlation vs. "what happens if we intervene?"

| Pattern / Method | What it does |
|---|---|
| ★ Potential Outcomes (Rubin) framework | ATE, ATT, CATE definitions |
| Causal Graphs (DAGs) | Causal structure; ★ confounders, colliders, mediators |
| ★ Backdoor / Frontdoor criteria | Which variables to adjust for |
| Structural Causal Models | Equations for causal mechanisms |
| Do-Calculus | Rules for reasoning about interventions |
| Propensity Score Matching | Compare similar treated/untreated units |
| Inverse Probability Weighting | Reweight by treatment probability |
| ★ Doubly Robust Estimation (AIPW) | Combine outcome model + propensity |
| Difference-in-Differences | Before/after × treated/control |
| ★ Synthetic Control | Build a weighted "twin" of the treated unit |
| Instrumental Variables | Handle unobserved confounding |
| Regression Discontinuity | Effects at a threshold |
| Treatment Effect Estimation | Average and individual effects |
| ★ Meta-learners (S/T/X-learner) | Use any ML model to estimate CATE |
| Causal Forests | Heterogeneous treatment effects |
| Double Machine Learning | Debiased ML for causal effects |
| Uplift Modelling | Who changes behaviour *because* of the treatment |
| ★ Causal Discovery | Learn the graph from data (PC, GES, NOTEARS) |

Applications: did the campaign increase sales? did the infra change reduce electricity? did new pricing cause churn?

---

### Pattern 16 — Ranking and Search

| Pattern | Algorithm / Technique |
|---|---|
| Pointwise Ranking | Score each item independently |
| Pairwise Ranking | Learn which of two items ranks higher |
| Listwise Ranking | Optimise the whole list (ListNet, ★ LambdaRank) |
| RankNet | Pairwise neural ranking |
| LambdaMART | Gradient-boosted ranking (strong default) |
| XGBoost Ranking | Learning-to-rank objectives in XGBoost/LightGBM |
| ★ Inverted Index | The data structure behind keyword search |
| BM25 | Classic lexical retrieval |
| Dense Retrieval | Semantic vector search |
| Bi-Encoder | Encode query and document separately (fast) |
| Cross-Encoder | Score query+document together (accurate re-ranker) |
| ★ ColBERT / Late Interaction | Token-level matching, between bi- and cross-encoder |
| ★ Hybrid Search | BM25 + dense vectors combined |
| Reciprocal Rank Fusion | Merge ranked lists by rank |
| Approximate Nearest Neighbour | HNSW, IVF, ★ product quantisation (FAISS, ScaNN) |
| ★ Query understanding | Spell correction, expansion, intent classification |
| ★ Ranking metrics | NDCG, MRR, MAP, Precision@K, Recall@K |

---

### Pattern 17 — Optimisation Algorithms

| Pattern | Algorithm |
|---|---|
| ★ Convexity | Why convex problems have one global minimum |
| Gradient Descent | Basic parameter optimisation |
| Stochastic Gradient Descent | Sample-based updates |
| Mini-batch Gradient Descent | Batch-based updates |
| Momentum | Accumulates velocity |
| Nesterov Momentum | Look-ahead momentum |
| AdaGrad | Per-parameter learning rates (sparse features) |
| RMSprop | Moving average of squared gradients |
| Adam | Momentum + RMSprop with bias correction |
| AdamW | Adam with decoupled weight decay (default for transformers) |
| ★ Lion / Adafactor / LAMB | Memory-efficient / large-batch optimisers |
| LBFGS | Quasi-Newton |
| Coordinate Descent | One parameter at a time (Lasso solvers) |
| Newton's Method | Second-order (Hessian) |
| Constrained Optimisation | ★ Lagrange multipliers, KKT conditions |
| ★ Linear / Integer Programming | Scheduling, allocation (simplex, branch & bound) |
| ★ Proximal methods | Optimise non-smooth terms like L1 |
| Genetic Algorithms | Evolution-inspired search |
| Simulated Annealing | Probabilistic hill climbing |
| Particle Swarm Optimisation | Population-based search |
| ★ CMA-ES | Strong evolutionary strategy for continuous black-box problems |

---

### Pattern 18 — Feature Engineering and Selection

The most practically important part of real-world tabular ML.

#### Feature Engineering
- Numerical transformations: ★ log, square root, Box-Cox / Yeo-Johnson
- Categorical encoding: one-hot, ordinal, target encoding (★ with out-of-fold to avoid leakage), ★ frequency/count encoding, ★ hashing trick, ★ embeddings for high-cardinality categories
- Scaling: normalisation (min-max), standardisation (z-score), ★ robust scaling
- Binning and discretisation
- Polynomial and interaction features
- Date/time extraction (★ cyclical sin/cos encoding of hour/day/month)
- Lag features, rolling mean/std (★ shift first to avoid leakage)
- ★ Aggregation features (group-by statistics: user's average spend, merchant's fraud rate)
- Missing-value imputation (mean/median/mode, ★ KNN imputation, ★ iterative/MICE, ★ missing-indicator flags)
- Text feature extraction, feature embeddings
- ★ Geospatial features (distance, geohash, clustering of coordinates)

#### Feature Selection

| Pattern | Technique |
|---|---|
| Filter Methods | Correlation, chi-square, mutual information, ★ variance threshold, ★ ANOVA F-test |
| Wrapper Methods | Forward selection, backward elimination |
| Embedded Methods | Lasso, tree-based feature importance |
| Recursive Feature Elimination | RFE / ★ RFECV |
| Permutation Importance | Drop in score when a feature is shuffled |
| SHAP | Per-prediction feature contributions |
| ★ Boruta | Compares features against shuffled "shadow" copies |
| ★ Multicollinearity check | VIF, correlation clusters |

---

### Pattern 19 — Model Evaluation and Validation

#### Validation patterns
- Train / Validation / Test Split, holdout
- K-Fold, Stratified K-Fold, Leave-One-Out
- Group K-Fold (no leakage across users/patients)
- Time Series Split, Walk-Forward Validation
- Nested Cross Validation (tune + evaluate honestly)
- ★ Purged / embargoed CV (finance-style time leakage)
- ★ Adversarial validation (detect train/test distribution mismatch)

#### Regression metrics
MAE · MSE · RMSE · R² · Adjusted R² · MAPE · SMAPE · Huber loss · ★ RMSLE · ★ MASE · ★ Quantile (pinball) loss

#### Classification metrics
Accuracy · Precision · Recall · F1 · ★ F-beta · Specificity · ROC-AUC · PR-AUC · Log Loss · Confusion Matrix · Matthews Correlation Coefficient · Cohen's Kappa · ★ Brier score · ★ Expected Calibration Error (ECE) · ★ Top-K accuracy · ★ Micro/Macro/Weighted averaging

#### Additional evaluation concepts
- Bias-variance tradeoff, overfitting, underfitting, regularisation
- Data leakage (★ target leakage, train-test contamination)
- Class imbalance, threshold tuning (★ cost-sensitive thresholds)
- Probability calibration, learning curves, ★ validation curves
- Error analysis (★ slice-based evaluation)
- Robustness testing, distribution shift (covariate / label / concept shift)
- ★ Statistical significance of model comparisons (paired tests, bootstrap confidence intervals)
- ★ Baselines first (mean, majority class, last value, seasonal naive)

---

### Pattern 20 — MLOps and Production ML

Where ML meets backend engineering.

| Pattern | What it covers |
|---|---|
| Data Pipelines | Ingestion and transformation (Airflow, ★ dbt, Spark) |
| Data Validation | Schema/quality checks (★ Great Expectations, TFDV) |
| ★ Data Versioning | DVC, lakeFS, Delta Lake |
| Feature Pipelines | Feature computation |
| Feature Store | Shared features, ★ online/offline consistency (Feast) |
| ★ Training-serving skew | Same feature logic in training and serving |
| Experiment Tracking | MLflow, Weights & Biases |
| Model Registry | Versioned, staged models |
| Model Versioning | Track model + data + code together |
| Model Serving | REST/gRPC endpoints (★ Triton, TorchServe, BentoML, vLLM for LLMs) |
| Batch Inference | Scheduled bulk predictions |
| Real-time Inference | Low-latency APIs |
| ★ Streaming Inference | Kafka/Flink event-driven predictions |
| Model Monitoring | Latency, errors, prediction quality |
| Data Drift Detection | Input distribution changes (★ PSI, KS test) |
| Concept Drift Detection | Input→output relationship changes |
| Retraining Pipelines | Scheduled or drift-triggered retraining |
| A/B Testing | Compare model versions on live traffic |
| Canary Deployment | Gradual rollout |
| Shadow Deployment | Run without affecting users |
| Model Explainability | Explain decisions (see Pattern 25) |
| Model Quantisation | INT8/INT4 for smaller, faster models |
| Model Pruning | Remove unnecessary weights |
| Distillation | Teacher → smaller student |
| ONNX Deployment | Portable inference |
| Distributed Training | ★ Data parallel, model/tensor parallel, pipeline parallel, FSDP/ZeRO |
| ★ CI/CD/CT for ML | Tests for data, models and pipelines; continuous training |
| ★ Cost & latency optimisation | Batching, caching, autoscaling, GPU utilisation |

---

## 3. Additional pattern families ★

These families were missing from the original list and are important for an ML or AI engineer today.

### Pattern 21 ★ — Statistics, Experimentation and A/B Testing

| Pattern | What it does |
|---|---|
| Hypothesis testing | Null/alternative, p-values, Type I/II errors |
| t-test, z-test, chi-square, Mann-Whitney U | Compare means, proportions, distributions |
| Confidence intervals & bootstrap | Quantify uncertainty without heavy assumptions |
| Power analysis & sample size | How long to run an experiment |
| Multiple testing correction | Bonferroni, Benjamini-Hochberg (FDR) |
| A/B and multivariate testing | Randomised experiments for products and models |
| CUPED / variance reduction | Detect smaller effects with the same traffic |
| Sequential testing | Peek safely at running experiments |
| Interleaving | Faster online comparison for ranking systems |
| Simpson's paradox | Aggregates that reverse when split by group |

### Pattern 22 ★ — Large Language Models and Foundation Models

| Pattern | What it does |
|---|---|
| Pretraining & scaling laws | How data, parameters and compute trade off |
| Tokenisation (BPE, SentencePiece) | Text → tokens; why token counts matter |
| Instruction tuning / SFT | Teach a base model to follow instructions |
| RLHF | Reward model + PPO to align with human preferences |
| DPO / ORPO / KTO | Preference alignment without a separate RL loop |
| Parameter-Efficient Fine-Tuning | LoRA, QLoRA, adapters, prefix/prompt tuning |
| Prompt engineering | Zero/few-shot, chain-of-thought, structured output |
| In-context learning | Learning from examples in the prompt |
| Retrieval-Augmented Generation (RAG) | Chunking, embeddings, retrieval, re-ranking, grounding |
| Vector databases | pgvector, FAISS, Pinecone, Weaviate, Qdrant |
| Function / tool calling & agents | ReAct, planning, memory, multi-agent workflows |
| Inference optimisation | KV cache, continuous batching, speculative decoding, paged attention |
| Quantisation for LLMs | GPTQ, AWQ, GGUF, bitsandbytes |
| Context-length extension | RoPE scaling, long-context attention |
| LLM evaluation | Benchmarks, LLM-as-judge, human evaluation, RAG metrics (faithfulness, relevance) |
| Guardrails & safety | Prompt injection, jailbreaks, PII filtering, hallucination control |
| Multimodal LLMs | Vision-language models (LLaVA-style), audio-language models |

### Pattern 23 ★ — Computer Vision Tasks

| Pattern | What it does |
|---|---|
| Image classification | One label per image |
| Object detection | Boxes + labels: YOLO, SSD, Faster R-CNN, DETR |
| Semantic segmentation | Label per pixel: U-Net, DeepLab |
| Instance / panoptic segmentation | Separate objects: Mask R-CNN, Mask2Former |
| Promptable segmentation | Segment Anything (SAM) |
| Keypoint / pose estimation | Human pose, facial landmarks |
| OCR & document AI | Text detection + recognition, layout models |
| Image retrieval & similarity | Embeddings + nearest neighbours |
| Zero-shot vision | CLIP-style text-prompted classification |
| Video understanding | Action recognition, tracking (SORT, DeepSORT) |
| Image augmentation | Flip, crop, color jitter, Mixup, CutMix |
| Detection metrics | IoU, mAP, Dice score |

### Pattern 24 ★ — Speech and Audio ML

| Pattern | What it does |
|---|---|
| Audio features | Waveform, spectrogram, mel-spectrogram, MFCC |
| Speech recognition (ASR) | CTC, RNN-T, attention seq2seq, Whisper |
| Text-to-speech (TTS) | Tacotron, FastSpeech, neural vocoders |
| Speaker identification / diarisation | Who spoke when |
| Audio classification | Sound events, keyword spotting |
| Self-supervised speech | wav2vec 2.0, HuBERT |
| Metrics | Word error rate (WER), MOS |

### Pattern 25 ★ — Explainability and Interpretability

| Pattern | What it does |
|---|---|
| Intrinsically interpretable models | Linear models, small trees, GAMs, rule lists |
| Global feature importance | Permutation importance, gain/split importance |
| SHAP | Shapley-value contributions per prediction |
| LIME | Local surrogate model around one prediction |
| Partial Dependence & ICE plots | How a feature changes predictions |
| Counterfactual explanations | "What would change the decision?" |
| Saliency / Grad-CAM / Integrated Gradients | Explain neural network predictions |
| Attention visualisation (with caution) | Inspect transformer attention patterns |
| Mechanistic interpretability | Probing, circuits, sparse autoencoders on LLMs |

### Pattern 26 ★ — Responsible AI: Fairness, Robustness, Privacy

| Pattern | What it does |
|---|---|
| Fairness metrics | Demographic parity, equalised odds, equal opportunity |
| Bias mitigation | Pre-processing (reweighing), in-processing, post-processing |
| Adversarial examples | FGSM, PGD attacks; adversarial training |
| Out-of-distribution detection | Know when the input is unlike the training data |
| Uncertainty quantification | Deep ensembles, MC dropout, conformal prediction |
| Differential privacy | DP-SGD, privacy budgets |
| Federated learning & secure aggregation | Train without centralising raw data |
| Model cards & datasheets | Document intended use and limitations |
| Data poisoning & model extraction | Security threats to ML systems |

### Pattern 27 ★ — Loss Functions (cross-cutting)

The loss *defines the task*. Knowing which loss to use is like knowing which data structure to use in DSA.

| Task | Loss |
|---|---|
| Regression | MSE, MAE, Huber, log-cosh, quantile (pinball) |
| Binary classification | Binary cross-entropy (log loss), hinge |
| Multiclass | Categorical cross-entropy, ★ label smoothing |
| Imbalanced classification | Weighted cross-entropy, focal loss |
| Segmentation | Dice loss, IoU / Jaccard loss |
| Ranking | Pairwise (RankNet), LambdaRank, softmax listwise |
| Metric / embedding learning | Contrastive, triplet, InfoNCE, ArcFace |
| Generative | Reconstruction + KL (VAE), adversarial (GAN), denoising score matching (diffusion) |
| Distribution matching | KL divergence, Wasserstein distance |

### Pattern 28 ★ — Data-Centric ML

Better data often beats a better model.

| Pattern | What it does |
|---|---|
| Data labelling & annotation | Guidelines, inter-annotator agreement |
| Learning with noisy labels | Confident learning (cleanlab), robust losses |
| Data augmentation | Images, text (back-translation), time series, tabular (SMOTE) |
| Synthetic data | Simulation, generative models, LLM-generated data |
| Deduplication & cleaning | Near-duplicate removal (MinHash), outlier filtering |
| Dataset versioning & lineage | Reproducible training data |
| Sampling strategies | Stratified, importance, hard-negative mining |

---

## 4. Specialised patterns you should not miss

| Pattern | Topics |
|---|---|
| Imbalanced Learning | SMOTE, ADASYN, undersampling, class weights, focal loss |
| Online Learning | Incremental learning, SGDClassifier, concept drift adaptation |
| Transfer Learning | Fine-tuning, feature extraction, domain adaptation |
| Multi-task Learning | Shared representations, task-specific heads |
| Meta Learning | MAML, prototypical networks, few-shot learning |
| Active Learning | Uncertainty sampling, query-by-committee |
| Federated Learning | Distributed training without centralising raw data |
| Continual Learning | Catastrophic forgetting, rehearsal, EWC regularisation |
| Domain Adaptation | Transfer between different data distributions |
| Survival Analysis | Kaplan-Meier, Cox Proportional Hazards, survival forests |
| Probability Calibration | Platt scaling, isotonic regression, temperature scaling |
| Conformal Prediction | Prediction sets/intervals with coverage guarantees |
| Multi-Label Learning | Binary relevance, classifier chains |
| Weak Supervision | Noisy labels, labelling functions, Snorkel |
| Privacy-Preserving ML | Differential privacy, secure aggregation |
| AutoML | Automated feature/model selection, tuning |
| Hyperparameter Optimisation | Grid, random, Bayesian optimisation, Optuna, ★ Hyperband/ASHA |
| Neural Architecture Search | Automated architecture discovery |
| Multimodal Learning | Text + image + audio + video |
| Continual Adaptation | Test-time adaptation, online adaptation |
| ★ Metric Learning | Siamese networks, triplet loss, face verification |
| ★ Kernel Methods | Kernel trick, RBF/polynomial kernels, kernel ridge |
| ★ Information Theory for ML | Entropy, cross-entropy, KL divergence, mutual information |
| ★ Tabular Deep Learning | TabNet, FT-Transformer, TabPFN |
| ★ Learning to Defer / Human-in-the-loop | Route uncertain cases to humans |
| ★ Edge / TinyML | On-device inference, quantisation-aware training |
| ★ Geospatial ML | Spatial features, spatial cross-validation, kriging |
| ★ Positive-Unlabelled (PU) Learning | Only positives are labelled (e.g., confirmed fraud) |
| ★ Knowledge Distillation | Soft targets, teacher–student training |

---

## 5. Recommended learning sequence

Don't learn everything at once. Later stages depend on the earlier foundations.

**Stage 1 — Mathematical foundations**
1. Linear Algebra
2. Vectors and Matrices
3. Matrix Multiplication
4. Eigenvalues and Eigenvectors
5. Calculus
6. Derivatives and Partial Derivatives
7. Chain Rule
8. Gradients
9. Probability
10. Conditional Probability and Bayes' Theorem
11. Statistics
12. Mean, Median, Variance and Standard Deviation
13. Distributions
14. Hypothesis Testing
15. Correlation and Covariance
    - ★ SVD and matrix decompositions
    - ★ Information theory (entropy, cross-entropy, KL divergence)
    - ★ Maximum likelihood estimation
    - ★ Convex optimisation basics

**Stage 2 — Python and data processing**

16. Python Fundamentals
17. NumPy
18. Pandas
19. Matplotlib
20. Seaborn
21. Exploratory Data Analysis (EDA)
22. Data Cleaning
23. Data Transformation
24. Missing Value Handling
25. Outlier Detection
    - ★ SQL for analytics (joins, window functions)
    - ★ Polars / Spark for larger data

**Stage 3 — Core machine learning**

26. Supervised Learning
27. Linear Regression
28. Logistic Regression
29. KNN
30. Naive Bayes
31. Decision Trees
32. Random Forest
33. SVM
34. Clustering
35. K-Means
36. DBSCAN
37. PCA
38. Feature Engineering
39. Model Evaluation
40. Cross Validation
41. Overfitting and Underfitting
    - ★ Bias-variance tradeoff and regularisation (L1/L2)
    - ★ Data leakage
    - ★ scikit-learn Pipelines (move from Stage 8 to here)

**Stage 4 — Advanced classical ML**

42. Gradient Boosting
43. XGBoost
44. LightGBM
45. CatBoost
46. Ensemble Learning
47. Anomaly Detection
48. Imbalanced Classification
49. Recommendation Systems
50. Time Series Analysis
51. Hyperparameter Tuning
52. Model Explainability
53. Causal ML Fundamentals
    - ★ A/B testing and experiment design
    - ★ Probability calibration and threshold tuning

**Stage 5 — Deep learning**

54. Neural Network Fundamentals
55. Forward Propagation
56. Backpropagation
57. Activation Functions
58. Loss Functions
59. Optimisers
60. Regularisation
61. CNN
62. RNN
63. LSTM and GRU
64. Attention Mechanism
65. Transformers
66. Transfer Learning
67. Autoencoders
    - ★ Weight initialisation, normalisation layers, residual connections
    - ★ Training debugging (overfit one batch, learning-rate finder, gradient checks)

**Stage 6 — Modern AI**

68. NLP
69. Embeddings
70. Self-supervised Learning
71. Foundation Models
72. Large Language Models
73. Tokenisation
74. Transformer Internals
75. Pretraining
76. Fine-tuning
77. LoRA and QLoRA
78. Retrieval-Augmented Generation (RAG)
79. Vector Databases
80. Semantic Search
81. Reranking
82. Multimodal Models
83. Diffusion Models
84. AI Agents
    - ★ Alignment: RLHF and DPO
    - ★ LLM evaluation and guardrails
    - ★ LLM inference optimisation (KV cache, batching, quantisation)

**Stage 7 — Specialisations**

85. Reinforcement Learning
86. Graph ML
87. Causal ML
88. Generative AI
89. Advanced Time Series
90. Computer Vision
91. Speech and Audio ML
92. Probabilistic ML
93. Optimisation Algorithms
94. Advanced Recommendation Systems
    - ★ Survival analysis
    - ★ Conformal prediction and uncertainty quantification

**Stage 8 — Production ML / MLOps**

95. Scikit-learn Pipelines
96. PyTorch
97. TensorFlow / Keras
98. MLflow
99. Docker
100. FastAPI
101. Model Serving
102. Batch and Streaming Inference
103. Model Monitoring
104. Data and Concept Drift
105. AWS SageMaker
106. Distributed Training
107. Model Deployment
108. CI/CD for ML
    - ★ Feature stores and training-serving skew
    - ★ Data validation and data versioning
    - ★ Kubernetes basics for ML workloads
    - ★ LLM serving (vLLM, TGI) and cost monitoring

---

## 6. How to recognise which pattern to use

The ML version of spotting a DSA pattern from the problem statement.

| Your problem | Pattern to consider |
|---|---|
| Predict a numerical value | Regression |
| Predict a category | Classification |
| Predict a range / uncertainty band | ★ Quantile regression, conformal prediction |
| Predict counts (calls per hour) | ★ Poisson regression |
| Find hidden groups | Clustering |
| Find unusual behaviour | Anomaly Detection |
| Predict future values | Time-Series Forecasting |
| Recommend products | Recommendation Systems |
| Reduce the number of features | Dimensionality Reduction |
| Find relationships between products | Association Rule Mining |
| Have limited labelled data | Semi-supervised / ★ active learning / transfer learning |
| Have no labelled data | Unsupervised / Self-supervised Learning |
| Only positives are labelled | ★ PU learning |
| Rare positive class | ★ Imbalanced learning + PR-AUC |
| Combine multiple models | Ensemble Learning |
| Tabular data, want the best accuracy fast | ★ Gradient boosting (LightGBM/XGBoost/CatBoost) |
| Learn through rewards | Reinforcement Learning |
| Choose between options online with feedback | ★ Multi-armed / contextual bandits |
| Generate new images or text | Generative Models |
| Understand text | NLP |
| Answer questions over private documents | ★ RAG (LLM + retrieval + re-ranking) |
| Understand images | Computer Vision |
| Understand speech | ★ Speech/Audio ML |
| Understand relationships between entities | Graph ML |
| Predict the impact of an intervention | Causal ML |
| Compare two product/model versions | ★ A/B testing |
| Rank search results | Learning to Rank |
| Find similar items fast | ★ Embeddings + ANN search |
| Predict risk over time | Survival Analysis |
| Make predictions with uncertainty guarantees | Conformal Prediction |
| Train on continuously arriving data | Online Learning |
| Explain a model decision | ★ SHAP / LIME / counterfactuals |
| Make the model smaller/faster | ★ Quantisation, pruning, distillation |
| Deploy predictions into applications | MLOps |

---

## 7. DSA vs ML: how your thinking changes

| DSA | Machine Learning |
|---|---|
| Identify the problem pattern | Identify the learning task |
| Choose a data structure | Choose a model architecture |
| Choose an algorithm | Choose a learning algorithm and ★ loss function |
| Brute force first | ★ Simple baseline first (mean, majority class, last value) |
| Optimise time complexity | Optimise prediction quality and cost |
| Analyse space complexity | Analyse memory and compute |
| Test edge cases | Test generalisation, robustness and ★ data slices |
| Write code | Train and evaluate the model |
| Deploy the application | Deploy **and monitor** the model (it degrades over time) |

**Worked example: reduce electricity consumption in a building**

```
Historical sensor data (temperature, occupancy, time, power usage)
        │
        ▼
Feature engineering ── lags, rolling stats, calendar, weather
        │
        ├──► Forecasting ──────────── predict future demand
        ├──► Anomaly detection ────── flag unusual consumption
        ├──► Causal analysis ★ ────── did the last change actually save energy?
        └──► Optimisation / RL ────── better schedules and control policies
        │
        ▼
Production system ── backend APIs + model serving + monitoring + retraining
```

As in DSA, where one problem can combine hashing, prefix sums and a sliding window, one real ML problem usually combines several patterns.

---

## 8. What to prioritise

You don't need to master all three directions.

**AI / ML Engineer** *(recommended starting point)*: build models and integrate them into applications.
- Python, NumPy, Pandas
- Statistics and mathematics
- Classical ML, feature engineering
- PyTorch
- Transformers and LLMs
- RAG and vector databases
- FastAPI and MLOps

**ML Research Engineer**: improve algorithms, architectures and training methods.
- Advanced mathematics, deep learning, optimisation
- Probabilistic ML, reinforcement learning
- Research papers, distributed training

**AI Backend / AI Systems Engineer**: build infrastructure around models.
- Python, Java / Node.js
- Model serving, LLM APIs, RAG, vector databases
- Distributed systems, GPU inference fundamentals
- Model monitoring, AI agent infrastructure

With a backend engineering background, start with AI/ML Engineer foundations and move gradually towards AI systems engineering. Your backend skills transfer directly to serving, pipelines and monitoring.

---

## 9. Progress checklist

Tick a family only when you understand its algorithms, its maths, and its practical implementation.

- [ ] Mathematics and Statistics
- [ ] Python and Data Processing
- [ ] Supervised Learning
- [ ] Unsupervised Learning
- [ ] Semi-supervised Learning
- [ ] Self-supervised Learning
- [ ] Ensemble Learning
- [ ] Anomaly Detection
- [ ] Recommendation Systems
- [ ] Time-Series ML
- [ ] Deep Learning
- [ ] CNN and Computer Vision
- [ ] RNN and Sequence Models
- [ ] Transformers
- [ ] Reinforcement Learning
- [ ] Generative Models
- [ ] NLP
- [ ] Graph Machine Learning
- [ ] Probabilistic ML
- [ ] Causal Machine Learning
- [ ] Ranking and Search
- [ ] Optimisation Algorithms
- [ ] Feature Engineering
- [ ] Model Evaluation
- [ ] MLOps and Production ML
- [ ] Transfer and Continual Learning
- [ ] Advanced Specialisations
- [ ] ★ Statistics, Experimentation and A/B Testing
- [ ] ★ LLMs and Foundation Models
- [ ] ★ Computer Vision Tasks
- [ ] ★ Speech and Audio ML
- [ ] ★ Explainability and Interpretability
- [ ] ★ Responsible AI (Fairness, Robustness, Privacy)
- [ ] ★ Loss Functions
- [ ] ★ Data-Centric ML

**Final advice:** don't try to learn 100 algorithms before building something. After the foundations, start small projects:
1. Electricity consumption forecasting (baseline → LightGBM with lags → evaluation with walk-forward CV)
2. Anomaly detection on the same data
3. An optimisation/scheduling layer on top
4. ★ A small RAG app over your own notes, with evaluation

The goal is to understand the maths, implement the algorithms, evaluate them properly, and then build production-grade systems.
