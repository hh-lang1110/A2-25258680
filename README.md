# PROG2004 Assessment 2 — Theme Park Management System

- **Unit:** PROG2004 Object Oriented Programming
- **Student:** Hao han
- **Student ID:** 25258680
- **Language:** Java 17 (OpenJDK)

## Overview

A console-based, interactive backbone for a theme park's attraction and
visitor management. The program starts in a menu; each option demonstrates
one of the eight assessment parts against a shared seeded park. Option 9 runs
all eight parts as one scripted simulation.

## Project structure

```
A2-25258680/
├── src/
│   ├── AssignmentTwo.java    # main method + interactive menu (Parts 1-8)
│   ├── Person.java            # abstract shared identity (id, name, age)
│   ├── Staff.java             # park staff; performs inspections
│   ├── Visitor.java          # visitor; Comparable by age, equals/hashCode by ID
│   ├── Inspectable.java      # interface for anything staff can inspect
│   ├── Attraction.java       # abstract common attraction backbone
│   ├── Ride.java             # ride; inspectable; refuses on empty/closed/no operator
│   ├── Show.java             # show; runs even to an empty house
│   ├── Toilet.java           # facility; inspectable but not an attraction
│   ├── ThemePark.java        # park-wide registry, distinct visitors, concurrent runner
│   └── ParkFileManager.java  # text-file backup / restore with error handling
├── .vscode/                 # VSCode Java run configuration
└── backup/                   # generated backup files at runtime
```

## How to compile and run

From the project root:

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out AssignmentTwo
```

Or open the folder in VSCode with the Java Extension Pack and launch the
**"Run AssignmentTwo"** configuration.

## Design decisions and collections

| Part | Concept | Choice | Reason |
|------|---------|--------|--------|
| 1 | Encapsulation | private fields + getters, validated setters/constructor | External code can read but cannot put an object in an invalid state |
| 1 | Ordering | `Visitor implements Comparable<Visitor>` (by age) | Natural age ordering inside the class |
| 1 | Equality | `equals`/`hashCode` based on numeric ID | The same visitor is never counted twice |
| 1 | Secondary order | `Comparator` name then age | Independent of the age-based natural ordering |
| 2 | Inheritance / abstraction | abstract `Attraction`; `Ride`, `Show` extend it | Shared state/machinery written once; generic attraction cannot be created |
| 2 | Interface | `Inspectable` implemented by `Ride` and `Toilet` | Unrelated types share a reusable inspection contract |
| 3 | Waiting line | `Queue<Visitor>` backed by `LinkedList` | Strict FIFO arrival order, no fixed capacity |
| 4 | History | `List<Visitor>` backed by `ArrayList` | Grows without a fixed size; traversed one element at a time |
| 4 | History lookup | `List.contains` relying on ID equality | Detects a visitor already served |
| 6 | ID lookup | `HashMap<String, Attraction>` | Direct one-step lookup by attraction ID |
| 6 | Distinct visitors | `HashSet<Visitor>` | Same visitor admitted multiple times counts once |
| 7 | Persistence | `BufferedReader`/`BufferedWriter`, try-with-resources | Resources always released; missing/corrupt files handled gracefully |
| 8 | Concurrency | `ExecutorService` fixed thread pool + `Future` | Attractions run in parallel; main waits for all to finish |
| 8 | Shared tally | `AtomicLong` park-wide total | Concurrent updates cannot corrupt the final count |

## Eight parts covered

1. **People** — staff and visitors created, printed fully, ordered by age.
2. **Attractions & inspection** — ride/show/toilet created; operator assigned
   and removed; ride and toilet inspected, closed during inspection, reopened.
3. **Waiting line** — visitors added, displayed in order, next served, redisplayed.
4. **Visit history** — visitors recorded, membership checked, count reported,
   displayed by age and by name-then-age.
5. **Operating** — cycles run; ride refuses without operator / empty queue /
   closed for inspection; show proceeds to an empty house.
6. **Park management** — attractions registered, looked up by ID, per-attraction
   seats reported, distinct visitors counted.
7. **Backup / restore** — park saved to text file and restored; missing file and
   malformed lines are reported and skipped without crashing.
8. **Concurrency** — attractions run in parallel through a thread pool; final
   park-wide total and distinct visitors reported after all finish.

## GenAI declaration

To be completed in the submission comments according to the unit's GenAI
guidelines.
