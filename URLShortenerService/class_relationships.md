# URL Shortener Service — Class Relationships Explained

---

## Relationship Type Primer

| Relationship | Symbol | Meaning | In Java |
|---|---|---|---|
| **Composition** | `◆───` | Owner creates & owns the child; child can't live without owner | Field instantiated in constructor; `private final` |
| **Aggregation** | `◇───` | Owner holds a reference but doesn't control lifecycle | Field injected from outside; object exists independently |
| **Dependency (Uses-A)** | `- - →` | Uses another class but doesn't hold it long-term | Method parameter or local variable |
| **Association (Stores)** | `───→` | Holds a reference for ongoing use | Field, but both can exist independently |
| **Realization (Implements)** | `- - ▷` | Fulfils a contract defined by an interface | `implements` keyword |
| **Inheritance (Is-A)** | `───▷` | Extends another class | `extends` keyword |

> **Note:** There is no inheritance (`extends`) in this codebase — all extension is via **interfaces** (Strategy pattern). This is intentional: *"favour composition over inheritance"*.

---

## Full Relationship Map

```
                           ┌──────────────────────────┐
                           │    UrlShortenerSystem     │  ← Facade (entry point)
                           │  (Composition)            │
                           └────────────┬─────────────┘
                        ◆──────────────┘
                        │              ◆──────────────────────────────────┐
                        ▼                                                  ▼
          ┌─────────────────────────┐                   ┌──────────────────────────────┐
          │   UrlShortenerService   │                   │      AnalyticsService         │
          └──────────┬──────────┬──┘                   └──────────────┬───────────────┘
                     │          │                                       │ ◆ (Composition)
                 ◆   │      ◇   │                                       ▼
       (Composition) │ (Aggregation)                   ┌──────────────────────────────┐
                     │          │                       │     AnalyticsManager          │
                     ▼          ▼                       └──────────────┬───────────────┘
          ┌──────────────┐  ┌──────────────────────┐                  │ (Association/Stores)
          │  UrlManager  │  │  ShortenerStrategy   │◁ - - - ┐         ▼
          └──────┬───────┘  │    <<interface>>     │        │  ┌────────────────┐
                 │ (Stores) └──────────────────────┘        │  │   Analytics    │
                 ▼                      ▲ - - - - - - - - - ┤  └────────────────┘
          ┌────────────┐       implements│            │
          │  ShortUrl  │           ┌────┴──────────┐ │ implements
          └────────────┘           │ Base62Strategy│ │
                                   └───────────────┘ │
                                                 ┌───┴──────────────┐
                                                 │HashBasedStrategy │───→ UrlManager
                                                 └──────────────────┘  (Dependency — design smell)
```

---

## Every Relationship, Explained

---

### 1. `UrlShortenerSystem` ◆─── `UrlShortenerService` — **Composition**

```java
public class UrlShortenerSystem {
    private final UrlShortenerService urlShortenerService; // ← final field
    ...
    public UrlShortenerSystem(UrlShortenerService urlShortenerService, ...) {
        this.urlShortenerService = urlShortenerService;
    }
}
```

**Why Composition?**  
`UrlShortenerSystem` is the Facade — it has no purpose without its child services. The system's identity **IS** the combination of these services. Passing via constructor (constructor injection) ensures the system is always in a valid state — you can never create a `UrlShortenerSystem` without its services.

**Why `private final`?**  
The reference must never change at runtime. Using `final` communicates intent to the next developer and prevents accidental reassignment.

---

### 2. `UrlShortenerSystem` ◆─── `AnalyticsService` — **Composition**

Same reasoning as above. The system owns analytics as an inseparable concern — you can't run a URL shortener without tracking clicks. Swapping analytics requires changing the system's construction, which is intentional.

---

### 3. `UrlShortenerService` ◆─── `UrlManager` — **Composition**

```java
public class UrlShortenerService {
    private final UrlManager urlManager;
    ...
}
```

**Why Composition?**  
`UrlShortenerService` IS the persistence gateway for URLs. Without a `UrlManager` it cannot function. The service controls *when* URLs are added/retrieved — the manager just does the actual storing. This is the **Repository pattern**: the service holds the repository as a composed piece.

---

### 4. `UrlShortenerService` ◇─── `ShortenerStrategy` — **Aggregation**

```java
public class UrlShortenerService {
    private final ShortenerStrategy shortenerStrategy; // interface reference
    ...
    public UrlShortenerService(UrlManager urlManager, ShortenerStrategy shortenerStrategy) { ... }
}
```

**Why Aggregation, not Composition?**  
The `ShortenerStrategy` object (`Base62Strategy`, `HashBasedStrategy`, etc.) is **created outside** `UrlShortenerService` and injected in. The strategy exists independently — you could share the same `Base62Strategy` instance across multiple services if needed. The service doesn't control the strategy's lifecycle.

**Why an interface reference?**  
This is the core of the **Strategy pattern**. By referencing `ShortenerStrategy` (the interface) instead of `Base62Strategy` (the concrete class), the service is completely decoupled from the algorithm. Swapping strategies requires zero changes to `UrlShortenerService`.

---

### 5. `Base62Strategy` ─ ─ ▷ `ShortenerStrategy` — **Realization (Implements)**

```java
public class Base62Strategy implements ShortenerStrategy { ... }
public class HashBasedStrategy implements ShortenerStrategy { ... }
```

