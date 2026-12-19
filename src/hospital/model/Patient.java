package hospital.model;

import java.util.Comparator;

/**
 * Represents a patient in the emergency department.
 * Urgency levels: 1 = critical ... 5 = non-urgent.
 */
public class Patient {

    public enum Status { WAITING, IN_TREATMENT, TREATED }

    public static final int MIN_URGENCY = 1; // critical
    public static final int MAX_URGENCY = 5; // non-urgent

    private final String id;
    private final String name;
    private final int urgency;
    private final int arrivalTime;   // simulation minute
    private Status status;
    private int treatmentStartTime;  // minute treatment started (-1 = not yet)

    public Patient(String id, String name, int urgency, int arrivalTime) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Patient ID cannot be empty.");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Patient name cannot be empty.");
        if (urgency < MIN_URGENCY || urgency > MAX_URGENCY)
            throw new IllegalArgumentException("Urgency must be between 1 and 5: " + urgency);
        if (arrivalTime < 0)
            throw new IllegalArgumentException("Arrival time cannot be negative: " + arrivalTime);

        this.id = id;
        this.name = name;
        this.urgency = urgency;
        this.arrivalTime = arrivalTime;
        this.status = Status.WAITING;
        this.treatmentStartTime = -1;
    }

    /** Order: urgency first (lower = more urgent), then arrival time, then ID as tie-breaker. */
    public static final Comparator<Patient> BY_PRIORITY =
            Comparator.comparingInt(Patient::getUrgency)
                    .thenComparingInt(Patient::getArrivalTime)
                    .thenComparing(Patient::getId);

    /** Used in reports: order by waiting time. */
    public static final Comparator<Patient> BY_WAITING_TIME =
            Comparator.comparingInt(Patient::getWaitingTime);

    public void startTreatment(int currentTime) {
        if (status != Status.WAITING)
            throw new IllegalStateException(id + " is already treated or in treatment.");
        if (currentTime < arrivalTime)
            throw new IllegalArgumentException("Treatment cannot start before arrival.");
        this.treatmentStartTime = currentTime;
        this.status = Status.IN_TREATMENT;
    }

    public void finishTreatment() {
        if (status != Status.IN_TREATMENT)
            throw new IllegalStateException(id + " is not in treatment.");
        this.status = Status.TREATED;
    }

    /** Minutes waited until treatment started; -1 if not started yet. */
    public int getWaitingTime() {
        return treatmentStartTime < 0 ? -1 : treatmentStartTime - arrivalTime;
    }

    public String getId()              { return id; }
    public String getName()            { return name; }
    public int getUrgency()            { return urgency; }
    public int getArrivalTime()        { return arrivalTime; }
    public Status getStatus()          { return status; }
    public int getTreatmentStartTime() { return treatmentStartTime; }

    @Override
    public String toString() {
        return String.format("%-6s %-20s urgency=%d arrival=%4d status=%-12s wait=%s",
                id, name, urgency, arrivalTime, status,
                getWaitingTime() < 0 ? "-" : getWaitingTime() + " min");
    }
}