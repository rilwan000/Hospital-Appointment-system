
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DoctorChannellingSystemConsole {

    // --- Data Structures for System State ---
    /** Stores registered patients by their ID for fast lookup. */
    private static Map<String, Patient> patients = new HashMap<>();
    /** Stores registered doctors by their ID for fast lookup. */
    private static Map<String, Doctor> doctors = new HashMap<>();
    /** Stores appointments, prioritized by patient need and booking time. */
    private static PriorityQueue<Appointment> appointments = new PriorityQueue<>();
    /** Stack to maintain registration order of patients (oldest to newest). */
    private static Stack<Patient> patientStack = new Stack<>();
    /** Scanner for reading user input from the console. */
    private static Scanner scanner = new Scanner(System.in);

    /**
     * Represents a Patient with all relevant registration info.
     */
    static class Patient {
        String id, name, mobile, email, city, medicalHistory;
        int age;
        LocalDateTime registrationTime;

        /** Constructor that initializes a Patient and records registration timestamp. */
        public Patient(String id, String name, String mobile, String email, String city, int age, String medicalHistory) {
            this.id = id;
            this.name = name;
            this.mobile = mobile;
            this.email = email;
            this.city = city;
            this.age = age;
            this.medicalHistory = medicalHistory;
            this.registrationTime = LocalDateTime.now(); // Registration time for sorting
        }
        // --- Getters for Patient fields ---
        public String getId() { return id; }
        public String getName() { return name; }
        public String getMobile() { return mobile; }
        public String getEmail() { return email; }
        public String getCity() { return city; }
        public int getAge() { return age; }
        public String getMedicalHistory() { return medicalHistory; }
        public LocalDateTime getRegistrationTime() { return registrationTime; }
    }

    /**
     * Represents a Doctor with details and their available time slots.
     */
    static class Doctor {
        String id, name, specialization;
        List<String> availableSlots;
        double consultationFee;

        /** Constructor that initializes a Doctor. */
        public Doctor(String id, String name, String specialization, List<String> availableSlots, double consultationFee) {
            this.id = id;
            this.name = name;
            this.specialization = specialization;
            this.availableSlots = new ArrayList<>(availableSlots); // Defensive copy
            this.consultationFee = consultationFee;
        }
        // --- Getters for Doctor fields ---
        public String getId() { return id; }
        public String getName() { return name; }
        public String getSpecialization() { return specialization; }
        public List<String> getAvailableSlots() { return availableSlots; }
        public double getConsultationFee() { return consultationFee; }
    }

    /**
     * Represents an Appointment, can be active or on the waiting list.
     * Implements Comparable for use in PriorityQueue by priority and time.
     */
    static class Appointment implements Comparable<Appointment> {
        String patientId, doctorId, slot;
        int priority;
        LocalDateTime bookingTime;
        boolean isWaitingList;

        /** Constructor for a normal (active) appointment. */
        public Appointment(String patientId, String doctorId, String slot, int priority) {
            this.patientId = patientId;
            this.doctorId = doctorId;
            this.slot = slot;
            this.priority = priority;
            this.bookingTime = LocalDateTime.now();
            this.isWaitingList = false;
        }
        /** Overloaded constructor for a waiting list appointment. */
        public Appointment(String patientId, String doctorId, String slot, int priority, boolean isWaitingList) {
            this(patientId, doctorId, slot, priority);
            this.isWaitingList = isWaitingList;
        }
        // --- Getters and setters ---
        public String getPatientId() { return patientId; }
        public String getDoctorId() { return doctorId; }
        public String getSlot() { return slot; }
        public int getPriority() { return priority; }
        public LocalDateTime getBookingTime() { return bookingTime; }
        public boolean isWaitingList() { return isWaitingList; }
        public void setWaitingList(boolean waitingList) { isWaitingList = waitingList; }
        /** For PriorityQueue: higher priority first, then earlier booking time. */
        @Override
        public int compareTo(Appointment other) {
            if (this.priority != other.priority) return Integer.compare(other.priority, this.priority);
            return this.bookingTime.compareTo(other.bookingTime);
        }
    }

    /**
     * Node class for Dijkstra's algorithm (represents a location in the graph).
     */
    static class Node implements Comparable<Node> {
        String id;
        int distance;
        public Node(String id, int distance) { this.id = id; this.distance = distance; }
        public String getId() { return id; }
        public int getDistance() { return distance; }
        @Override
        public int compareTo(Node other) { return Integer.compare(this.distance, other.distance); }
    }

    /**
     * Edge class for Bellman-Ford algorithm (represents a connection in the graph).
     */
    static class Edge {
        String source, destination;
        int weight;
        public Edge(String source, String destination, int weight) {
            this.source = source; this.destination = destination; this.weight = weight;
        }
    }

    /**
     * Entry point for the Doctor Channelling System.
     */
    public static void main(String[] args) {
        printBanner();
        initializeSampleData(); // Add example data for easier testing
        boolean running = true;
        while (running) {
            displayMainMenu();
            int choice = getIntInput("Select an option [1-9]: ", 1, 9);
            switch (choice) {
                case 1: registerPatient(); break;
                case 2: registerDoctor(); break;
                case 3: bookAppointment(); break;
                case 4: cancelAppointment(); break;
                case 5: requestReschedule(); break;
                case 6: viewAppointments(); break;
                case 7: manageHomeVisits(); break;
                case 8: viewPatientRecords(); break;
                case 9:
                    printSeparator();
                    System.out.println(centerText("Thank you for using the Doctor Channelling System! Goodbye!", 70));
                    printSeparator();
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    /**
     * Prints the initial banner for the application.
     */
    private static void printBanner() {
        printSeparator();
        System.out.println(centerText("DOCTOR CHANNELLING SYSTEM", 70));
        System.out.println(centerText("Designed with Recursion and Greedy Algorithms", 70));
        printSeparator();
    }

    /**
     * Prints a line separator for UI clarity.
     */
    private static void printSeparator() { System.out.println("=".repeat(70)); }

    /**
     * Centers text within a given width. Useful for headings.
     */
    private static String centerText(String text, int width) {
        int pad = (width - text.length()) / 2;
        return " ".repeat(Math.max(0, pad)) + text;
    }

    /**
     * Displays the main menu options to the user.
     */
    private static void displayMainMenu() {
        printSeparator();
        System.out.println(centerText("[ MAIN MENU ]", 70));
        printSeparator();
        System.out.println(" 1  Register Patient");
        System.out.println(" 2  Register Doctor");
        System.out.println(" 3  Book Appointment");
        System.out.println(" 4  Cancel Appointment");
        System.out.println(" 5  Request Reschedule");
        System.out.println(" 6  View All Scheduled Appointments");
        System.out.println(" 7  Manage Home Visits");
        System.out.println(" 8  View Patient Records");
        System.out.println(" 9  Exit");
        printSeparator();
    }

    /**
     * Registers a new patient by collecting input and storing in system.
     */
    private static void registerPatient() {
        printSeparator();
        System.out.println(centerText("PATIENT REGISTRATION", 70));
        printSeparator();
        String id = "P" + (patients.size() + 1001);
        System.out.println("Generated Patient ID: " + id);

        // Collect patient data from user
        String name = getStringInput("Patient name: ");
        String mobile = getStringInput("Mobile number: ");
        String email = getStringInput("Email: ");
        String city = getStringInput("City: ");
        int age = getIntInput("Age: ", 0, 120);
        String medicalHistory = getStringInput("Medical history (or 'none'): ");

        // Store patient in HashMap and Stack
        Patient patient = new Patient(id, name, mobile, email, city, age, medicalHistory);
        patients.put(id, patient);
        patientStack.push(patient);

        System.out.println();
        System.out.println(centerText("Patient registered successfully!", 70));
        System.out.println("Patient ID: " + id);
        System.out.println("Name: " + name);
        printSeparator();
    }

    /**
     * Registers a new doctor by collecting input and storing in system.
     */
    private static void registerDoctor() {
        printSeparator();
        System.out.println(centerText("DOCTOR REGISTRATION", 70));
        printSeparator();
        String id = "D" + (doctors.size() + 101);
        System.out.println("Generated Doctor ID: " + id);

        // Collect doctor data from user
        String name = getStringInput("Doctor name: ");
        String specialization = getStringInput("Specialization: ");
        System.out.println("Time slots (comma separated, e.g., 9:00-10:00,11:00-12:00):");
        String slotsInput = scanner.nextLine();
        List<String> availableSlots = new ArrayList<>(Arrays.asList(slotsInput.split(",")));
        double consultationFee = getDoubleInput("Consultation fee: ");

        // Store doctor in HashMap
        Doctor doctor = new Doctor(id, name, specialization, availableSlots, consultationFee);
        doctors.put(id, doctor);

        System.out.println();
        System.out.println(centerText("Doctor registered successfully!", 70));
        System.out.println("Doctor ID: " + id);
        System.out.println("Name: Dr. " + name);
        System.out.println("Specialization: " + specialization);
        printSeparator();
    }

    /**
     * Books an appointment for a patient with a doctor in an available time slot.
     */
    private static void bookAppointment() {
        printSeparator();
        System.out.println(centerText("BOOK APPOINTMENT", 70));
        printSeparator();
        if (patients.isEmpty()) { System.out.println("No patients found. Please register a patient first."); return; }
        if (doctors.isEmpty()) { System.out.println("No doctors found. Please register a doctor first."); return; }

        // List patients and prompt for selection
        System.out.println("\nRegistered Patients:");
        patients.values().forEach(p -> System.out.println(p.getId() + ": " + p.getName()));
        String patientId = getStringInput("Enter patient ID: ");
        if (!patients.containsKey(patientId)) { System.out.println("Invalid patient ID."); return; }

        // List doctors and prompt for selection
        System.out.println("\nAvailable Doctors:");
        doctors.values().forEach(d -> System.out.println(d.getId() + ": Dr. " + d.getName() + " (" + d.getSpecialization() + ")"));
        String doctorId = getStringInput("Enter doctor ID: ");
        if (!doctors.containsKey(doctorId)) { System.out.println("Invalid doctor ID."); return; }

        Doctor doctor = doctors.get(doctorId);

        // Compute available slots (exclude already booked)
        List<String> currentAvailableSlots = new ArrayList<>(doctor.getAvailableSlots());
        for (Appointment appt : appointments)
            if (appt.getDoctorId().equals(doctorId) && !appt.isWaitingList())
                currentAvailableSlots.remove(appt.getSlot());

        if (currentAvailableSlots.isEmpty()) {
            System.out.println("No available slots for Dr. " + doctor.getName() + ". Try rescheduling or another doctor.");
            return;
        }

        // Prompt user for slot selection
        System.out.println("\nAvailable Time Slots for Dr. " + doctor.getName() + ":");
        currentAvailableSlots.forEach(System.out::println);
        String slot = getStringInput("Preferred time slot: ");
        if (!currentAvailableSlots.contains(slot)) {
            System.out.println("Invalid or unavailable time slot.");
            return;
        }

        // Prevent double-booking for the same patient/doctor/slot
        boolean alreadyBooked = appointments.stream().anyMatch(appt ->
            appt.getPatientId().equals(patientId) && appt.getDoctorId().equals(doctorId) && appt.getSlot().equals(slot) && !appt.isWaitingList());
        if (alreadyBooked) {
            System.out.println("You already have an appointment with Dr. " + doctor.getName() + " at " + slot + ".");
            return;
        }

        // Calculate appointment priority based on age and medical history
        Patient patient = patients.get(patientId);
        int priority = calculatePriority(patient.getAge(), patient.getMedicalHistory());
        Appointment appointment = new Appointment(patientId, doctorId, slot, priority);
        appointments.add(appointment);

        System.out.println();
        System.out.println(centerText("Appointment booked successfully!", 70));
        System.out.println("Patient: " + patient.getName());
        System.out.println("Doctor: Dr. " + doctor.getName());
        System.out.println("Time: " + slot);
        System.out.println("Priority: " + getPriorityDescription(priority));
        printSeparator();
    }

    /**
     * Cancels an appointment and assigns the slot to the next patient in the waiting list (if any).
     */
    private static void cancelAppointment() {
        printSeparator();
        System.out.println(centerText("CANCEL APPOINTMENT", 70));
        printSeparator();
        if (appointments.isEmpty()) { System.out.println("No appointments scheduled."); return; }

        // Display all appointments for user reference
        displayAppointmentsWithDetails(appointments);

        // Get appointment details to cancel
        String patientId = getStringInput("Patient ID to cancel: ");
        String doctorId = getStringInput("Doctor ID to cancel: ");
        String slotToCancel = getStringInput("Time slot to cancel (e.g., 9:00-10:00): ");

        // Remove the appointment from the queue
        Appointment cancelledAppointment = null;
        List<Appointment> tempAppointments = new ArrayList<>();
        boolean found = false;
        while (!appointments.isEmpty()) {
            Appointment appt = appointments.poll();
            if (appt.getPatientId().equals(patientId) && appt.getDoctorId().equals(doctorId) && appt.getSlot().equals(slotToCancel) && !appt.isWaitingList()) {
                cancelledAppointment = appt; found = true; break;
            }
            tempAppointments.add(appt);
        }
        appointments.addAll(tempAppointments);

        if (!found) {
            System.out.println("Appointment not found for those details.");
            return;
        }
        System.out.println();
        System.out.println(centerText("Appointment cancelled successfully!", 70));
        printSeparator();

        // Assign slot to next patient in waiting list, if any (highest priority/earliest booking)
        Appointment nextWaitingAppointment = null;
        List<Appointment> remainingWaitingList = new ArrayList<>();
        while (!appointments.isEmpty()) {
            Appointment currentAppt = appointments.poll();
            if (currentAppt.isWaitingList() && currentAppt.getDoctorId().equals(cancelledAppointment.getDoctorId()) && currentAppt.getSlot().equals(cancelledAppointment.getSlot())) {
                if (nextWaitingAppointment == null ||
                    currentAppt.getPriority() > nextWaitingAppointment.getPriority() ||
                    (currentAppt.getPriority() == nextWaitingAppointment.getPriority() && currentAppt.getBookingTime().isBefore(nextWaitingAppointment.getBookingTime()))) {
                    if (nextWaitingAppointment != null) remainingWaitingList.add(nextWaitingAppointment);
                    nextWaitingAppointment = currentAppt;
                } else remainingWaitingList.add(currentAppt);
            } else remainingWaitingList.add(currentAppt);
        }
        appointments.addAll(remainingWaitingList);

        if (nextWaitingAppointment != null) {
            nextWaitingAppointment.setWaitingList(false);
            appointments.add(nextWaitingAppointment);
            System.out.println("Slot assigned to next patient on waiting list: " + patients.get(nextWaitingAppointment.getPatientId()).getName() +
                    " for Dr. " + doctors.get(nextWaitingAppointment.getDoctorId()).getName() + " at " + nextWaitingAppointment.getSlot());
        } else System.out.println("No patient on waiting list for this slot.");
        printSeparator();
    }

    /**
     * Moves an active appointment to the waiting list (reschedule request).
     */
    private static void requestReschedule() {
        printSeparator();
        System.out.println(centerText("REQUEST RESCHEDULE", 70));
        printSeparator();
        if (patients.isEmpty()) { System.out.println("No patients registered."); return; }
        if (doctors.isEmpty()) { System.out.println("No doctors registered."); return; }

        // Show user's appointments for selection
        System.out.println("\nYour scheduled appointments:");
        List<Appointment> patientAppointments = new ArrayList<>();
        for (Appointment appt : appointments) if (!appt.isWaitingList()) patientAppointments.add(appt);
        if (patientAppointments.isEmpty()) { System.out.println("You have no active appointments."); return; }
        displayAppointmentsWithDetails(patientAppointments);

        // Get appointment to reschedule
        String patientId = getStringInput("Your Patient ID: ");
        if (!patients.containsKey(patientId)) { System.out.println("Invalid Patient ID."); return; }
        String doctorId = getStringInput("Doctor ID to reschedule: ");
        if (!doctors.containsKey(doctorId)) { System.out.println("Invalid Doctor ID."); return; }
        String currentSlot = getStringInput("Current time slot to reschedule: ");
        Appointment appointmentToReschedule = null;
        List<Appointment> tempActiveAppointments = new ArrayList<>();
        while (!appointments.isEmpty()) {
            Appointment appt = appointments.poll();
            if (appt.getPatientId().equals(patientId) && appt.getDoctorId().equals(doctorId) && appt.getSlot().equals(currentSlot) && !appt.isWaitingList())
                appointmentToReschedule = appt;
            else tempActiveAppointments.add(appt);
        }
        appointments.addAll(tempActiveAppointments);

        if (appointmentToReschedule == null) { System.out.println("Active appointment not found."); return; }

        // Add to waiting list for same slot
        Appointment waitingAppointment = new Appointment(
                appointmentToReschedule.getPatientId(),
                appointmentToReschedule.getDoctorId(),
                appointmentToReschedule.getSlot(),
                appointmentToReschedule.getPriority(),
                true
        );
        appointments.add(waitingAppointment);
        System.out.println();
        System.out.println(centerText("Reschedule request placed. You're now on the waiting list.", 70));
        printSeparator();
    }

    /**
     * Shows all scheduled and waiting list appointments.
     */
    private static void viewAppointments() {
        printSeparator();
        System.out.println(centerText("ALL SCHEDULED & WAITING APPOINTMENTS", 70));
        printSeparator();
        if (appointments.isEmpty()) { System.out.println("No appointments scheduled."); return; }
        displayAppointmentsWithDetails(appointments);
        printSeparator();
    }

    /**
     * Displays a formatted table of appointments with all details.
     */
    private static void displayAppointmentsWithDetails(Collection<Appointment> apptCollection) {
        System.out.printf("%-10s %-20s %-20s %-15s %-15s %-15s%n",
                "Type", "Patient", "Doctor", "Time", "Priority", "Booked At");
        System.out.println("-".repeat(95));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        List<Appointment> sortedAppts = new ArrayList<>(apptCollection);
        sortedAppts.sort(Comparator.comparing(Appointment::getBookingTime));
        for (Appointment appt : sortedAppts) {
            Patient p = patients.get(appt.getPatientId());
            Doctor d = doctors.get(appt.getDoctorId());
            String formattedTime = appt.getBookingTime().format(formatter);
            String apptType = appt.isWaitingList() ? "WAITING" : "ACTIVE";
            System.out.printf("%-10s %-20s %-20s %-15s %-15s %-15s%n",
                    apptType,
                    p != null ? p.getName() : "Unknown",
                    d != null ? "Dr. " + d.getName() : "Unknown",
                    appt.getSlot(),
                    getPriorityDescription(appt.getPriority()),
                    formattedTime);
        }
    }

    /**
     * Menu for home visit route optimization features.
     */
    private static void manageHomeVisits() {
        printSeparator();
        System.out.println(centerText("HOME VISIT ROUTE OPTIMIZATION", 70));
        printSeparator();
        System.out.println("1. Find shortest path using Dijkstra's algorithm");
        System.out.println("2. Compare shortest path algorithms (Dijkstra vs. Bellman-Ford)");
        System.out.println("3. Return to main menu");
        int choice = getIntInput("Select an option [1-3]: ", 1, 3);
        switch (choice) {
            case 1: findShortestPathDijkstra(); break;
            case 2: compareShortestPathAlgorithms(); break;
            case 3: return;
        }
    }

    /**
     * Finds shortest path from starting location to all others using Dijkstra's algorithm.
     */
    private static void findShortestPathDijkstra() {
        printSeparator();
        System.out.println(centerText("DIJKSTRA'S SHORTEST PATH", 70));
        printSeparator();
        Map<String, Map<String, Integer>> graph = createSampleGraph();
        System.out.println("Available Locations:");
        graph.keySet().forEach(System.out::println);
        String start = getStringInput("Enter starting location (e.g., Hospital): ");
        if (!graph.containsKey(start)) { System.out.println("Invalid starting location."); return; }
        Map<String, Integer> distances = dijkstra(graph, start);
        System.out.printf("%-15s %-10s%n", "Location", "Distance");
        System.out.println("-".repeat(25));
        distances.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
            if (entry.getValue() == Integer.MAX_VALUE) System.out.printf("%-15s %-10s%n", entry.getKey(), "Unreachable");
            else System.out.printf("%-15s %-10d%n", entry.getKey(), entry.getValue());
        });
        printSeparator();
    }

    /**
     * Compares Dijkstra's and Bellman-Ford algorithms on the same graph and prints result and timing.
     */
    private static void compareShortestPathAlgorithms() {
        printSeparator();
        System.out.println(centerText("SHORTEST PATH ALGORITHM COMPARISON", 70));
        printSeparator();
        Map<String, Map<String, Integer>> graph = createSampleGraph();
        String start = "Hospital";
        // Measure Dijkstra's time
        long startTimeDijkstra = System.nanoTime();
        Map<String, Integer> dijkstraDistances = dijkstra(graph, start);
        long dijkstraTime = System.nanoTime() - startTimeDijkstra;
        // Measure Bellman-Ford's time
        long startTimeBellmanFord = System.nanoTime();
        Map<String, Integer> bellmanFordDistances = bellmanFord(graph, start);
        long bellmanFordTime = System.nanoTime() - startTimeBellmanFord;
        // Print both algorithm results
        System.out.printf("%-15s %-15s %-15s%n", "Location", "Dijkstra", "Bellman-Ford");
        System.out.println("-".repeat(45));
        for (String location : graph.keySet()) {
            String distDijkstra = (dijkstraDistances.get(location) == Integer.MAX_VALUE) ? "Unreachable" : String.valueOf(dijkstraDistances.get(location));
            String distBellmanFord = (bellmanFordDistances.get(location) == Integer.MAX_VALUE) ? "Unreachable" : String.valueOf(bellmanFordDistances.get(location));
            System.out.printf("%-15s %-15s %-15s%n", location, distDijkstra, distBellmanFord);
        }
        System.out.println();
        System.out.println("Dijkstra's algorithm: " + dijkstraTime + " ns");
        System.out.println("Bellman-Ford algorithm: " + bellmanFordTime + " ns");
        printSeparator();
    }

    /**
     * Menu for viewing and sorting patient records.
     */
    private static void viewPatientRecords() {
        printSeparator();
        System.out.println(centerText("PATIENT RECORDS", 70));
        printSeparator();
        System.out.println("1. View all patients (oldest to newest)");
        System.out.println("2. View all patients (newest to oldest)");
        System.out.println("3. Sort patients by age");
        System.out.println("4. Return to main menu");
        int choice = getIntInput("Select an option [1-4]: ", 1, 4);
        switch (choice) {
            case 1: displayPatientsOldestToNewest(); break;
            case 2: displayPatientsNewestToOldest(); break;
            case 3: sortPatientsByAge(); break;
            case 4: return;
        }
    }

    /**
     * Displays patients ordered by registration time (oldest first).
     */
    private static void displayPatientsOldestToNewest() {
        printSeparator();
        System.out.println(centerText("PATIENTS (OLDEST TO NEWEST)", 70));
        printSeparator();
        if (patients.isEmpty()) { System.out.println("No patients registered."); return; }
        List<Patient> sortedPatients = new ArrayList<>(patients.values());
        sortedPatients.sort(Comparator.comparing(Patient::getRegistrationTime));
        displayPatientList(sortedPatients);
        printSeparator();
    }

    /**
     * Displays patients ordered by registration time (newest first).
     */
    private static void displayPatientsNewestToOldest() {
        printSeparator();
        System.out.println(centerText("PATIENTS (NEWEST TO OLDEST)", 70));
        printSeparator();
        if (patientStack.isEmpty()) { System.out.println("No patients registered."); return; }
        Stack<Patient> tempStack = (Stack<Patient>) patientStack.clone();
        List<Patient> reversedPatients = new ArrayList<>();
        while (!tempStack.isEmpty()) reversedPatients.add(tempStack.pop());
        displayPatientList(reversedPatients);
        printSeparator();
    }

    /**
     * Lets user select sorting algorithm (merge/quick sort) for patients by age and displays result.
     */
    private static void sortPatientsByAge() {
        printSeparator();
        System.out.println(centerText("SORT PATIENTS BY AGE", 70));
        printSeparator();
        if (patients.isEmpty()) { System.out.println("No patients registered to sort."); return; }
        List<Patient> patientList = new ArrayList<>(patients.values());
        System.out.println("1. Merge Sort");
        System.out.println("2. Quick Sort");
        int choice = getIntInput("Select sorting algorithm [1-2]: ", 1, 2);
        long startTime = System.nanoTime();
        if (choice == 1) {
            patientList = mergeSortPatients(patientList);
            System.out.println("Sorted using Merge Sort:");
        } else {
            quickSortPatients(patientList, 0, patientList.size() - 1);
            System.out.println("Sorted using Quick Sort:");
        }
        long duration = System.nanoTime() - startTime;
        displayPatientList(patientList);
        System.out.println("\nSorting completed in " + duration + " nanoseconds.");
        printSeparator();
    }

    /**
     * Displays a formatted table of patients.
     */
    private static void displayPatientList(List<Patient> patientList) {
        System.out.printf("%-10s %-20s %-5s %-15s %-30s %-20s%n",
                "ID", "Name", "Age", "City", "Medical History", "Registered");
        System.out.println("-".repeat(105));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (Patient p : patientList) {
            System.out.printf("%-10s %-20s %-5d %-15s %-30s %-20s%n",
                    p.getId(), p.getName(), p.getAge(), p.getCity(),
                    p.getMedicalHistory(), p.getRegistrationTime().format(formatter));
        }
    }

    // --- Utility and Algorithm Functions ---

    /**
     * Calculates appointment priority using age and medical history.
     */
    private static int calculatePriority(int age, String medicalHistory) {
        int priority = 0;
        if (age >= 60) priority += 2;
        else if (age <= 12) priority += 1;
        if (medicalHistory != null && !medicalHistory.equalsIgnoreCase("none") && !medicalHistory.trim().isEmpty())
            priority += 1;
        return priority;
    }

    /**
     * Returns a user-friendly string for appointment priority.
     */
    private static String getPriorityDescription(int priority) {
        switch (priority) {
            case 0: return "Normal";
            case 1: return "Low";
            case 2: return "Medium";
            case 3: return "High";
            default: return "Unknown";
        }
    }

    /**
     * Dijkstra's algorithm for shortest paths from startNode in a weighted graph.
     */
    private static Map<String, Integer> dijkstra(Map<String, Map<String, Integer>> graph, String startNode) {
        Map<String, Integer> distances = new HashMap<>();
        PriorityQueue<Node> pq = new PriorityQueue<>();
        for (String node : graph.keySet()) distances.put(node, Integer.MAX_VALUE);
        distances.put(startNode, 0);
        pq.add(new Node(startNode, 0));
        while (!pq.isEmpty()) {
            Node currentNode = pq.poll();
            String u = currentNode.getId(); int currentDistance = currentNode.getDistance();
            if (currentDistance > distances.get(u)) continue;
            if (graph.containsKey(u)) {
                for (Map.Entry<String, Integer> neighborEntry : graph.get(u).entrySet()) {
                    String v = neighborEntry.getKey();
                    int weight = neighborEntry.getValue();
                    if (distances.get(u) + weight < distances.get(v)) {
                        distances.put(v, distances.get(u) + weight);
                        pq.add(new Node(v, distances.get(v)));
                    }
                }
            }
        }
        return distances;
    }

    /**
     * Bellman-Ford algorithm for shortest paths, allows negative weights.
     */
    private static Map<String, Integer> bellmanFord(Map<String, Map<String, Integer>> graph, String startNode) {
        Map<String, Integer> distances = new HashMap<>();
        List<Edge> edges = new ArrayList<>();
        for (String node : graph.keySet()) {
            distances.put(node, Integer.MAX_VALUE);
            if (graph.containsKey(node)) {
                for (Map.Entry<String, Integer> neighborEntry : graph.get(node).entrySet())
                    edges.add(new Edge(node, neighborEntry.getKey(), neighborEntry.getValue()));
            }
        }
        distances.put(startNode, 0);
        int numNodes = graph.keySet().size();
        // Relax all edges |V|-1 times
        for (int i = 1; i < numNodes; i++) {
            for (Edge edge : edges) {
                String u = edge.source, v = edge.destination; int weight = edge.weight;
                if (distances.get(u) != Integer.MAX_VALUE && distances.get(u) + weight < distances.get(v))
                    distances.put(v, distances.get(u) + weight);
            }
        }
        // Check for negative weights
        for (Edge edge : edges) {
            String u = edge.source, v = edge.destination; int weight = edge.weight;
            if (distances.get(u) != Integer.MAX_VALUE && distances.get(u) + weight < distances.get(v)) {
                System.out.println("Graph contains negative cycle!");
                return null;
            }
        }
        return distances;
    }

    /**
     * Merge Sort for sorting patients by age.
     */
    private static List<Patient> mergeSortPatients(List<Patient> list) {
        if (list.size() <= 1) return list;
        int mid = list.size() / 2;
        List<Patient> left = mergeSortPatients(new ArrayList<>(list.subList(0, mid)));
        List<Patient> right = mergeSortPatients(new ArrayList<>(list.subList(mid, list.size())));
        return mergePatients(left, right);
    }
    /** Helper for merging two sorted patient lists. */
    private static List<Patient> mergePatients(List<Patient> left, List<Patient> right) {
        List<Patient> merged = new ArrayList<>(); int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (left.get(i).getAge() <= right.get(j).getAge()) merged.add(left.get(i++));
            else merged.add(right.get(j++));
        }
        while (i < left.size()) merged.add(left.get(i++));
        while (j < right.size()) merged.add(right.get(j++));
        return merged;
    }
    /**
     * Quick Sort for sorting patients by age.
     */
    private static void quickSortPatients(List<Patient> list, int low, int high) {
        if (low < high) {
            int pi = partitionPatients(list, low, high);
            quickSortPatients(list, low, pi - 1);
            quickSortPatients(list, pi + 1, high);
        }
    }
    /** Partition helper for Quick Sort. */
    private static int partitionPatients(List<Patient> list, int low, int high) {
        Patient pivot = list.get(high);
        int i = (low - 1);
        for (int j = low; j < high; j++) {
            if (list.get(j).getAge() <= pivot.getAge()) {
                i++;
                Patient temp = list.get(i); list.set(i, list.get(j)); list.set(j, temp);
            }
        }
        Patient temp = list.get(i + 1); list.set(i + 1, list.get(high)); list.set(high, temp);
        return i + 1;
    }

    // --- User Input Helper Methods ---

    /**
     * Prompts the user and reads a line of text.
     */
    private static String getStringInput(String prompt) { System.out.print(prompt); return scanner.nextLine(); }

    /**
     * Prompts the user for an integer within a specified range.
     */
    private static int getIntInput(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine());
                if (value >= min && value <= max) return value;
                else System.out.println("Enter a value between " + min + " and " + max + ".");
            } catch (NumberFormatException e) { System.out.println("Invalid input. Enter a number."); }
        }
    }
    /**
     * Prompts the user for a double value.
     */
    private static double getDoubleInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Double.parseDouble(scanner.nextLine()); }
            catch (NumberFormatException e) { System.out.println("Invalid input. Enter a valid number."); }
        }
    }

    /**
     * Initializes the system with sample patients, doctors, and appointments.
     */
    private static void initializeSampleData() {
        Patient p1 = new Patient("P1001", "Rilwan", "0740895726", "riwlan@example.com", "kurunegal", 21, "None");
        Patient p2 = new Patient("P1002", "Nashan", "0712345678", "nashan@example.com", "Kandy", 55, "Typhoid Fever");
        Patient p3 = new Patient("P1003", "Kamal", "0755436789", "kamal@example.com", "colombo", 23, "Dengue Fever");
        Patient p4 = new Patient("P1004", "nimal", "0723456788", "nimal@example.com", "kandy", 41, "Diabetes Mellitus");
        Patient p5 = new Patient("P1005", "kumar", "0750987666", "kumar@example.com", "puttalam", 52, "High Blood Pressure");
        patients.put(p1.getId(), p1); patients.put(p2.getId(), p2); patients.put(p3.getId(), p3); patients.put(p4.getId(), p4); patients.put(p5.getId(), p5);
        patientStack.push(p1); patientStack.push(p2); patientStack.push(p3); patientStack.push(p4); patientStack.push(p5);
        Doctor d1 = new Doctor("D101", "Dr. Neelika Malavige", "Cardiologist", Arrays.asList("9:00-10:00", "10:00-12:00", "15:00-16:00"), 1500.00);
        Doctor d2 = new Doctor("D102", "Dr. Vajira Dissanayake", "Immunology and Infectious Diseases", Arrays.asList("11:00-12:00", "13:00-14:00", "15:00-16:00"), 1000.00);
        Doctor d3 = new Doctor("D103", "Dr. Wijaya Godakumbura", "Pediatrician", Arrays.asList("8:00-9:00", "11:00-12:00", "14:00-15:00"), 3000.00);
        doctors.put(d1.getId(), d1); doctors.put(d2.getId(), d2); doctors.put(d3.getId(), d3);
        appointments.add(new Appointment("P1001", "D101", "9:00-10:00", calculatePriority(p1.getAge(), p1.getMedicalHistory())));
        appointments.add(new Appointment("P1002", "D103", "10:00-11:00", calculatePriority(p2.getAge(), p2.getMedicalHistory())));
        appointments.add(new Appointment("P1003", "D102", "11:00-12:00", calculatePriority(p3.getAge(), p3.getMedicalHistory())));
        appointments.add(new Appointment("P1004", "D101", "9:00-10:00", calculatePriority(p4.getAge(), p4.getMedicalHistory()), true));
        appointments.add(new Appointment("P1005", "D101", "10:00-11:00", calculatePriority(p5.getAge(), p5.getMedicalHistory()), true));
        System.out.println(centerText("Sample data initialized.", 70));
        printSeparator();
    }

    /**
     * Creates a sample undirected graph representing locations for route optimization.
     */
    private static Map<String, Map<String, Integer>> createSampleGraph() {
        Map<String, Map<String, Integer>> graph = new HashMap<>();
        Map<String, Integer> hospitalNeighbors = new HashMap<>();
        hospitalNeighbors.put("Patient_A_Loc", 10); hospitalNeighbors.put("Patient_B_Loc", 15); hospitalNeighbors.put("Patient_C_Loc", 20);
        graph.put("Hospital", hospitalNeighbors);
        Map<String, Integer> patientANeighbors = new HashMap<>();
        patientANeighbors.put("Hospital", 10); patientANeighbors.put("Patient_B_Loc", 5); patientANeighbors.put("Patient_D_Loc", 25);
        graph.put("Patient_A_Loc", patientANeighbors);
        Map<String, Integer> patientBNeighbors = new HashMap<>();
        patientBNeighbors.put("Hospital", 15); patientBNeighbors.put("Patient_A_Loc", 5); patientBNeighbors.put("Patient_C_Loc", 8);
        graph.put("Patient_B_Loc", patientBNeighbors);
        Map<String, Integer> patientCNeighbors = new HashMap<>();
        patientCNeighbors.put("Hospital", 20); patientCNeighbors.put("Patient_B_Loc", 8); patientCNeighbors.put("Patient_E_Loc", 12);
        graph.put("Patient_C_Loc", patientCNeighbors);
        Map<String, Integer> patientDNeighbors = new HashMap<>();
        patientDNeighbors.put("Patient_A_Loc", 25); patientDNeighbors.put("Patient_E_Loc", 7);
        graph.put("Patient_D_Loc", patientDNeighbors);
        Map<String, Integer> patientENeighbors = new HashMap<>();
        patientENeighbors.put("Patient_C_Loc", 12); patientENeighbors.put("Patient_D_Loc", 7);
        graph.put("Patient_E_Loc", patientENeighbors);
        return graph;
    }
}