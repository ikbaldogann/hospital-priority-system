package hospital.test;

import edu.princeton.cs.algs4.MinPQ;
import hospital.data.PatientGenerator;
import hospital.data.PatientLoader;
import hospital.ds.BinaryHeapPQ;
import hospital.model.Patient;
import hospital.service.HospitalSystem;

import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

/**
 * Test suite for the hospital triage system.
 * Covers normal operations, edge cases and different dataset sizes.
 * Each test prints PASS/FAIL and its execution time.
 */
public class TestRunner {

    @FunctionalInterface
    interface TestCase { void run() throws Exception; }

    private static int passed = 0, failed = 0;

    // ---------------- mini test framework ----------------

    private static void test(String name, TestCase t) {
        long start = System.nanoTime();
        try {
            t.run();
            passed++;
            System.out.printf("PASS  %-62s %9.3f ms%n", name, (System.nanoTime() - start) / 1e6);
        } catch (Throwable e) {
            failed++;
            System.out.printf("FAIL  %-62s -> %s%n", name, e.getMessage());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void expectThrows(Class<? extends Throwable> type, TestCase t) {
        try {
            t.run();
        } catch (Throwable e) {
            if (type.isInstance(e)) return;
            throw new AssertionError("Expected " + type.getSimpleName() + " but got " + e);
        }
        throw new AssertionError("Expected " + type.getSimpleName() + " but nothing was thrown");
    }

    // ---------------- tests ----------------

    public static void main(String[] args) {
        System.out.println("=== Hospital Priority System - Test Suite ===\n");

        // ---- own BinaryHeapPQ ----

        test("1. Heap returns random integers in sorted order", () -> {
            Random rnd = new Random(1);
            int[] values = new int[1000];
            BinaryHeapPQ<Integer> heap = new BinaryHeapPQ<>(Comparator.<Integer>naturalOrder());
            for (int i = 0; i < values.length; i++) {
                values[i] = rnd.nextInt(10_000);
                heap.insert(values[i]);
            }
            Arrays.sort(values);
            for (int v : values) check(heap.delMin() == v, "wrong order");
            check(heap.isEmpty(), "heap should be empty");
        });

        test("2. Edge case: delMin/peek on empty heap throw exception", () -> {
            BinaryHeapPQ<Integer> heap = new BinaryHeapPQ<>(Comparator.<Integer>naturalOrder());
            expectThrows(NoSuchElementException.class, heap::delMin);
            expectThrows(NoSuchElementException.class, heap::peek);
        });

        test("3. Edge case: inserting null is rejected", () -> {
            BinaryHeapPQ<Integer> heap = new BinaryHeapPQ<>(Comparator.<Integer>naturalOrder());
            expectThrows(IllegalArgumentException.class, () -> heap.insert(null));
        });

        test("4. Heap grows and shrinks correctly (resize)", () -> {
            BinaryHeapPQ<Integer> heap = new BinaryHeapPQ<>(Comparator.<Integer>naturalOrder());
            for (int i = 5000; i > 0; i--) heap.insert(i);
            check(heap.size() == 5000, "size should be 5000");
            check(heap.peek() == 1, "min should be 1");
            for (int i = 1; i <= 5000; i++) check(heap.delMin() == i, "wrong order after resize");
            check(heap.size() == 0, "size should be 0");
        });

        // ---- priority rules ----

        test("5. Most urgent patient is treated first", () -> {
            HospitalSystem hs = new HospitalSystem();
            hs.registerPatient("P1", "Ali", 4);
            hs.registerPatient("P2", "Ayse", 1);
            hs.registerPatient("P3", "Mehmet", 3);
            check(hs.treatNextPatient().getId().equals("P2"), "P2 (urgency 1) should be first");
            check(hs.treatNextPatient().getId().equals("P3"), "P3 (urgency 3) should be second");
            check(hs.treatNextPatient().getId().equals("P1"), "P1 (urgency 4) should be last");
        });

        test("6. Same urgency: earlier arrival is treated first", () -> {
            HospitalSystem hs = new HospitalSystem();
            hs.registerPatient("A", "First", 2);
            hs.advanceTime(5);
            hs.registerPatient("B", "Second", 2);
            check(hs.treatNextPatient().getId().equals("A"), "earlier arrival should be first");
        });

        test("7. Waiting time is recorded correctly", () -> {
            HospitalSystem hs = new HospitalSystem();
            hs.registerPatient("P1", "Ali", 3);
            hs.advanceTime(15);
            Patient p = hs.treatNextPatient();
            check(p.getWaitingTime() == 15, "expected 15 min, got " + p.getWaitingTime());
            check(p.getStatus() == Patient.Status.TREATED, "status should be TREATED");
        });

        // ---- validation and edge cases ----

        test("8. Edge case: invalid urgency levels (0, 6) are rejected", () -> {
            HospitalSystem hs = new HospitalSystem();
            expectThrows(IllegalArgumentException.class, () -> hs.registerPatient("X1", "Test", 0));
            expectThrows(IllegalArgumentException.class, () -> hs.registerPatient("X2", "Test", 6));
            check(hs.getTotalPatients() == 0, "no patient should be registered");
        });

        test("9. Edge case: duplicate patient ID is rejected", () -> {
            HospitalSystem hs = new HospitalSystem();
            hs.registerPatient("P1", "Ali", 3);
            expectThrows(IllegalArgumentException.class, () -> hs.registerPatient("p1", "Other", 2));
            check(hs.getWaitingCount() == 1, "only one patient should be waiting");
        });

        test("10. Edge case: empty input and unknown ID lookup", () -> {
            HospitalSystem hs = new HospitalSystem();
            expectThrows(IllegalArgumentException.class, () -> hs.registerPatient("", "Ali", 3));
            expectThrows(IllegalArgumentException.class, () -> hs.registerPatient("P1", "  ", 3));
            check(hs.findPatient("NOPE") == null, "unknown ID should return null");
            check(hs.findPatient("") == null, "empty ID should return null");
        });

        test("11. Edge case: treating with empty waiting list", () -> {
            HospitalSystem hs = new HospitalSystem();
            check(hs.treatNextPatient() == null, "should return null");
            check(hs.generateReport(5).startsWith("No patients"), "report should say no patients");
        });

        // ---- data files ----

        test("12. Edge case: loading a missing file throws IOException", () ->
                expectThrows(IOException.class, () -> PatientLoader.load("data/does_not_exist.csv")));

        test("13. Dataset file loads 100 valid patients", () -> {
            List<Patient> list = PatientLoader.load("data/patients_100.csv");
            check(list.size() == 100, "expected 100, got " + list.size());
            HospitalSystem hs = new HospitalSystem();
            for (Patient p : list) hs.admitPatient(p);
            check(hs.getWaitingCount() == 100, "all 100 should be waiting");
        });

        // ---- different dataset sizes: own heap vs algs4 MinPQ ----

        for (int n : new int[]{100, 10_000, 200_000}) {
            test("14. Own heap matches algs4 MinPQ order (N = " + n + ")", () -> {
                List<Patient> patients = PatientGenerator.generate(n, 7);
                BinaryHeapPQ<Patient> own = new BinaryHeapPQ<>(Patient.BY_PRIORITY);
                MinPQ<Patient> ref = new MinPQ<>(Patient.BY_PRIORITY);
                for (Patient p : patients) { own.insert(p); ref.insert(p); }
                while (!ref.isEmpty()) check(own.delMin() == ref.delMin(), "order differs");
                check(own.isEmpty(), "own heap should be empty");
            });
        }

        System.out.printf("%nResult: %d passed, %d failed%n", passed, failed);
        if (failed > 0) System.exit(1);
    }
}