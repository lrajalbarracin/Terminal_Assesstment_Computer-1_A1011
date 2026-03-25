import java.io.*;
import java.util.*;




    static final double HOURLY_RATE = 150.0;
    static final double EXPECTED_HOURS = 8.0;

     void main() {

         String filePath = "employee_ids.txt";
        List<String[]> employees = loadEmployees(filePath);

        if (employees.isEmpty()) {
            System.out.println("No employee data found. Check your file path!");
            return;
        }

        boolean allPass = true;

        for (String[] emp : employees) {
            try {
                String name = emp[1] + " " + emp[2];
                double timeIn = Double.parseDouble(emp[3]);
                double timeOut = Double.parseDouble(emp[4]);
                double breakTime = Double.parseDouble(emp[5]);

                boolean passed = processEmployee(name, timeIn, timeOut, breakTime);
                if (!passed) allPass = false;
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                System.out.println("Error processing a row in the text file. Check formatting.");
                allPass = false;
            }
        }

        System.out.println("\n===============================");
        if (allPass) {
            System.out.println("All employees processed successfully.");
        } else {
            System.out.println("Some employees failed validation.");
        }
    }

    public static List<String[]> loadEmployees(String filePath) {
        List<String[]> employees = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println("File not found at: " + file.getAbsolutePath());
            return employees;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {
                if (firstLine) { // Skips CSV/Text header
                    firstLine = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;

                String[] parts = line.trim().split("\\s+");
                if (parts.length >= 6) {
                    employees.add(parts);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
        return employees;
    }

    public static boolean processEmployee(String name, double timeIn, double timeOut, double breakTime) {
        if (timeOut < timeIn) {
            System.out.println("Invalid time data for " + name);
            return false;
        }

        double totalHours = (timeOut - timeIn) - breakTime;
        double overtime = Math.max(0, totalHours - EXPECTED_HOURS);
        double regularHours = Math.min(totalHours, EXPECTED_HOURS);

        double grossSalary = (regularHours * HOURLY_RATE) + (overtime * HOURLY_RATE * 1.25);

        double sss = grossSalary * 0.045;
        double philHealth = grossSalary * 0.02;
        double pagIbig = Math.min(grossSalary * 0.02, 100);

        double taxableIncome = grossSalary - (sss + philHealth + pagIbig);
        double tax = computeTax(taxableIncome);
        double netSalary = taxableIncome - tax;

        printEmployee(name, totalHours, grossSalary, sss, philHealth, pagIbig, tax, netSalary);
        return netSalary >= 0;
    }

    public static double computeTax(double income) {
        if (income <= 20833) return 0;
        else if (income <= 33333) return (income - 20833) * 0.15;
        else if (income <= 66667) return 1875 + (income - 33333) * 0.20;
        else if (income <= 166667) return 8541.67 + (income - 66667) * 0.25;
        else if (income <= 666667) return 33541.67 + (income - 166667) * 0.30;
        else return 183541.67 + (income - 66667) * 0.35;
    }

    public static void printEmployee(String name, double hours, double gross, double sss,
                                     double philHealth, double pagIbig, double tax, double net) {
        System.out.println("\n-------------------------------");
        System.out.println("Employee: " + name);
        System.out.printf("Hours: %.2f | Gross: PHP %.2f\n", hours, gross);
        System.out.printf("Deductions: SSS: %.2f, PhilHealth: %.2f, Pag-IBIG: %.2f\n", sss, philHealth, pagIbig);
        System.out.printf("Tax: PHP %.2f | Net Salary: PHP %.2f\n", tax, net);
    }
