package hospital.app;

import hospital.service.HospitalSystem;

public class Main {
    public static void main(String[] args) {
        new ConsoleMenu(new HospitalSystem()).run();

    }
}