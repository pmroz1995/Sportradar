---
name: Java Pure Clean Code
description: Write and review clean Plain Java 17+ code using Craftsmanship rules (SOLID, YAGNI, guard clauses, composition over inheritance, one top-level type per file, no magic literals, null-safe guards, domain exceptions) and AssertJ tests in Arrange/Act/Assert style. Use for implementing, refactoring, or reviewing Java code, especially in Plain Java Maven projects.
---

# Java Pure Clean Code (Uncle Bob)

## Purpose

Enforce absolute code cleanliness, reduce technical debt, and apply rigorous
object-oriented design using only native Java mechanisms. This skill targets
Plain Java 17+ with no code-generating libraries. It is domain-agnostic: the
examples below use a generic order-processing domain only for illustration.

## When to use this skill

- Implementing a new Java library, package, or module.
- Refactoring existing Java code toward clean code and SOLID.
- Reviewing Java code before a pull request or code review.
- Writing unit tests that must follow Arrange/Act/Assert with AssertJ.

## Non-negotiable rules

1. **Plain Java 17+.** Use only native language mechanisms and explicit
   object wiring; no code-generating annotations.
2. **SOLID.** Every class has one reason to change; depend on abstractions,
   not concrete details.
3. **YAGNI.** Do not build abstractions, layers, or extension points that are
   not needed today. An interface is justified only by DIP or by test seams,
   not by speculation.
4. **Guard clauses.** Replace the arrow anti-pattern with early returns or
   early throws.
5. **Composition over inheritance.** Inject collaborators through the
   constructor; do not extend a class to reuse behavior. The only accepted
   inheritance is a domain exception hierarchy.
6. **`private final` fields whenever possible.** Prefer immutability.
7. **No `final` on method parameters.** Parameters are already effectively
   local; the keyword adds noise. Never reassign a parameter.
8. **No `Optional<T>` as a method parameter.** Use `Optional` only as the
   return type of a query that may have no result.
9. **Tests use `// Arrange`, `// Act`, `// Assert`** and AssertJ assertions.
10. **One top-level type per file.** Never nest a record, enum, or helper class
    inside another type; extract it to its own file.
11. **No magic literals.** Every meaningful string or number becomes a
    `private static final` constant with an intention-revealing name.
12. **Null safety.** Guard reference parameters at the boundary, and compare
    string literals from the literal side: `"text".equals(value)`.
13. **Domain exceptions for business behavior.** When a throw expresses a
    business outcome (a rule violated, an entity missing, a forbidden state
    transition), declare and throw an exception named after that business
    failure. Standard JDK exceptions remain right for programming and technical
    errors (see "Error handling").

## Methods and functions

- **Small and smaller.** A method should rarely exceed 10–15 lines. It must do
  one thing (Do One Thing) and do it well.
- **Single Level of Abstraction (SLAP).** Do not mix business logic with
  low-level string, collection, or bit manipulation inside one method. Extract
  well-named private methods instead.
- **At most 2–3 arguments.** Zero arguments are ideal. One or two are
  acceptable. Three require justification. More than three require a dedicated
  parameter object or record.
- **Command-Query Separation.** A method either changes state (command) or
  returns data (query), not both. Do not hide side effects behind a getter-like
  name.
- **Intention-revealing names.** Use `daysSinceCreation`, not `d`. Use
  `pendingOrders`, not `list`.

### Guard clauses instead of the arrow anti-pattern

Avoid deep nesting and the "arrow" shape created by stacked `if` blocks:

```java
// Avoid: arrow anti-pattern
public void applyDiscount(Order order, int percent) {
    if (order != null) {
        if (order.isOpen()) {
            if (percent >= 0 && percent <= 100) {
                // real work buried three levels deep
            }
        }
    }
}
```

Use guard clauses that fail fast and keep the happy path flat. Business rule
violations throw domain exceptions; a `null` argument is a programming error:

```java
// Prefer: guard clauses
public void applyDiscount(Order order, int percent) {
    requireOpen(order);
    requireValidPercentage(percent);

    // real work at one level of abstraction
}

private void requireOpen(Order order) {
    if (order == null) {
        throw new IllegalArgumentException(ORDER_REQUIRED_MESSAGE);
    }
    if (!order.isOpen()) {
        throw new OrderClosedException(order.id());
    }
}
```

## SOLID

- **Single Responsibility (SRP).** One reason to modify a class. Extract I/O,
  validation, parsing, and persistence into separate collaborators.
