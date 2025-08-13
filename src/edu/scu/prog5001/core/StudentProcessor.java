package edu.scu.prog5001.core;

import edu.scu.prog5001.model.Student;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Processes Student lists: filtering, sorting, ranking.
 *
 * HD-ready improvements:
 *  - Supports double thresholds for marks.
 *  - Manual sorting (no Stream API) to match early-semester teaching scope.
 *  - topKByTotal() reusable for both top and bottom N.
 *  - Null-safe; returns new lists (does not mutate originals).
 */
public class StudentProcessor {

    /**
     * Filters students whose total mark is below the given threshold.
     *
     * @param allStudents List of Student
     * @param threshold   TOTAL mark threshold (double)
     * @return new list with filtered students
     */
    public List<Student> filterBelowThreshold(List<Student> allStudents, double threshold) {
        List<Student> result = new ArrayList<>();
        if (allStudents == null) return result;

        for (Student s : allStudents) {
            if (s != null && s.getTotal() < threshold) {
                result.add(s);
            }
        }
        return result;
    }

    /**
     * Sorts students by total mark.
     *
     * @param allStudents List of Student
     * @param descending  true for high→low, false for low→high
     * @return new sorted list
     */
    public List<Student> sortByTotal(List<Student> allStudents, boolean descending) {
        List<Student> copy = new ArrayList<>();
        if (allStudents != null) copy.addAll(allStudents);

        // Manual Comparator to avoid advanced APIs
        Collections.sort(copy, new Comparator<Student>() {
            @Override
            public int compare(Student s1, Student s2) {
                double diff = s1.getTotal() - s2.getTotal();
                if (diff == 0) return 0;
                return diff > 0 ? 1 : -1;
            }
        });

        if (descending) {
            Collections.reverse(copy);
        }
        return copy;
    }

    /**
     * Returns top K students by total mark.
     *
     * @param allStudents List of Student
     * @param k           number of students to return
     * @param descending  true for top K (high→low), false for bottom K (low→high)
     * @return new list of size ≤ k
     */
    public List<Student> topKByTotal(List<Student> allStudents, int k, boolean descending) {
        if (k <= 0) return new ArrayList<>();
        List<Student> sorted = sortByTotal(allStudents, descending);
        List<Student> result = new ArrayList<>();

        for (int i = 0; i < sorted.size() && i < k; i++) {
            result.add(sorted.get(i));
        }
        return result;
    }
}