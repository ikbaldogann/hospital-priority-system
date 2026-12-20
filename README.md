# Hospital Patient Priority Management System

Data Structures – Individual Term Project (2026/2027)
Project 5: Hospital Patient Priority Management System

Author: <İKBAL DOĞAN> – <1007668>

## About

A console application that simulates an emergency department triage system.
Patients are treated by **urgency level first (1 = critical … 5 = non-urgent)** and
by **arrival time second**. The same patient stream is also processed with an
ordinary FIFO queue to show why a priority queue is needed.

## Requirements

- Java JDK 17 or newer
- Princeton algs4 library (included: `lib/algs4.jar`)
- IntelliJ IDEA (optional)

## Project structure

```
src/hospital/
├── app/         Main, ConsoleMenu            – menu-driven user interface
├── model/       Patient                      – patient entity + Comparators
├── ds/          BinaryHeapPQ                 – OWN priority queue implementation
├── service/     HospitalSystem               – triage logic
├── data/        PatientGenerator, Loader     – dataset generation / CSV loading
├── benchmark/   PolicyComparison             – PQ vs FIFO comparison and timings
└── test/        TestRunner                   – 16 test cases
data/            patients_100 / 1000 / 10000 / 100000 .csv
results/         timing_results.csv
lib/             algs4.jar
```

## Library code vs own implementation

| Component | Source |
|---|---|
| `BinaryHeapPQ` (binary min-heap: insert, delMin, swim, sink, resize) | **Own implementation** |
| `MinPQ`, `MaxPQ`, `Queue`, `SeparateChainingHashST`, `MergeX` | algs4 library |
| `Comparator` | `java.util` |

## How to run

### IntelliJ IDEA
1. Open the project folder (`lib/algs4.jar` is already configured as a library).
2. Run any of these classes with the ▶ button:

| Class | Purpose |
|---|---|
| `hospital.data.PatientGenerator` | Generates the datasets in `data/` (already included) |
| `hospital.app.Main` | Starts the interactive menu |
| `hospital.benchmark.PolicyComparison` | Runs the PQ vs FIFO comparison and timing tests |
| `hospital.test.TestRunner` | Runs all test cases |

### Command line (Windows PowerShell, from the project folder)
```powershell
javac -cp lib\algs4.jar -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "out;lib\algs4.jar" hospital.app.Main
java -cp "out;lib\algs4.jar" hospital.benchmark.PolicyComparison
java -cp "out;lib\algs4.jar" hospital.test.TestRunner
```

### Command line (Linux / macOS)
```bash
javac -cp lib/algs4.jar -d out $(find src -name "*.java")
java -cp "out:lib/algs4.jar" hospital.app.Main
```

## Using the menu

```
1. Register new patient          5. Advance clock
2. Treat next patient            6. Show treated patients (sorted by waiting time)
3. Show waiting list             7. End-of-shift report
4. Find patient by ID            8. Load patients from file
0. Exit
```
Quick demo: choose `8` and press Enter (loads `data/patients_100.csv`),
then `2` a few times, then `7` for the report.

## Dataset

Simulated data created by `PatientGenerator` with a fixed seed (42), so results are reproducible.
CSV format: `id,name,urgency,arrivalTime`
Urgency distribution: 1 = 10%, 2 = 15%, 3 = 30%, 4 = 25%, 5 = 20%.
Arrival gap: 0–8 minutes; one treatment takes 10 minutes.

## Tests

`TestRunner` contains 16 test cases: heap correctness, empty heap, null input,
resizing, priority rules, equal-urgency ordering, waiting time, invalid urgency,
duplicate IDs, empty input / unknown IDs, empty waiting list, missing file,
dataset loading, and own heap vs algs4 MinPQ on N = 100, 10 000 and 200 000.

## Main results

- Critical patients (urgency 1, 1000 patients): average wait **6 min with PQ vs 2763 min with FIFO**.
- Overall average waiting time is identical for both policies – the PQ only redistributes waiting time.
- Low-urgency patients wait longer with PQ (starvation risk).
- FIFO operations are O(1); heap operations are O(log N), so the gap grows with N.