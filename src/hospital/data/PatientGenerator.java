package hospital.data;

import hospital.model.Patient;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Generates simulated patient records and writes them to CSV files.
 * A fixed seed makes every run produce the same data (reproducible experiments).
 *
 * Urgency distribution: 1 = 10%, 2 = 15%, 3 = 30%, 4 = 25%, 5 = 20%.
 * Arrivals: random gap of 0..8 minutes (average ~4 min). Treatment takes 10 min,
 * so a queue builds up and the scheduling policy matters.
 */
public class PatientGenerator {

    private static final String[] FIRST_NAMES = {
            "Ali", "Ayse", "Mehmet", "Fatma", "Mustafa", "Zeynep", "Ahmet", "Elif",
            "Emre", "Merve", "Can", "Selin", "Burak", "Ece", "Murat", "Deniz",
            "Hakan", "Esra", "Kerem", "Buse", "Omer", "Irem", "Yusuf", "Gamze"
    };
    private static final String[] LAST_NAMES = {
            "Yilmaz", "Kaya", "Demir", "Sahin", "Celik", "Yildiz", "Aydin", "Ozturk",
            "Arslan", "Dogan", "Kilic", "Aslan", "Cetin", "Kara", "Koc", "Kurt"
    };

    private static final int MAX_ARRIVAL_GAP = 8;

    /** Generates n patients with increasing arrival times. */
    public static List<Patient> generate(int n, long seed) {
        if (n <= 0) throw new IllegalArgumentException("n must be positive.");
        Random rnd = new Random(seed);
        List<Patient> list = new ArrayList<>(n);
        int time = 0;
        for (int i = 1; i <= n; i++) {
            time += rnd.nextInt(MAX_ARRIVAL_GAP + 1);
            String id = "P" + i;
            String name = FIRST_NAMES[rnd.nextInt(FIRST_NAMES.length)] + " "
                    + LAST_NAMES[rnd.nextInt(LAST_NAMES.length)];
            list.add(new Patient(id, name, randomUrgency(rnd), time));
        }
        return list;
    }

    private static int randomUrgency(Random rnd) {
        int r = rnd.nextInt(100);
        if (r < 10) return 1;
        if (r < 25) return 2;
        if (r < 55) return 3;
        if (r < 80) return 4;
        return 5;
    }

    /** Writes patients as CSV: id,name,urgency,arrivalTime */
    public static void writeCsv(List<Patient> patients, String path) throws IOException {
        File file = new File(path);
        if (file.getParentFile() != null) file.getParentFile().mkdirs();
        try (PrintWriter out = new PrintWriter(file)) {
            out.println("id,name,urgency,arrivalTime");
            for (Patient p : patients) {
                out.printf("%s,%s,%d,%d%n", p.getId(), p.getName(), p.getUrgency(), p.getArrivalTime());
            }
        }
    }

    public static void main(String[] args) throws IOException {
        int[] sizes = {100, 1_000, 10_000, 100_000};
        for (int n : sizes) {
            String path = "data/patients_" + n + ".csv";
            writeCsv(generate(n, 42), path);
            System.out.println("Generated " + n + " patients -> " + path);
        }
    }
}