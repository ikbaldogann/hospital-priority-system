package hospital.data;

import hospital.model.Patient;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Reads patient records from a CSV file (id,name,urgency,arrivalTime). */
public class PatientLoader {

    public static List<Patient> load(String path) throws IOException {
        if (path == null || path.isBlank())
            throw new IllegalArgumentException("File path cannot be empty.");

        List<Patient> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = reader.readLine();          // skip header
            int lineNo = 1;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;
                String[] parts = line.split(",");
                if (parts.length != 4)
                    throw new IllegalArgumentException("Line " + lineNo + ": expected 4 fields.");
                try {
                    list.add(new Patient(parts[0].trim(), parts[1].trim(),
                            Integer.parseInt(parts[2].trim()),
                            Integer.parseInt(parts[3].trim())));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Line " + lineNo + ": invalid number.");
                }
            }
        }
        return list;
    }
}