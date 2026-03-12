package planner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Stack;

/*
 * AssignmentManager
 * =================
 * This class is the data structure and algorithm layer of the program.
 *
 * Data Structures:
 *   LinkedList<Assignment>  - primary storage (O(1) insert/delete at node)
 *   Stack<Assignment>       - undo-delete     (LIFO)
 *   HashMap<String,Integer> - subject stats   (O(1) average lookup)
 *   ArrayList<Assignment>   - filter/sort results (index-based display)
 *
 * Algorithms:
 *   Linear Search   O(n)      - find assignment by ID
 *   TimSort         O(n logn) - Collections.sort with custom Comparator
 *   Filter Scan     O(n)      - predicate-based filtering
 *   Frequency Count O(n)      - HashMap counting per subject
 */
public class AssignmentManager {

    // PRIMARY STORAGE: LinkedList
    // - O(1) insert at tail
    // - O(1) delete once node is found (no element shifting like ArrayList)
    // - O(n) iteration for display/filter/search (same as ArrayList)
    private final LinkedList<Assignment> assignments = new LinkedList<Assignment>();

    // UNDO STACK: Last-In-First-Out
    // push() when deleting, pop() when undoing
    private final Stack<Assignment> undoStack = new Stack<Assignment>();

    private int nextId = 1;

    // ----------------------------------------------------------------
    // ADD
    // ----------------------------------------------------------------
    public void add(Assignment a) {
        assignments.addLast(a);   // O(1)
    }

    public int getNextId() {
        return nextId++;
    }

    public void setNextId(int n) {
        if (n > this.nextId) this.nextId = n;
    }

    // ----------------------------------------------------------------
    // FIND BY ID - Linear Search O(n)
    // ----------------------------------------------------------------
    public Assignment findById(int id) {
        for (Assignment a : assignments) {
            if (a.getId() == id) return a;
        }
        return null;
    }

    // ----------------------------------------------------------------
    // DELETE (with undo)
    // ----------------------------------------------------------------
    public boolean delete(int id) {
        Iterator<Assignment> it = assignments.iterator();
        while (it.hasNext()) {
            Assignment a = it.next();
            if (a.getId() == id) {
                undoStack.push(a);      // push to Stack before removing
                it.remove();            // O(1) LinkedList node removal
                return true;
            }
        }
        return false;
    }

    // ----------------------------------------------------------------
    // UNDO DELETE - Stack.pop() O(1)
    // ----------------------------------------------------------------
    public Assignment undoDelete() {
        if (undoStack.isEmpty()) return null;
        Assignment a = undoStack.pop();
        assignments.addLast(a);
        return a;
    }

    public boolean canUndo()   { return !undoStack.isEmpty(); }
    public int     totalCount(){ return assignments.size(); }
    public boolean isEmpty()   { return assignments.isEmpty(); }

    public List<Assignment> getAll() {
        return new ArrayList<Assignment>(assignments);
    }

    // ----------------------------------------------------------------
    // FILTER - O(n) linear scan with predicate checks
    // All parameters optional: pass null to skip that filter.
    // ----------------------------------------------------------------
    public List<Assignment> filter(String subject,
                                   Assignment.Priority priority,
                                   Assignment.Status status,
                                   String keyword) {
        List<Assignment> result = new ArrayList<Assignment>();
        for (Assignment a : assignments) {
            if (subject  != null && !a.getSubject().equalsIgnoreCase(subject))  continue;
            if (priority != null && a.getPriority() != priority)                continue;
            if (status   != null && a.getStatus()   != status)                  continue;
            if (keyword  != null && !containsKeyword(a, keyword))               continue;
            result.add(a);
        }
        return result;
    }

    private boolean containsKeyword(Assignment a, String kw) {
        String k = kw.toLowerCase();
        return a.getTitle().toLowerCase().contains(k)
                || a.getSubject().toLowerCase().contains(k)
                || a.getNotes().toLowerCase().contains(k);
    }

    // ----------------------------------------------------------------
    // SORT - Collections.sort = TimSort, O(n log n)
    // Comparator is passed as strategy - different sort orders
    // without changing the sort algorithm itself.
    // ----------------------------------------------------------------
    public void sortByDueDateAsc(List<Assignment> list) {
        Collections.sort(list, new Comparator<Assignment>() {
            public int compare(Assignment a, Assignment b) { return a.compareTo(b); }
        });
    }

    public void sortByDueDateDesc(List<Assignment> list) {
        Collections.sort(list, new Comparator<Assignment>() {
            public int compare(Assignment a, Assignment b) { return b.compareTo(a); }
        });
    }

    public void sortByPriorityHighFirst(List<Assignment> list) {
        Collections.sort(list, new Comparator<Assignment>() {
            public int compare(Assignment a, Assignment b) {
                return priRank(a.getPriority()) - priRank(b.getPriority());
            }
        });
    }

    public void sortBySubject(List<Assignment> list) {
        Collections.sort(list, new Comparator<Assignment>() {
            public int compare(Assignment a, Assignment b) {
                return a.getSubject().compareToIgnoreCase(b.getSubject());
            }
        });
    }

    public void sortByStatus(List<Assignment> list) {
        Collections.sort(list, new Comparator<Assignment>() {
            public int compare(Assignment a, Assignment b) {
                return staRank(a.getStatus()) - staRank(b.getStatus());
            }
        });
    }

    private int priRank(Assignment.Priority p) {
        if (p == Assignment.Priority.HIGH)   return 0;
        if (p == Assignment.Priority.MEDIUM) return 1;
        return 2;
    }

    private int staRank(Assignment.Status s) {
        if (s == Assignment.Status.IN_PROGRESS) return 0;
        if (s == Assignment.Status.PENDING)     return 1;
        return 2;
    }

    // ----------------------------------------------------------------
    // STATISTICS
    // ----------------------------------------------------------------
    public int countByStatus(Assignment.Status s) {
        int c = 0;
        for (Assignment a : assignments) if (a.getStatus() == s) c++;
        return c;
    }

    public int countOverdue() {
        int c = 0;
        for (Assignment a : assignments) if (a.isOverdue()) c++;
        return c;
    }

    public int countDueSoon() {
        int c = 0;
        for (Assignment a : assignments) if (a.isDueSoon()) c++;
        return c;
    }

    // Subject frequency - HashMap O(1) avg per put/get
    public Map<String, Integer> subjectCount() {
        Map<String, Integer> map = new HashMap<String, Integer>();
        for (Assignment a : assignments) {
            String s = a.getSubject();
            if (map.containsKey(s)) map.put(s, map.get(s) + 1);
            else                    map.put(s, 1);
        }
        return map;
    }

    // Overdue list
    public List<Assignment> getOverdue() {
        List<Assignment> result = new ArrayList<Assignment>();
        for (Assignment a : assignments) if (a.isOverdue()) result.add(a);
        sortByDueDateAsc(result);
        return result;
    }

    // Due soon (within 3 days)
    public List<Assignment> getDueSoon() {
        List<Assignment> result = new ArrayList<Assignment>();
        for (Assignment a : assignments) if (a.isDueSoon()) result.add(a);
        sortByDueDateAsc(result);
        return result;
    }

    // Replace all data (used when loading from file)
    public void loadAll(List<Assignment> loaded) {
        assignments.clear();
        for (Assignment a : loaded) {
            assignments.addLast(a);
            if (a.getId() >= nextId) nextId = a.getId() + 1;
        }
    }
}
