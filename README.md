# HFT-Nexus: High-Frequency Trading Platform

> Production-grade concurrent trading system demonstrating expert-level Java concurrency

## 🎯 Highlights

- ⚡ **639μs** average order processing latency
- ✅ **100%** order success rate
- 🧪 **6/6** tests passing
- 🔒 **5** thread-safe order book implementations
- 🚀 **Lock-free** data structures (Treiber Stack, Michael-Scott Queue)

## 🏗️ What's Inside

### Order Book Implementations
1. **SynchronizedOrderBook** - Basic `synchronized` keyword
2. **ReentrantLockOrderBook** - Explicit locks with fairness
3. **ReadWriteLockOrderBook** - Optimized for read-heavy workloads
4. **StampedLockOrderBook** - Optimistic reading (Java 8+)
5. **LockFreeOrderBook** - CAS-based, zero locks

### Components
- Complete trading system with monitoring
- Order matching engine
- Lock-free stack & queue
- Async order processor (CompletableFuture)
- High-performance order book
- Market data pipeline
- Comprehensive test suite

## 🚀 Quick Start
```bash
# Build
mvn clean package

# Run system
mvn exec:java -Dexec.mainClass="com.hftnexus.system.CompleteTradingSystem"

# Run tests
mvn test
```

## 📚 Concepts Covered

- Thread fundamentals & lifecycle
- Synchronization (synchronized, locks, conditions)
- Executor framework & thread pools
- CompletableFuture async programming
- Atomic variables (AtomicInteger, LongAdder)
- Concurrent collections (ConcurrentHashMap, BlockingQueue)
- Lock-free algorithms (CAS operations)
- Memory visibility & volatile
- Production patterns (shutdown, monitoring, error handling)

## 💼 Built For

- FAANG interviews (Google, Amazon, Meta)
- Quantitative finance firms (Jane Street, Citadel)
- Senior/Staff engineering positions

## 📊 Stats

- **42 Java classes**
- **10,000+ lines of code**
- **6 comprehensive test classes**
- **100% test pass rate**
- **Sub-millisecond latency**

## 🎓 Author

**Diksha Sahare**  
Northeastern University  
Tech: Java 17, Maven, JUnit 5, CompletableFuture, Lock-Free Algorithms

## 📝 License

MIT License
