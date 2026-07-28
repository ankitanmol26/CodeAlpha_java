package student;


import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Scanner;

public class GradeTracker {
    private static final DecimalFormat DF = new DecimalFormat("0.00");
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final ArrayList<Student> STUDENTS = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   STUDENT GRADE TRACKER");
        System.out.println("========================================");

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ", 1, 5);

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> addGrade();
                case 3 -> displayAllStudents();
                case 4 -> displaySummaryReport();
                case 5 -> System.out.println("\nGoodbye!");
            }
        } while (choice != 5);

        SCANNER.close();
    }

    private static void printMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1. Add a new student");
        System.out.println("2. Add a grade to a student");
        System.out.println("3. Display all students");
        System.out.println("4. Display summary report");
        System.out.println("5. Exit");
    }

    private static void addStudent() {
        System.out.print("\nEnter student name: ");
        String name = SCANNER.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        // Check for duplicates
        for (Student s : STUDENTS) {
            if (s.getName().equalsIgnoreCase(name)) {
                System.out.println("Student \"" + name + "\" already exists.");
                return;
            }
        }

        STUDENTS.add(new Student(name));
        System.out.println("Student \"" + name + "\" added successfully.");
    }

    private static void addGrade() {
        if (STUDENTS.isEmpty()) {
            System.out.println("\nNo students yet. Add a student first.");
            return;
        }

        System.out.println("\n--- Select a student ---");
        for (int i = 0; i < STUDENTS.size(); i++) {
            System.out.println((i + 1) + ". " + STUDENTS.get(i).getName());
        }

        int idx = readInt("Enter number: ", 1, STUDENTS.size()) - 1;
        Student student = STUDENTS.get(idx);

        int grade = readInt("Enter grade (0–100): ", 0, 100);
        student.addGrade(grade);
        System.out.println("Grade " + grade + " added to " + student.getName() + ".");
    }

    private static void displayAllStudents() {
        if (STUDENTS.isEmpty()) {
            System.out.println("\nNo students to display.");
            return;
        }

        System.out.println("\n========================================");
        System.out.println("          ALL STUDENTS");
        System.out.println("========================================");
        for (Student s : STUDENTS) {
            System.out.println("\nName: " + s.getName());
            System.out.println("Grades: " + formatGrades(s.getGrades()));
            if (s.getGradeCount() > 0) {
                System.out.println("Average: " + DF.format(s.getAverage()));
                System.out.println("Highest: " + s.getHighest());
                System.out.println("Lowest:  " + s.getLowest());
            } else {
                System.out.println("(no grades recorded yet)");
            }
        }
    }

    private static void displaySummaryReport() {
        if (STUDENTS.isEmpty()) {
            System.out.println("\nNo students to report on.");
            return;
        }

        int totalGrades = 0;
        int sumAll = 0;
        int overallHighest = Integer.MIN_VALUE;
        int overallLowest = Integer.MAX_VALUE;
        int studentsWithGrades = 0;

        for (Student s : STUDENTS) {
            int count = s.getGradeCount();
            if (count > 0) {
                studentsWithGrades++;
                totalGrades += count;
                sumAll += s.getAverage() * count; // reconstruct sum from average * count
                if (s.getHighest() > overallHighest) overallHighest = s.getHighest();
                if (s.getLowest() < overallLowest) overallLowest = s.getLowest();
            }
        }

        System.out.println("\n========================================");
        System.out.println("         SUMMARY REPORT");
        System.out.println("========================================");
        System.out.println("Total students:   " + STUDENTS.size());
        System.out.println("Students with grades: " + studentsWithGrades);
        System.out.println("Total grades recorded: " + totalGrades);

        if (studentsWithGrades > 0) {
            double classAvg = (double) sumAll / totalGrades;
            System.out.println("Class average:    " + DF.format(classAvg));
            System.out.println("Overall highest:  " + overallHighest);
            System.out.println("Overall lowest:   " + overallLowest);
        } else {
            System.out.println("No grades have been entered yet.");
        }

        // Per-student snapshot
        System.out.println("\n--- Per-Student Snapshot ---");
        System.out.printf("%-20s %10s %10s %10s %10s%n", "Name", "Grades", "Avg", "High", "Low");
        System.out.println("-------------------------------------------------------------");
        for (Student s : STUDENTS) {
            String avgStr = s.getGradeCount() > 0 ? DF.format(s.getAverage()) : "-";
            String highStr = s.getGradeCount() > 0 ? String.valueOf(s.getHighest()) : "-";
            String lowStr = s.getGradeCount() > 0 ? String.valueOf(s.getLowest()) : "-";
            System.out.printf("%-20s %10s %10s %10s %10s%n",
                    s.getName(),
                    s.getGradeCount(),
                    avgStr,
                    highStr,
                    lowStr);
        }
    }

    /** Reads an integer from the console within [min, max]. */
    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    /** Formats a list of integers as a compact string: [85, 92, 78] */
    private static String formatGrades(ArrayList<Integer> grades) {
        if (grades.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < grades.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(grades.get(i));
        }
        sb.append("]");
        return sb.toString();
    }
}