- **Open/Closed (OCP).** Prefer interfaces and polymorphism over growing
  `switch` statements and `if/else` ladders.
- **Liskov Substitution (LSP).** A subtype must be fully substitutable for its
  base type. Never throw `UnsupportedOperationException` from an overridden
  method.
- **Interface Segregation (ISP).** Small, focused interfaces. Clients must not
  depend on methods they do not use.
- **Dependency Inversion (DIP).** High-level and low-level modules depend on
  abstractions. In Plain Java, use strict constructor injection.

```java
// Prefer: constructor injection of an abstraction
public final class OrderService implements Orders {

    private final Clock clock;
    private final Map<UUID, Order> orders = new ConcurrentHashMap<>();

    public OrderService(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }
}
```

## Composition over inheritance

Reuse behavior by delegating to collaborators, not by extending a class:

```java
// Avoid: inheritance for reuse
public class AuditedOrderService extends OrderService { ... }

// Prefer: composition
public final class AuditedOrders implements Orders {

    private final Orders delegate;
    private final Clock clock;

    public AuditedOrders(Orders delegate, Clock clock) {
        this.delegate = delegate;
        this.clock = clock;
    }

    @Override
    public Order place(String customer, List<OrderLine> lines) {
        return delegate.place(customer, lines);
    }
}
```

## Encapsulation and immutability

- Keep data and behavior together.
- Mark fields `private final` whenever possible.
- Use native `record` for pure data (Value Objects, DTOs).
- Implement a static inner `Builder` only when constructing a genuinely
  complex object; do not add builders speculatively (YAGNI).
- Never expose mutable internal collections. Return defensive copies or
  unmodifiable views.

```java
// Prefer: immutable value object
public record Order(UUID id, String customer, List<OrderLine> lines,
                    OrderStatus status, Instant placedAt) { }
```

## File structure

- **One top-level type per file.** Every record, enum, class, and interface
  lives in its own file named after the type.
- **No nested types.** Do not hide a helper record or class inside the type
  that uses it. Extract it to a package-private top-level type in the same
  package.
- **Visibility follows the API.** Make the extracted type `public` only when it
  is part of the published contract; otherwise keep it package-private so it
  cannot leak out of the package. Domain exceptions that callers are expected
  to catch are part of the contract and are `public`.

```java
// Avoid: helper record buried inside the service
public final class OrderService implements Orders {

    private record TrackedOrder(Order order, long sequence) { }
}
```

```java
// Prefer: package-private top-level type in TrackedOrder.java
record TrackedOrder(Order order, long sequence) {

    TrackedOrder withStatus(OrderStatus status) {
        return new TrackedOrder(order.withStatus(status), sequence);
    }
}
```

## Magic literals

- **No magic strings or numbers.** Give every repeated or meaningful literal a
  `private static final` constant with an intention-revealing name, for example
  `ORDER_NOT_FOUND_MESSAGE` or `MAX_RETRIES`.
- **Error messages are literals too.** Keep the whole template in a constant
  and fill it with `.formatted(...)`; do not concatenate fragments at the throw
  site. For a domain exception the constant lives in the exception class; for a
  JDK exception it is a `private static final` constant in the throwing class.
- **Do not hoist test data.** Values such as `"Alice"` or `10` in a test's
  Arrange section document the scenario and stay local; only configuration and
  message literals belong in constants.

```java
// Avoid: magic string and inline concatenation for a business failure
throw new RuntimeException("Order not found: " + orderId);
```

```java
// Prefer: the domain exception owns the message template
public class OrderNotFoundException extends OrderException {

    private static final String MESSAGE = "Order not found: %s";

    public OrderNotFoundException(UUID orderId) {
        super(MESSAGE.formatted(orderId));
    }
}

throw new OrderNotFoundException(orderId);
```

## Naming and comments

- **Code is documentation.** Prefer clear class, method, and variable names
  over explanatory comments.
- **A comment is a failure** when it explains what the code does. Extract the
  block into a well-named private method instead.
- Comments are acceptable only for non-obvious constraints, external formats,
  or genuinely complex algorithms.
- **No commented-out code. No dead code. No TODO graveyards.**

## Error handling

- Do not return `null`; it hides intent and produces `NullPointerException`.
- Use `Optional<T>` as a return type for queries that may have no result:

```java
// Prefer: Optional return type
Optional<Order> findById(UUID id);

// Avoid: Optional parameter
void update(UUID id, Optional<Order> order);
```