**Why an interface and not an abstract class?**  
These strategies share no common *state* or *behaviour* — only a **contract** (`generateShortUrl`). An abstract class would be overkill and would introduce coupling. The interface lets any class implement it without forcing a class hierarchy.

**Key design win for Base62Strategy:**  
Unlike `HashBasedStrategy`, `Base62Strategy` has **no dependency on `UrlManager`**. It's a pure function: `id → encoded string`. This is cleaner — a strategy should only know *how to generate a code*, not how to check if it's already used.

```
HashBasedStrategy  →  depends on UrlManager  (design smell — reaches into storage)
Base62Strategy     →  depends on nothing       (pure algorithm — ideal)
```

---

### 6. `AnalyticsService` ◆─── `AnalyticsManager` — **Composition (post-fix)**

```java
public class AnalyticsService {
    private final AnalyticsManager analyticsManager;   // ← injected, owned

    public AnalyticsService(AnalyticsManager analyticsManager) {
        this.analyticsManager = analyticsManager;
    }
}
```

**The Bug This Fixed:**  
Before the fix, `AnalyticsService` had its own `ConcurrentHashMap<String, Analytics>` — completely separate from `AnalyticsManager`'s map. This meant:
- Adding analytics via `UrlShortenerSystem` → stored in `AnalyticsService`'s map
- Querying via `AnalyticsManager` → looked in a *different, empty map*
- Two sources of truth → data inconsistency

**After the fix:**  
`AnalyticsService` owns `AnalyticsManager` as its single storage. All reads/writes go through one map. The **service layer is pure orchestration**; the **manager layer owns state**.

---

### 7. `UrlManager` ───→ `ShortUrl` — **Association (Stores)**

```java
public class UrlManager {
    private final ConcurrentHashMap<String, ShortUrl> urlMap = new ConcurrentHashMap<>();
}
```

**Why Association (not Composition)?**  
`ShortUrl` objects are created by `UrlShortenerService` (via `new ShortUrl(...)`) and merely *stored* in `UrlManager`. The manager didn't create them — it's a dumb storage container. `ShortUrl` has meaning independent of `UrlManager` (it carries business data: the URL, TTL, active status).

**Why `ConcurrentHashMap`?**  
Thread-safe under concurrent reads and writes without locking the entire map (unlike `Collections.synchronizedMap`). Perfect for a URL shortener where many threads may read/write simultaneously.

---

### 8. `AnalyticsManager` ───→ `Analytics` — **Association (Stores)**

```java
public class AnalyticsManager {
    private final ConcurrentHashMap<String, Analytics> analyticsMap = new ConcurrentHashMap<>();
}
```

Same reasoning as above. `Analytics` objects are created by `UrlShortenerSystem` (`new Analytics()`) and handed to `AnalyticsManager` for storage. The manager stores; it doesn't own the lifecycle.

**Why `ConcurrentLinkedDeque<Long>` inside `Analytics`?**  
Timestamps are appended (never removed). A `ConcurrentLinkedDeque` is an unbounded, thread-safe queue — O(1) appends with no locking needed.

---

## Layer-by-Layer Dependency Flow

```
[Demo.java]  ← wires everything together (composition root / DI container)
     │
     ▼
[UrlShortenerSystem]  ← Facade: single public API
     │                    hides all complexity below
     ├──────────────────────────────────────┐
     ▼                                      ▼
[UrlShortenerService]             [AnalyticsService]
     │          │                           │
     │          │ (Strategy)                │ (delegates)
     ▼          ▼                           ▼
[UrlManager]  [ShortenerStrategy]   [AnalyticsManager]
     │           ▲        ▲               │
     │       [Base62]  [HashBased]        │
     ▼                                    ▼
[ShortUrl]                          [Analytics]
```

**Rule:** Each layer only talks to the layer directly below it.  
`UrlShortenerSystem` never touches `UrlManager` or `Analytics` directly — it goes through the service layer. This is the **Law of Demeter**.

---

## What Each Relationship Enables

| Relationship | Benefit |
|---|---|
| **Facade (`UrlShortenerSystem`)** | One stable API — internals can be refactored freely |
| **Strategy pattern** | Swap `Base62Strategy` → `SnowflakeStrategy` without touching service code |
| **Constructor injection** | Easy to unit test — just pass mock implementations |
| **Interfaces** | Mock-friendly; enables testing `UrlShortenerService` without real storage |
| **`private final` fields** | Immutable wiring — no accidental state change after construction |
| **`ConcurrentHashMap`** | Thread-safe in-memory store — production would swap for Redis/Postgres |

---

## Testability View

Because all dependencies are **injected via constructor** (not `new`'d inside), you can test each layer in isolation:

```java
// Unit test UrlShortenerService with a mock strategy
ShortenerStrategy mockStrategy = longUrl -> "fixed-code";
UrlManager urlManager = new UrlManager();
UrlShortenerService service = new UrlShortenerService(urlManager, mockStrategy);

assertEquals("fixed-code", service.shortenUrl("https://example.com"));
```

```java
// Unit test AnalyticsService with a mock manager
AnalyticsManager mockManager = mock(AnalyticsManager.class);
AnalyticsService service = new AnalyticsService(mockManager);
// verify delegation happens
```

This is **Dependency Inversion Principle (DIP)** in action — high-level modules (`UrlShortenerService`) depend on abstractions (`ShortenerStrategy` interface), not concrete implementations.
