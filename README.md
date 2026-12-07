# PROG2004 Assessment 2 — Theme Park Attraction & Visitor Management System

**Unit:** PROG2004 Object Oriented Programming (Session 5, 2026)
**Assessment:** Assessment 2 — Portfolio/programming (60%, individual)
**Due:** Monday of Week 7, 07 Dec 2026, 11:59 pm
**Author:** lihaolin
**Language:** Java (JDK 21)

A console-only backbone for a theme park: staff operate attractions, visitors
queue for and ride them, the park keeps the waiting lines and visit histories,
saves and restores its state, and runs several attractions concurrently. There
is no GUI — `AssignmentTwo.main` is a scripted simulation, and every method that
changes state prints a log message so the whole run can be followed from the
console output.

---

## How to run

The `java` on the Windows `PATH` is a Java 8 runtime and `javac` is not on the
`PATH`, so use the JDK 21 that VS Code is already configured with:

```powershell
$env:JAVA_HOME = "C:\Users\Moran\.jdks\jdk-21.0.13+9"
& "$env:JAVA_HOME\bin\javac.exe" -encoding UTF-8 -d out src\*.java
& "$env:JAVA_HOME\bin\java.exe" -cp out AssignmentTwo
```

Or open the folder in VS Code and press **Run** on `AssignmentTwo` (the
workspace already points at JDK 21, `src` and `out`).

The run creates `data/park.txt` (the Part 7 backup) and
`data/park-corrupt.txt` (a deliberately damaged copy used to prove error
handling).

---

## Class map

| Class / file | Responsibility | Part |
|---|---|---|
| `AssignmentTwo` | Entry point; `main` is split into eight labelled sections, one per part. | — |
| `Validation` | Shared checks: digits-only positive ID, non-blank text, sensible age, no comma in free text. | 1, 2, 7 |
| `Staff` | Park employee: validated ID/name/age, role, readable `toString()`, `equals`/`hashCode`, `performInspection`. | 1, 2 |
| `Visitor` | Park guest: validated ID/name/age, ticket type, `toString()`, `equals`/`hashCode` on ID, `Comparable` by age. | 1, 4, 6 |
| `Inspectable` | Interface: the contract every inspectable item honours (status, closed during inspection, outcome). | 2 |
| `Attraction` | Abstract shared core: ID, name, batch size, queue, history, operator, cycle counter, final `runCycle()`. | 2–5, 8 |
| `Ride` | Attraction that runs only when someone is waiting; implements `Inspectable`. | 2, 5 |
| `Show` | Attraction that runs even to an empty house; deliberately **not** `Inspectable`. | 2, 5 |
| `Toilet` | Facility, not an attraction; implements `Inspectable`, no queue/history. | 2 |
| `Park` | Holds all attractions, direct lookup by ID, seat and distinct-visitor reports, total cycles. | 6, 8 |
| `ParkStorage` | Saves the whole park to one text file and restores it; survives missing, unreadable and malformed input. | 7 |

---

## Design decisions — and where to point the camera in the video

### The four OOP pillars in this code

| Pillar | Where it is used | Why it is there |
|---|---|---|
| **Encapsulation** | `Visitor`, `Staff`, `Attraction`, `Toilet`: every field is `private final` and validated in the constructor; only getters are exposed. | External code can read a staff member or visitor but can never put an object into an invalid state. |
| **Inheritance** | `Attraction` → `Ride`, `Show`. | The queue, history, operator and cycle counter are written once in the parent instead of twice. |
| **Abstraction** | `abstract class Attraction` (cannot be instantiated); `interface Inspectable`. | No "generic attraction" can be created, and inspection is defined by what an item can do, not by what it inherits. |
| **Polymorphism** | `Attraction.runCycle()` is `final` and calls the overridden `canRun()` / `cannotRunReason()`; `Staff.performInspection(Inspectable)` accepts a ride or a toilet. | The same cycle sequence and the same inspection code work for different kinds without `if (kind == ...)` tests. |

### Collections, and why each one

| Need | Collection | Why this one |
|---|---|---|
| Waiting line (Part 3) | `ArrayDeque` via the `Queue` interface | Strict FIFO, no fixed capacity, O(1) add at the back and remove from the front. A `PriorityQueue` would re-order visitors; removing index 0 from an `ArrayList` is O(n). |
| Visit history (Part 4) | `ArrayList` | Only grows, keeps service order, allows the same visitor more than once, and copies cheaply for the two sorted displays. |
| Lookup by ID (Part 6) | `LinkedHashMap<String, Attraction>` | One-step lookup instead of scanning; the linked variant keeps registration order for reports and the backup file. |
| Distinct visitors (Part 6) | `LinkedHashSet<Visitor>` | A set removes duplicates using `equals`/`hashCode`; a visitor who attends twice is counted once. |
| Order by age (Parts 1, 4) | `Comparable<Visitor>` | Age ordering belongs to the visitor itself, so a plain `Collections.sort(list)` works. |
| Order by name + ticket type (Part 4) | `Comparator` | A second, independent ordering that must not change the natural one. |
| Park-wide served total (Part 8) | `AtomicInteger` (one static field in `Attraction`) | Every concurrent attraction increments the same counter; `AtomicInteger` makes the update atomic so no increment is lost. |

### Part-by-part notes

