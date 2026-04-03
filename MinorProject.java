import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MinorProject {
    static class Patient implements Serializable {
        private static final long serialVersionUID = 1L;
        final String id;
        String name;
        LocalDate dob;
        String gender;
        String phone;
        String address;
        String emergencyContact;
        boolean admitted;
        String wardId;
        List<String> prescriptions = new ArrayList<>();
        public Patient(String id, String name, LocalDate dob, String gender, String phone, String address, String emergencyContact) {
            this.id = id;
            this.name = name;
            this.dob = dob;
            this.gender = gender;
            this.phone = phone;
            this.address = address;
            this.emergencyContact = emergencyContact;
            this.admitted = false;
            this.wardId = null;
        }
        public String toString() {
            return String.format("Patient[id=%s, name=%s, dob=%s, gender=%s, phone=%s, admitted=%s, ward=%s]",
                    id, name, dob, gender, phone, admitted, wardId == null ? "N/A" : wardId);
        }
    }
    static class Doctor implements Serializable {
        private static final long serialVersionUID = 1L;
        final String id;
        String name;
        String specialization;
        String phone;
        double consultationFee;
        public Doctor(String id, String name, String specialization, String phone, double consultationFee) {
            this.id = id;
            this.name = name;
            this.specialization = specialization;
            this.phone = phone;
            this.consultationFee = consultationFee;
        }
        public String toString() {
            return String.format("Doctor[id=%s, name=%s, spec=%s, phone=%s, fee=%.2f]", id, name, specialization, phone, consultationFee);
        }
    }
    static class Appointment implements Serializable {
        private static final long serialVersionUID = 1L;
        final String id;
        String patientId;
        String doctorId;

        LocalDateTime dateTime;
        String notes;
        boolean canceled;
        public Appointment(String id, String patientId, String doctorId, LocalDateTime dateTime, String notes) {
            this.id = id;
            this.patientId = patientId;
            this.doctorId = doctorId;
            this.dateTime = dateTime;
            this.notes = notes;
            this.canceled = false;
        }
        public String toString() {
            return String.format("Appointment[id=%s, patient=%s, doctor=%s, when=%s, canceled=%s]",
                    id, patientId, doctorId, dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), canceled);
        }
    }
    static class Bill implements Serializable {
        private static final long serialVersionUID = 1L;
        final String id;
        String patientId;
        LocalDateTime date;
        Map<String, Double> items = new LinkedHashMap<>();
        boolean paid;
        public Bill(String id, String patientId) {
            this.id = id;
            this.patientId = patientId;
            this.date = LocalDateTime.now();
            this.paid = false;
        }
        public double total() {
            return items.values().stream().mapToDouble(Double::doubleValue).sum();
        }
        public String toString() {
            return String.format("Bill[id=%s, patient=%s, date=%s, total=%.2f, paid=%s]",
                    id, patientId, date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), total(), paid);
        }
    }
    static class Ward implements Serializable {
        private static final long serialVersionUID = 1L;
        final String id;
        String name;
        int capacity;
        List<String> currentPatients = new ArrayList<>();
        public Ward(String id, String name, int capacity) {
            this.id = id;
            this.name = name;
            this.capacity = capacity;
        }
        public boolean hasSpace() {
            return currentPatients.size() < capacity;
        }
        public String toString() {
            return String.format("Ward[id=%s, name=%s, capacity=%d, occupied=%d]", id, name, capacity, currentPatients.size());
        }
    }
    static class DataStore {
        private static final String PATIENTS_FILE = "patients.db";
        private static final String DOCTORS_FILE = "doctors.db";
        private static final String APPOINTMENTS_FILE = "appointments.db";
        private static final String BILLS_FILE = "bills.db";

        private static final String WARDS_FILE = "wards.db";
        List<Patient> patients = new ArrayList<>();
        List<Doctor> doctors = new ArrayList<>();
        List<Appointment> appointments = new ArrayList<>();
        List<Bill> bills = new ArrayList<>();
        List<Ward> wards = new ArrayList<>();
        public DataStore() {
            loadAll();
        }
        @SuppressWarnings("unchecked")
        private <T> List<T> loadList(String filename) {
            File f = new File(filename);
            if (!f.exists()) return new ArrayList<>();
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
                Object obj = ois.readObject();
                if (obj instanceof List) {
                    return (List<T>) obj;
                }
            } catch (Exception e) {
            }
            return new ArrayList<>();
        }
        private <T> void saveList(String filename, List<T> list) {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
                oos.writeObject(list);
            } catch (Exception e) {
            }
        }
        public void loadAll() {
            patients = loadList(PATIENTS_FILE);
            doctors = loadList(DOCTORS_FILE);
            appointments = loadList(APPOINTMENTS_FILE);
            bills = loadList(BILLS_FILE);
            wards = loadList(WARDS_FILE);
            if (wards.isEmpty()) {
                wards.add(new Ward("W-1", "General", 10));
                wards.add(new Ward("W-2", "ICU", 5));
                wards.add(new Ward("W-3", "Pediatrics", 8));
                saveAll();
            }
        }
        public void saveAll() {
            saveList(PATIENTS_FILE, patients);
            saveList(DOCTORS_FILE, doctors);
            saveList(APPOINTMENTS_FILE, appointments);
            saveList(BILLS_FILE, bills);
            saveList(WARDS_FILE, wards);
        }
        public Optional<Patient> findPatientById(String id) {
            return patients.stream().filter(p -> p.id.equals(id)).findFirst();
        }
        public Optional<Doctor> findDoctorById(String id) {
            return doctors.stream().filter(d -> d.id.equals(id)).findFirst();
        }
        public Optional<Appointment> findAppointmentById(String id) {
            return appointments.stream().filter(a -> a.id.equals(id)).findFirst();
        }
        public Optional<Bill> findBillById(String id) {
            return bills.stream().filter(b -> b.id.equals(id)).findFirst();
        }

        public Optional<Ward> findWardById(String id) {
            return wards.stream().filter(w -> w.id.equals(id)).findFirst();
        }
    }
    static class Utils {
    static Scanner scanner = new Scanner(System.in);
    private static int idCounter = 100;

    static String input(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    static int inputInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (s.isEmpty()) return 0;
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer!");
            }
        }
    }
    static double inputDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (s.isEmpty()) return 0.0;
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
            }
        }
    }

    static LocalDate parseDate(String s) {
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            System.out.println("Invalid date! Use format YYYY-MM-DD.");
            return null;
        }
    }

    static LocalDateTime parseDateTime(String s) {
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return LocalDateTime.parse(s, fmt);
        } catch (Exception e) {
            System.out.println("Invalid date-time! Use format YYYY-MM-DD HH:MM.");
            return null;
        }
    }
    static String generateId(String prefix) {
        idCounter++;
        return prefix + idCounter;
    }

    static void pause() {
        System.out.println("\nPress ENTER to continue...");
        scanner.nextLine();
    }
}
    static class App {
        DataStore ds;
        public App() {
            ds = new DataStore();
        }
        public void mainMenu() {
            while (true) {
                clearScreen();
                System.out.println("----Hospital Management System----");
                System.out.println("1. Patients");
                System.out.println("2. Doctors");
                System.out.println("3. Appointments");
                System.out.println("4. Wards (Admit/Discharge)");
                System.out.println("5. Billing");
                System.out.println("6. Prescriptions");
                System.out.println("7. Reports & Search");
                System.out.println("8. Save & Exit");
                System.out.println("9. Load sample data");
                String choice = Utils.input("Choose : ");
                switch (choice) {
                    case "1": patientsMenu(); break;
                    case "2": doctorsMenu(); break;
                    case "3": appointmentsMenu(); break;

                    case "4": wardsMenu(); break;
                    case "5": billingMenu(); break;
                    case "6": prescriptionsMenu(); break;
                    case "7": reportsMenu(); break;
                    case "8":
                        ds.saveAll();
                        System.out.println("Saved. Exiting.");
                        return;
                    case "9":
                        loadSampleData();
                        break;
                    default:
                        System.out.println("Invalid choice.");
                        Utils.pause();
                }
            }
        }
        void patientsMenu() {
            while (true) {
                clearScreen();
                System.out.println("    Patients");
                System.out.println("1. Add Patient");
                System.out.println("2. View All Patients");
                System.out.println("3. Update Patient");
                System.out.println("4. Delete Patient");
                System.out.println("5. View Patient Details");
                System.out.println("6. Back");
                String c = Utils.input("Choose : ");
                switch (c) {
                    case "1": addPatient(); break;
                    case "2": viewAllPatients(); break;
                    case "3": updatePatient(); break;
                    case "4": deletePatient(); break;
                    case "5": viewPatientDetails(); break;
                    case "6": return;
                    default: System.out.println("Invalid"); Utils.pause();
                }
            }
        }
        void addPatient() {
            clearScreen();
            System.out.println("Add Patient");
            String name = Utils.input("Name: ");
            LocalDate dob = null;
            while (dob == null) {
                String s = Utils.input("DOB (YYYY-MM-DD): ");
                dob = Utils.parseDate(s);
                if (dob == null) System.out.println("Invalid date format.");
            }
            String gender = Utils.input("Gender: ");
            String phone = Utils.input("Phone: ");
            String address = Utils.input("Address: ");
            String em = Utils.input("Emergency contact: ");
            String id = Utils.generateId("P");
            Patient p = new Patient(id, name, dob, gender, phone, address, em);
            ds.patients.add(p);
            ds.saveAll();
            System.out.println("Patient added with ID: " + id);
            Utils.pause();
        }

        void viewAllPatients() {
            clearScreen();
            System.out.println("All Patients:");
            ds.patients.forEach(p -> System.out.println(p));
            Utils.pause();
        }
        void updatePatient() {
            clearScreen();
            String id = Utils.input("Enter patient ID: ");
            Optional<Patient> op = ds.findPatientById(id);
            if (!op.isPresent()) { System.out.println("Patient not found."); Utils.pause(); return; }
            Patient p = op.get();
            System.out.println("Updating " + p.name);
            String name = Utils.input("Name (" + p.name + "): ");
            if (!name.isEmpty()) p.name = name;
            String dobS = Utils.input("DOB (" + p.dob + "): ");
            if (!dobS.isEmpty()) {
                LocalDate d = Utils.parseDate(dobS);
                if (d != null) p.dob = d;
            }
            String gender = Utils.input("Gender (" + p.gender + "): ");
            if (!gender.isEmpty()) p.gender = gender;
            String phone = Utils.input("Phone (" + p.phone + "): ");
            if (!phone.isEmpty()) p.phone = phone;
            String address = Utils.input("Address (" + p.address + "): ");
            if (!address.isEmpty()) p.address = address;
            String em = Utils.input("Emergency (" + p.emergencyContact + "): ");
            if (!em.isEmpty()) p.emergencyContact = em;
            ds.saveAll();
            System.out.println("Updated.");
            Utils.pause();
        }
        void deletePatient() {
            clearScreen();
            String id = Utils.input("Enter patient ID to delete: ");
            Optional<Patient> op = ds.findPatientById(id);
            if (!op.isPresent()) { System.out.println("Not found."); Utils.pause(); return; }
            ds.patients.remove(op.get());
            ds.saveAll();
            System.out.println("Deleted patient " + id);
            Utils.pause();
        }
        void viewPatientDetails() {
            clearScreen();
            String id = Utils.input("Patient ID: ");
            Optional<Patient> op = ds.findPatientById(id);
            if (!op.isPresent()) { System.out.println("Not found."); Utils.pause(); return; }
            Patient p = op.get();
            System.out.println("DETAILS:");
            System.out.println("ID: " + p.id);
            System.out.println("Name: " + p.name);
            System.out.println("DOB: " + p.dob);
            System.out.println("Gender: " + p.gender);
            System.out.println("Phone: " + p.phone);
            System.out.println("Address: " + p.address);
            System.out.println("Emergency: " + p.emergencyContact);
            System.out.println("Admitted: " + p.admitted + (p.admitted ? (" in " + p.wardId) : ""));
            System.out.println("--- Prescriptions ---");
            p.prescriptions.forEach(System.out::println);
            Utils.pause();

        }
        void doctorsMenu() {
            while (true) {
                clearScreen();
                System.out.println("   Doctors");
                System.out.println("1. Add Doctor");
                System.out.println("2. View All Doctors");
                System.out.println("3. Update Doctor");
                System.out.println("4. Delete Doctor");
                System.out.println("5. Back");
                String c = Utils.input("Choose : ");
                switch (c) {
                    case "1": addDoctor(); break;
                    case "2": viewAllDoctors(); break;
                    case "3": updateDoctor(); break;
                    case "4": deleteDoctor(); break;
                    case "5": return;
                    default: System.out.println("Invalid"); Utils.pause();
                }
            }
        }
        void addDoctor() {
            clearScreen();
            System.out.println("Add Doctor");
            String name = Utils.input("Name: ");
            String spec = Utils.input("Specialization: ");
            String phone = Utils.input("Phone: ");
            double fee = Utils.inputDouble("Consultation fee (default 0): ");
            String id = Utils.generateId("D");
            Doctor d = new Doctor(id, name, spec, phone, fee);
            ds.doctors.add(d);
            ds.saveAll();
            System.out.println("Doctor added with ID: " + id);
            Utils.pause();
        }
        void viewAllDoctors() {
            clearScreen();
            System.out.println("All Doctors:");
            ds.doctors.forEach(d -> System.out.println(d));
            Utils.pause();
        }
        void updateDoctor() {
            clearScreen();
            String id = Utils.input("Enter doctor ID: ");
            Optional<Doctor> od = ds.findDoctorById(id);
            if (!od.isPresent()) { System.out.println("Doctor not found."); Utils.pause(); return; }
            Doctor d = od.get();
            String name = Utils.input("Name (" + d.name + "): ");
            if (!name.isEmpty()) d.name = name;
            String spec = Utils.input("Spec (" + d.specialization + "): ");
            if (!spec.isEmpty()) d.specialization = spec;
            String phone = Utils.input("Phone (" + d.phone + "): ");
            if (!phone.isEmpty()) d.phone = phone;
            String feeS = Utils.input("Fee (" + d.consultationFee + "): ");
            if (!feeS.isEmpty()) {
                try { d.consultationFee = Double.parseDouble(feeS); } catch (Exception e) { }
            }
            ds.saveAll();
            System.out.println("Updated.");
            Utils.pause();

        }
        void deleteDoctor() {
            clearScreen();
            String id = Utils.input("Enter doctor ID to delete: ");
            Optional<Doctor> od = ds.findDoctorById(id);
            if (!od.isPresent()) { System.out.println("Not found."); Utils.pause(); return; }
            ds.doctors.remove(od.get());
            ds.saveAll();
            System.out.println("Deleted doctor " + id);
            Utils.pause();
        }
        void appointmentsMenu() {
            while (true) {
                clearScreen();
                System.out.println("    Appointments");
                System.out.println("1. Schedule Appointment");
                System.out.println("2. View Appointments");
                System.out.println("3. Cancel Appointment");
                System.out.println("4. Back");
                String c = Utils.input("Choose : ");
                switch (c) {
                    case "1": scheduleAppointment(); break;
                    case "2": viewAppointments(); break;
                    case "3": cancelAppointment(); break;
                    case "4": return;
                    default: System.out.println("Invalid"); Utils.pause();
                }
            }
        }
        void scheduleAppointment() {
            clearScreen();
            System.out.println("Schedule Appointment");
            String pid = Utils.input("Patient ID: ");
            Optional<Patient> op = ds.findPatientById(pid);
            if (!op.isPresent()) { System.out.println("Patient not found."); Utils.pause(); return; }
            String did = Utils.input("Doctor ID: ");
            Optional<Doctor> od = ds.findDoctorById(did);
            if (!od.isPresent()) { System.out.println("Doctor not found."); Utils.pause(); return; }
            LocalDateTime dt = null;
            while (dt == null) {
                String s = Utils.input("Date & Time (YYYY-MM-DD HH:MM): ");
                dt = Utils.parseDateTime(s);
                if (dt == null) System.out.println("Invalid format.");
            }
            String notes = Utils.input("Notes: ");
            String id = Utils.generateId("A");
            Appointment a = new Appointment(id, pid, did, dt, notes);
            ds.appointments.add(a);
            ds.saveAll();
            System.out.println("Appointment scheduled with ID: " + id);
            Utils.pause();
        }
        void viewAppointments() {
            clearScreen();
            System.out.println("All Appointments:");
            ds.appointments.stream().sorted(Comparator.comparing(a -> a.dateTime)).forEach(a -> System.out.println(a));
            Utils.pause();
        }
        void cancelAppointment() {
            clearScreen();

            String id = Utils.input("Appointment ID to cancel: ");
            Optional<Appointment> oa = ds.findAppointmentById(id);
            if (!oa.isPresent()) { System.out.println("Not found."); Utils.pause(); return; }
            Appointment a = oa.get();
            a.canceled = true;
            ds.saveAll();
            System.out.println("Appointment canceled.");
            Utils.pause();
        }
        void wardsMenu() {
            while (true) {
                clearScreen();
                System.out.println("    Wards");
                System.out.println("1. View Wards");
                System.out.println("2. Admit Patient");
                System.out.println("3. Discharge Patient");
                System.out.println("4. Back");
                String c = Utils.input("Choose : ");
                switch (c) {
                    case "1": viewWards(); break;
                    case "2": admitPatient(); break;
                    case "3": dischargePatient(); break;
                    case "4": return;
                    default: System.out.println("Invalid"); Utils.pause();
                }
            }
        }
        void viewWards() {
            clearScreen();
            System.out.println("Wards:");
            ds.wards.forEach(System.out::println);
            Utils.pause();
        }
        void admitPatient() {
            clearScreen();
            String pid = Utils.input("Patient ID to admit: ");
            Optional<Patient> op = ds.findPatientById(pid);
            if (!op.isPresent()) { System.out.println("Not found."); Utils.pause(); return; }
            Patient p = op.get();
            System.out.println("Available wards:");
            ds.wards.forEach(w -> System.out.println(w));
            String wid = Utils.input("Ward ID: ");
            Optional<Ward> ow = ds.findWardById(wid);
            if (!ow.isPresent()) { System.out.println("Ward not found."); Utils.pause(); return; }
            Ward w = ow.get();
            if (!w.hasSpace()) { System.out.println("Ward full."); Utils.pause(); return; }
            w.currentPatients.add(p.id);
            p.admitted = true;
            p.wardId = w.id;
            ds.saveAll();
            System.out.println("Patient admitted to " + w.name);
            Utils.pause();
        }
        void dischargePatient() {
            clearScreen();
            String pid = Utils.input("Patient ID to discharge: ");
            Optional<Patient> op = ds.findPatientById(pid);
            if (!op.isPresent()) { System.out.println("Not found."); Utils.pause(); return; }
            Patient p = op.get();
            if (!p.admitted) { System.out.println("Patient not currently admitted."); Utils.pause(); return; }

            Optional<Ward> ow = ds.findWardById(p.wardId);
            if (ow.isPresent()) {
                Ward w = ow.get();
                w.currentPatients.remove(p.id);
            }
            p.admitted = false;
            p.wardId = null;
            ds.saveAll();
            System.out.println("Patient discharged.");
            Utils.pause();
        }
        void billingMenu() {
            while (true) {
                clearScreen();
                System.out.println("    Billing");
                System.out.println("1. Create Bill");
                System.out.println("2. View Bills");
                System.out.println("3. Pay Bill");
                System.out.println("4. Back");
                String c = Utils.input("Choose : ");
                switch (c) {
                    case "1": createBill(); break;
                    case "2": viewBills(); break;
                    case "3": payBill(); break;
                    case "4": return;
                    default: System.out.println("Invalid"); Utils.pause();
                }
            }
        }
        void createBill() {
            clearScreen();
            String pid = Utils.input("Patient ID: ");
            Optional<Patient> op = ds.findPatientById(pid);
            if (!op.isPresent()) { System.out.println("Not found."); Utils.pause(); return; }
            Bill b = new Bill(Utils.generateId("B"), pid);
            while (true) {
                String item = Utils.input("Item (blank to finish): ");
                if (item.isEmpty()) break;
                double amt = Utils.inputDouble("Amount: ");
                b.items.put(item, amt);
            }
            ds.bills.add(b);
            ds.saveAll();
            System.out.println("Created bill " + b.id + " total: " + b.total());
            Utils.pause();
        }
        void viewBills() {
            clearScreen();
            System.out.println("Bills:");
            ds.bills.forEach(System.out::println);
            Utils.pause();
        }
        void payBill() {
            clearScreen();
            String id = Utils.input("Bill ID to pay: ");
            Optional<Bill> ob = ds.findBillById(id);
            if (!ob.isPresent()) { System.out.println("Not found."); Utils.pause(); return; }
            Bill b = ob.get();
            if (b.paid) { System.out.println("Already paid."); Utils.pause(); return; }
            double total = b.total();

            System.out.println("Total: " + total);
            String confirmation = Utils.input("Type 'PAY' to confirm payment: ");
            if ("PAY".equalsIgnoreCase(confirmation)) {
                b.paid = true;
                ds.saveAll();
                System.out.println("Paid.");
            } else {
                System.out.println("Payment cancelled.");
            }
            Utils.pause();
        }
        void prescriptionsMenu() {
            while (true) {
                clearScreen();
                System.out.println("    Prescriptions");
                System.out.println("1. Add Prescription to Patient");
                System.out.println("2. View Patient Prescriptions");
                System.out.println("3. Back");
                String c = Utils.input("Choose : ");
                switch (c) {
                    case "1": addPrescription(); break;
                    case "2": viewPatientPrescriptions(); break;
                    case "3": return;
                    default: System.out.println("Invalid"); Utils.pause();
                }
            }
        }
        void addPrescription() {
            clearScreen();
            String pid = Utils.input("Patient ID: ");
            Optional<Patient> op = ds.findPatientById(pid);
            if (!op.isPresent()) { System.out.println("Not found."); Utils.pause(); return; }
            String note = Utils.input("Prescription (e.g., 'Paracetamol 500mg, 1-0-1'): ");
            Patient p = op.get();
            p.prescriptions.add(String.format("[%s] %s", LocalDate.now(), note));
            ds.saveAll();
            System.out.println("Added.");
            Utils.pause();
        }
        void viewPatientPrescriptions() {
            clearScreen();
            String pid = Utils.input("Patient ID: ");
            Optional<Patient> op = ds.findPatientById(pid);
            if (!op.isPresent()) { System.out.println("Not found."); Utils.pause(); return; }
            Patient p = op.get();
            System.out.println("Prescriptions for " + p.name);
            p.prescriptions.forEach(System.out::println);
            Utils.pause();
        }
        void reportsMenu() {
            while (true) {
                clearScreen();
                System.out.println("    Reports & Search");
                System.out.println("1. Search Patients by name or phone");
                System.out.println("2. Search Doctors by name or specialization");
                System.out.println("3. Export Patients to text file");
                System.out.println("4. Export Appointments to text file");
                System.out.println("5. Back");
                String c = Utils.input("Choose : ");
                switch (c) {

                    case "1": searchPatients(); break;
                    case "2": searchDoctors(); break;
                    case "3": exportPatients(); break;
                    case "4": exportAppointments(); break;
                    case "5": return;
                    default: System.out.println("Invalid"); Utils.pause();
                }
            }
        }
        void searchPatients() {
            clearScreen();
            String q = Utils.input("Search term: ").toLowerCase();
            ds.patients.stream().filter(p -> p.name.toLowerCase().contains(q) || p.phone.toLowerCase().contains(q)).forEach(System.out::println);
            Utils.pause();
        }
        void searchDoctors() {
            clearScreen();
            String q = Utils.input("Search term: ").toLowerCase();
            ds.doctors.stream().filter(d -> d.name.toLowerCase().contains(q) || d.specialization.toLowerCase().contains(q)).forEach(System.out::println);
            Utils.pause();
        }
        void exportPatients() {
            clearScreen();
            String fname = Utils.input("Export filename (default patients_report.txt): ");
            if (fname.isEmpty()) fname = "patients_report.txt";
            try (PrintWriter pw = new PrintWriter(new FileWriter(fname))) {
                for (Patient p : ds.patients) {
                    pw.println("ID: " + p.id);
                    pw.println("Name: " + p.name);
                    pw.println("DOB: " + p.dob);
                    pw.println("Phone: " + p.phone);
                    pw.println("Address: " + p.address);
                    pw.println("Admitted: " + p.admitted);
                    pw.println("---------------------------------");
                }
                System.out.println("Exported " + ds.patients.size() + " patients to " + fname);
            } catch (IOException e) {
                System.out.println("Failed: " + e.getMessage());
            }
            Utils.pause();
        }
        void exportAppointments() {
            clearScreen();
            String fname = Utils.input("Export filename (default appointments_report.txt): ");
            if (fname.isEmpty()) fname = "appointments_report.txt";
            try (PrintWriter pw = new PrintWriter(new FileWriter(fname))) {
                for (Appointment a : ds.appointments) {
                    pw.println(a);
                }
                System.out.println("Exported " + ds.appointments.size() + " appointments to " + fname);
            } catch (IOException e) {
                System.out.println("Failed: " + e.getMessage());
            }
            Utils.pause();
        }
        void loadSampleData() {
            ds.patients.clear();
            ds.doctors.clear();

            ds.appointments.clear();
            ds.bills.clear();
            Patient p1 = new Patient(Utils.generateId("P"), "Kunal Singh", LocalDate.of(1990, 5, 12), "F", "9876500011", "12 MG Road", "9876599999");
            Patient p2 = new Patient(Utils.generateId("P"), "Ravi Singh", LocalDate.of(1985, 3, 3), "M", "9876500022", "34 Park Ave", "9876511111");
            ds.patients.add(p1);
            ds.patients.add(p2);
            Doctor d1 = new Doctor(Utils.generateId("D"), "Dr. Meera Sharma", "General Physician", "9811002233", 300.0);
            Doctor d2 = new Doctor(Utils.generateId("D"), "Dr. Sunil Agarwal", "Cardiology", "9811002244", 500.0);
            ds.doctors.add(d1);
            ds.doctors.add(d2);
            Appointment a1 = new Appointment(Utils.generateId("A"), p1.id, d1.id, LocalDateTime.now().plusDays(1).withHour(10).withMinute(0), "Routine checkup");
            ds.appointments.add(a1);
            Bill b1 = new Bill(Utils.generateId("B"), p1.id);
            b1.items.put("Consultation", d1.consultationFee);
            b1.items.put("Blood Test", 250.0);
            ds.bills.add(b1);
            ds.saveAll();
            System.out.println("Sample data loaded.");
            Utils.pause();
        }
        static void clearScreen() {
            System.out.println("\n\n");
        }
    }
    public static void main(String[] args) {
        App app = new App();
        app.mainMenu();
    }
}