### Business failure or programming error?

Before writing a `throw`, decide which kind of failure it is:

| Kind                                                                                                              | Exception                                                              |
|-------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------|
| **Business behavior:** a rule is violated, an entity is not found, a state transition is forbidden, input is invalid in business terms. A caller may reasonably react to it. | A **domain exception** (`OrderNotFoundException`, `OrderClosedException`, `InvalidQuantityException`). |
| **Programming or technical error:** `null` where the contract forbids it, a missing injected collaborator, a broken internal invariant, an unsupported operation. A caller cannot meaningfully recover. | A standard **JDK exception** (`NullPointerException` via `Objects.requireNonNull`, `IllegalArgumentException`, `IllegalStateException`). |

Never throw bare `RuntimeException` or `Exception`; pick the most specific type
of the right kind.

### Domain exceptions

A business failure is a business concept and gets its own exception type. The
type name tells the caller what went wrong, so no one has to parse a message or
guess from a generic JDK type.

- **Declare, do not reuse JDK types for business failures.** When a guard or a
  lookup expresses a business outcome, create (or reuse an existing) domain
  exception instead of `IllegalStateException` or `NoSuchElementException`.
- **Unchecked.** Domain exceptions extend `RuntimeException`, directly or
  through a single module-level base exception (for example `OrderException`)
  so callers may catch the whole family. Checked exceptions are avoided because
  they pollute higher-layer signatures.
- **One failure, one type.** Distinct outcomes (invalid input, unknown entity,
  illegal state transition) are distinct types, so a caller can tell a bad
  request from a stale one. Do not reuse one exception for unrelated causes.
- **Named after the business failure,** not the technical symptom:
  `InsufficientStockException`, not `ValidationFailedException`.
- **Own file, own message.** Each exception is a top-level type in its own file.
  It owns its message template as a `private static final` constant, takes the
  offending values as constructor arguments, and builds the message with
  `.formatted(...)`. Throw sites never build message strings.
- **Carry context, not text.** Expose the identifying values (for example the
  order id) through the constructor arguments or accessors when callers need
  them to react.
- **Do not catch to rethrow generically.** Catch an exception only to translate
  it into a more meaningful domain exception, and keep the original as the
  cause.
- **YAGNI applies.** Create a new exception type only when a real failure needs
  it; do not predefine a taxonomy that no code throws.
- **Atomic failures.** A rejected call must not change state; validate before
  mutating.

```java
// Avoid: JDK exception for a business failure
if (!order.isOpen()) {
    throw new IllegalStateException("order is closed");
}

// Prefer: domain exception for a business failure
if (!order.isOpen()) {
    throw new OrderClosedException(order.id());
}

// Fine: JDK exception for a programming error
this.clock = Objects.requireNonNull(clock, "clock must not be null");
```

```java
// OrderException.java: module-level base type
public class OrderException extends RuntimeException {

    protected OrderException(String message) {
        super(message);
    }
}
```

```java
// OrderClosedException.java
public final class OrderClosedException extends OrderException {

    private static final String MESSAGE = "Order is already closed: %s";

    private final UUID orderId;

    public OrderClosedException(UUID orderId) {
        super(MESSAGE.formatted(orderId));
        this.orderId = orderId;
    }

    public UUID orderId() {
        return orderId;
    }
}
```

## Null safety

- **Guard reference parameters at the boundary.** Reject `null` with a precise
  message, or model absence with `Optional` as a return type. A method must
  never throw an accidental `NullPointerException` for input it could have
  validated. Use a JDK exception for a contract violation (a `null` that should
  never arrive), and a domain exception when the value is business input that
  a caller may legitimately get wrong (for example a blank customer name).
- **Put the literal first in string comparisons.** `"text".equals(value)` is
  safe when `value` is `null`; `value.equals("text")` is not.
- **Compare enums with `==`.** It is null-safe and never invokes a method on a
  `null` reference.
- **Use `Objects.equals(a, b)`** when both sides are variables that may be
  `null`.
- **Use `Objects.requireNonNull(..., message)` for parameters of public
  constructors and factories**, where `null` can come from outside. It fails
  fast at the source with a clear message; it does not hide the error. A missing
  collaborator is a programming error, not a business failure.
- **Do not guard what cannot be null.** Internal and package-private types
  built only from already validated values need no guard; extra guards are dead
  code.
- **Guard before instance calls.** After a null guard,
  `value.equalsIgnoreCase(other)` is safe; without it, guard both sides first.
