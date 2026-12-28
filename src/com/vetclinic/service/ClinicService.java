package com.vetclinic.service;

import com.vetclinic.dao.OwnerDAO;
import com.vetclinic.dao.PetDAO;
import com.vetclinic.dao.TreatmentDAO;
import com.vetclinic.model.Owner;
import com.vetclinic.model.Pet;
import com.vetclinic.model.Treatment;
import com.vetclinic.util.InputUtil;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Interactive console workflows for Owners, Patients/Pets, Treatments, and Reports.
 */
public class ClinicService {

    private static final String[] GENDER_OPTIONS = {"Male", "Female", "Unknown"};
    private static final String[] STATUS_OPTIONS = {"Scheduled", "In Progress", "Completed", "Cancelled"};

    private final OwnerDAO ownerDAO = new OwnerDAO();
    private final PetDAO petDAO = new PetDAO();
    private final TreatmentDAO treatmentDAO = new TreatmentDAO();
    private final InputUtil input;

    public ClinicService(InputUtil input) {
        this.input = input;
    }

    // ==================== OWNERS ====================

    public void manageOwners() {
        while (true) {
            System.out.println("\n--- Manage Owners ---");
            System.out.println("1. Add Owner");
            System.out.println("2. View All Owners");
            System.out.println("3. Search Owners");
            System.out.println("4. Update Owner");
            System.out.println("5. Delete Owner");
            System.out.println("0. Back to Main Menu");

            int choice = input.readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1 -> addOwner();
                    case 2 -> printOwners(ownerDAO.getAllOwners());
                    case 3 -> searchOwners();
                    case 4 -> updateOwner();
                    case 5 -> deleteOwner();
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (SQLException e) {
                printSqlError("Owner operation failed", e);
            }
        }
    }

    private void addOwner() throws SQLException {
        System.out.println("\n[Add New Owner]");
        String name = input.readRequiredString("Full Name: ");
        String phone = input.readRequiredString("Phone: ");
        String email = input.readOptionalString("Email (optional): ");
        String address = input.readOptionalString("Address (optional): ");

        Owner owner = new Owner(name, phone, email, address);
        int id = ownerDAO.addOwner(owner);
        System.out.println("Owner added successfully with ID: " + id);
    }

    private void searchOwners() throws SQLException {
        String keyword = input.readRequiredString("Search keyword (name, phone, or email): ");
        printOwners(ownerDAO.searchOwners(keyword));
    }

    private void updateOwner() throws SQLException {
        int id = input.readInt("Enter Owner ID to update: ");
        Owner owner = ownerDAO.getOwnerById(id);
        if (owner == null) {
            System.out.println("No owner found with ID: " + id);
            return;
        }
        System.out.println("Press Enter to keep the current value.");
        owner.setFullName(input.readStringWithDefault("Full Name", owner.getFullName()));
        owner.setPhone(input.readStringWithDefault("Phone", owner.getPhone()));
        owner.setEmail(input.readStringWithDefault("Email", owner.getEmail()));
        owner.setAddress(input.readStringWithDefault("Address", owner.getAddress()));

        if (ownerDAO.updateOwner(owner)) {
            System.out.println("Owner updated successfully.");
        } else {
            System.out.println("Owner update failed.");
        }
    }