- **Part 1** — IDs are digits only and positive (checked with a regular
  expression plus "not all zeros"). The convenience constructor
  `Visitor(id, name, age)` gives a sensible default ticket type, and
  `Staff(id, name, age)` a default role. `equals`/`hashCode` use the ID only:
  two objects with the same ID are the same person.
- **Part 2** — `Attraction` is abstract, so nobody can create a "generic
  attraction". A ride and a toilet share no ancestor, so inspection is an
  interface (`Inspectable`), not a superclass: `staff.performInspection(item)`
  closes the item, records the outcome and reopens it. The brief's table marks a
  show as *not* inspectable, so `Show` does not implement `Inspectable` — and
  that is the point: the contract is only for things that need it.
- **Part 3** — `joinQueue`, `serveNextVisitor` and `displayWaitingLine` are on
  `Attraction`; the line has no cap, and both operations log what happened.
  Serving from an empty line logs the failure and returns `null` instead of
  throwing.
- **Part 4** — `recordServed` allows repeats (a visitor may ride twice and each
  visit is a separate seat). `hasServed` relies on `Visitor.equals`. The two
  ordered displays use `Comparable` (age) and a `Comparator` (name, then ticket
  type, then ID for stability).
- **Part 5** — `runCycle()` is the template method: check `canRun()`, take up to
  `visitorsPerCycle` visitors from the front, move them into the history,
  increment the cycle counter, log every step. A ride refuses with a reason
  (no operator / nobody waiting / closed for inspection); a show needs only an
  operator and counts an empty performance as a cycle.
- **Part 6** — `Park` registers attractions by ID (duplicates rejected), looks
  one up in a single map lookup, reports seats per attraction, and unions all
  histories into a `LinkedHashSet` for the distinct-visitor count.
- **Part 7** — One comma-separated file: `STAFF`, `VISITOR`, `ATTRACTION`,
  `QUEUE`, `HISTORY` records. Staff and visitors are written first, then
  attractions, then the queue/history references, so the file can be read in one
  pass. `try-with-resources` closes every reader and writer. A missing file is
  reported and produces an empty park; a malformed line is reported with its
  line number and skipped; an unreadable path throws `IOException`, which the
  demo reports and survives. Free text is validated to contain no comma, so the
  format needs no escaping.
- **Part 8** — A fixed thread pool (`Executors.newFixedThreadPool`) runs one job
  per attraction, `shutdown()` + `awaitTermination()` + `Future.get()` make the
  main thread wait, and the shared total is an `AtomicInteger`. The demo prints
  the final total and cross-checks it against the seats recorded in the three
  histories.

---

## The eight parts — demonstration checklist

Each part is demonstrated independently in `main`, under a comment banner.

| Done | Part | What the console shows | Weight |
|---|---|---|---|
| [x] | 1 — People | Staff and visitors printed in full, visitors sorted by age, duplicate-ID equality, rejected invalid objects. | 5% |
| [x] | 2 — Attractions | Ride, show and toilet created; operator assigned, removed, re-assigned; ride and toilet inspected and closed during inspection; show is not inspectable. | 15% |
| [x] | 3 — Waiting line | Four visitors join, line displayed front-first, next visitor served, line displayed again, empty line handled. | 7.5% |
| [x] | 4 — Visit history | History with a repeat visitor, `hasServed`, count, display in service order, by age and by name + ticket type. | 7.5% |
| [x] | 5 — Operating | Ride and show run cycles, state before/after, ride refusals (empty queue, closed for inspection), show to an empty house, show refusal without an operator. | 12.5% |
| [x] | 6 — Park | Three attractions registered, lookup by ID (hit and miss), duplicate rejected, seats per attraction, distinct-visitor total, total cycles. | 7.5% |
| [x] | 7 — Backup/restore | Park saved, restored into a fresh park and compared field by field (YES), missing file, corrupted file with two bad lines, unreadable path. | 15% |
| [x] | 8 — Concurrency | Three attractions run in three pool threads, final park-wide total 12, cross-check against the histories. | 10% |

---

## Submission checklist

Items you still have to do outside this folder are tracked in
[`SUBMISSION.md`](SUBMISSION.md). Inside the project:

- [x] Java project `A2-lihaolin` with every source file in `src/`.
- [x] `AssignmentTwo.main` segmented into the eight parts with comments.
- [x] Javadoc on every class and public method, plus inline comments.
- [x] A console log for every state change.
- [ ] GitHub repository and regular commits (see `SUBMISSION.md`).
- [ ] WakaTime screenshot/report as `A2-lihaolin-WakaTime.[png/jpg/pdf]`.
- [ ] Short video (≤ 5 min) with a shareable link.
- [ ] GenAI declaration in the submission comments.

---

## What the video should cover

1. The four pillars, pointing at the code: private final fields + validation
   (`Visitor`), `Attraction` → `Ride`/`Show`, abstract `Attraction` and
   `Inspectable`, and `runCycle()` calling the overridden `canRun()`.
2. The collections: `ArrayDeque` queue, `ArrayList` history,
   `LinkedHashMap` lookup, `LinkedHashSet` distinct visitors, `Comparable`
   versus `Comparator`, `AtomicInteger` for the shared total.
3. Why a show is not `Inspectable` while a toilet is.
4. How the Part 7 file is written and read, and what happens to a bad line.
