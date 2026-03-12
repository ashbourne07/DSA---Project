package planner;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/*
 * Assignment Planner and Deadline Tracker
 * =======================================
 * A menu-driven console application for DSA (Java) project.
 * KL University
 *
 * Features:
 *   1.  Add Assignment
 *   2.  View All Assignments
 *   3.  View Assignment Details
 *   4.  Edit Assignment
 *   5.  Delete Assignment
 *   6.  Mark as Complete
 *   7.  Search Assignments
 *   8.  Filter Assignments
 *   9.  Sort Assignments
 *   10. Overdue Assignments
 *   11. Upcoming (Due Soon)
 *   12. Dashboard / Statistics
 *   13. Undo Last Delete
 *   14. Export Report
 *   0.  Exit
 */
public class Main {

    private static final AssignmentManager manager = new AssignmentManager();
    private static final Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        System.out.println();
        System.out.println("=========================================");
        System.out.println("  Assignment Planner & Deadline Tracker  ");
        System.out.println("  DSA Project  |  KL University          ");
        System.out.println("=========================================");

        boolean loaded = Storage.load(manager);
        if (loaded) {
            System.out.println("  Data loaded. " + manager.totalCount() + " assignment(s) found.");
        } else {
            System.out.println("  No saved data found. Starting fresh.");
        }

