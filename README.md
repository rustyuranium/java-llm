# java-llm

A Java-based project focused on understanding and implementing the mathematical and architectural foundations behind Artificial Intelligence and Large Language Models (LLMs).

Rather than relying on high-level machine-learning frameworks, this project builds the core components of an LLM from scratch in pure Java—from low-level linear algebra and memory management to neural network layers and training loops.

## Project Goals

The primary goal is to understand how modern AI systems work internally by designing, implementing, and testing every layer of the stack manually.

### Key Objectives
* **Mathematical Foundations:** Implement linear algebra, calculus, and probability operations directly in Java.
* **Memory & Performance:** Explore cache-friendly data layouts, primitive array storage, and low-overhead numerical computations.
* **Neural Network Mechanics:** Build forward propagation, automatic/manual backpropagation, and gradient-based optimizers from the ground up.
* **LLM Architecture:** Implement tokenization, embeddings, attention mechanisms, and Transformer blocks.
* **Engineering Discipline:** Maintain clean architecture, strict input validation, and comprehensive unit testing as the codebase scales.

## Technology Stack

| Technology | Purpose |
| :--- | :--- |
| **Java** | Core implementation language |
| **Gradle** | Build automation and dependency management |
| **JUnit 5** | Unit testing and numerical verification |
| **Git** | Version control |
| **IntelliJ IDEA** | Development environment |

## 📁 Project Architecture

The repository is structured as a multi-package Gradle project that separates low-level numerical primitives from higher-level model components:

```text
ChatBot
├───.gradle
├───.idea
├───app
│   ├───build
│   └───src
│       ├───main
│       │   ├───java
│       │   │   └───org
│       │   │       ├───app
│       │   │       ├───chat
│       │   │       ├───data
│       │   │       ├───lm
│       │   │       ├───math
│       │   │       ├───nn
│       │   │       ├───tokeniser
│       │   │       ├───training
│       │   │       └───ui
│       │   └───resources
│       └───test
│           ├───java
│           │   └───org
│           │       ├───chat
│           │       ├───data
│           │       ├───lm
│           │       ├───math
│           │       ├───nn
│           │       ├───tokeniser
│           │       └───training
│           └───resources
├───build/
├───gradle/
├───workspace/
├── gradlew
├── gradlew.bat
├── settings.gradle
└── README.md
```

> **Note:** As the project progresses through the roadmap, new packages (such as `nn`, `tokenizer`, `optim`, and `transformer`) will be introduced alongside `org.math`.

## Core Design Principles

Building an LLM from scratch requires balancing several engineering trade-offs:

* **Memory Efficiency:** Utilizing flat primitive `float[]` arrays in row-major order rather than nested objects or `double` arrays to reduce memory footprint and improve CPU cache locality.
* **Performance vs. Safety:** Exploring both strictly validated general-purpose operations and fast-path routines with stricter preconditions to understand computational bottlenecks.
* **Numerical Precision:** Designing operations and test suites around floating-point tolerances to ensure stability during matrix multiplications and gradient updates.

## Current Progress

The project is currently focused on establishing a reliable, well-tested numerical computing layer:

* **Linear Algebra Engine (`org.math`):** Implemented dense 2D matrix abstractions supporting element-wise arithmetic, scalar operations, transposition, standard and optimized matrix multiplication, row-vector broadcasting, reductions, and tolerance-based comparisons.
* **Automated Testing:** Verified core numerical operations, edge cases, and dimension validations with a passing suite of **25 JUnit 5 unit tests**.

### Running the Test Suite

Execute the test suite via Gradle from the project root:

**Windows:**
```powershell
.\gradlew.bat test
```

**Linux / macOS:**
```bash
./gradlew test
```

## Development Roadmap

This project is an active work in progress. The roadmap outlines the planned progression from raw math to a functioning language model:

### Phase 1: Numerical Foundations
- [x] Flat row-major dense matrix representation
- [x] Element-wise arithmetic, broadcasting, and reductions
- [x] Standard and optimized matrix multiplication
- [x] Comprehensive JUnit 5 test coverage
- [ ] Tensor abstractions and multi-dimensional operations

### Phase 2: Neural Network Building Blocks
- [ ] Activation functions (ReLU, GELU, Softmax)
- [ ] Loss functions (Cross-Entropy, MSE)
- [ ] Gradient computation and backpropagation engine
- [ ] Optimization algorithms (SGD, AdamW)

### Phase 3: Transformer & Language Modeling
- [ ] Subword tokenization
- [ ] Token and positional embeddings
- [ ] Scaled dot-product and multi-head self-attention
- [ ] Transformer encoder/decoder blocks
- [ ] End-to-end training and text generation loop

## Development Approach

This repository is built as a hands-on engineering and learning exercise. AI tools are utilized for architectural brainstorming, mathematical derivations, code reviews, and edge-case test ideas, while all Java code is authored, debugged, and refined manually.

## Author

**Kashinath Anoop**  
Exploring Java, numerical computing, linear algebra, calculus, and Artificial Intelligence—one layer of abstraction at a time.
