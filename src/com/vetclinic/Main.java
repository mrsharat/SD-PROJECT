package com.vetclinic;

import com.vetclinic.config.DBConnection;
import com.vetclinic.service.ClinicService;
import com.vetclinic.util.InputUtil;

import java.util.Scanner;

/**
 * Entry point for the Veterinary Clinic Management System (Java + JDBC + MySQL).
 * Domain: Community and Services
 * Core Tables: owners, patients_pets, treatments
 */
public class Main {

    public static void main(String[] args) {
        printBanner();

        try (Scanner scanner = new Scanner(System.in)) {
            InputUtil input = new InputUtil(scanner);
            ClinicService service = new ClinicService(input);

            System.out.println("Checking database connection (" + DBConnection.getUrl() + ")...");
            if (DBConnection.testConnection()) {
                System.out.println("Connected to MySQL successfully!\n");
            } else {
                System.out.println("Could not connect to MySQL yet.");
                System.out.println("Tip: Check config/db.properties, ensure MySQL is running,");
                System.out.println("     run sql/schema.sql, and place mysql-connector-j-*.jar in lib/.\n");
            }

            while (true) {
                System.out.println("===========================================");
                System.out.println("   Veterinary Clinic Management System");
                System.out.println("===========================================");
                System.out.println("1. Manage Owners");
                System.out.println("2. Manage Patients / Pets");
                System.out.println("3. Manage Treatments");
                System.out.println("4. Reports & Clinic Summary");
                System.out.println("5. Test Database Connection");
                System.out.println("0. Exit");
                System.out.println("-------------------------------------------");

                int choice = input.readInt("Enter choice: ");
                switch (choice) {
                    case 1 -> service.manageOwners();
                    case 2 -> service.managePets();
                    case 3 -> service.manageTreatments();
                    case 4 -> service.showReports();
                    case 5 -> {
                        if (DBConnection.testConnection()) {
                            System.out.println("Database connection OK (" + DBConnection.getUsername() + " @ " + DBConnection.getUrl() + ").");
                        } else {
                            System.out.println("Database connection failed. Please verify MySQL and config/db.properties.");
                        }
                    }
                    case 0 -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option. Please choose between 0 and 5.");
                }
            }
        }
    }

    private static void printBanner() {
        System.out.println("*******************************************");
        System.out.println("*  VETERINARY CLINIC MANAGEMENT SYSTEM    *");
        System.out.println("*  Domain: Community and Services         *");
        System.out.println("*  Stack:  Java 21 | JDBC | MySQL         *");
        System.out.println("*******************************************\n");
    }
}
