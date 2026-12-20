package hospital.benchmark;

import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Queue;
import hospital.data.PatientGenerator;
import hospital.data.PatientLoader;
import hospital.ds.BinaryHeapPQ;
import hospital.model.Patient;
import hospital.service.HospitalSystem;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Required comparison: priority queue vs. ordinary FIFO queue.
 *
 * Part A - waiting times: the same patient stream is processed by a single doctor
 *          with three policies and waiting times per urgency level are compared.
 * Part B - running times: N inserts followed by N removals for growing N.
 */
public class PolicyComparison {

    enum Policy { OWN_HEAP_PQ, ALGS4_MINPQ, FIFO_QUEUE }

    /** Common interface so the simulation does not depend on the concrete structure. */
    interface WaitQueue {
        void add(Patient p);
        Patient next();
        boolean isEmpty();
    }

    static WaitQueue create(Policy policy) {
        switch (policy) {
            case OWN_HEAP_PQ: {
                BinaryHeapPQ<Patient> heap = new BinaryHeapPQ<>(Patient.BY_PRIORITY);
                return new WaitQueue() {
                    public void add(Patient p)  { heap.insert(p); }
                    public Patient next()       { return heap.delMin(); }
                    public boolean isEmpty()    { return heap.isEmpty(); }
                };
            }
            case ALGS4_MINPQ: {
                MinPQ<Patient> pq = new MinPQ<>(Patient.BY_PRIORITY);
                return new WaitQueue() {
                    public void add(Patient p)  { pq.insert(p); }
                    public Patient next()       { return pq.delMin(); }
                    public boolean isEmpty()    { return pq.isEmpty(); }
                };
            }
            default: {
                Queue<Patient> q = new Queue<>();
                return new WaitQueue() {
                    public void add(Patient p)  { q.enqueue(p); }
                    public Patient next()       { return q.dequeue(); }
                    public boolean isEmpty()    { return q.isEmpty(); }
                };
            }
        }
    }

    // ===================== Part A: waiting times =====================

    static class Result {
        final long[] sum = new long[Patient.MAX_URGENCY + 1];
        final int[] count = new int[Patient.MAX_URGENCY + 1];
        final int[] max = new int[Patient.MAX_URGENCY + 1];
        final String[] order;

        Result(int n) { order = new String[n]; }

        void record(Patient p, int wait, int position) {
            int u = p.getUrgency();
            sum[u] += wait;
            count[u]++;
            if (wait > max[u]) max[u] = wait;
            order[position] = p.getId();
        }

        double avg(int u) { return count[u] == 0 ? 0 : (double) sum[u] / count[u]; }

        double overallAvg() {
            long s = 0; int c = 0;
            for (int u = Patient.MIN_URGENCY; u <= Patient.MAX_URGENCY; u++) { s += sum[u]; c += count[u]; }
            return c == 0 ? 0 : (double) s / c;
        }
    }

    /**
     * Single-doctor simulation. Patients must be sorted by arrival time.
     * Patients are not modified, so the same list can be reused for every policy.
     */
    static Result simulate(List<Patient> patients, Policy policy) {
        int n = patients.size();
        WaitQueue queue = create(policy);
        Result result = new Result(n);
        int time = 0, next = 0, position = 0;

        while (next < n || !queue.isEmpty()) {
            // doctor is idle: jump to the next arrival
            if (queue.isEmpty() && patients.get(next).getArrivalTime() > time)
                time = patients.get(next).getArrivalTime();
            // everyone who has arrived by now joins the waiting line
            while (next < n && patients.get(next).getArrivalTime() <= time)
                queue.add(patients.get(next++));

            Patient p = queue.next();
            result.record(p, time - p.getArrivalTime(), position++);
            time += HospitalSystem.TREATMENT_DURATION;
        }
        return result;
    }

    static void compareWaitingTimes(String path) throws IOException {
        List<Patient> patients = PatientLoader.load(path);
        Result own  = simulate(patients, Policy.OWN_HEAP_PQ);
        Result algs = simulate(patients, Policy.ALGS4_MINPQ);
        Result fifo = simulate(patients, Policy.FIFO_QUEUE);

        System.out.println("\n=== Part A: waiting times (" + patients.size() + " patients, " + path + ") ===");
        System.out.println("Own heap gives the same treatment order as algs4 MinPQ: "
                + Arrays.equals(own.order, algs.order));
        System.out.println("Urgency | Count | PQ avg  | PQ max  | FIFO avg | FIFO max");
        for (int u = Patient.MIN_URGENCY; u <= Patient.MAX_URGENCY; u++) {
            System.out.printf(Locale.US, "   %d    | %5d | %7.1f | %7d | %8.1f | %8d%n",
                    u, own.count[u], own.avg(u), own.max[u], fifo.avg(u), fifo.max[u]);
        }
        System.out.printf(Locale.US, "Overall | %5d | %7.1f |         | %8.1f |%n",
                patients.size(), own.overallAvg(), fifo.overallAvg());
    }

    // ===================== Part B: running times =====================

    /** Time in milliseconds for N inserts followed by N removals. */
    static double timeOnce(List<Patient> patients, Policy policy) {
        long start = System.nanoTime();
        WaitQueue q = create(policy);
        for (Patient p : patients) q.add(p);
        while (!q.isEmpty()) q.next();
        return (System.nanoTime() - start) / 1_000_000.0;
    }

    /** Average of several runs after warm-up runs (lets the JIT compiler optimise first). */
    static double averageTime(List<Patient> patients, Policy policy) {
        int warmups = 3, runs = 5;
        for (int i = 0; i < warmups; i++) timeOnce(patients, policy);
        double total = 0;
        for (int i = 0; i < runs; i++) total += timeOnce(patients, policy);
        return total / runs;
    }

    static void compareRunningTimes() throws IOException {
        int[] sizes = {1_000, 10_000, 100_000, 1_000_000};
        new File("results").mkdirs();

        System.out.println("\n=== Part B: running time of N inserts + N removals (ms, average of 5 runs) ===");
        System.out.println("        N | Own heap PQ | algs4 MinPQ | FIFO Queue | heap/FIFO");
        try (PrintWriter csv = new PrintWriter("results/timing_results.csv")) {
            csv.println("N,ownHeapMs,algs4MinPQMs,fifoQueueMs");
            for (int n : sizes) {
                List<Patient> patients = PatientGenerator.generate(n, 42);
                double own  = averageTime(patients, Policy.OWN_HEAP_PQ);
                double algs = averageTime(patients, Policy.ALGS4_MINPQ);
                double fifo = averageTime(patients, Policy.FIFO_QUEUE);
                System.out.printf(Locale.US, "%9d | %11.2f | %11.2f | %10.2f | %8.1fx%n",
                        n, own, algs, fifo, own / fifo);
                csv.printf(Locale.US, "%d,%.3f,%.3f,%.3f%n", n, own, algs, fifo);
            }
        }
        System.out.println("Saved to results/timing_results.csv");
    }

    public static void main(String[] args) throws IOException {
        compareWaitingTimes("data/patients_100.csv");
        compareWaitingTimes("data/patients_1000.csv");
        compareRunningTimes();
    }
}