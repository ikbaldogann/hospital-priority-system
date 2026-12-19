package hospital.app;

import hospital.model.Patient;
import hospital.service.HospitalSystem;

import java.util.List;
import java.util.Scanner;

/** Menu-driven console interface for the hospital triage system. */
public class ConsoleMenu {

    private final HospitalSystem system;
    private final Scanner in = new Scanner(System.in);

    public ConsoleMenu(HospitalSystem system) {
        this.system = system;
    }

    public void run() {
        System.out.println("=== Hospital Patient Priority Management System ===");
        while (true) {
            printMenu();
            int choice = readInt("Choice: ", 0, 7);
            try {
                switch (choice) {
                    case 1 -> registerPatient();
                    case 2 -> treatNext();
                    case 3 -> showWaitingList();
                    case 4 -> findPatient();
                    case 5 -> advanceClock();
                    case 6 -> showTreated();
                    case 7 -> System.out.println(system.generateReport(5));
                    case 0 -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.printf("%n[Time: %d min | Waiting: %d | Treated: %d]%n",
                system.getCurrentTime(), system.getWaitingCount(), system.getTreatedCount());
        System.out.println("1. Register new patient");
        System.out.println("2. Treat next patient");
        System.out.println("3. Show waiting list (priority order)");
        System.out.println("4. Find patient by ID");
        System.out.println("5. Advance clock");
        System.out.println("6. Show treated patients (sorted by waiting time)");
        System.out.println("7. End-of-shift report");
        System.out.println("0. Exit");
    }

    // ---------------- menu actions ----------------

    private void registerPatient() {
        String id = readNonEmpty("Patient ID: ");
        String name = readNonEmpty("Name: ");
        int urgency = readInt("Urgency (1 = critical ... 5 = non-urgent): ",
                Patient.MIN_URGENCY, Patient.MAX_URGENCY);
        Patient p = system.registerPatient(id, name, urgency);
        System.out.println("Registered: " + p);
    }

    private void treatNext() {
        Patient p = system.treatNextPatient();
        if (p == null) System.out.println("No patients waiting.");
        else System.out.println("Treated: " + p);
    }

    private void showWaitingList() {
        List<Patient> list = system.getWaitingList();
        if (list.isEmpty()) {
            System.out.println("Waiting list is empty.");
            return;
        }
        System.out.println("Pos  Patient");
        int pos = 1;
        for (Patient p : list) {
            System.out.printf("%3d  %s (waiting %d min)%n", pos++, p, system.currentWaitOf(p));
        }
    }

    private void findPatient() {
        String id = readNonEmpty("Patient ID: ");
        Patient p = system.findPatient(id);
        if (p == null) {
            System.out.println("No patient found with ID " + id);
        } else {
            System.out.println(p);
            if (p.getStatus() == Patient.Status.WAITING)
                System.out.println("Currently waiting for " + system.currentWaitOf(p) + " min.");
        }
    }

    private void advanceClock() {
        int minutes = readInt("Minutes to advance: ", 1, 10_000);
        system.advanceTime(minutes);
        System.out.println("Clock is now " + system.getCurrentTime() + " min.");
    }

    private void showTreated() {
        Patient[] treated = system.getTreatedSortedByWait();
        if (treated.length == 0) {
            System.out.println("No patients treated yet.");
            return;
        }
        for (Patient p : treated) System.out.println(p);
    }

    // ---------------- input helpers (validation) ----------------

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) return value;
                System.out.printf("Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, try again.");
            }
        }
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("Input cannot be empty.");
        }
    }
}