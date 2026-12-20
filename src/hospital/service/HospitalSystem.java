package hospital.service;

import edu.princeton.cs.algs4.MaxPQ;
import edu.princeton.cs.algs4.MergeX;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.SeparateChainingHashST;
import hospital.ds.BinaryHeapPQ;
import hospital.model.Patient;

import java.util.List;

/**
 * Core triage logic of the emergency department.
 *
 * Data structures:
 *   - BinaryHeapPQ (own implementation): waiting list ordered by urgency, then arrival time
 *   - SeparateChainingHashST (algs4 hash symbol table): patient lookup by ID
 *   - Queue (algs4): log of treated patients in treatment order
 *   - MaxPQ (algs4): longest-waiting patients for reports
 *   - MergeX (algs4): sorting treated patients by waiting time
 */
public class HospitalSystem {

    /** Simulated minutes one treatment takes (single doctor model). */
    public static final int TREATMENT_DURATION = 10;

    private final SeparateChainingHashST<String, Patient> patients = new SeparateChainingHashST<>();
    private final BinaryHeapPQ<Patient> waitingList = new BinaryHeapPQ<>(Patient.BY_PRIORITY);
    private final Queue<Patient> treatedLog = new Queue<>();
    private int currentTime = 0;   // simulation clock in minutes

    // ---------------- registration & lookup ----------------

    /** Registers a new patient arriving at the current simulation time. */
    public Patient registerPatient(String id, String name, int urgency) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Patient ID cannot be empty.");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Patient name cannot be empty.");
        String cleanId = id.trim().toUpperCase();
        if (patients.contains(cleanId))
            throw new IllegalArgumentException("A patient with ID " + cleanId + " already exists.");

        Patient p = new Patient(cleanId, name.trim(), urgency, currentTime);
        patients.put(cleanId, p);
        waitingList.insert(p);
        return p;
    }

    /**
     * Admits an already-created patient (e.g. loaded from a file).
     * The clock moves forward to the patient's arrival time if needed.
     */
    public void admitPatient(Patient p) {
        if (p == null)
            throw new IllegalArgumentException("Patient cannot be null.");
        if (patients.contains(p.getId()))
            throw new IllegalArgumentException("A patient with ID " + p.getId() + " already exists.");
        if (p.getStatus() != Patient.Status.WAITING)
            throw new IllegalArgumentException("Only waiting patients can be admitted.");
        if (p.getArrivalTime() > currentTime) currentTime = p.getArrivalTime();
        patients.put(p.getId(), p);
        waitingList.insert(p);
    }

    /** Returns the patient with the given ID, or null if not found. */
    public Patient findPatient(String id) {
        if (id == null || id.isBlank()) return null;
        return patients.get(id.trim().toUpperCase());
    }

    // ---------------- treatment ----------------

    /** Treats the most urgent, earliest-arrived patient. Returns null if nobody is waiting. */
    public Patient treatNextPatient() {
        if (waitingList.isEmpty()) return null;
        Patient p = waitingList.delMin();
        p.startTreatment(currentTime);
        p.finishTreatment();
        treatedLog.enqueue(p);
        currentTime += TREATMENT_DURATION;
        return p;
    }

    /** Moves the simulation clock forward. */
    public void advanceTime(int minutes) {
        if (minutes <= 0)
            throw new IllegalArgumentException("Minutes must be positive.");
        currentTime += minutes;
    }

    // ---------------- queries ----------------

    /** Waiting patients in the order they will be treated. */
    public List<Patient> getWaitingList() { return waitingList.toSortedList(); }

    /** How long a waiting patient has been waiting so far. */
    public int currentWaitOf(Patient p) { return currentTime - p.getArrivalTime(); }

    public Iterable<Patient> getTreatedLog() { return treatedLog; }
    public int getWaitingCount()  { return waitingList.size(); }
    public int getTreatedCount()  { return treatedLog.size(); }
    public int getTotalPatients() { return patients.size(); }
    public int getCurrentTime()   { return currentTime; }

    /** Treated patients sorted by waiting time (ascending) using algs4 MergeX. */
    public Patient[] getTreatedSortedByWait() {
        Patient[] arr = new Patient[treatedLog.size()];
        int i = 0;
        for (Patient p : treatedLog) arr[i++] = p;
        MergeX.sort(arr, Patient.BY_WAITING_TIME);
        return arr;
    }

    // ---------------- reports ----------------

    /** End-of-shift report: per-urgency average/max waiting time and the k longest waits. */
    public String generateReport(int topK) {
        if (treatedLog.isEmpty()) return "No patients have been treated yet.";

        int levels = Patient.MAX_URGENCY + 1;
        long[] sum = new long[levels];
        int[] count = new int[levels];
        int[] max = new int[levels];
        long totalWait = 0;

        MaxPQ<Patient> longest = new MaxPQ<>(Patient.BY_WAITING_TIME);
        for (Patient p : treatedLog) {
            int u = p.getUrgency();
            int w = p.getWaitingTime();
            sum[u] += w;
            count[u]++;
            max[u] = Math.max(max[u], w);
            totalWait += w;
            longest.insert(p);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("===== END-OF-SHIFT REPORT =====\n");
        sb.append(String.format("Current time: %d min | Treated: %d | Still waiting: %d%n",
                currentTime, treatedLog.size(), waitingList.size()));
        sb.append(String.format("Overall average wait: %.1f min%n%n",
                (double) totalWait / treatedLog.size()));

        sb.append("Urgency | Treated | Avg wait (min) | Max wait (min)\n");
        for (int u = Patient.MIN_URGENCY; u <= Patient.MAX_URGENCY; u++) {
            if (count[u] == 0) {
                sb.append(String.format("   %d    |    0    |       -        |       -%n", u));
            } else {
                sb.append(String.format("   %d    |  %4d   |    %8.1f    |    %6d%n",
                        u, count[u], (double) sum[u] / count[u], max[u]));
            }
        }

        sb.append("\nLongest waits:\n");
        for (int i = 0; i < topK && !longest.isEmpty(); i++) {
            sb.append("  ").append(longest.delMax()).append('\n');
        }
        return sb.toString();
    }
}