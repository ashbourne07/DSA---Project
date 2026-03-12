package planner;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Storage {

    private static final String FILE = "assignments.txt";

    public static void save(AssignmentManager manager) {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(FILE));
            for (Assignment a : manager.getAll()) {
                bw.write(a.toFileLine());
                bw.newLine();
            }
            bw.close();
        } catch (IOException e) {
            System.out.println("  [Error] Could not save: " + e.getMessage());
        }
    }

    public static boolean load(AssignmentManager manager) {
        File f = new File(FILE);
        if (!f.exists()) return false;
        List<Assignment> loaded = new ArrayList<Assignment>();
        try {
            BufferedReader br = new BufferedReader(new FileReader(FILE));
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    Assignment a = Assignment.fromFileLine(line);
                    if (a != null) loaded.add(a);
                }
            }
            br.close();
            manager.loadAll(loaded);
            return true;
        } catch (IOException e) {
            System.out.println("  [Error] Could not load: " + e.getMessage());
            return false;
        }
    }

    public static void exportReport(AssignmentManager manager) {
        String fname = "report.txt";
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(fname));
            bw.write("ASSIGNMENT PLANNER - FULL REPORT");
            bw.newLine();
            bw.write("================================");
            bw.newLine();
            bw.newLine();
            int i = 1;
            for (Assignment a : manager.getAll()) {
                bw.write(i++ + ". [" + a.getId() + "] " + a.getTitle());
                bw.newLine();
                bw.write("   Subject  : " + a.getSubject());
                bw.newLine();
                bw.write("   Due Date : " + a.getFmtDue());
                bw.newLine();
                bw.write("   Priority : " + a.getPriority());
                bw.newLine();
                bw.write("   Status   : " + a.getStatus());
                bw.newLine();
                bw.write("   Deadline : " + a.getDueStatus());
                bw.newLine();
                if (!a.getNotes().isEmpty()) {
                    bw.write("   Notes    : " + a.getNotes());
                    bw.newLine();
                }
                bw.write("   --------");
                bw.newLine();
            }
            bw.close();
            System.out.println("  Report saved to: " + fname);
        } catch (IOException e) {
            System.out.println("  [Error] Export failed: " + e.getMessage());
        }
    }
}
