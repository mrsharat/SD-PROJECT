package com.vetclinic.util;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Helper utility for validated console input.
 */
public class InputUtil {

    private final Scanner scanner;

    public InputUtil(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public String readRequiredString(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("  This field cannot be empty. Please try again.");
        }
    }

    public String readOptionalString(String prompt) {
        String value = readLine(prompt);
        return value.isEmpty() ? null : value;
    }

    public String readStringWithDefault(String prompt, String currentValue) {
        String display = (currentValue == null || currentValue.isEmpty()) ? "none" : currentValue;
        String value = readLine(prompt + " [" + display + "]: ");
        return value.isEmpty() ? currentValue : value;
    }

    public int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid whole number.");
            }
        }
    }

    public BigDecimal readOptionalBigDecimal(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input.isEmpty()) {
                return null;
            }
            try {
                BigDecimal value = new BigDecimal(input);
                if (value.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("  Value cannot be negative.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number (e.g., 12.50) or leave blank.");
            }
        }
    }

    public BigDecimal readBigDecimal(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                BigDecimal value = new BigDecimal(input);
                if (value.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("  Value cannot be negative.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid amount (e.g., 750.00).");
            }
        }
    }

    public BigDecimal readBigDecimalWithDefault(String prompt, BigDecimal currentValue) {
        while (true) {
            String display = currentValue == null ? "none" : currentValue.toPlainString();
            String input = readLine(prompt + " [" + display + "]: ");
            if (input.isEmpty()) {
                return currentValue;
            }
            try {
                BigDecimal value = new BigDecimal(input);
                if (value.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("  Value cannot be negative.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number or press Enter to keep current value.");
            }
        }
    }

    public Date readDate(String prompt) {
        while (true) {
            String input = readLine(prompt + " (YYYY-MM-DD): ");
            try {
                return Date.valueOf(LocalDate.parse(input));
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid date format. Please use YYYY-MM-DD (e.g., 2026-12-28).");
            }
        }
    }

    public Date readOptionalDate(String prompt) {
        while (true) {
            String input = readLine(prompt + " (YYYY-MM-DD, optional): ");
            if (input.isEmpty()) {
                return null;
            }
            try {
                return Date.valueOf(LocalDate.parse(input));
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid date format. Use YYYY-MM-DD or press Enter to skip.");
            }
        }
    }

    public Date readDateWithDefault(String prompt, Date currentValue) {
        while (true) {
            String display = currentValue == null ? "none" : currentValue.toString();
            String input = readLine(prompt + " [" + display + ", YYYY-MM-DD or '-' to clear]: ");
            if (input.isEmpty()) {
                return currentValue;
            }
            if (input.equals("-")) {
                return null;
            }
            try {
                return Date.valueOf(LocalDate.parse(input));
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid date format. Use YYYY-MM-DD, '-' to clear, or press Enter.");
            }
        }
    }

    public String readChoice(String prompt, String[] options, String defaultOption) {
        StringBuilder sb = new StringBuilder(prompt).append(" (");
        for (int i = 0; i < options.length; i++) {
            if (i > 0) {
                sb.append(" / ");
            }
            sb.append(options[i]);
        }
        sb.append(") [").append(defaultOption).append("]: ");

        while (true) {
            String input = readLine(sb.toString());
            if (input.isEmpty()) {
                return defaultOption;
            }
            for (String option : options) {
                if (option.equalsIgnoreCase(input)) {
                    return option;
                }
            }
            System.out.println("  Invalid choice. Please enter one of the listed options.");
        }
    }

    public boolean confirm(String prompt) {
        String input = readLine(prompt + " (y/n): ");
        return input.equalsIgnoreCase("y") || input.equalsIgnoreCase("yes");
    }

    public static String truncate(String text, int maxLen) {
        if (text == null) {
            return "-";
        }
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, Math.max(0, maxLen - 3)) + "...";
    }
}
