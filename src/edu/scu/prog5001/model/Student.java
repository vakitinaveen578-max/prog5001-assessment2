package edu.scu.prog5001.model;

/**
 * Student entity for PROG5001 Assessment 2.
 *
 * HD-aligned notes:
 *  - Uses double for marks (A1/A2/A3) to support decimals from dataset.
 *  - Encapsulation: private fields + getters/setters; derived total recomputed on updates.
 *  - No I/O or sorting logic here (SRP); this class is a clean data model.
 */
public class Student {
    private String studentId;
    private String name;

    private double a1;
    private double a2;
    private double a3;

    private double total; // derived: a1 + a2 + a3

    public Student(String studentId, String name, double a1, double a2, double a3) {
        this.studentId = studentId;
        this.name = name;
        this.a1 = a1;
        this.a2 = a2;
        this.a3 = a3;
        computeTotal();
    }

    // --- Getters ---
    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public double getA1() { return a1; }
    public double getA2() { return a2; }
    public double getA3() { return a3; }
    public double getTotal() { return total; }

    // --- Setters (recompute total when marks change) ---
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setName(String name) { this.name = name; }

    public void setA1(double a1) { this.a1 = a1; computeTotal(); }
    public void setA2(double a2) { this.a2 = a2; computeTotal(); }
    public void setA3(double a3) { this.a3 = a3; computeTotal(); }

    private void computeTotal() {
        this.total = a1 + a2 + a3;
    }

    @Override
    public String toString() {
        // Format with one decimal place for readability in logs/debug
        return String.format("%s - %s : A1=%.1f A2=%.1f A3=%.1f TOTAL=%.1f",
                studentId, name, a1, a2, a3, total);
    }
}