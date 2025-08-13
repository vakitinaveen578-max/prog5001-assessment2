package edu.scu.prog5001.core;

import edu.scu.prog5001.model.Student;

import java.util.List;

/**
 * Custom sorter for Student objects using Bubble Sort.
 *
 * HD-ready improvements:
 *  - Manual algorithm (no Collections.sort / Stream API) to align with fundamentals.
 *  - Supports ascending or descending order.
 *  - Null-safe checks; avoids modifying null lists.
 */
public class Sorter {

    /**
     * Sorts a list of students by their total mark.
     *
     * @param students   list to sort (modified in place)
     * @param descending true for high→low, false for low→high
     */
    public void bubbleSortByTotal(List<Student> students, boolean descending) {
        if (students == null || students.size() < 2) {
            return; // nothing to sort
        }

        int n = students.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                Student s1 = students.get(j);
                Student s2 = students.get(j + 1);

                if (needsSwap(s1, s2, descending)) {
                    students.set(j, s2);
                    students.set(j + 1, s1);
                }
            }
        }
    }

    /**
     * Determines if two students should be swapped based on order.
     */
    private boolean needsSwap(Student s1, Student s2, boolean descending) {
        if (s1 == null || s2 == null) {
            return false; // skip nulls
        }
        if (descending) {
            return s1.getTotal() < s2.getTotal();
        } else {
            return s1.getTotal() > s2.getTotal();
        }
    }
}