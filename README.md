# ARIANE: Agentic Knowledge Notarization Engine

ARIANE is a next-generation knowledge management system that combines **Agentic AI**, **Semantic Reasoning (OWL2)**, and **Blockchain Notarization** to create a deterministic, verifiable, and observable knowledge pipeline.

Built with Java 21 and a clean Hexagonal Architecture, ARIANE transforms unstructured text into structured, semantically validated knowledge nodes, permanently anchored on the blockchain for absolute integrity.

---

## 🏗️ Architecture & Core Principles

ARIANE follows **Domain-Driven Design (DDD)** and **Hexagonal Architecture** principles to ensure strict separation between business logic and infrastructure.

- **Domain Layer**: Defines the core entities (`KnowledgeNode`, `ArianeState`) and port interfaces.
- **Usecase Layer**: Orchestrates the workflow using **LangGraph4j**, implementing complex agentic patterns with retries and self-correction.
- **Infrastructure Layer**: Implements adapters for:
    - **Extraction**: LLM-based extraction (Ollama/LangChain4j).
    - **Validation**: OWL2 Reasoning using Apache Jena.
    - **Persistence**: Knowledge Graph storage in Neo4j.
    - **Notarization**: Blockchain anchoring via Web3j.
    - **Monitoring**: Observability stack with Micrometer, Prometheus, and Grafana.

---

## 🚀 Key Features

### 1. Agentic Workflow (LangGraph4j)
A stateful graph-based workflow that handles the entire lifecycle of a knowledge node:
`Extraction` → `Validation` ↔ `Retry (Self-Correction)` → `Persistence` → `Notarization`.

### 2. Semantic Integrity (OWL2 / Jena)
Every extraction is validated against a formal **OWL2 Ontology**. The system uses a complete reasoner to detect logical inconsistencies or missing mandatory properties before data is persisted.

### 3. Blockchain Anchoring (Web3j / Ethereum)
Knowledge nodes are summarized into a cryptographic hash and anchored on an Ethereum-compatible blockchain (Anvil for dev). This provides a permanent, immutable timestamped proof of knowledge existence.

### 4. Real-time Observability
A complete monitoring stack is integrated:
- **Custom Metrics**: Track success rates, logic violations, and workflow latency.
- **Grafana Dashboard**: Auto-provisioned cockpit for real-time visualization of the agentic state.

---

## 🛠️ Getting Started

### Prerequisites
- **Java 21**
- **Maven 3.9+**
- **Docker & Docker Compose**

### 1. Start Infrastructure
Launch the database, blockchain node, and monitoring stack:
```bash
docker compose up -d
```

### 2. Build and Run
Build the entire project and launch the ARIANE engine:
```bash
mvn clean install -DskipTests
mvn -pl ariane-app spring-boot:run
```

---

## 📊 Monitoring & Observability

- **Prometheus UI**: [http://localhost:9090](http://localhost:9090)
- **Grafana Dashboard**: [http://localhost:3000/d/ariane-dash](http://localhost:3000/d/ariane-dash)
  - *Login: admin / ariane-password*
- **Metrics Endpoint**: `http://localhost:8083/actuator/prometheus`

---

## 📂 Project Structure

```text
ariane-project/
├── ariane-domain/          # Core entities and port interfaces
├── ariane-usecase/         # LangGraph4j workflow orchestration
├── ariane-infrastructure/  # Technologic adapters (Neo4j, Jena, Web3j, Prometheus)
└── ariane-app/             # Spring Boot configuration and runner
```

---

## ⚖️ License
ARIANE is designed for sovereign knowledge management and secure notarization.
