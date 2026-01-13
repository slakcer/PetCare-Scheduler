package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PetCareScheduler {

    private static final List<Pet> petList = new ArrayList<>();
    private static final List<Appointment> appointmentList = new ArrayList<>();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadExistingData();

        boolean running = true;
        System.out.println("--- Welcome to PetCare Scheduler ---");

        while (running) {
            displayMenu();
            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1": registerPet(); break;
                    case "2": scheduleAppointment(); break;
                    case "3": storeData(); break;
                    case "4": displayRecords(); break;
                    case "5": generateReports(); break;
                    case "6":
                        running = false;
                        System.out.println("Exiting system. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please select 1-6.");
                }
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    private static void displayMenu() {
        System.out.println("\nMain Menu:");
        System.out.println("1. Register Pet");
        System.out.println("2. Schedule Appointment");
        System.out.println("3. Store Data (Save)");
        System.out.println("4. Display Records");
        System.out.println("5. Generate Reports");
        System.out.println("6. Exit");
        System.out.print("Select an option: ");
    }

    private static void registerPet() {
        try {
            System.out.print("Enter Unique Pet ID (Number): ");
            Long id = Long.parseLong(scanner.nextLine());
            System.out.print("Enter Pet Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Species/Breed: ");
            String species = scanner.nextLine();
            System.out.print("Enter Age: ");
            int age = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter Owner Name: ");
            String owner = scanner.nextLine();
            System.out.print("Enter Contact Info: ");
            String contact = scanner.nextLine();

            Pet newPet = new Pet(id, name, species, age, owner, contact, LocalDate.now());
            petList.add(newPet);
            System.out.println("Pet registered successfully!");
        } catch (NumberFormatException e) {
            System.out.println("Error: Pet ID and Age must be numeric values.");
        }
    }

    private static void scheduleAppointment() {
        try {
            System.out.print("Enter Pet ID (Number): ");
            Long id = Long.parseLong(scanner.nextLine());

            Pet pet = petList.stream()
                    .filter(p -> p.getPetId().equals(id))
                    .findFirst()
                    .orElse(null);

            if (pet == null) {
                System.out.println("Error: Pet ID not found.");
                return;
            }

            // Validate Appointment Type
            System.out.print("Type (Vet Visit, Vaccination, Grooming): ");
            String type = scanner.nextLine();
            if (!type.equalsIgnoreCase("Vet Visit") &&
                    !type.equalsIgnoreCase("Vaccination") &&
                    !type.equalsIgnoreCase("Grooming")) {
                System.out.println("Error: Invalid appointment type.");
                return;
            }

            System.out.print("Enter Date (yyyy-MM-dd HH:mm): ");
            String dateInput = scanner.nextLine();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            LocalDateTime appointmentDate = LocalDateTime.parse(dateInput, formatter);

            if (appointmentDate.isBefore(LocalDateTime.now())) {
                System.out.println("Error: Appointment must be in the future.");
                return;
            }

            System.out.print("Enter notes: ");
            String notes = scanner.nextLine();

            Appointment newAppt = new Appointment(type, appointmentDate, notes);
            pet.addAppointment(newAppt);
            appointmentList.add(newAppt);
            System.out.println("Appointment scheduled successfully!");

        } catch (DateTimeParseException e) {
            System.out.println("Error: Invalid date format. Please use yyyy-MM-dd HH:mm");
        } catch (NumberFormatException e) {
            System.out.println("Error: Numerical input required for ID.");
        }
    }

    private static void storeData() {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter("pet_data.txt"))) {
            for (Pet pet : petList) {
                writer.println("PET:" + pet.getPetId() + "," + pet.getName() + "," + pet.getSpecies() + ","
                        + pet.getAge() + "," + pet.getOwnerName() + "," + pet.getContactInfo() + "," + pet.getRegistrationDate());
                for (Appointment a : pet.getAppointments()) {
                    writer.println("APP:" + pet.getPetId() + "," + a.getAppointmentType() + "," + a.getDateAndTime() + "," + a.getNotes());
                }
            }
            System.out.println("Data successfully written to pet_data.txt");
        } catch (java.io.IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private static void displayRecords() {
        System.out.println("\n--- Display Records ---");
        System.out.println("a. View All Registered Pets");
        System.out.println("b. View Appointments for a Specific Pet");
        System.out.println("c. View All Upcoming Appointments");
        System.out.print("Choice: ");
        String subChoice = scanner.nextLine().toLowerCase();

        switch (subChoice) {
            case "a":
                petList.forEach(System.out::println);
                break;
            case "b":
                System.out.print("Enter Pet ID: ");
                Long id = Long.parseLong(scanner.nextLine());
                petList.stream()
                        .filter(p -> p.getPetId().equals(id))
                        .findFirst()
                        .ifPresentOrElse(
                                p -> p.getAppointments().forEach(System.out::println),
                                () -> System.out.println("Pet not found.")
                        );
                break;
            case "c":
                appointmentList.stream()
                        .filter(a -> a.getDateAndTime().isAfter(LocalDateTime.now()))
                        .forEach(System.out::println);
                break;
        }
    }

    private static void generateReports() {
        System.out.println("\n--- Priority Reports ---");

        // 1. Upcoming in the next week
        LocalDateTime nextWeek = LocalDateTime.now().plusWeeks(1);
        System.out.println("\n[Pets with Appointments in Next 7 Days]");
        petList.stream()
                .filter(p -> p.getAppointments().stream()
                        .anyMatch(a -> a.getDateAndTime().isAfter(LocalDateTime.now()) &&
                                a.getDateAndTime().isBefore(nextWeek)))
                .forEach(p -> System.out.println(p.getName() + " (Owner: " + p.getOwnerName() + ")"));

        // 2. Overdue for Vet Visit (No visit in last 6 months)
        LocalDateTime sixMonthsAgo = LocalDateTime.now().minusMonths(6);
        System.out.println("\n[Pets Overdue for Vet Visit (> 6 Months)]");
        petList.stream()
                .filter(p -> p.getAppointments().stream()
                        .noneMatch(a -> a.getAppointmentType().equalsIgnoreCase("Vet Visit") &&
                                a.getDateAndTime().isAfter(sixMonthsAgo)))
                .forEach(p -> System.out.println(p.getName() + " - Action Required"));
    }

    private static void loadExistingData() {
        java.io.File file = new java.io.File("pet_data.txt");
        if (!file.exists()) {
            System.out.println("No existing data found. Starting fresh.");
            return;
        }

        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":", 2);
                String type = parts[0];
                String[] data = parts[1].split(",");
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");


                if (type.equals("PET")) {
                    Pet pet = new Pet(Long.parseLong(data[0]), data[1], data[2], Integer.parseInt(data[3]), data[4], data[5],
                            LocalDate.parse(data[6], formatter));
                    petList.add(pet);
                } else if (type.equals("APP")) {
                    Long petId = Long.parseLong(data[0]);
                    String apptType = data[1];
                    LocalDateTime dateTime = LocalDateTime.parse(data[2]);
                    String notes = data[3];

                    Appointment appt = new Appointment(apptType, dateTime, notes);
                    appointmentList.add(appt);

                    // Link appointment to the specific pet
                    petList.stream()
                            .filter(p -> p.getPetId().equals(petId))
                            .findFirst()
                            .ifPresent(p -> p.addAppointment(appt));
                }
            }
            System.out.println("Existing records loaded successfully.");
        } catch (Exception e) {
            System.out.println("Notice: Could not fully load existing data (" + e.getMessage() + ").");
        }
    }
}