    private void deleteOwner() throws SQLException {
        int id = input.readInt("Enter Owner ID to delete: ");
        Owner owner = ownerDAO.getOwnerById(id);
        if (owner == null) {
            System.out.println("No owner found with ID: " + id);
            return;
        }
        System.out.println("Selected: " + owner.getFullName() + " (" + owner.getPhone() + ")");
        if (input.confirm("WARNING: Deleting this owner also deletes their pets & treatments. Continue?")) {
            if (ownerDAO.deleteOwner(id)) {
                System.out.println("Owner deleted successfully.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void printOwners(List<Owner> owners) {
        if (owners.isEmpty()) {
            System.out.println("No owners found.");
            return;
        }
        String line = "+------+----------------------+--------------+--------------------------+--------------------------+";
        System.out.println(line);
        System.out.printf("| %-4s | %-20s | %-12s | %-24s | %-24s |%n",
                "ID", "Full Name", "Phone", "Email", "Address");
        System.out.println(line);
        for (Owner o : owners) {
            System.out.printf("| %-4d | %-20s | %-12s | %-24s | %-24s |%n",
                    o.getOwnerId(),
                    InputUtil.truncate(o.getFullName(), 20),
                    InputUtil.truncate(o.getPhone(), 12),
                    InputUtil.truncate(o.getEmail(), 24),
                    InputUtil.truncate(o.getAddress(), 24));
        }
        System.out.println(line);
        System.out.println("Total: " + owners.size());
    }

    // ==================== PATIENTS / PETS ====================

    public void managePets() {
        while (true) {
            System.out.println("\n--- Manage Patients / Pets ---");
            System.out.println("1. Register New Pet");
            System.out.println("2. View All Pets");
            System.out.println("3. View Pets by Owner");
            System.out.println("4. Search Pets");
            System.out.println("5. Update Pet");
            System.out.println("6. Delete Pet");
            System.out.println("0. Back to Main Menu");

            int choice = input.readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1 -> addPet();
                    case 2 -> printPets(petDAO.getAllPets());
                    case 3 -> viewPetsByOwner();
                    case 4 -> searchPets();
                    case 5 -> updatePet();
                    case 6 -> deletePet();
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (SQLException e) {
                printSqlError("Pet operation failed", e);
            }
        }
    }

    private void addPet() throws SQLException {
        System.out.println("\n[Register New Pet]");
        List<Owner> owners = ownerDAO.getAllOwners();
        if (owners.isEmpty()) {
            System.out.println("No owners exist yet. Please add an owner first.");
            return;
        }
        printOwners(owners);

        int ownerId = input.readInt("Owner ID: ");
        if (ownerDAO.getOwnerById(ownerId) == null) {
            System.out.println("Owner ID " + ownerId + " not found.");
            return;
        }

        String petName = input.readRequiredString("Pet Name: ");
        String species = input.readRequiredString("Species (e.g., Dog, Cat, Bird, Rabbit): ");
        String breed = input.readOptionalString("Breed (optional): ");
        String gender = input.readChoice("Gender", GENDER_OPTIONS, "Unknown");
        Date dob = input.readOptionalDate("Date of Birth");
        BigDecimal weight = input.readOptionalBigDecimal("Weight in kg (optional): ");
        String notes = input.readOptionalString("Medical Notes (optional): ");

        Pet pet = new Pet(ownerId, petName, species, breed, gender, dob, weight, notes);
        int id = petDAO.addPet(pet);
        System.out.println("Pet registered successfully with ID: " + id);
    }

    private void viewPetsByOwner() throws SQLException {
        int ownerId = input.readInt("Enter Owner ID: ");
        Owner owner = ownerDAO.getOwnerById(ownerId);
        if (owner == null) {
            System.out.println("No owner found with ID: " + ownerId);
            return;
        }
        System.out.println("Pets owned by " + owner.getFullName() + ":");
        printPets(petDAO.getPetsByOwner(ownerId));
    }

    private void searchPets() throws SQLException {
        String keyword = input.readRequiredString("Search keyword (pet name, species, breed, or owner): ");
        printPets(petDAO.searchPets(keyword));
    }

    private void updatePet() throws SQLException {
        int petId = input.readInt("Enter Pet ID to update: ");
        Pet pet = petDAO.getPetById(petId);
        if (pet == null) {
            System.out.println("No pet found with ID: " + petId);
            return;
        }

        System.out.println("Press Enter to keep the current value.");
        String ownerInput = input.readLine("Owner ID [" + pet.getOwnerId() + "]: ");
        if (!ownerInput.isEmpty()) {
            try {
                int newOwnerId = Integer.parseInt(ownerInput);
                if (ownerDAO.getOwnerById(newOwnerId) == null) {
                    System.out.println("Owner ID " + newOwnerId + " does not exist. Update cancelled.");
                    return;
                }
                pet.setOwnerId(newOwnerId);
            } catch (NumberFormatException e) {
                System.out.println("Invalid Owner ID. Update cancelled.");
                return;
            }
        }

        pet.setPetName(input.readStringWithDefault("Pet Name", pet.getPetName()));
        pet.setSpecies(input.readStringWithDefault("Species", pet.getSpecies()));
        pet.setBreed(input.readStringWithDefault("Breed", pet.getBreed()));
        pet.setGender(input.readChoice("Gender", GENDER_OPTIONS, pet.getGender()));
        pet.setDateOfBirth(input.readDateWithDefault("Date of Birth", pet.getDateOfBirth()));
        pet.setWeightKg(input.readBigDecimalWithDefault("Weight (kg)", pet.getWeightKg()));
        pet.setMedicalNotes(input.readStringWithDefault("Medical Notes", pet.getMedicalNotes()));

        if (petDAO.updatePet(pet)) {
            System.out.println("Pet updated successfully.");
        } else {
            System.out.println("Pet update failed.");
        }
    }

    private void deletePet() throws SQLException {
        int petId = input.readInt("Enter Pet ID to delete: ");
        Pet pet = petDAO.getPetById(petId);
        if (pet == null) {
            System.out.println("No pet found with ID: " + petId);
            return;
        }
        System.out.println("Selected: " + pet.getPetName() + " (" + pet.getSpecies() + ", Owner: " + pet.getOwnerName() + ")");
        if (input.confirm("WARNING: Deleting this pet also deletes its treatments. Continue?")) {
            if (petDAO.deletePet(petId)) {
                System.out.println("Pet deleted successfully.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void printPets(List<Pet> pets) {
        if (pets.isEmpty()) {
            System.out.println("No pets found.");
            return;
        }
        String line = "+------+----------------+----------+------------------+---------+------------+--------+------------------+";
        System.out.println(line);
        System.out.printf("| %-4s | %-14s | %-8s | %-16s | %-7s | %-10s | %-6s | %-16s |%n",
                "ID", "Pet Name", "Species", "Breed", "Gender", "DOB", "Wt(kg)", "Owner");
        System.out.println(line);
        for (Pet p : pets) {
            String dobStr = p.getDateOfBirth() == null ? "-" : p.getDateOfBirth().toString();
            String wtStr = p.getWeightKg() == null ? "-" : p.getWeightKg().toPlainString();
            System.out.printf("| %-4d | %-14s | %-8s | %-16s | %-7s | %-10s | %-6s | %-16s |%n",
                    p.getPetId(),
                    InputUtil.truncate(p.getPetName(), 14),
                    InputUtil.truncate(p.getSpecies(), 8),
                    InputUtil.truncate(p.getBreed(), 16),
                    InputUtil.truncate(p.getGender(), 7),
                    dobStr,
                    wtStr,
                    InputUtil.truncate(p.getOwnerName(), 16));
        }
        System.out.println(line);
        System.out.println("Total: " + pets.size());
    }

    // ==================== TREATMENTS ====================

    public void manageTreatments() {
        while (true) {
            System.out.println("\n--- Manage Treatments ---");
            System.out.println("1. Record New Treatment");
            System.out.println("2. View All Treatments");
            System.out.println("3. View Treatments by Pet");
            System.out.println("4. View Treatments by Status");
            System.out.println("5. Update Treatment Details");
            System.out.println("6. Update Treatment Status Only");
            System.out.println("7. Delete Treatment");
            System.out.println("0. Back to Main Menu");

            int choice = input.readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1 -> addTreatment();
                    case 2 -> printTreatments(treatmentDAO.getAllTreatments());
                    case 3 -> viewTreatmentsByPet();
                    case 4 -> viewTreatmentsByStatus();
                    case 5 -> updateTreatment();
                    case 6 -> updateTreatmentStatus();
                    case 7 -> deleteTreatment();
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (SQLException e) {
                printSqlError("Treatment operation failed", e);
            }
        }
    }

    private void addTreatment() throws SQLException {
        System.out.println("\n[Record New Treatment]");
        List<Pet> pets = petDAO.getAllPets();
        if (pets.isEmpty()) {
            System.out.println("No pets registered yet. Please register a pet first.");
            return;
        }
        printPets(pets);

        int petId = input.readInt("Pet ID: ");
        if (petDAO.getPetById(petId) == null) {
            System.out.println("Pet ID " + petId + " not found.");
            return;
        }

        Date date = input.readDateWithDefault("Treatment Date", Date.valueOf(LocalDate.now()));
        if (date == null) {
            date = Date.valueOf(LocalDate.now());
        }
        String vetName = input.readRequiredString("Veterinarian Name: ");
        String diagnosis = input.readRequiredString("Diagnosis: ");
        String description = input.readOptionalString("Treatment Description (optional): ");
        String medication = input.readOptionalString("Medication (optional): ");
        BigDecimal cost = input.readBigDecimal("Cost: ");
        Date followUp = input.readOptionalDate("Follow-up Date");
        String status = input.readChoice("Status", STATUS_OPTIONS, "Scheduled");

        Treatment treatment = new Treatment(petId, date, vetName, diagnosis, description, medication, cost, followUp, status);
        int id = treatmentDAO.addTreatment(treatment);
        System.out.println("Treatment recorded successfully with ID: " + id);
    }

    private void viewTreatmentsByPet() throws SQLException {
        int petId = input.readInt("Enter Pet ID: ");
        Pet pet = petDAO.getPetById(petId);
        if (pet == null) {
            System.out.println("No pet found with ID: " + petId);
            return;
        }
        System.out.println("Medical History for " + pet.getPetName() + " (Owner: " + pet.getOwnerName() + "):");
        printTreatments(treatmentDAO.getTreatmentsByPet(petId));
    }

    private void viewTreatmentsByStatus() throws SQLException {
        String status = input.readChoice("Filter Status", STATUS_OPTIONS, "Scheduled");
        printTreatments(treatmentDAO.getTreatmentsByStatus(status));
    }

    private void updateTreatment() throws SQLException {
        int id = input.readInt("Enter Treatment ID to update: ");
        Treatment t = treatmentDAO.getTreatmentById(id);
        if (t == null) {
            System.out.println("No treatment found with ID: " + id);
            return;
        }

        System.out.println("Press Enter to keep the current value.");
        Date newDate = input.readDateWithDefault("Treatment Date", t.getTreatmentDate());
        if (newDate != null) {
            t.setTreatmentDate(newDate);
        }
        t.setVetName(input.readStringWithDefault("Veterinarian", t.getVetName()));
        t.setDiagnosis(input.readStringWithDefault("Diagnosis", t.getDiagnosis()));
        t.setTreatmentDescription(input.readStringWithDefault("Description", t.getTreatmentDescription()));
        t.setMedication(input.readStringWithDefault("Medication", t.getMedication()));
        t.setCost(input.readBigDecimalWithDefault("Cost", t.getCost()));
        t.setFollowUpDate(input.readDateWithDefault("Follow-up Date", t.getFollowUpDate()));
        t.setStatus(input.readChoice("Status", STATUS_OPTIONS, t.getStatus()));

        if (treatmentDAO.updateTreatment(t)) {
            System.out.println("Treatment updated successfully.");
        } else {
            System.out.println("Treatment update failed.");
        }
    }

    private void updateTreatmentStatus() throws SQLException {
        int id = input.readInt("Enter Treatment ID: ");
        Treatment t = treatmentDAO.getTreatmentById(id);
        if (t == null) {
            System.out.println("No treatment found with ID: " + id);
            return;
        }
        System.out.println("Current status for Treatment #" + id + " (" + t.getPetName() + "): " + t.getStatus());
        String newStatus = input.readChoice("New Status", STATUS_OPTIONS, t.getStatus());
        if (treatmentDAO.updateStatus(id, newStatus)) {
            System.out.println("Status updated to: " + newStatus);
        }
    }

    private void deleteTreatment() throws SQLException {
        int id = input.readInt("Enter Treatment ID to delete: ");
        Treatment t = treatmentDAO.getTreatmentById(id);
        if (t == null) {
            System.out.println("No treatment found with ID: " + id);
            return;
        }
        System.out.println("Selected: #" + t.getTreatmentId() + " | " + t.getPetName() + " | " + t.getDiagnosis());
        if (input.confirm("Delete this treatment record?")) {
            if (treatmentDAO.deleteTreatment(id)) {
                System.out.println("Treatment deleted successfully.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void printTreatments(List<Treatment> treatments) {
        if (treatments.isEmpty()) {
            System.out.println("No treatments found.");
            return;
        }
        String line = "+------+------------+------------+----------------+------------------+--------------------+----------+------------+-------------+";
        System.out.println(line);
        System.out.printf("| %-4s | %-10s | %-10s | %-14s | %-16s | %-18s | %-8s | %-10s | %-11s |%n",
                "ID", "Date", "Pet", "Owner", "Vet", "Diagnosis", "Cost", "Follow-up", "Status");
        System.out.println(line);
        for (Treatment t : treatments) {
            String followUp = t.getFollowUpDate() == null ? "-" : t.getFollowUpDate().toString();
            String cost = t.getCost() == null ? "0.00" : String.format("%.2f", t.getCost());
            System.out.printf("| %-4d | %-10s | %-10s | %-14s | %-16s | %-18s | %-8s | %-10s | %-11s |%n",
                    t.getTreatmentId(),
                    t.getTreatmentDate(),
                    InputUtil.truncate(t.getPetName(), 10),
                    InputUtil.truncate(t.getOwnerName(), 14),
                    InputUtil.truncate(t.getVetName(), 16),
                    InputUtil.truncate(t.getDiagnosis(), 18),
                    cost,
                    followUp,
                    InputUtil.truncate(t.getStatus(), 11));
        }
        System.out.println(line);
        System.out.println("Total: " + treatments.size());
    }

    // ==================== REPORTS ====================

    public void showReports() {
        while (true) {
            System.out.println("\n--- Reports & Clinic Summary ---");
            System.out.println("1. Overall Clinic Statistics");
            System.out.println("2. Upcoming Follow-ups");
            System.out.println("3. Pet Medical History");
            System.out.println("0. Back to Main Menu");

            int choice = input.readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1 -> printClinicStats();
                    case 2 -> {
                        System.out.println("\n[Upcoming Follow-ups]");
                        printTreatments(treatmentDAO.getUpcomingFollowUps());
                    }
                    case 3 -> viewTreatmentsByPet();
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (SQLException e) {
                printSqlError("Report failed", e);
            }
        }
    }

    private void printClinicStats() throws SQLException {
        System.out.println("\n=== Clinic Summary ===");
        System.out.println("Total Owners           : " + ownerDAO.countOwners());
        System.out.println("Total Patients (Pets)  : " + petDAO.countPets());
        System.out.println("Total Treatments       : " + treatmentDAO.countTreatments());
        System.out.printf("Completed Revenue      : %.2f%n", treatmentDAO.getTotalRevenueCompleted());

        Map<String, Object[]> summary = treatmentDAO.getSummaryByStatus();
        if (!summary.isEmpty()) {
            System.out.println("\nTreatments by Status:");
            System.out.println("+---------------+-------+--------------+");
            System.out.printf("| %-13s | %-5s | %-12s |%n", "Status", "Count", "Total Cost");
            System.out.println("+---------------+-------+--------------+");
            for (Map.Entry<String, Object[]> entry : summary.entrySet()) {
                int count = (int) entry.getValue()[0];
                BigDecimal total = (BigDecimal) entry.getValue()[1];
                System.out.printf("| %-13s | %-5d | %12.2f |%n", entry.getKey(), count, total);
            }
            System.out.println("+---------------+-------+--------------+");
        }
    }

    private void printSqlError(String context, SQLException e) {
        System.err.println("[Error] " + context + ": " + e.getMessage());
    }
}
