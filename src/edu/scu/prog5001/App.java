package edu.scu.prog5001;

import edu.scu.prog5001.core.StudentProcessor;
import edu.scu.prog5001.model.Student;
import edu.scu.prog5001.io.FileReaderUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * PROG5001 – Assessment 2
 * Main entry + text menu (HD-ready)
 *
 * Enhancements:
 *  - Supports decimal marks (double) end-to-end
 *  - Threshold read as double
 *  - Load report: unit name, loaded count, invalid count + sample
 *  - Clean formatting for decimals
 */
public class App {

    private final Scanner in = new Scanner(System.in);
    private StudentProcessor processor;
    private List<Student> students = new ArrayList<>();
    private String loadedFilePath = "";

    public static void main(String[] args) {
        new App().run();
    }

    private void run() {
        println("=== Student Marks Toolkit (PROG5001 A2) ===");
        boolean keepGoing = true;
        while (keepGoing) {
            showMenu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> loadFile();
                case 2 -> showBelowThreshold();
                case 3 -> showTopFive();
                case 4 -> showBottomFive();
                case 5 -> printAllStudents();
                case 6 -> {
                    println("Goodbye!");
                    keepGoing = false;
                }
                default -> println("Invalid option. Try again.");
            }
        }
    }

    private void showMenu() {
        println("");
        println("1) Load students file");
        println("2) Filter: students with TOTAL < threshold");
        println("3) Show TOP 5 students");
        println("4) Show BOTTOM 5 students");
        println("5) Show ALL loaded students");
        println("6) Exit");
    }

    private void loadFile() {
        String path = readLine("Enter path to input file [default ./data/students_input.txt]: ").trim();
        if (path.isEmpty()) path = "./data/students_input.txt";

        File f = new File(path);
        if (!f.exists() || !f.isFile()) {
            println("! File not found: " + path);
            return;
        }

        try {
            processor = new StudentProcessor();
            FileReaderUtil.ReadResult rr = FileReaderUtil.loadStudentsWithReport(path);
            students = rr.students;
            loadedFilePath = path;

            if (rr.unitName != null && !rr.unitName.isBlank()) {
                println("Unit: " + rr.unitName);
            }
            println("Loaded " + students.size() + " record(s)"
                    + (rr.invalidCount > 0
                    ? (", skipped " + rr.invalidCount
                        + (rr.sampleInvalidLine != null ? " (e.g., " + rr.sampleInvalidLine + ")" : ""))
                    : "")
                    + " from: " + path);
        } catch (Exception e) {
            println("! Failed to read file: " + e.getMessage());
        }
    }

    private void showBelowThreshold() {
        if (!ensureLoaded()) return;

        double threshold = readDouble("Enter total-mark threshold (0–300): ");
        if (threshold < 0) threshold = 0.0;
        if (threshold > 300) threshold = 300.0; // 3 assessments assumed

        // NOTE: StudentProcessor.filterBelowThreshold now uses double (we'll update that file next)
        List<Student> filtered = processor.filterBelowThreshold(students, threshold);
        if (filtered.isEmpty()) {
            println("No students with TOTAL < " + fmt1(threshold) + ".");
            return;
        }
        println("Students with TOTAL < " + fmt1(threshold) + ":");
        printTableHeader();
        for (Student s : filtered) {
            printStudentRow(s);
        }
    }

    private void showTopFive() {
        if (!ensureLoaded()) return;

        List<Student> top = processor.topKByTotal(students, 5, /*descending=*/true);
        println("TOP 5 by TOTAL (high → low):");
        printTableHeader();
        for (Student s : top) {
            printStudentRow(s);
        }
    }

    private void showBottomFive() {
        if (!ensureLoaded()) return;

        List<Student> bottom = processor.topKByTotal(students, 5, /*descending=*/false);
        println("BOTTOM 5 by TOTAL (low → high):");
        printTableHeader();
        for (Student s : bottom) {
            printStudentRow(s);
        }
    }

    private void printAllStudents() {
        if (!ensureLoaded()) return;

        println("All loaded students" + (loadedFilePath.isEmpty() ? "" : " (from " + loadedFilePath + ")") + ":");
        printTableHeader();
        for (Student s : students) {
            printStudentRow(s);
        }
    }

    // ---- helpers ----

    private boolean ensureLoaded() {
        if (processor == null || students == null || students.isEmpty()) {
            println("! No students loaded yet. Use option 1 to load a file first.");
            return false;
        }
        return true;
    }

    private int readInt(String prompt) {
        while (true) {
            print(prompt);
            String line = in.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException nfe) {
                println("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            print(prompt);
            String line = in.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException nfe) {
                println("Please enter a valid number (e.g., 75 or 82.5).");
            }
        }
    }

    private void printTableHeader() {
        println(String.format("%-12s %-24s %8s %8s %8s %10s",
                "StudentID", "Name", "A1", "A2", "A3", "TOTAL"));
        println("-------------------------------------------------------------------------------");
    }

    private void printStudentRow(Student s) {
        println(String.format("%-12s %-24s %8s %8s %8s %10s",
                s.getStudentId(),
                truncate(s.getName(), 24),
                fmt1(s.getA1()), fmt1(s.getA2()), fmt1(s.getA3()),
                fmt1(s.getTotal())));
    }

    private String fmt1(double v) {
        // one decimal place looks clean for assessment marks
        return String.format("%.1f", v);
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        if (s.length() <= max) return s;
        return s.substring(0, max - 1) + "…";
    }

    private void print(String s) { System.out.print(s); }
    private void println(String s) { System.out.println(s); }

    private String readLine(String prompt) {
        print(prompt);
        return in.nextLine();
    }
}