        // Show reminders on startup
        showStartupReminders();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt();
            System.out.println();
            switch (choice) {
                case 1:  addAssignment();    break;
                case 2:  viewAll();          break;
                case 3:  viewDetails();      break;
                case 4:  editAssignment();   break;
                case 5:  deleteAssignment(); break;
                case 6:  markComplete();     break;
                case 7:  searchMenu();       break;
                case 8:  filterMenu();       break;
                case 9:  sortMenu();         break;
                case 10: viewOverdue();      break;
                case 11: viewUpcoming();     break;
                case 12: dashboard();        break;
                case 13: undoDelete();       break;
                case 14: exportReport();     break;
                case 0:
                    Storage.save(manager);
                    System.out.println("  Data saved. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("  Invalid option. Please enter 0-14.");
            }
        }
        sc.close();
    }

    // ================================================================
    // MAIN MENU
    // ================================================================
    private static void printMainMenu() {
        System.out.println();
        System.out.println("-----------------------------------------");
        System.out.println("              MAIN MENU                  ");
        System.out.println("-----------------------------------------");
        System.out.println("  1.  Add Assignment");
        System.out.println("  2.  View All Assignments");
        System.out.println("  3.  View Assignment Details");
        System.out.println("  4.  Edit Assignment");
        System.out.println("  5.  Delete Assignment");
        System.out.println("  6.  Mark as Complete");
        System.out.println("  7.  Search Assignments");
        System.out.println("  8.  Filter Assignments");
        System.out.println("  9.  Sort Assignments");
        System.out.println("  10. View Overdue Assignments");
        System.out.println("  11. View Upcoming (Due in 3 days)");
        System.out.println("  12. Dashboard / Statistics");
        System.out.println("  13. Undo Last Delete");
        System.out.println("  14. Export Report to File");
        System.out.println("  0.  Save & Exit");
        System.out.println("-----------------------------------------");
        System.out.print("  Enter choice: ");
    }

    // ================================================================
    // 1. ADD ASSIGNMENT
    // ================================================================
    private static void addAssignment() {
        System.out.println("-----------------------------------------");
        System.out.println("           ADD NEW ASSIGNMENT            ");
        System.out.println("-----------------------------------------");

        String title = readNonEmpty("  Title: ");
        String subject = readNonEmpty("  Subject: ");
        LocalDate due = readDate("  Due Date (dd/MM/yyyy), or press Enter to skip: ", true);
        Assignment.Priority priority = readPriority();
        Assignment.Status status = readStatus();
        System.out.print("  Notes (optional, press Enter to skip): ");
        String notes = sc.nextLine().trim();

        int id = manager.getNextId();
        Assignment a = new Assignment(id, title, subject, due, priority, status, notes);
        manager.add(a);
        Storage.save(manager);

        System.out.println();
        System.out.println("  Assignment added successfully. ID: " + id);
    }

    // ================================================================
    // 2. VIEW ALL ASSIGNMENTS
    // ================================================================
    private static void viewAll() {
        List<Assignment> list = manager.getAll();
        System.out.println("-----------------------------------------");
        System.out.println("         ALL ASSIGNMENTS (" + list.size() + ")           ");
        System.out.println("-----------------------------------------");
        if (list.isEmpty()) {
            System.out.println("  No assignments found.");
            return;
        }
        printTable(list);
    }

    // ================================================================
    // 3. VIEW DETAILS
    // ================================================================
    private static void viewDetails() {
        System.out.print("  Enter Assignment ID: ");
        int id = readInt();
        Assignment a = manager.findById(id);
        if (a == null) {
            System.out.println("  No assignment found with ID: " + id);
            return;
        }
        System.out.println();
        System.out.println("-----------------------------------------");
        System.out.println("         ASSIGNMENT DETAILS              ");
        System.out.println("-----------------------------------------");
        System.out.println("  ID       : " + a.getId());
        System.out.println("  Title    : " + a.getTitle());
        System.out.println("  Subject  : " + a.getSubject());
        System.out.println("  Due Date : " + a.getFmtDue());
        System.out.println("  Priority : " + a.getPriority());
        System.out.println("  Status   : " + a.getStatus());
        System.out.println("  Deadline : " + a.getDueStatus());
        System.out.println("  Notes    : " + (a.getNotes().isEmpty() ? "-" : a.getNotes()));
        System.out.println("-----------------------------------------");
    }

    // ================================================================
    // 4. EDIT ASSIGNMENT
    // ================================================================
    private static void editAssignment() {
        viewAll();
        System.out.print("  Enter ID of assignment to edit: ");
        int id = readInt();
        Assignment a = manager.findById(id);
        if (a == null) {
            System.out.println("  No assignment found with ID: " + id);
            return;
        }

        System.out.println();
        System.out.println("-----------------------------------------");
        System.out.println("  Editing: " + a.getTitle());
        System.out.println("  Press Enter on any field to keep current value.");
        System.out.println("-----------------------------------------");

        System.out.print("  Title [" + a.getTitle() + "]: ");
        String v = sc.nextLine().trim();
        if (!v.isEmpty()) a.setTitle(v);

        System.out.print("  Subject [" + a.getSubject() + "]: ");
        v = sc.nextLine().trim();
        if (!v.isEmpty()) a.setSubject(v);

        System.out.print("  Due Date [" + a.getFmtDue() + "] (dd/MM/yyyy or Enter to keep): ");
        String ds = sc.nextLine().trim();
        if (!ds.isEmpty()) {
            try { a.setDueDate(LocalDate.parse(ds, FMT)); }
            catch (DateTimeParseException e) { System.out.println("  Invalid date, keeping original."); }
        }

        System.out.println("  Priority [" + a.getPriority() + "]");
        System.out.println("    1. HIGH   2. MEDIUM   3. LOW   (Enter to keep)");
        System.out.print("  Choice: ");
        String ps = sc.nextLine().trim();
        if (ps.equals("1")) a.setPriority(Assignment.Priority.HIGH);
        else if (ps.equals("2")) a.setPriority(Assignment.Priority.MEDIUM);
        else if (ps.equals("3")) a.setPriority(Assignment.Priority.LOW);

        System.out.println("  Status [" + a.getStatus() + "]");
        System.out.println("    1. PENDING   2. IN_PROGRESS   3. COMPLETED   (Enter to keep)");
        System.out.print("  Choice: ");
        String ss = sc.nextLine().trim();
        if (ss.equals("1")) a.setStatus(Assignment.Status.PENDING);
        else if (ss.equals("2")) a.setStatus(Assignment.Status.IN_PROGRESS);
        else if (ss.equals("3")) a.setStatus(Assignment.Status.COMPLETED);

        System.out.print("  Notes [" + (a.getNotes().isEmpty() ? "-" : a.getNotes()) + "]: ");
        String ns = sc.nextLine().trim();
        if (!ns.isEmpty()) a.setNotes(ns);

        Storage.save(manager);
        System.out.println("  Assignment updated.");
    }

    // ================================================================
    // 5. DELETE ASSIGNMENT
    // ================================================================
    private static void deleteAssignment() {
        viewAll();
        System.out.print("  Enter ID of assignment to delete: ");
        int id = readInt();
        Assignment a = manager.findById(id);
        if (a == null) {
            System.out.println("  No assignment found with ID: " + id);
            return;
        }
        System.out.print("  Delete \"" + a.getTitle() + "\"? (y/n): ");
        String confirm = sc.nextLine().trim();
        if (confirm.equalsIgnoreCase("y")) {
            manager.delete(id);
            Storage.save(manager);
            System.out.println("  Deleted. Use option 13 to undo.");
        } else {
            System.out.println("  Cancelled.");
        }
    }

    // ================================================================
    // 6. MARK COMPLETE
    // ================================================================
    private static void markComplete() {
        // Show only non-completed
        List<Assignment> list = manager.filter(null, null, Assignment.Status.PENDING, null);
        List<Assignment> inprog = manager.filter(null, null, Assignment.Status.IN_PROGRESS, null);
        list.addAll(inprog);
        manager.sortByDueDateAsc(list);

        System.out.println("-----------------------------------------");
        System.out.println("     PENDING / IN-PROGRESS (" + list.size() + ")          ");
        System.out.println("-----------------------------------------");
        if (list.isEmpty()) {
            System.out.println("  All assignments are already completed.");
            return;
        }
        printTable(list);

        System.out.print("  Enter ID to mark as complete: ");
        int id = readInt();
        if (manager.findById(id) == null) {
            System.out.println("  No assignment found with ID: " + id);
            return;
        }
        manager.findById(id).setStatus(Assignment.Status.COMPLETED);
        Storage.save(manager);
        System.out.println("  Marked as COMPLETED.");
    }

    // ================================================================
    // 7. SEARCH
    // ================================================================
    private static void searchMenu() {
        System.out.print("  Enter keyword to search (title / subject / notes): ");
        String kw = sc.nextLine().trim();
        if (kw.isEmpty()) { System.out.println("  No keyword entered."); return; }

        List<Assignment> result = manager.filter(null, null, null, kw);
        System.out.println();
        System.out.println("-----------------------------------------");
        System.out.println("  Search results for: \"" + kw + "\" (" + result.size() + " found)");
        System.out.println("-----------------------------------------");
        if (result.isEmpty()) System.out.println("  No matches found.");
        else printTable(result);
    }

    // ================================================================
    // 8. FILTER
    // ================================================================
    private static void filterMenu() {
        System.out.println("-----------------------------------------");
        System.out.println("           FILTER ASSIGNMENTS            ");
        System.out.println("-----------------------------------------");
        System.out.println("  Filter by (press Enter to skip any):");

        System.out.print("  Subject: ");
        String subject = sc.nextLine().trim();
        if (subject.isEmpty()) subject = null;

        System.out.println("  Priority: 1. HIGH   2. MEDIUM   3. LOW   (Enter = all)");
        System.out.print("  Choice: ");
        String ps = sc.nextLine().trim();
        Assignment.Priority pri = null;
        if (ps.equals("1")) pri = Assignment.Priority.HIGH;
        else if (ps.equals("2")) pri = Assignment.Priority.MEDIUM;
        else if (ps.equals("3")) pri = Assignment.Priority.LOW;

        System.out.println("  Status: 1. PENDING   2. IN_PROGRESS   3. COMPLETED   (Enter = all)");
        System.out.print("  Choice: ");
        String ss = sc.nextLine().trim();
        Assignment.Status sta = null;
        if (ss.equals("1")) sta = Assignment.Status.PENDING;
        else if (ss.equals("2")) sta = Assignment.Status.IN_PROGRESS;
        else if (ss.equals("3")) sta = Assignment.Status.COMPLETED;

        List<Assignment> result = manager.filter(subject, pri, sta, null);
        System.out.println();
        System.out.println("-----------------------------------------");
        System.out.println("  Filtered results: " + result.size() + " assignment(s)");
        System.out.println("-----------------------------------------");
        if (result.isEmpty()) System.out.println("  No assignments match the filter.");
        else printTable(result);
    }

    // ================================================================
    // 9. SORT
    // ================================================================
    private static void sortMenu() {
        System.out.println("-----------------------------------------");
        System.out.println("           SORT ASSIGNMENTS              ");
        System.out.println("-----------------------------------------");
        System.out.println("  1. By Due Date  (Earliest first)");
        System.out.println("  2. By Due Date  (Latest first)");
        System.out.println("  3. By Priority  (High to Low)");
        System.out.println("  4. By Subject   (A to Z)");
        System.out.println("  5. By Status    (In-Progress first)");
        System.out.print("  Enter choice: ");
        int ch = readInt();

        List<Assignment> list = manager.getAll();
        switch (ch) {
            case 1: manager.sortByDueDateAsc(list);      break;
            case 2: manager.sortByDueDateDesc(list);     break;
            case 3: manager.sortByPriorityHighFirst(list); break;
            case 4: manager.sortBySubject(list);         break;
            case 5: manager.sortByStatus(list);          break;
            default: System.out.println("  Invalid choice."); return;
        }
        System.out.println();
        System.out.println("-----------------------------------------");
        System.out.println("           SORTED RESULTS                ");
        System.out.println("-----------------------------------------");
        printTable(list);
    }

    // ================================================================
    // 10. OVERDUE
    // ================================================================
    private static void viewOverdue() {
        List<Assignment> list = manager.getOverdue();
        System.out.println("-----------------------------------------");
        System.out.println("      OVERDUE ASSIGNMENTS (" + list.size() + ")           ");
        System.out.println("-----------------------------------------");
        if (list.isEmpty()) System.out.println("  No overdue assignments. Great job!");
        else printTable(list);
    }

    // ================================================================
    // 11. UPCOMING
    // ================================================================
    private static void viewUpcoming() {
        List<Assignment> list = manager.getDueSoon();
        System.out.println("-----------------------------------------");
        System.out.println("   DUE IN NEXT 3 DAYS (" + list.size() + ")              ");
        System.out.println("-----------------------------------------");
        if (list.isEmpty()) System.out.println("  No assignments due in the next 3 days.");
        else printTable(list);
    }

    // ================================================================
    // 12. DASHBOARD / STATISTICS
    // ================================================================
    private static void dashboard() {
        int total     = manager.totalCount();
        int pending   = manager.countByStatus(Assignment.Status.PENDING);
        int inprog    = manager.countByStatus(Assignment.Status.IN_PROGRESS);
        int completed = manager.countByStatus(Assignment.Status.COMPLETED);
        int overdue   = manager.countOverdue();
        int dueSoon   = manager.countDueSoon();
        int pct       = total == 0 ? 0 : (completed * 100) / total;

        System.out.println("-----------------------------------------");
        System.out.println("        DASHBOARD / STATISTICS           ");
        System.out.println("-----------------------------------------");
        System.out.println("  Total Assignments : " + total);
        System.out.println("  Pending           : " + pending);
        System.out.println("  In Progress       : " + inprog);
        System.out.println("  Completed         : " + completed);
        System.out.println("  Overdue           : " + overdue);
        System.out.println("  Due in 3 Days     : " + dueSoon);
        System.out.println("  Completion Rate   : " + pct + "%");
        System.out.println();

        // Progress bar (text-based)
        int filled = pct / 5; // 20-char bar
        System.out.print("  Progress : [");
        for (int i = 0; i < filled; i++)      System.out.print("#");
        for (int i = filled; i < 20; i++)     System.out.print(".");
        System.out.println("] " + pct + "%");

        // Subject breakdown
        System.out.println();
        System.out.println("  Assignments by Subject:");
        System.out.println("  -----------------------");
        Map<String, Integer> freq = manager.subjectCount();
        if (freq.isEmpty()) {
            System.out.println("  No data.");
        } else {
            for (Map.Entry<String, Integer> e : freq.entrySet()) {
                System.out.printf("  %-20s : %d%n", e.getKey(), e.getValue());
            }
        }
        System.out.println("-----------------------------------------");
    }

    // ================================================================
    // 13. UNDO DELETE
    // ================================================================
    private static void undoDelete() {
        if (!manager.canUndo()) {
            System.out.println("  Nothing to undo.");
            return;
        }
        Assignment a = manager.undoDelete();
        Storage.save(manager);
        System.out.println("  Restored: [" + a.getId() + "] " + a.getTitle());
    }

    // ================================================================
    // 14. EXPORT REPORT
    // ================================================================
    private static void exportReport() {
        Storage.exportReport(manager);
    }

    // ================================================================
    // STARTUP REMINDERS
    // ================================================================
    private static void showStartupReminders() {
        List<Assignment> overdue = manager.getOverdue();
        List<Assignment> soon    = manager.getDueSoon();

        if (!overdue.isEmpty()) {
            System.out.println();
            System.out.println("  *** WARNING: " + overdue.size() + " assignment(s) are OVERDUE! ***");
            for (Assignment a : overdue) {
                System.out.println("      - [" + a.getId() + "] " + a.getTitle()
                        + " (" + a.getSubject() + ") - " + a.getDueStatus());
            }
        }
        if (!soon.isEmpty()) {
            System.out.println();
            System.out.println("  REMINDER: " + soon.size() + " assignment(s) due within 3 days:");
            for (Assignment a : soon) {
                System.out.println("      - [" + a.getId() + "] " + a.getTitle()
                        + " (" + a.getSubject() + ") - " + a.getDueStatus());
            }
        }
    }

    // ================================================================
    // PRINT TABLE
    // ================================================================
    private static void printTable(List<Assignment> list) {
        System.out.printf("  %-4s  %-22s  %-14s  %-10s  %-11s  %-10s  %s%n",
                "ID", "TITLE", "SUBJECT", "DUE DATE", "PRIORITY", "STATUS", "DEADLINE");
        System.out.println("  " + "-".repeat(100));
        for (Assignment a : list) {
            System.out.printf("  %-4d  %-22s  %-14s  %-10s  %-11s  %-10s  %s%n",
                    a.getId(),
                    truncate(a.getTitle(),   22),
                    truncate(a.getSubject(), 14),
                    a.getFmtDue(),
                    a.getPriority(),
                    a.getStatus(),
                    a.getDueStatus());
        }
        System.out.println("  " + "-".repeat(100));
    }

    // ================================================================
    // INPUT HELPERS
    // ================================================================
    private static int readInt() {
        try {
            int n = Integer.parseInt(sc.nextLine().trim());
            return n;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("  This field cannot be empty. Please try again.");
        }
    }

    private static LocalDate readDate(String prompt, boolean optional) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (s.isEmpty() && optional) return null;
            try { return LocalDate.parse(s, DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
            catch (DateTimeParseException e) {
                System.out.println("  Invalid format. Use dd/MM/yyyy (e.g. 25/03/2026)");
            }
        }
    }

    private static Assignment.Priority readPriority() {
        while (true) {
            System.out.println("  Priority:  1. HIGH   2. MEDIUM   3. LOW");
            System.out.print("  Choice: ");
            String s = sc.nextLine().trim();
            if (s.equals("1")) return Assignment.Priority.HIGH;
            if (s.equals("2")) return Assignment.Priority.MEDIUM;
            if (s.equals("3")) return Assignment.Priority.LOW;
            System.out.println("  Please enter 1, 2 or 3.");
        }
    }

    private static Assignment.Status readStatus() {
        while (true) {
            System.out.println("  Status:  1. PENDING   2. IN_PROGRESS   3. COMPLETED");
            System.out.print("  Choice: ");
            String s = sc.nextLine().trim();
            if (s.equals("1")) return Assignment.Status.PENDING;
            if (s.equals("2")) return Assignment.Status.IN_PROGRESS;
            if (s.equals("3")) return Assignment.Status.COMPLETED;
            System.out.println("  Please enter 1, 2 or 3.");
        }
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + ".";
    }
}