- **Never unbox a nullable wrapper implicitly.** Check for `null` before
  assigning an `Integer`, `Long`, or `Boolean` to a primitive.

```java
// Avoid: NPE when value is null
if (value.equals("active")) { ... }

// Prefer: literal-first comparison
if ("active".equals(value)) { ... }

// Avoid: NPE when either name is null
if (billingName.equalsIgnoreCase(shippingName)) { ... }

// Prefer: guard both sides, then compare
requireName(billingName);
requireName(shippingName);
if (billingName.equalsIgnoreCase(shippingName)) { ... }

private void requireName(String name) {
    if (name == null || name.isBlank()) {
        throw new InvalidCustomerNameException();
    }
}
```

## Concurrency (when state is shared)

- Prefer immutable values plus thread-safe collections
  (`ConcurrentHashMap`, `AtomicLong`, `LongAdder`).
- A concurrent collection does not make compound operations atomic. Use
  `compute`, `computeIfPresent`, or `merge` for check-then-act logic.
- Avoid a global `synchronized` bottleneck when independent per-key updates
  are enough; document the chosen trade-off.
- Never publish partially constructed objects; make fields `final`.

## Tests

- Use **JUnit 5** and **AssertJ** (`assertThat(...)`).
- Structure every test with `// Arrange`, `// Act`, `// Assert`.
- Name tests as behavior: `shouldReturnOrdersSortedByPlacementTime`.
- One logical assertion per test; assert observable behavior, not internals.
- Cover the happy path, validation, lifecycle errors, ordering ties, and
  concurrency where relevant.
- Assert the **exact exception type** (and its message when it matters): the
  domain exception for business failures, never a broad `Exception` or
  `RuntimeException`.
- No `Thread.sleep` in tests. Inject a `Clock` or use deterministic
  synchronization primitives.

```java
@Test
void shouldSortOrdersByPlacementTime() {
    // Arrange
    Orders orders = new OrderService(Clock.systemUTC());
    Order first = orders.place("Alice", List.of(new OrderLine("book", 1)));
    Order second = orders.place("Bob", List.of(new OrderLine("pen", 3)));

    // Act
    List<Order> sorted = orders.listByPlacementTime();

    // Assert
    assertThat(sorted)
            .extracting(Order::id)
            .containsExactly(first.id(), second.id());
}
```

```java
@Test
void shouldRejectCancellingUnknownOrder() {
    // Arrange
    Orders orders = new OrderService(Clock.systemUTC());
    UUID unknownId = UUID.randomUUID();

    // Act & Assert
    assertThatThrownBy(() -> orders.cancel(unknownId))
            .isInstanceOf(OrderNotFoundException.class)
            .hasMessageContaining(unknownId.toString());
}
```

## Review checklist

Before considering Java code done, verify:

- [ ] Only native Java mechanisms; no code-generating annotations.
- [ ] SOLID respected; no god classes.
- [ ] No arrow anti-pattern; guard clauses used.
- [ ] Methods small, one level of abstraction, at most 2–3 arguments.
- [ ] Composition used instead of inheritance for reuse.
- [ ] Fields `private final` whenever possible.
- [ ] No `final` on method parameters.
- [ ] No `Optional` in method parameters; `Optional` only as a return type.
- [ ] No `null` returns.
- [ ] Every business failure throws a domain exception; JDK exceptions are used only for programming or technical errors; no bare `RuntimeException` or `Exception`.
- [ ] Domain exceptions are unchecked, named after the business failure, one per distinct failure, each in its own file.
- [ ] Each domain exception owns its message constant and fills it with `.formatted(...)`; throw sites build no strings.
- [ ] A rejected call leaves state unchanged.
- [ ] One top-level type per file; no nested records or helper classes.
- [ ] Extracted helper types are package-private unless they are public API.
- [ ] No magic strings or numbers; meaningful literals are `private static final`.
- [ ] Reference parameters are guarded; no method NPEs on `null` input.
- [ ] String comparisons are literal-first (`"text".equals(value)`).
- [ ] Public constructors and factories reject `null` parameters with `Objects.requireNonNull`; no redundant guards on internal types.
- [ ] YAGNI respected; no speculative abstractions or unused exception types.
- [ ] No commented-out code or dead code.
- [ ] Tests use Arrange/Act/Assert and AssertJ, and assert domain exception types.
- [ ] Boy Scout Rule: the code is cleaner than when you found it.
