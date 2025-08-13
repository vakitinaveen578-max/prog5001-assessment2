package edu.scu.prog5001.io;

import edu.scu.prog5001.model.Student;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Robust file reader for PROG5001 A2.
 *
 * HD alignment:
 *  - Accepts commas, tabs, or spaces as separators (TXT file, CSV-like friendly).
 *  - Ignores comment/blank lines (#, //, ;, --).
 *  - First non-comment line that IS NOT a student record is treated as the unit name.
 *  - Supports decimal marks (double), validates 0..100 inclusive.
 *  - Returns a ReadResult with counts and a sample invalid line for reporting.
 *
 * Expected student record format (flexible):
 *   StudentID  <Name possibly with spaces>  A1  A2  A3
 * Examples:
 *   23851391, Aanchal Karki, 27, 18.5, 24.5
 *   23851391  Aanchal Karki  27  18.5  24.5
 */
public final class FileReaderUtil {

    private FileReaderUtil() { /* utility class */ }

    // ====== Public API ======

    /**
     * Preferred API: read file and get full report (students + diagnostics).
     */
    public static ReadResult loadStudentsWithReport(String path) throws IOException {
        ReadResult result = new ReadResult();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            boolean firstContentSeen = false;
            int lineNo = 0;

            while ((line = br.readLine()) != null) {
                lineNo++;
                String raw = line;
                line = trim(line);
                if (isCommentOrBlank(line)) continue;

                // First meaningful line: decide whether it's unit name or a student record
                if (!firstContentSeen) {
                    firstContentSeen = true;
                    if (!looksLikeStudentRecord(line)) {
                        // Treat as unit name
                        result.unitName = raw.startsWith("#") ? stripLeadingComment(raw) : raw.trim();
                        continue;
                    }
                }

                ParseOutcome po = parseStudentLine(line);
                if (po.ok) {
                    result.students.add(po.student);
                } else {
                    result.invalidCount++;
                    if (result.sampleInvalidLine == null) {
                        result.sampleInvalidLine = "Line " + lineNo + ": \"" + raw + "\" — " + po.reason;
                    }
                }
            }
        }
        return result;
    }

    /**
     * Back-compat API: returns only students. Use loadStudentsWithReport(...) for diagnostics.
     */
    public static List<Student> loadStudentsFromFile(String path) throws IOException {
        return loadStudentsWithReport(path).students;
    }

    // ====== Parsing helpers ======

    private static boolean isCommentOrBlank(String s) {
        if (s == null) return true;
        String t = s.trim();
        if (t.isEmpty()) return true;
        return t.startsWith("#") || t.startsWith("//") || t.startsWith(";") || t.startsWith("--");
    }

    private static String stripLeadingComment(String s) {
        String t = s.trim();
        if (t.startsWith("#")) return t.substring(1).trim();
        if (t.startsWith("//")) return t.substring(2).trim();
        if (t.startsWith(";")) return t.substring(1).trim();
        if (t.startsWith("--")) return t.substring(2).trim();
        return t;
    }

    private static String trim(String s) {
        return (s == null) ? "" : s.trim();
    }

    /**
     * Heuristic: a student record must end with three numeric (double) tokens.
     */
    private static boolean looksLikeStudentRecord(String raw) {
        String[] tok = tokenize(raw);
        if (tok.length < 4) return false;
        int n = tok.length;
        return isNumber(tok[n - 1]) && isNumber(tok[n - 2]) && isNumber(tok[n - 3]);
    }

    /**
     * Tokenize by normalizing commas and tabs to single spaces, collapsing multiple spaces.
     */
    private static String[] tokenize(String raw) {
        String normalized = raw.replace(',', ' ')
                               .replace('\t', ' ')
                               .trim()
                               .replaceAll("\\s+", " ");
        return normalized.isEmpty() ? new String[0] : normalized.split(" ");
    }

    private static ParseOutcome parseStudentLine(String raw) {
        String[] t = tokenize(raw);
        if (t.length < 4) return ParseOutcome.err("Too few tokens");

        int n = t.length;
        String m3 = t[n - 1], m2 = t[n - 2], m1 = t[n - 3];
        if (!isNumber(m3) || !isNumber(m2) || !isNumber(m1)) {
            return ParseOutcome.err("Last three tokens must be numbers");
        }

        double a1, a2, a3;
        try {
            a3 = Double.parseDouble(m3);
            a2 = Double.parseDouble(m2);
            a1 = Double.parseDouble(m1);
        } catch (NumberFormatException nfe) {
            return ParseOutcome.err("Invalid numeric format in marks");
        }

        if (!inRange(a1, 0, 100) || !inRange(a2, 0, 100) || !inRange(a3, 0, 100)) {
            return ParseOutcome.err("Marks out of range (expected 0..100)");
        }

        // StudentID = first token
        String studentId = t[0];
        if (studentId.isEmpty()) return ParseOutcome.err("Missing student ID");

        // Name = tokens [1 .. n-4] (must be >=1 token)
        if (n - 4 < 1) return ParseOutcome.err("Missing name");
        StringBuilder name = new StringBuilder();
        for (int i = 1; i <= n - 4; i++) {
            if (i > 1) name.append(' ');
            name.append(t[i]);
        }

        if (name.length() == 0) return ParseOutcome.err("Empty name");

        return ParseOutcome.ok(new Student(studentId, name.toString(), a1, a2, a3));
    }

    private static boolean isNumber(String s) {
        if (s == null) return false;
        String x = s.trim();
        if (x.isEmpty()) return false;
        // Allow leading +/-, integer or decimal
        try {
            Double.parseDouble(x);
            return true;
        } catch (NumberFormatException nfe) {
            return false;
        }
    }

    private static boolean inRange(double v, double lo, double hi) {
        return v >= lo && v <= hi;
    }

    // ====== Types ======

    /**
     * Result object with diagnostics for reporting to the user.
     */
    public static final class ReadResult {
        public String unitName = null;
        public final List<Student> students = new ArrayList<>();
        public int invalidCount = 0;
        public String sampleInvalidLine = null;
    }

    private static final class ParseOutcome {
        final boolean ok;
        final Student student;
        final String reason;

        private ParseOutcome(boolean ok, Student student, String reason) {
            this.ok = ok;
            this.student = student;
            this.reason = reason;
        }

        static ParseOutcome ok(Student s) {
            return new ParseOutcome(true, s, null);
        }

        static ParseOutcome err(String reason) {
            return new ParseOutcome(false, null, reason);
        }
    }
}