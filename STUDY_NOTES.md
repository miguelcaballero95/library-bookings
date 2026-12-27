# Study Notes: Java Refresh

Notes from the **LibraryBookings** course: 9 modules of short lessons, each one adding a concept to the same app. For every lesson: the concepts and definitions, small generic code examples, where the concept lives in this project, what was refactored and why, and the clarifications that came up along the way.

Base package: `com.miguel.librarybookings` (abbreviated `…` below).

---

## Table of contents

1. [Module 1: Project setup & domain modeling](#module-1--project-setup--domain-modeling)
2. [Module 2: Interfaces, polymorphism & dependency injection](#module-2--interfaces-polymorphism--dependency-injection)
3. [Module 3: Collections & generics](#module-3--collections--generics)
4. [Module 4: Exceptions](#module-4--exceptions)
5. [Module 5: Functional Java](#module-5--functional-java)
6. [Module 6: Annotations & reflection](#module-6--annotations--reflection)
7. [Module 7: Persistence with JDBC](#module-7--persistence-with-jdbc)
8. [Module 8: HTTP & JSON](#module-8--http--json)
9. [Refactoring log](#refactoring-log)
10. [Common errors & gotchas](#common-errors--gotchas)
11. [Glossary](#glossary)

---

# Module 1 — Project Setup & Domain Modeling

## 1.1 Maven basics

**Maven** is a build tool, the equivalent of Composer plus a build script in PHP. It handles three things:
1. **Dependencies**: downloads the libraries you list into `~/.m2/repository`.
2. **Conventions**: a standard folder layout that every tool understands.
3. **Build lifecycle**: standard commands to compile, test and package.

**Coordinates** identify every project and library:
| Element | Meaning | Example |
|---|---|---|
| `groupId` | Owner, as a reversed domain; usually the base package | `com.miguel` |
| `artifactId` | Project name; also the folder name | `library-bookings` |
| `version` | `SNAPSHOT` = in development | `1.0-SNAPSHOT` |

**`pom.xml`** (Project Object Model) is the single config file, like `composer.json`:
```xml
<project>
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.miguel</groupId>
  <artifactId>library-bookings</artifactId>
  <version>1.0-SNAPSHOT</version>

  <properties>
    <maven.compiler.release>21</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  </properties>

  <dependencies>
    <!-- libraries -->
  </dependencies>
</project>
```

**Standard layout:**
```
project/
├── pom.xml
├── src/main/java/         ← code (package = folders)
├── src/main/resources/    ← non-code files, copied to the classpath
├── src/test/java/         ← tests (mirror the main packages)
└── target/                ← generated build output (never edit or commit)
```

**Plugins.** Maven does little on its own; plugins do the work (`maven-compiler-plugin` compiles, `maven-jar-plugin` packages). The standard ones are pulled in automatically.

**Lifecycle phases.** Each phase also runs all the phases before it.
| Command | Does |
|---|---|
| `mvn compile` | `.java` → `.class` in `target/classes` |
| `mvn test` | compile + run tests |
| `mvn package` | compile + test + build a `.jar` |
| `mvn clean` | delete `target/` |

**Archetypes** are project templates, like `composer create-project` or `laravel new`:
```bash
mvn archetype:generate \
  -DgroupId=com.miguel \
  -DartifactId=library-bookings \
  -DarchetypeArtifactId=maven-archetype-quickstart \
  -DarchetypeVersion=1.5 \
  -DinteractiveMode=false
```
| Option | Meaning |
|---|---|
| `-DgroupId` / `-DartifactId` | The project's coordinates |
| `-DarchetypeArtifactId` | The template (`quickstart` = simple Java app) |
| `-DarchetypeVersion` | Template version (set it explicitly) |
| `-DinteractiveMode=false` | Don't ask questions |

The quickstart template set the compiler release to 17, so I changed it to 21 by hand.

**Running the app:**
| Way | Works when | Notes |
|---|---|---|
| `java -cp target/classes com.miguel.librarybookings.app.Main` | **No dependencies** | `target/classes` holds only my own classes |
| `mvn compile exec:java -Dexec.mainClass=…app.Main` | Always | `exec-maven-plugin` builds the full classpath including dependencies |
| `mvn compile exec:java` | When `exec-maven-plugin` is configured with `<mainClass>` in the pom | Shorter |
| VS Code Run button | Always | Compiles with VS Code's own compiler (not Maven); builds the classpath from the pom |

Optional pom config to shorten the command:
```xml
<build>
  <plugins>
    <plugin>
      <groupId>org.codehaus.mojo</groupId>
      <artifactId>exec-maven-plugin</artifactId>
      <version>3.5.0</version>
      <configuration>
        <mainClass>com.miguel.librarybookings.app.Main</mainClass>
      </configuration>
    </plugin>
  </plugins>
</build>
```

**Daily workflow:** `mvn compile` is enough to run the app, and it's faster than `package` (no tests, no jar). Use `clean` only when something behaves strangely, especially after renaming or moving classes, because old `.class` files can stay behind.

**Q&A from this lesson:**
- *VS Code's "Create Java Project" vs the archetype command?* With the **Maven** option it's the same thing: VS Code runs `archetype:generate` interactively. The **"No build tools"** option creates a plain folder without a pom, so no dependency management. Avoid it.
- *`.vscode/settings.json` with `"java.configuration.updateBuildConfiguration": "interactive"`?* It's fine. It controls whether VS Code asks before syncing its internal project model when `pom.xml` changes (`interactive` / `automatic` / `disabled`). If the editor shows red errors but `mvn compile` works, run "Java: Reload Projects".
- *Commit `.mvn/`?* Yes. It holds per-project Maven config (`jvm.config`, `maven.config`, and the Maven Wrapper if added). It isn't generated output.

**`.gitignore`:**
```gitignore
target/
*.class
*.log
.vscode/
.idea/
*.iml
.DS_Store
.env
```
Commit `pom.xml`, `.mvn/` and `src/`.

---

## 1.2 Packages and project structure

**A package** is a namespace, like a PHP namespace. It **groups** related classes and **separates names** (`com.a.Book` ≠ `com.b.Book`).

**Rule: the `package` line must match the folder.**
```java
// File: src/main/java/com/miguel/librarybookings/model/Book.java
package com.miguel.librarybookings.model;
```
- **Fully qualified name** = package + class: `com.miguel.librarybookings.model.Book`. `java -cp` needs it.
- If the package line and the folder don't match, the class is compiled under the wrong name and running fails with `Could not find or load main class`. VS Code flags it right away.

**Imports** work like PHP's `use`. They aren't needed for classes in the same package or for `java.lang` (`String`, `System`, `Math`).

**Access modifiers:**
| Modifier | Visible to |
|---|---|
| `public` | Everyone |
| *(none)*: package-private | Same package only |
| `protected` | Same package + subclasses |
| `private` | Same class only |

**Conventions:** packages are all lowercase with no underscores. Base package = groupId + project name.

**Layered structure used in the project:**
```
…librarybookings
├── app          entry point + user interaction
├── service      business rules
├── repository   storing and retrieving data
└── model        domain objects
```
Packages added later: `exception`, `validation`, `database`, `config`, `web`.

Alternative: **package-by-feature** (`book/`, `member/`), common in larger apps. Layers were chosen because each one has a single, clear responsibility.

Git doesn't track empty folders; packages only appear in the repo once they hold a file.

**In the project:** `App.java` moved to `app/Main.java`, and the test moved to mirror the new package.

---

## 1.3 Classes and encapsulation

**Class** = blueprint. **Object** = one instance, created with `new`.

```java
public class Product {
    private final long id;          // field: state
    private final String name;
    private double price;

    public Product(long id, String name, double price) {   // constructor: same name as the class, no return type
        this.id = id;               // this.id = field, id = parameter
        this.name = name;
        this.price = price;
    }

    public long getId() { return id; }                      // getter
    public String getName() { return name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }   // setter, only if it really changes
}
```

**PHP vs Java:**
| PHP | Java |
|---|---|
| `__construct()` | Method named like the class |
| `$this->name` | `this.name` |
| Constructor property promotion | Doesn't exist: declare fields, then assign them |
| `readonly` | `final` |
| Optional types | Everything is typed |

**Encapsulation** = `private` fields + controlled access through methods. It prevents invalid state and lets the internals change without breaking callers. Trying `book.title = "x"` from outside gives the compile error `title has private access in Book`.

**`final` fields** are assigned exactly once, in the constructor, and get no setter.

**Conventions:**
- Classes are `PascalCase`, one public class per file, and the file name matches the class.
- Fields and methods are `camelCase`.
- Getters are `getX()`; for booleans, `isX()`.
- Libraries such as Jackson rely on these getter names (see 8.2).

**In the project:** `model/Book.java` (id, title, author) and `model/Member.java` (later converted to a record).

---

## 1.4 Enums and records

### Enums
An enum is a fixed set of values (like PHP 8.1 enums):
```java
public enum OrderStatus { PENDING, SHIPPED, DELIVERED }

OrderStatus s = OrderStatus.PENDING;
s == OrderStatus.PENDING;                       // compare enums with ==
OrderStatus.valueOf("SHIPPED");                 // String → enum
OrderStatus.values();                           // all values
s.name();                                       // enum → String ("PENDING")
```
- Safer than strings: a typo doesn't compile.
- `valueOf("LOST")` with an unknown name throws `IllegalArgumentException: No enum constant …`.
- **`name()` vs `toString()`:** both return `"PENDING"` by default, but `toString()` can be overridden for display. Use **`name()` for storage** (it always matches `valueOf`) and `toString()` for display.

### Records
A record is an immutable data class in one line:
```java
public record Point(int x, int y) { }
```
Generated automatically:
- `private final` fields
- a constructor with all components (the **canonical constructor**)
- **accessors** without `get`: `x()`, `y()`
- `equals`, `hashCode` and `toString` (`Point[x=1, y=2]`)

**Q&A: is a record a class?** Yes. It's a special kind of class (implicitly `final`, extends `java.lang.Record`).
- ✅ It **has** a constructor (generated, and you can write your own).
- ✅ Fields are `private final`.
- ❌ **No setters, ever**: it's immutable.
- ✅ It can have methods, static members, and implement interfaces.
- ❌ It can't `extend` a class, can't declare extra instance fields, and can't change after construction.

**Class or record?**
| Record | Class |
|---|---|
| Data that never changes | State that changes over time |
| Equal values = same thing | Identity matters |
| DTOs, value objects | Entities (e.g., a book whose status changes) |

**A field with a default value instead of a constructor parameter:**
```java
public Order(long id) {
    this.id = id;
    this.status = OrderStatus.PENDING;
}
```

**Q&A: one public type per file.** A `.java` file can contain **only one public top-level type**, and the file must be named after it. A second type in the same file can't be public, which makes it package-private and invisible to other packages. **Fix:** `BookStatus` goes in its own file `model/BookStatus.java`. A nested `public enum` inside `Book` (used as `Book.BookStatus`) also works, but is meant for types that only make sense inside their outer class.

**In the project:**
- `model/BookStatus.java`: `AVAILABLE`, `BOOKED`
- `Book.status`: not `final`, always starts as `AVAILABLE`
- `model/Member.java` → `record Member(long id, String name, String email)`

**Refactor:** converting `Member` to a record replaced `getName()` with `name()` in `Main`.

---

## 1.5 Dates with `java.time`

Avoid the old `Date` and `Calendar` classes (mutable and confusing).
| Type | Holds |
|---|---|
| `LocalDate` | Date only |
| `LocalDateTime` | Date + time, no time zone |
| `Instant` | An exact UTC moment (timestamps) |

```java
LocalDate today = LocalDate.now();
LocalDate d = LocalDate.of(2026, 12, 25);
LocalDate p = LocalDate.parse("2026-12-25");          // ISO yyyy-MM-dd

LocalDate due = today.plusDays(14);                   // returns a NEW date (immutable)
today.plusWeeks(1);                                   // result thrown away: does nothing

due.isAfter(today); due.isBefore(today); due.isEqual(today);

long days = ChronoUnit.DAYS.between(today, due);      // negative if the second date is earlier

DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
d.format(fmt);                                        // "25/12/2026"
```

**Records can hold objects and have methods.** Pass "today" as a **parameter** instead of calling `now()` inside, which keeps the method predictable and testable:
```java
public record Shipment(long id, Order order, LocalDate deliveryDate) {
    public boolean isLate(LocalDate today) { return today.isAfter(deliveryDate); }
}
```

**In the project:** `model/Booking.java` = `record Booking(long id, Book book, Member member, LocalDate startDate, LocalDate dueDate)` with `isOverdue(LocalDate today)`. The 14-day rule later moved into `BookingService`.

---

## 1.6 `equals`, `hashCode`, `toString` and immutability

Every class inherits these from `Object`:
| Method | Default | Usually wanted |
|---|---|---|
| `toString()` | `Book@1b6d3586` | Readable fields |
| `equals()` | Same object in memory | Same meaning |
| `hashCode()` | Based on the memory address | Based on the same fields as `equals` |

**`==` vs `.equals()`:**
- `==` compares references. Use it for primitives and enums.
- `.equals()` compares meaning. Use it for objects, **including `String`**.

```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Product other)) return false;   // type check + cast (pattern matching)
    return id == other.id;
}

@Override
public int hashCode() { return Objects.hash(id); }

@Override
public String toString() { return "Product[id=" + id + ", name=" + name + "]"; }
```

**The contract:** if two objects are `equals`, they **must** have the same `hashCode`. Always override both, using the same fields. Without `hashCode`, a `HashSet` kept 2 "equal" books instead of 1.

**Which fields to compare:**
- **Entities** (identity over time, like `Book`): **id only**.
- **Values** (records): all fields, which records do automatically.

VS Code can generate these: right-click → *Source Action…*

**Shallow immutability:** a record can't change *which* object it points to, but that object (e.g., a `Book`) can still change its own state.

**In the project:** `Book` overrides `toString` (`Book[id=…, title=…, author=…, status=…]`) and `equals`/`hashCode` by **id**.

---

# Module 2 — Interfaces, Polymorphism & Dependency Injection

## 2.1 Interfaces

An interface is a **contract**: *what* a type can do, not *how*.
```java
public interface ProductRepository {
    void save(Product product);        // implicitly public abstract, no body
    List<Product> findAll();
}

public class InMemoryProductRepository implements ProductRepository {
    @Override public void save(Product p) { ... }
    @Override public List<Product> findAll() { ... }
}

ProductRepository repo = new InMemoryProductRepository();   // variable = interface, object = implementation
```
- You can't instantiate an interface.
- A missing method → `… is not abstract and does not override abstract method …`.

**Naming:**
- the interface gets the plain name: `BookRepository`
- implementations describe *how*: `InMemoryBookRepository`, `JdbcBookRepository`
- avoid `IBookRepository` and `BookRepositoryImpl`

**Protect internal collections:** return `List.copyOf(internalList)`. It's an unmodifiable copy, and calling `add` on it throws `UnsupportedOperationException`.

**In the project:** `repository/BookRepository.java`, `repository/InMemoryBookRepository.java`.

---

## 2.2 Polymorphism

One type, many implementations: **the same call produces different behavior**.
- **Static type** = the declared type. The compiler only allows the methods it has.
- **Runtime type** = the actual object. Java runs *its* version of the method (**dynamic dispatch**).
- `obj.getClass().getSimpleName()` shows the runtime type.

**Program to the interface:**
```java
static void announce(Notifier notifier) { ... }        // ✅ works with any Notifier
static void announce(EmailNotifier notifier) { ... }   // ❌ locked to one implementation
```
Warning sign: `if (x instanceof SomeImpl)` + casting means the behavior belongs inside the implementations.

`static` helper methods are needed when calling directly from `static main`.

**In the project:** `repository/LoggingBookRepository.java` (first version: duplicated storage + `[LOG]` lines). It was swapped in by changing one `new …` in `Main`.

---

## 2.3 Abstract classes, default methods, composition

### Abstract class
A half-finished class: fields, a constructor and finished methods, plus abstract methods for subclasses to write. It can't be created with `new`.
```java
public abstract class Shape {
    private final String name;
    protected Shape(String name) { this.name = name; }
    public abstract double area();
    public String describe() { return name + " with area " + area(); }
}
public class Circle extends Shape {
    private final double r;
    public Circle(double r) { super("Circle"); this.r = r; }
    @Override public double area() { return Math.PI * r * r; }
}
```
| | Interface | Abstract class |
|---|---|---|
| Purpose | Contract | Partial base with shared state/logic |
| Fields | Constants only | Any |
| Constructor | No | Yes |
| A class can use | Many (`implements A, B`) | One (`extends`) |
| Default choice | ✅ | Only when real state/logic is shared |

### Default methods
An interface method with a body. Every implementation gets it and can override it. It can only use the interface's other methods.
```java
default int count() { return findAll().size(); }
```
Polymorphism works inside default methods: with the logging wrapper, `count()` triggered the *logging* `findAll()`, so the log line appeared twice.

### Composition over inheritance
- **Inheritance** = "is a" (`extends`).
- **Composition** = "has a" (a field).

**Decorator pattern:** implement the same interface, hold an instance of it, and add behavior before or after delegating:
```java
public class LoggingNotifier implements Notifier {
    private final Notifier delegate;
    public LoggingNotifier(Notifier delegate) { this.delegate = delegate; }
    @Override public void send(String m) {
        System.out.println("[LOG] sending");
        delegate.send(m);
    }
}
new LoggingNotifier(new EmailNotifier());
```

**Why not `LoggingBookRepository extends InMemoryBookRepository`?**
- It would be locked to one implementation; the wrapper works with **any** `BookRepository`, including `JdbcBookRepository` later.
- It would be coupled to the parent's internals (the fragile base class problem).
- Java allows only one `extends`.

**Refactor:** `LoggingBookRepository` dropped its own list and now wraps a `BookRepository` through its constructor. `BookRepository` gained `default count()`.

---

## 2.4 Constructor injection by hand

A **dependency** is an object a class needs. There are two ways to get one:
```java
private final Notifier notifier = new EmailNotifier();   // ❌ hard-wired forever

public OrderService(Notifier notifier) {                  // ✅ injected
    this.notifier = notifier;
}
```
**Dependency injection** = pass dependencies in instead of calling `new` inside. No framework needed.

**Why the constructor:**
- the object is never half-built
- the field can be `final`
- the needs are visible in the signature

**The composition root:** the one place (`main`) that calls every `new` and wires the object graph. Everything else uses it.

**Q&A:** if `BookService` created `new InMemoryBookRepository()` itself, switching to the logging version would mean editing `BookService`, even though its logic didn't change. That's depending on a **concrete implementation** instead of an **abstraction**. Injection also allows passing fakes in tests.

**In the project:**
- `service/BookService.java`: `private final BookRepository`, plus `addBook` and `getAllBooks`
- `Main` wires repository → service

---

## 2.5 Layered architecture

```
 User ──► Controller (app)      input/output only, no business rules
             ▼
          Service (service)     business rules, no input/output
             ▼
          Repository            data storage, no rules, no input/output
             ▼
          model ◄── used by every layer, knows none of them
```
**Rules:**
1. Calls go **down only**. `service` never imports from `app`.
2. Don't skip layers. The controller → the service, never → the repository.
3. Input and output stay in the controller. Logging is a cross-cutting exception.

**Q&A: the flow of a request.** User types "3" → `BookController` → `bookService.getBooksSortedByAuthor()` → `bookRepository.findAll()`. The data travels back up: the repository returns it, the service sorts it, the controller prints it. The repository doesn't care about order; the service decides.

### Console input with `Scanner`
```java
Scanner scanner = new Scanner(System.in);
String name = scanner.nextLine();
int age = Integer.parseInt(scanner.nextLine());
long id = Long.parseLong(scanner.nextLine());
```
- Always use `nextLine()` and convert yourself. Mixing in `nextInt()` leaves a newline behind.
- Don't close a `Scanner` that wraps `System.in`.

### Switch expression (Java 14+)
```java
switch (option) {
    case "1" -> listOrders();
    case "0" -> running = false;
    default -> System.out.println("Invalid option");
}
```
There's no `break` and no fall-through.

**In the project:**
- `app/BookController.java`: a `run()` menu loop, with one private method per action
- `Main` became a composition root only

**Refactor:** the printing and demo code moved out of `Main`.

---

# Module 3 — Collections & Generics

## 3.1 List vs Set vs Map

| Interface | What | Duplicates | Order | Lookup |
|---|---|---|---|---|
| `List<E>` | Ordered sequence | Allowed | By index | By index / scan |
| `Set<E>` | Unique elements | No (`equals`/`hashCode`) | Depends on the implementation | Contains? |
| `Map<K,V>` | Key → value | Unique keys | Depends on the implementation | By key, direct |

| | No order guarantee | Insertion order | Sorted |
|---|---|---|---|
| List | `ArrayList` | — | — |
| Set | `HashSet` | `LinkedHashSet` | `TreeSet` |
| Map | `HashMap` | `LinkedHashMap` | `TreeMap` |

```java
list.add(x); list.get(0); list.size(); list.contains(x); list.remove(x);
set.add("a"); set.add("a");          // size stays 1
map.put(1L, "Ana"); map.put(1L, "Luis");   // replaces
map.get(1L);                         // null if missing
map.containsKey(1L); map.values(); map.keySet();
List.copyOf(map.values());           // unmodifiable list
List.of(...); Set.of(...); Map.of(...);    // unmodifiable literals
```
- `1L` is a `long` literal. Map keys must be objects, so `long` → `Long` automatically (**autoboxing**).
- Finding by id in a list checks every element; `map.get` jumps straight to the entry.
- `HashMap` with small `Long` keys *looks* sorted, but that's a coincidence. `LinkedHashMap` keeps insertion order.

**Q&A:**
- *Are `List`/`Map` interfaces?* Yes. That's why `new List()` doesn't compile. `ArrayList` and `HashMap` are implementations: the same pattern as `BookRepository` / `InMemoryBookRepository`.
- *Is a list an array and a map a multi-dimensional array?* A list ≈ a **resizable array** (real arrays like `String[]` have a fixed size). A map is **not** multi-dimensional: it's key → value, like a PHP associative array. Multi-dimensional = collections of collections (`int[][]`, `List<List<String>>`, `Map<Long, List<Booking>>`).

**Refactor:** `InMemoryBookRepository` went from `List<Book>` to `LinkedHashMap<Long, Book>` (only this file changed). Saving an existing id now **replaces** the book instead of duplicating it.

---

## 3.2 Generics

Generics move type errors from **runtime to compile time** and remove casts.
```java
List list = new ArrayList();          // raw type: anything goes, ClassCastException later
List<String> list = new ArrayList<>(); // typed; <> = diamond (type inferred)
```
**Writing generic types:**
```java
public class Box<T> {
    private final T value;
    public Box(T value) { this.value = value; }
    public T getValue() { return value; }
}

public interface Repository<T, ID> {
    void save(T entity);
    List<T> findAll();
}

public interface ProductRepository extends Repository<Product, Long> { }   // fixes T and ID
```
- Naming: `T` type, `E` element, `K`/`V` key/value, `ID` for ids.
- Primitives aren't allowed (`List<int>` ✗) → use `Integer` or `Long`.
- `Class<?>`: the `?` wildcard means "some unknown type".

**In the project:**
- `repository/Repository.java` (generic)
- `repository/MemberRepository.java` (`extends Repository<Member, Long>`)
- `repository/InMemoryMemberRepository.java`

Saving a `Book` into the member repository → `incompatible types: Book cannot be converted to Member`.

---

## 3.3 `Optional` basics

`Optional<T>` = a box holding **one value or nothing**. A return type of `Optional` says "this might not find anything".
```java
Optional.of(x);            // must not be null
Optional.empty();
Optional.ofNullable(x);    // empty if null (bridge from Map.get)

if (o.isPresent()) { o.get(); }   // or o.isEmpty()
o.orElse("default");
```
- `get()` on an empty Optional → `NoSuchElementException: No value present`.
- ✅ Use it as a return type for lookups.
- ❌ Don't use it for fields or parameters, or to wrap collections.
- ❌ Never return `null` from a method declared to return `Optional`.

**In the project:** `Repository.findById(ID id)` returns `Optional<T>`, implemented in `InMemoryMemberRepository` with `Optional.ofNullable(map.get(id))`.

---

## 3.4 Sorting: `Comparable` vs `Comparator`

**`Comparable`**: the natural order, inside the class.
```java
public class Product implements Comparable<Product> {
    @Override public int compareTo(Product other) { return this.name.compareTo(other.name); }
}
```
`compareTo` returns **negative** (this comes before), **0** (same position) or **positive** (this comes after). `compareToIgnoreCase` ignores case.

**`Comparator`**: an external order; you can have many.
```java
public class ProductPriceComparator implements Comparator<Product> {
    @Override public int compare(Product a, Product b) { return Double.compare(a.getPrice(), b.getPrice()); }
}
```
Use `Integer.compare`, `Long.compare` or `Double.compare`; never subtract (overflow).

```java
List<Product> list = new ArrayList<>(products);   // modifiable copy!
list.sort(null);                                  // natural order
list.sort(new ProductPriceComparator().reversed());
```
- Sorting the unmodifiable list from `List.copyOf` → `UnsupportedOperationException`.
- **Gotcha:** `Book.equals` uses the id but `compareTo` uses the title. That's fine for lists, but `TreeSet`/`TreeMap` use `compareTo` for duplicates, so two books with the same title would collapse into one.
- Sorting is a **service** responsibility. The repository just returns data.

**Q&A:**
- `compareTo` requires `implements Comparable<T>`. Without it, `list.sort(null)` fails with a `ClassCastException`.
- A custom comparator = a class implementing `Comparator<T>` with `compare(a, b)`, or a lambda (Module 5).
- **Interfaces** are *extended* only by other interfaces (`interface A extends B, C`, many allowed). **Classes** *implement* interfaces (many) and *extend* one class. Both at once: `class X extends Y implements A, B`.

**In the project:**
- `Book implements Comparable<Book>` (title, ignoring case)
- `service/BookAuthorComparator.java` (later deleted in 5.1)
- `BookService.getBooksSortedByTitle()` / `getBooksSortedByAuthor()`
- menu options 1 and 3

---

# Module 4 — Exceptions

## 4.1 Checked vs unchecked, try/catch/finally

**Stack trace:** line 1 = type + message; then the call chain, newest first. Find the **first line from your own package**.

**Hierarchy:**
```
Throwable
├── Error                 JVM problems (OutOfMemoryError). Don't catch.
└── Exception             CHECKED
    └── RuntimeException  UNCHECKED (NullPointer, IllegalArgument, NumberFormat, UnsupportedOperation…)
```

**All exceptions happen at runtime.** The difference is whether the **compiler forces you to prepare** for them:
| | Checked | Unchecked |
|---|---|---|
| When | Runtime | Runtime |
| Compiler | **Checks** you catch or declare it | Nothing |
| Typical cause | Outside your code: file, network, DB | Bugs or invalid data |
| Examples | `IOException`, `SQLException` | `NullPointerException`, `NumberFormatException` |

"Checked" means checked *by the compiler*, not "happens at compile time". The `Files.readString` compile error (`unreported exception java.io.IOException; must be caught or declared to be thrown`) appeared because the method **declares** `throws IOException`, not because a file was read during compilation. `NumberFormatException` is unchecked even though it comes from user input, because forcing a try/catch around every parse would be noise.

**Handling:**
```java
public String read() throws IOException { ... }   // declare

try {
    int n = Integer.parseInt(text);
} catch (NumberFormatException e) {               // most specific first
    System.out.println("Not a number: " + e.getMessage());
} finally {
    // always runs
}
catch (IllegalArgumentException | IllegalStateException e) { ... }   // multi-catch
```

**Good habits:**
- never use an empty `catch`
- don't catch `Exception` everywhere
- catch where you can do something useful

**Keep the `try` small** and leave early with `return`:
```java
double price;
try {
    price = Double.parseDouble(scanner.nextLine());
} catch (NumberFormatException e) {
    System.out.println("Price must be a number.");
    return;                      // leave the method; nothing below runs
}
// price is usable here: declared before the try, always assigned when we get here
```
Wrapping everything would give misleading messages if another line threw the same exception type.

**Trend:** modern Java code favors unchecked exceptions; checked ones from libraries are often wrapped (as done with `SQLException` in Module 7).

---

## 4.2 Custom exceptions

```java
public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(long id) {
        super("Product with id " + id + " not found");   // message stored, read with getMessage()
    }
}

throw new ProductNotFoundException(id);   // stops the method
```
- The name ends with `Exception`.
- Put the useful data in the message.
- Extend `RuntimeException`.
- The **service throws**, because it knows the rule; the **controller catches**, because it knows how to present the error.
- Custom exceptions are for domain situations. Built-in ones (`IllegalArgumentException`, `IllegalStateException`) are for generic programming errors.
- They live in their own `exception` package, since several layers use them.

**In the project:**
- `exception/BookNotFoundException.java`
- `BookService.getBookById(long)` (a loop at first)
- menu option 4

---

## 4.3 Handling errors at the boundary

The **boundary** is the edge where the outside world enters (the console loop, an HTTP handler). Inner layers throw; the boundary catches, translates and keeps the app alive. Exceptions travel up the call stack on their own.

```java
try {
    switch (option) { ... }
} catch (OrderNotFoundException e) {
    System.out.println(e.getMessage());
} catch (NumberFormatException e) {
    System.out.println("Please enter a valid number.");
} catch (RuntimeException e) {                     // safety net
    System.out.println("Unexpected error: " + e.getMessage());
}
```
- **Order matters.** A general catch before a specific one → `exception … has already been caught`.
- Trade-off vs lesson 4.1's small `try`: the messages are more generic, but there's far less repetition.
- Extract helpers like `readLong(String prompt)`.

### try-with-resources
```java
try (BufferedReader reader = Files.newBufferedReader(Path.of("data.txt"))) {
    ...
}   // closed automatically, even if an exception is thrown
```
It works with any `AutoCloseable`. It's essential for JDBC (Module 7).

**Refactor:** all try/catch blocks moved from `addBook`/`findBook` into `run()` in `BookController`, and a `readLong` helper was added. Only this file changed.

---

# Module 5 — Functional Java

## 5.1 Lambdas and functional interfaces

**Functional interface** = exactly one abstract method (e.g., `Comparator`). **Lambda** = an inline implementation of it.
```java
list.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));

(a, b) -> a + b      x -> x * 2      () -> "hi"      x -> { int y = x * 2; return y + 1; }
```
| Interface | Method | Shape | Use |
|---|---|---|---|
| `Predicate<T>` | `test` | T → boolean | Conditions/filters |
| `Function<T,R>` | `apply` | T → R | Transform |
| `Supplier<T>` | `get` | () → T | Produce on demand |
| `Consumer<T>` | `accept` | T → void | Do something |
| `BiConsumer<T,U>` | `accept` | (T, U) → void | `Map.forEach` |

**Passing behavior as a parameter:**
```java
private List<Product> filter(Predicate<Product> condition) { ... condition.test(p) ... }
public List<Product> findCheap() { return filter(p -> p.getPrice() < 10); }
```
Lambdas can capture **effectively final** local variables.

**Refactor:**
- `BookAuthorComparator` became a lambda, and the class was **deleted**.
- `BookService` got `filter(Predicate<Book>)` and `searchByAuthor(String)`.
- Menu option 5 was added.

---

## 5.2 Method references

A shorter lambda when the lambda only calls one method.
| Kind | Reference | Lambda |
|---|---|---|
| Static | `Integer::parseInt` | `s -> Integer.parseInt(s)` |
| Specific object | `System.out::println` | `x -> System.out.println(x)` |
| Object passed in | `String::toUpperCase`, `Book::getTitle` | `s -> s.toUpperCase()` |
| Constructor | `ArrayList::new` | `() -> new ArrayList<>()` |

```java
list.sort(Comparator.comparing(Product::getName));
list.sort(Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER));
list.sort(Comparator.comparing(Product::getPrice).reversed());
list.sort(Comparator.comparing(Product::getCategory).thenComparing(Product::getName));
products.forEach(System.out::println);
```
A lambda that chains calls or uses captured variables (`p -> p.getName().toLowerCase().contains(text)`) can't be a method reference. Don't force it.

**Refactor:**
- the author sort became `Comparator.comparing(Book::getAuthor, String.CASE_INSENSITIVE_ORDER).thenComparing(Book::getTitle)`
- the controller prints with `forEach(System.out::println)`

**Seed data used from here on:**
| Id | Title | Author |
|---|---|---|
| 1 | Clean Code | Robert C. Martin |
| 2 | Effective Java | Joshua Bloch |
| 3 | Refactoring | Martin Fowler |
| 4 | Patterns of Enterprise Application Architecture | Martin Fowler |
| 5 | Domain-Driven Design | Eric Evans |

---

## 5.3 Streams 1: `filter`, `map`, `sorted`, `collect`

```
source.stream() ─► intermediate ops (lazy) ─► terminal op
```
```java
List<String> names = products.stream()
        .filter(p -> p.getPrice() < 10)
        .map(Product::getName)
        .toList();
```
| Intermediate | Does |
|---|---|
| `filter(Predicate)` | Keeps matching elements |
| `map(Function)` | Transforms (can change the type) |
| `sorted()` / `sorted(Comparator)` | Natural / custom order |
| `distinct()` | Removes duplicates (`equals`) |
| `limit(n)` | Keeps the first n |

| Terminal | Returns |
|---|---|
| `toList()` | Unmodifiable `List` (Java 16+) |
| `collect(Collectors.toSet())` | `Set` |
| `collect(Collectors.joining(", "))` | `String` |
| `count()` | `long` |
| `findFirst()` | `Optional<T>` |
| `anyMatch(Predicate)` | `boolean` |
| `forEach(Consumer)` | — |

**Rules:**
- the source is never modified, so no copy is needed before `sorted()`
- nothing runs until the terminal operation
- a stream can be used only once

**Refactor (only `BookService`):**
- `searchByAuthor` uses a stream, and the `filter` helper was deleted
- the sorted methods use `stream().sorted(...)`
- `getBookById` uses `filter` + `findFirst`
- new `getAuthors()`: `map(Book::getAuthor).distinct().sorted()`

Plus menu option 6. The other options behaved the same, which is the benefit of layers.

---

## 5.4 Streams 2: grouping and counting

```java
Map<String, List<Product>> byCat = products.stream().collect(Collectors.groupingBy(Product::getCategory));
Map<String, Long> countByCat = products.stream()
        .collect(Collectors.groupingBy(Product::getCategory, Collectors.counting()));
Map<String, List<String>> names = products.stream()
        .collect(Collectors.groupingBy(Product::getCategory,
                 Collectors.mapping(Product::getName, Collectors.toList())));
Map<String, Long> sorted = products.stream()
        .collect(Collectors.groupingBy(Product::getCategory, TreeMap::new, Collectors.counting()));
Map<Boolean, List<Product>> split = products.stream()
        .collect(Collectors.partitioningBy(p -> p.getPrice() < 10));

countByCat.forEach((cat, count) -> System.out.println(cat + ": " + count));   // BiConsumer
```
- `counting()` returns `Long`.
- The default map is a `HashMap` (no order); pass `TreeMap::new` for sorted keys.
- Keys only exist for values that actually appear.

**In the project:**
- `BookService.countBooksByAuthor()` (`TreeMap`)
- `BookService.countBooksByStatus()`
- menu option 7 (Reports)

---

## 5.5 More `Optional`

```java
repo.findById(id).orElseThrow(() -> new ProductNotFoundException(id));   // Supplier returns the exception
repo.findById(id).orElseThrow();                                        // NoSuchElementException
repo.findById(id).map(Product::getName).orElse("Unknown");
repo.findById(id).filter(p -> p.getPrice() < 10);
repo.findById(id).ifPresent(p -> ...);
repo.findById(id).ifPresentOrElse(p -> ..., () -> ...);
.orElse(createDefault())             // ALWAYS evaluated
.orElseGet(() -> createDefault())    // only when empty
```
`ProductNotFoundException::new` only fits a `Supplier` if the constructor takes no arguments; with an id, use a lambda.

| Instead of | Write |
|---|---|
| `isPresent()` + `get()` + throw | `orElseThrow(() -> …)` |
| `isPresent()` + `get().getName()` | `map(T::getName).orElse("?")` |
| `if (o.isPresent()) print(o.get())` | `o.ifPresent(...)` |

**Refactor:** `BookService.getBookById` became one statement: `stream → filter → findFirst → orElseThrow`.

---

# Module 6 — Annotations & Reflection

## 6.1 Built-in annotations

An annotation is **metadata**. It does nothing unless something reads it: the compiler, tools, or code at runtime (via reflection, as in lesson 6.2).

| Annotation | Read by | Effect |
|---|---|---|
| `@Override` | Compiler | Error if it doesn't really override |
| `@FunctionalInterface` | Compiler | Error unless there's exactly one abstract method |
| `@Deprecated` | Compiler + IDE | Warning / strike-through |
| `@SuppressWarnings("...")` | Compiler | Silences a warning |

Without `@Override`, a typo like `tostring()` silently creates a new method, and the default `toString` keeps running.

**Declaring annotations:**
```java
@Target(ElementType.METHOD)           // where it may be placed
@Retention(RetentionPolicy.SOURCE)    // how long it survives
public @interface Override { }
```
| `@Target` | On |
|---|---|
| `TYPE` | Classes, interfaces, enums, records |
| `METHOD` / `FIELD` / `PARAMETER` | Methods / fields / parameters |

| `@Retention` | Kept until | Readable by |
|---|---|---|
| `SOURCE` | End of compilation | Compiler |
| `CLASS` (default) | `.class` file | Bytecode tools |
| `RUNTIME` | Program execution | Reflection |

Errors seen:
- `@Override` on a class → `annotation interface not applicable to this kind of declaration`
- two abstract methods with `@FunctionalInterface` → `not a functional interface`

---

## 6.2 A custom annotation read with reflection

```java
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Positive {
    String message() default "must be positive";   // element with a default
}
```
**Reflection** = inspecting code while it runs:
```java
Class<?> type = obj.getClass();
for (Field field : type.getDeclaredFields()) {            // includes private fields
    if (field.isAnnotationPresent(Positive.class)) {
        Positive rule = field.getAnnotation(Positive.class);
        field.setAccessible(true);
        Object value;
        try {
            value = field.get(obj);                        // checked IllegalAccessException
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read field " + field.getName(), e);   // wrap, keep the cause
        }
        // check value after the try; use rule.message()
    }
}
```
Blank check: `value == null || (value instanceof String s && s.isBlank())`.

**Q&A from the exercise:** `throw e;` inside the catch doesn't compile, because the exception stays checked and the method doesn't declare it. Instead:
- wrap it in an unchecked exception with the original as the cause
- use the annotation's `message()` instead of hardcoding text
- keep the `try` around `field.get` only

**Chain:** annotation (label) → model (labelled fields) → validator (reflection) → service (calls it before saving) → controller (catches at the boundary). With `RetentionPolicy.SOURCE`, the annotation is gone at runtime and invalid books save silently.

**In the project:**
- `validation/NotBlank.java`
- `validation/Validator.java` (`static validate(Object)`)
- `exception/ValidationException.java`
- `@NotBlank` on `Book.title` and `Book.author`
- `BookService.addBook` validates first
- `BookController` catches `ValidationException`

---

# Module 7 — Persistence with JDBC

## 7.1 PostgreSQL in Docker + JDBC connection

**JDBC** (`java.sql`) is Java's standard DB API (≈ PDO), mostly interfaces. The **driver** JAR is the vendor's implementation, which is polymorphism at scale.

**URL:** `jdbc:postgresql://localhost:5432/library` (`jdbc` : driver : host : port / database).

```java
try (Connection conn = DriverManager.getConnection(url, user, password)) {
    conn.getMetaData().getDatabaseProductName();
} catch (SQLException e) { ... }     // checked
```
- Always close connections (try-with-resources), or the DB eventually refuses new ones.
- One class owns the connection details (`ConnectionFactory`) and is injected where needed.

**Docker:**
```bash
docker run --name library-db -e POSTGRES_USER=library -e POSTGRES_PASSWORD=library \
  -e POSTGRES_DB=library -p 5432:5432 -d postgres:18
docker ps / docker stop library-db / docker start library-db
docker exec -it library-db psql -U library -d library -c "SELECT * FROM books;"
```
**Driver dependency:**
```xml
<dependency>
  <groupId>org.postgresql</groupId>
  <artifactId>postgresql</artifactId>
  <version>42.7.8</version>
</dependency>
```

**Q&A: `No suitable driver found for jdbc:postgresql://…`.** This isn't the PostgreSQL version. The driver JAR wasn't on the runtime classpath, because `java -cp target/classes` doesn't include dependencies. Run with `mvn compile exec:java …` or the VS Code Run button. Check with `mvn dependency:tree`.

Errors seen:
- wrong password → `FATAL: password authentication failed`
- container stopped → `Connection to localhost:5432 refused`

**In the project:** `database/ConnectionFactory.java` (url/user/password through the constructor; `getConnection() throws SQLException`).

---

## 7.2 `PreparedStatement` & `ResultSet`

```java
String sql = "SELECT id, name, price FROM products WHERE name = ?";
try (Connection conn = factory.getConnection();
     PreparedStatement stmt = conn.prepareStatement(sql)) {   // several resources, closed in reverse order
    stmt.setString(1, name);                                  // placeholders start at 1
    try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
            products.add(mapRow(rs));
        }
    }
} catch (SQLException e) {
    throw new DataAccessException("Could not load products", e);
}
```
- **Never concatenate input into SQL** (SQL injection). Use `?`.
- `executeQuery()` is for `SELECT` and returns a `ResultSet`. `executeUpdate()` is for `INSERT`/`UPDATE`/`DELETE` and returns the number of affected rows.
- `rs.getLong("id")`, `rs.getString("title")`: by column name.
- **Mapping** = row → object, in a private `mapRow(ResultSet)` method.

**Pick the setter by column type:**
| Column | Setter |
|---|---|
| `BIGINT` | `setLong(1, book.getId())` |
| `VARCHAR` | `setString(2, book.getTitle())` |
| `VARCHAR` (enum) | `setString(4, book.getStatus().name())` |
| `DATE` | `setObject(3, localDate)` |

`book.getId().toString()` doesn't compile, because a primitive `long` has no methods.

**Upsert** (insert or replace):
```sql
INSERT INTO books (id, title, author, status) VALUES (?, ?, ?, ?)
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, author = EXCLUDED.author, status = EXCLUDED.status
```

**Constructor overloading + `this(...)`:**
```java
public Book(long id, String title, String author) { this(id, title, author, BookStatus.AVAILABLE); }
public Book(long id, String title, String author, BookStatus status) { ... }
```

**Wrapping `SQLException`:** the interface mustn't know about databases, so wrap it in the unchecked `DataAccessException(message, cause)`.

**Q&A from debugging:**
- The SQL typo `EXLUDED` caused the insert failure.
- `mapRow` must read the status: `BookStatus.valueOf(rs.getString("status"))`.
- Put the statement and result set in try-with-resources too.
- Make the injected field `final`.
- **Debugging tip:** the real DB message is in `e.getCause().getMessage()` or `e.printStackTrace()`.

**In the project:**
- `exception/DataAccessException.java`
- `repository/JdbcBookRepository.java`
- the second `Book` constructor

**Refactor:** `Main` now wraps `JdbcBookRepository` in `LoggingBookRepository`, and the seed books were removed (they're in the DB). Services and controller **unchanged**: books survive restarts.

---

## 7.3 Transactions

A **transaction** = several statements that all succeed (**commit**) or all get undone (**rollback**). JDBC defaults to **auto-commit** (each statement is its own transaction).
```java
try (Connection conn = factory.getConnection()) {
    conn.setAutoCommit(false);
    try {
        // statement 1
        // statement 2
        conn.commit();
    } catch (SQLException | RuntimeException e) {
        conn.rollback();
        throw e;                       // RuntimeException passes through; SQLException goes to the outer catch
    }
} catch (SQLException e) {
    throw new DataAccessException("Transfer failed", e);
}
```
- Use the **same connection** for every statement in the transaction.
- **Conditional update**, to check and change in one step without race conditions:
```sql
UPDATE books SET status = 'BOOKED' WHERE id = ? AND status = 'AVAILABLE'
```
`executeUpdate()` returns `1` (we got it) or `0` (not available).
- `BIGSERIAL` = an auto-generated id.
- **Repository** answers "did it work?"; the **service** decides what that means and owns the rules (the 14-day loan).

**Atomicity experiment:**
- With the transaction and a simulated crash between the statements → the book stays `AVAILABLE` and no booking row exists.
- Without the transaction → the book is `BOOKED` with no booking row: inconsistent.

**In the project:**
- `exception/BookUnavailableException.java`
- `repository/BookingRepository.java` (`boolean create(bookId, memberId, startDate, dueDate)`)
- `repository/JdbcBookingRepository.java`
- `service/BookingService.java` (`borrowBook` returns the due date; uses `BookService.getBookById` for the 404 case)
- menu option 8
- `BookController` received `BookingService` as a second constructor parameter

---

## 7.4 Configuration outside the code

**Why:** different environments need different values, and secrets don't belong in Git (≈ Laravel's `.env`).
- `src/main/resources` is copied to `target/classes`, so it's on the classpath.
- `.properties` = `key=value`.

```java
Properties props = new Properties();
try (InputStream in = getClass().getClassLoader().getResourceAsStream("app.properties")) {
    if (in == null) throw new IllegalStateException("app.properties not found on classpath");
    props.load(in);
} catch (IOException e) {
    throw new IllegalStateException("Could not read app.properties", e);
}
props.getProperty("key");       // null if missing
System.getenv("KEY");           // null if not set
```
**Override order:** environment variable → properties file → **fail fast at startup**. Key → env name: uppercase, dots → underscores (`db.password` → `DB_PASSWORD`).
```bash
DB_PASSWORD=wrong mvn compile exec:java
```

**In the project:**
- `src/main/resources/application.properties` (`db.url`, `db.user`, `db.password`, later `server.port`)
- `config/AppConfig.java` (`get(key)`)
- `Main` holds no DB values anymore

---

# Module 8 — HTTP & JSON

## 8.1 HTTP & REST basics

Request = method + path + headers + optional body. Response = status + headers + body. HTTP is **stateless**.

| Method | Meaning | Body | Safe | Idempotent |
|---|---|---|---|---|
| GET | Read | No | ✅ | ✅ |
| POST | Create / action | Yes | ❌ | ❌ |
| PUT | Replace | Yes | ❌ | ✅ |
| PATCH | Partial change | Yes | ❌ | usually ❌ |
| DELETE | Remove | No | ❌ | ✅ |

| Code | When |
|---|---|
| 200 OK | Successful GET |
| 201 Created | Successful POST |
| 204 No Content | Success, nothing to return |
| 400 Bad Request | Invalid input |
| 404 Not Found | Unknown resource |
| 405 Method Not Allowed | Method not supported |
| 409 Conflict | Clashes with the current state |
| 500 Internal Server Error | Bug / server failure |

4xx = the client's fault, 5xx = the server's fault.

**REST conventions:**
- plural nouns: `GET /products/7`, never `/getProduct?id=7`
- path parameters identify one item
- query parameters filter, search or sort
- JSON with `Content-Type: application/json`

**API design review (my answers, corrected):**
- `POST /books` body without `status`: new books are always `AVAILABLE`, a server rule.
- `GET /books/{id}` also returns `400` for non-numeric ids.
- A search with no matches = `200` + `[]`, not `400` or `404`.
- `POST /bookings` = `201` (it creates something) with the due date in the body. Errors: `400`, `404`, `409`.

| Method | Path | Success | Errors |
|---|---|---|---|
| GET | `/books` | 200 | — |
| POST | `/books` `{id,title,author}` | 201 | 400 |
| GET | `/books?sort=author` | 200 | — |
| GET | `/books/{id}` | 200 | 400, 404 |
| GET | `/books?author=martin` | 200 (maybe `[]`) | — |
| GET | `/authors` | 200 | — |
| GET | `/reports` | 200 | — |
| POST | `/bookings` `{bookId,memberId}` | 201 | 400, 404, 409 |

---

## 8.2 JSON with Jackson

```java
ObjectMapper mapper = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);   // LocalDate → "2027-01-09"
mapper.writeValueAsString(obj);                                     // serialize
mapper.readValue(json, Type.class);                                 // deserialize
mapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
```
- **Serializing:** classes go through their **getters** (`getTitle()` → `"title"`); records through their accessors; enums become their names; lists become arrays.
- **Deserializing:** Jackson must create the object. Records work; `Book` (no no-arg constructor, no setters) fails with `Cannot construct instance … (no Creators, like default constructor, exist)`.
- **DTOs:** records shaped like the JSON, separate from the domain. The client sends only what it's allowed to, and the domain and API can change independently.
- `JsonProcessingException` is checked in Jackson 2 (it extends `IOException`).
- Create **one** `ObjectMapper` and inject it (thread-safe, expensive to build).
- Jackson 3 has the `tools.jackson…` packages and unchecked exceptions, with the same concepts.

**Dependencies (same version for both):**
```xml
<dependency>
  <groupId>com.fasterxml.jackson.core</groupId>
  <artifactId>jackson-databind</artifactId>
  <version>2.20.0</version>
</dependency>
<dependency>
  <groupId>com.fasterxml.jackson.datatype</groupId>
  <artifactId>jackson-datatype-jsr310</artifactId>
  <version>2.20.0</version>
</dependency>
```
**In the project:** `web/CreateBookRequest.java` (record + `toBook()`).

---

## 8.3 The JDK `HttpServer` basics

```
GET /books ─► HttpServer (port) ─► handler for "/books" ─► service ─► JSON ─► 200
```
```java
HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);   // 0 = default queue size
server.createContext("/books", handler);   // the prefix matches /books and everything below it
server.start();                            // background threads; returns immediately
```
```java
public class ProductHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException { ... }   // one call per request
}
```
**Writing a response (in this order):**
```java
byte[] bytes = json.getBytes(StandardCharsets.UTF_8);                  // 1. bytes
exchange.getResponseHeaders().set("Content-Type", "application/json"); // 2. headers
exchange.sendResponseHeaders(200, bytes.length);                       // 3. status + BYTE length
try (OutputStream body = exchange.getResponseBody()) {                 // 4. body; close = done
    body.write(bytes);
}
```
- Use the byte length, not `json.length()` (`ó` = 2 bytes).
- The status can't change once the body starts.
- `JsonProcessingException` is an `IOException`, already covered by `throws IOException`.

**Imports:**
```java
import com.sun.net.httpserver.HttpServer;     // supported JDK API (module jdk.httpserver), no Maven dependency
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.net.InetSocketAddress;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
```
The console and the server run at the same time.

**In the project:**
- `web/BookHttpHandler.java`
- `server.port=8080`
- `Main` starts the server before `controller.run()`

---

## 8.4 Routing inside a handler

```java
String method = exchange.getRequestMethod();
String[] parts = exchange.getRequestURI().getPath().split("/");
```
| Path | `parts` | length |
|---|---|---|
| `/products` | `["", "products"]` | 2 |
| `/products/7` | `["", "products", "7"]` | 3 |

```java
if (!method.equals("GET"))      sendEmpty(exchange, 405);
else if (parts.length == 2)     listProducts(exchange);
else if (parts.length == 3)     getProduct(exchange, parts[2]);
else                            sendEmpty(exchange, 404);
```
Empty responses: `exchange.sendResponseHeaders(status, -1); exchange.close();`

**Refactor (only `BookHttpHandler`):**
- extracted `sendJson(exchange, status, data)` and `sendEmpty(exchange, status)`
- `handle` became a router

---

## 8.5 Mapping exceptions to status codes

The HTTP handler is a **boundary**, like the console loop in 4.3:
| Exception | Status |
|---|---|
| `BookNotFoundException` | 404 |
| `NumberFormatException`, `ValidationException` | 400 |
| `BookUnavailableException` (8.6) | 409 |
| `JsonProcessingException` (8.7) | 400 |
| Other `RuntimeException` | 500 |

```java
try {
    route(exchange);
} catch (ProductNotFoundException e) {
    sendError(exchange, 404, e.getMessage());
} catch (RuntimeException e) {
    e.printStackTrace();                                 // details for the developer
    sendError(exchange, 500, "Internal server error");   // vague for the client
}
```
- Never leak internal details (SQL errors, stack traces) to clients.
- The exceptions happen before the response starts, so sending a status from the `catch` is still possible.
- Error body: `record ErrorResponse(int status, String message)` → `{"status":404,"message":"…"}`.

**In the project:**
- `web/ErrorResponse.java`
- `BookHttpHandler`: `handle` → try/catch around `route`, plus `sendError`

---

## 8.6 A shared base handler (template method)

**The problem:** a second handler would duplicate the helpers and the error mapping. **The fix:** an abstract class, the right tool when subclasses share **state** (`ObjectMapper`) and **logic** (helpers + error handling).

**Template method pattern:** the base class defines the fixed structure; subclasses fill in one step.
```java
public abstract class JsonHttpHandler implements HttpHandler {
    protected final ObjectMapper objectMapper;
    protected JsonHttpHandler(ObjectMapper objectMapper) { this.objectMapper = objectMapper; }

    @Override
    public final void handle(HttpExchange exchange) throws IOException {   // final: can't be overridden
        try { route(exchange); } catch (...) { ... }
    }

    protected abstract void route(HttpExchange exchange) throws IOException;
    protected void sendJson(...) { ... }
    protected void sendEmpty(...) { ... }
    protected void sendError(...) { ... }
}

public class ProductHttpHandler extends JsonHttpHandler {
    public ProductHttpHandler(ProductService s, ObjectMapper m) { super(m); this.productService = s; }
    @Override protected void route(HttpExchange exchange) throws IOException { ... }
}
```
| Keyword | Meaning |
|---|---|
| `protected` | Visible to subclasses (and the package) |
| `final` method | Can't be overridden |
| `abstract` method | Subclasses must implement it |
| `super(...)` | Calls the parent's constructor; must be the first line |

**Refactor:**
- new `web/JsonHttpHandler.java`
- `BookHttpHandler extends JsonHttpHandler` and kept only its constructor, `route` and its actions
- added `BookUnavailableException` → 409

Behavior unchanged.

---

## 8.7 `POST /bookings`

```java
CreateOrderRequest request = objectMapper.readValue(exchange.getRequestBody(), CreateOrderRequest.class);
```
| Client sends | Result |
|---|---|
| Broken JSON | `JsonProcessingException` (checked → needs its own catch → 400) |
| An unknown field | `JsonProcessingException` by default → 400 |
| A missing field | No error. A primitive `long` becomes **0**, and a `Long` becomes **null** |

Use **wrapper types** (`Long`) in request DTOs and check for `null` → `ValidationException` → 400.

Request DTO in, response DTO out, and `201 Created` for creations.

**In the project:**
- `web/CreateBookingRequest.java` (`Long bookId`, `Long memberId`)
- `web/BookingResponse.java` (`long bookId`, `long memberId`, `LocalDate dueDate`)
- `web/BookingHttpHandler.java`
- `JsonHttpHandler` catches `JsonProcessingException` → 400 `Invalid JSON`
- `Main` registers `/bookings`
- `BookingService` **unchanged**: the same transaction now runs over HTTP

---

# Refactoring log

How each new concept changed existing code, and why:

| Lesson | Files changed | Change | Why |
|---|---|---|---|
| 1.2 | `App.java` → `app/Main.java`, test | Moved, renamed, package fixed | Layered packages under the base package |
| 1.4 | `Member`, `Main` | Class → record; `getName()` → `name()` | Immutable data → record |
| 1.4 | `BookStatus` | Moved to its own file | One public type per file |
| 2.3 | `LoggingBookRepository` | Own list → wraps a `BookRepository` | Composition over inheritance (decorator) |
| 2.4 | `Main`, `BookService` | Service receives the repository | Dependency injection |
| 2.5 | `Main`, `BookController` | Printing moved to the controller; `Main` only wires | Layered architecture, composition root |
| 3.1 | `InMemoryBookRepository` | `List` → `LinkedHashMap<Long, Book>` | Lookup by id; same id replaces |
| 4.1 | `BookController.addBook` | Small `try` + early `return` | Don't crash on invalid ids |
| 4.3 | `BookController` | All catches moved into `run()`; `readLong` helper | Central handling at the boundary |
| 5.1 | `BookService`, `BookAuthorComparator` | Comparator class → lambda; class deleted | Lambdas replace one-method classes |
| 5.2 | `BookService`, `BookController` | `Comparator.comparing` + `thenComparing`; `forEach(System.out::println)` | Method references |
| 5.3 | `BookService` | Loops/copy+sort → streams; `filter` helper deleted | Declarative pipelines |
| 5.5 | `BookService.getBookById` | → `findFirst().orElseThrow(...)` | Functional `Optional` |
| 7.2 | `Book`, `Main` | Second constructor with status; `JdbcBookRepository` swapped in; seed removed | Persistence; services unchanged |
| 7.4 | `Main` | Hardcoded DB values → `AppConfig` | Config outside the code |
| 8.4 | `BookHttpHandler` | Helpers extracted; `handle` → router | Method/path routing |
| 8.5 | `BookHttpHandler` | `handle` → try/catch around `route` | Exception → status mapping |
| 8.6 | `BookHttpHandler`, new `JsonHttpHandler` | Shared code moved to an abstract base | Avoid duplication (template method) |

**Recurring lesson:** when changes stay inside one layer (the repository swap in 3.1 and 7.2, the streams refactor in 5.3), the other layers don't notice. That's what layers and interfaces are for.

---

# Common errors & gotchas

| Symptom | Cause | Fix |
|---|---|---|
| `Could not find or load main class` | `package` line ≠ folder | Match them |
| `title has private access in Book` | Direct field access | Use getters |
| `No enum constant …` | `valueOf` with an unknown name | Valid names only |
| `UnsupportedOperationException` | Modifying `List.copyOf` / `toList()` / `List.of` | Copy into a `new ArrayList<>(…)` |
| `HashSet` keeps "equal" duplicates | `equals` without `hashCode` | Override both |
| Enum not visible from other packages | Non-public type in another class's file | Own file, `public` |
| `NumberFormatException` | Parsing non-numeric text | Catch at the boundary |
| `… has already been caught` | General catch before a specific one | Specific first |
| `unreported exception …; must be caught or declared` | Checked exception not handled | Catch, declare or wrap |
| `throw e` doesn't compile in a catch | Rethrowing a checked exception | Wrap it in an unchecked one with the cause |
| `NoSuchElementException: No value present` | `get()`/`orElseThrow()` on an empty `Optional` | Check, or `orElseThrow(() -> …)` |
| `No suitable driver found` | Dependencies missing from the classpath (`java -cp target/classes`) | `mvn compile exec:java` or the Run button |
| Insert fails silently with a generic message | Real cause hidden inside `DataAccessException` | Inspect `e.getCause()` / print the stack trace |
| Status always `AVAILABLE` from the DB | `mapRow` ignores the status column | `BookStatus.valueOf(rs.getString("status"))` |
| `Cannot construct instance … no Creators` | Jackson can't build a class without a suitable constructor | Use a record DTO |
| `curl: (52) Empty reply from server` | Exception escaped the HTTP handler | Catch in the handler, send a status |
| Missing JSON field becomes 0 | Primitive in the request DTO | Use `Long`/`Integer` + a null check |
| Annotation "does nothing" | `RetentionPolicy.SOURCE` (or nothing reads it) | `RUNTIME` + a reader |
| `nextLine()` returns empty | `nextInt()` left a newline behind | Always `nextLine()` + parse |

---

# Glossary

- **Abstract class**: a partially implemented class that can't be instantiated; it holds shared state and logic for subclasses.
- **Annotation**: metadata on code; it only has an effect when something reads it.
- **Autoboxing**: automatic conversion between primitives and wrappers (`long` ↔ `Long`).
- **Boundary**: the edge where external input enters (console loop, HTTP handler); exceptions are translated there.
- **Checked exception**: an exception the compiler forces you to catch or declare.
- **Classpath**: the locations where the JVM looks for classes and resources at runtime.
- **Composition**: building behavior by holding other objects ("has a").
- **Composition root**: the single place that creates and wires the object graph (`main`).
- **Decorator**: a wrapper implementing the same interface that adds behavior and delegates.
- **Dependency injection**: receiving dependencies from outside instead of creating them.
- **DTO**: Data Transfer Object, a record shaped like the API's JSON, separate from the domain.
- **Dynamic dispatch**: the runtime type decides which method implementation runs.
- **Effectively final**: a variable never reassigned after being set, so lambdas can capture it.
- **Entity**: an object with identity over time (compared by id).
- **Functional interface**: an interface with exactly one abstract method.
- **Idempotent**: repeating the request has the same effect as doing it once.
- **Lambda**: an inline implementation of a functional interface.
- **Mapping (row)**: converting a database row into an object.
- **Method reference**: `Class::method` shorthand for a lambda that calls one method.
- **Polymorphism**: one type, many implementations, with behavior chosen at runtime.
- **Record**: an immutable data class with a generated constructor, accessors, `equals`, `hashCode` and `toString`.
- **Reflection**: inspecting and using classes, fields and methods at runtime.
- **Retention**: how long an annotation survives (`SOURCE`, `CLASS`, `RUNTIME`).
- **Stream**: a lazy pipeline of operations over a collection.
- **Template method**: a base class fixes an algorithm's structure; subclasses implement specific steps.
- **Transaction**: statements that all commit or all roll back.
- **Unchecked exception**: a `RuntimeException`; the compiler doesn't force handling.
- **Upsert**: insert, or update if the row already exists.