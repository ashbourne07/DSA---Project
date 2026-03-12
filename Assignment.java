package planner;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Assignment implements Comparable<Assignment> {

    public enum Priority { HIGH, MEDIUM, LOW }
    public enum Status   { PENDING, IN_PROGRESS, COMPLETED }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final int    id;
    private String       title;
    private String       subject;
    private LocalDate    dueDate;
    private Priority     priority;
    private Status       status;
    private String       notes;

    public Assignment(int id, String title, String subject, LocalDate dueDate,
                      Priority priority, Status status, String notes) {
        this.id       = id;
        this.title    = title;
        this.subject  = subject;
        this.dueDate  = dueDate;
        this.priority = priority;
        this.status   = status;
        this.notes    = (notes == null) ? "" : notes;
    }

    // Natural ordering: earliest due date first (for sorting)
    public int compareTo(Assignment other) {
        if (this.dueDate == null && other.dueDate == null) return 0;
        if (this.dueDate == null) return 1;
        if (other.dueDate == null) return -1;
        return this.dueDate.compareTo(other.dueDate);
    }

    public boolean isOverdue() {
        return dueDate != null
                && dueDate.isBefore(LocalDate.now())
                && status != Status.COMPLETED;
    }

    public boolean isDueSoon() {
        if (dueDate == null || status == Status.COMPLETED) return false;
        long days = ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
        return days >= 0 && days <= 3;
    }

    public long daysUntilDue() {
        if (dueDate == null) return Long.MAX_VALUE;
        return ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }

    public String getDueStatus() {
        if (status == Status.COMPLETED) return "Completed";
        if (dueDate == null)            return "No due date";
        long days = daysUntilDue();
        if (days < 0)  return "OVERDUE by " + Math.abs(days) + " day(s)";
        if (days == 0) return "Due TODAY";
        if (days == 1) return "Due TOMORROW";
        if (days <= 3) return "Due in " + days + " days  [URGENT]";
        return "Due in " + days + " days";
    }

    // File serialisation
    public String toFileLine() {
        return id + "," + esc(title) + "," + esc(subject) + ","
                + (dueDate != null ? dueDate.format(FMT) : "") + ","
                + priority.name() + "," + status.name() + "," + esc(notes);
    }

    public static Assignment fromFileLine(String line) {
        String[] p = line.split(",", -1);
        if (p.length < 7) return null;
        try {
            int      id       = Integer.parseInt(p[0].trim());
            String   title    = unesc(p[1]);
            String   subject  = unesc(p[2]);
            LocalDate due     = p[3].trim().isEmpty() ? null : LocalDate.parse(p[3].trim(), FMT);
            Priority priority = Priority.valueOf(p[4].trim());
            Status   status   = Status.valueOf(p[5].trim());
            String   notes    = unesc(p[6]);
            return new Assignment(id, title, subject, due, priority, status, notes);
        } catch (Exception e) { return null; }
    }

    private static String esc(String s)   { return s.replace(",", "[C]").replace("\n", "[N]"); }
    private static String unesc(String s) { return s.replace("[C]", ",").replace("[N]", "\n"); }

    public int      getId()       { return id; }
    public String   getTitle()    { return title; }
    public String   getSubject()  { return subject; }
    public LocalDate getDueDate() { return dueDate; }
    public Priority getPriority() { return priority; }
    public Status   getStatus()   { return status; }
    public String   getNotes()    { return notes; }
    public String   getFmtDue()   { return dueDate == null ? "Not set" : dueDate.format(FMT); }

    public void setTitle(String v)    { this.title    = v; }
    public void setSubject(String v)  { this.subject  = v; }
    public void setDueDate(LocalDate v){ this.dueDate = v; }
    public void setPriority(Priority v){ this.priority= v; }
    public void setStatus(Status v)   { this.status   = v; }
    public void setNotes(String v)    { this.notes    = v == null ? "" : v; }
}
