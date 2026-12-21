# Module KiwiRegistry

A lightweight, type-safe, and immutable registry library for Kotlin.

kiwi-registry lets you define typed registries, fill them through a DSL or
reusable contributors, validate them, and expose them as an immutable
[io.github.kiwiwhale.kiwiregistry.core.RegistryGraph]. A thread-safe
[io.github.kiwiwhale.kiwiregistry.provider.RegistryProvider] lets you swap the
current graph atomically at runtime.

> **Early development.** APIs and implementation are subject to change.

## Installation

```kotlin
dependencies {
    implementation("io.github.kiwiwhale:kiwi-registry:2.0.0")
}
```

## Quick start

```kotlin
data class User(val name: String, val level: Int)

// 1. A key carries namespace, name, and key/value types.
val USER_REGISTRY = registryKey<String, User>("example", "users")

// 2. Build an immutable graph.
val graph = registryGraph {
    registry(USER_REGISTRY) {
        add("admin", User("Administrator", 100))
        add("guest", User("Guest", 1))
    }
}

// 3. Read entries.
val users = graph[USER_REGISTRY]
println(users["admin"]) // User(name=Administrator, level=100)
```

## Where to start

| I want to...                                  | Look at                                                                 |
|-----------------------------------------------|-------------------------------------------------------------------------|
| Define a registry and add entries             | `registryKey`, `registryGraph` (dsl, core)                              |
| Let independent modules add entries           | `RegistryContributor` (builder)                                         |
| Reject bad configuration before building      | `validate { }` and `RegistryValidationScope` (dsl, validation)          |
| Combine graphs                                | `RegistryGraph.merge` (core)                                            |
| Replace the live graph at runtime             | `RegistryProvider` (provider)                                           |
| Handle failures                               | `RegistryException` and its subclasses (exception)                      |

## Which exception, when?

| Exception                           | Thrown when                                                          |
|-------------------------------------|----------------------------------------------------------------------|
| `RegistryNotFoundException`         | The requested registry ID does not exist in the graph.               |
| `RegistryEntryNotFoundException`    | The requested entry key does not exist in a registry.                |
| `RegistryTypeMismatchException`     | The ID exists but its key/value types differ from the requested key. |
| `RegistryBuildException`            | Graph construction fails, for example a duplicate entry key.         |
| `RegistryValidationException`       | A validation rule reports at least one `ERROR`.                      |

# Package io.github.kiwiwhale.kiwiregistry.core

The immutable data model: [io.github.kiwiwhale.kiwiregistry.core.RegistryId]
(`namespace:key`), [io.github.kiwiwhale.kiwiregistry.core.RegistryKey] (a typed
identifier), [io.github.kiwiwhale.kiwiregistry.core.Registry] (a read-only,
insertion-ordered view of entries) and
[io.github.kiwiwhale.kiwiregistry.core.RegistryGraph] (a set of registries,
mergeable into a new graph).

# Package io.github.kiwiwhale.kiwiregistry.dsl

The entry point for most users: `registryGraph { ... }` and the scopes available
inside it, including the `validate { }` block.

# Package io.github.kiwiwhale.kiwiregistry.builder

The mutable construction side: [io.github.kiwiwhale.kiwiregistry.builder.RegistryBuilder],
the scope used to add entries, and
[io.github.kiwiwhale.kiwiregistry.builder.RegistryContributor] for reusable,
transactionally applied configuration. Contributor IDs must be unique within a builder.

# Package io.github.kiwiwhale.kiwiregistry.validation

Validation results and rules. Issues have a severity: `ERROR` prevents graph
construction, `WARNING` and `INFO` do not.

# Package io.github.kiwiwhale.kiwiregistry.provider

[io.github.kiwiwhale.kiwiregistry.provider.RegistryProvider] holds the current
graph in an atomic reference. `update` may run its transform more than once under
contention, so keep it free of side effects.

# Package io.github.kiwiwhale.kiwiregistry.exception

All library exceptions extend
[io.github.kiwiwhale.kiwiregistry.exception.RegistryException] (except
`RegistryValidationException`, which carries a full validation result).
