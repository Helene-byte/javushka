# Library Catalog Persistence Layer

A Spring Data JPA & Hibernate persistence layer demonstrating relational entity mapping, repositories, specifications, dirty checking, optimistic locking, auditing, and fetch optimization.

## Core Concepts & Architectural Explanations

### 1. Repository Abstraction Hierarchies
* **`Repository`**: A marker interface (base of all repositories).
* **`CrudRepository`**: Adds generic CRUD operations (`save`, `findById`, `delete`, etc.).
* **`PagingAndSortingRepository`**: Adds methods specifically for pagination (`Pageable`) and sorting (`Sort`).
* **`JpaRepository`**: Extends both Crud and PagingAndSorting repositories while adding JPA-specific batch flushing, entity deletion in batch, and flush capabilities. It is used here as the standard comprehensive toolkit.

### 2. Persistence Context & Dirty Checking
* **Persistence Context**: An internal first-level cache managed by the `EntityManager`. It keeps track of loaded entities within a transaction session.
* **Dirty Checking**: Hibernate automatically compares the current state of managed entities against their initial database snapshot when a transaction commits. If changes are detected, SQL `UPDATE` statements are automatically generated and flushed without requiring explicit `.save()` calls.

### 3. Optimistic Locking
* **What it is**: A concurrency control mechanism that uses a version number (`@Version`) column.
* **How it prevents lost updates**: When two transactions attempt to update the same row, the first transaction commits and increments the version. When the second transaction tries to commit with an outdated version, Hibernate throws an `OptimisticLockException`, aborting the stale write.

### 4. Fetch Strategies & The N+1 Problem
* **Lazy vs. Eager**: Collections (like `@OneToMany` and `@ManyToMany`) default to `LAZY` loading to prevent loading unnecessary data.
* **N+1 Problem**: Occurs when querying a parent entity and subsequently triggering separate queries for each associated child (1 query for authors + N queries for their books).
* **Solution**: Resolved using `JOIN FETCH` queries (`@Query("select b from Book b join fetch b.author")`) or `@EntityGraph` to fetch associations in a single SQL join.