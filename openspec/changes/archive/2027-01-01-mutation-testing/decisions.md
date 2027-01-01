# Decisions: mutation-testing

Chunk: none (tooling before wave 4)
Confirmed by the user on 2027-01-01: try PIT on `contract/` and the app's logic, following the bootcamp's patterns.

## Summary

`./gradlew mutationReport` in `contract/` and `mobile/` shows which small changes to the code no test notices. It works only on demand: normal builds and CI don't change, and no minimum is enforced.

## Decisions

### D1: Scope

- **Question**: Which builds get it?
- **Decision**: `contract/` and `mobile/`. Not `backend/`.
- **Alternatives**: all three
- **Why**: the user accepted it on 2027-01-01. Most tests of `identity` and `recipes` start Spring or a database, which is too slow to repeat for every mutant.
- **Depends on**: none

### D2: Tool

- **Question**: What makes the mutants?
- **Decision**: The command line tool of PIT 1.30.2 with its `DEFAULTS` mutators, started by our own Gradle plugin.
- **Alternatives**: the `info.solidsoft.pitest` plugin; PIT 1.31.1
- **Why**: bootcamp pattern and version; the ready-made plugins don't fit Kotlin Multiplatform modules.
- **Depends on**: none

### D3: Which tests count

- **Question**: Which tests are run against the mutants?
- **Decision**: `jvmTest` in `contract/`, the Android host tests in `mobile/`.
- **Alternatives**: none practical; PIT runs only on the JVM
- **Why**: bootcamp pattern
- **Depends on**: D2

### D4: What is left out

- **Question**: Which code is not changed?
- **Decision**: In `mobile/` the code `coverageReport` leaves out, and, with the bootcamp's own PIT filter, composable functions, functions that return a `Modifier`, and the lambdas and classes inside them. In both builds the code the Kotlin compiler makes, as far as its name shows it.
- **Alternatives**: Arcmutate's Kotlin plugin, which costs money
- **Why**: bootcamp pattern. Some compiler-made mutants stay, mostly in `suspend` code and inlined lambdas.
- **Depends on**: D2

### D5: Task and options

- **Question**: What is the command?
- **Decision**: `mutationReport`, with the optional `-Pmutation.threads` and `-Pmutation.minScore`. It writes an HTML report and prints the mutation score, the test strength and the counts.
- **Alternatives**: also `mutation.modules` and a merged report, as in the bootcamp
- **Why**: bootcamp names. Each of our builds has one module to test, so there is nothing to choose or merge.
- **Depends on**: D2

### D6: Only on demand

- **Question**: When is PIT part of a build?
- **Decision**: Only when `mutationReport` is asked for by its full name. Otherwise the plugin's build is not even included.
- **Alternatives**: always include it
- **Why**: chosen by the agent; the same as Kover, and CI doesn't have to build the plugin.
- **Depends on**: D5

## Facts

- PIT 1.30.2 works with Kotlin 2.5.0, AGP 9.4.1 and JDK 25: tried on 2027-01-01.
- First results: `contract/` score 59.0%, test strength 90.0%, 61 mutants; `mobile/` score 69.5%, test strength 79.7%, 979 mutants.
- In `contract/` 19 of the 21 mutants no test reaches are getters of data classes.
- The model is the `13-pitest-setup` branch of the bootcamp's `cardigan-mobile` repository.

## Out of scope

- The backend, a CI step, a minimum score and new tests for the survivors.

## Deferred

None
