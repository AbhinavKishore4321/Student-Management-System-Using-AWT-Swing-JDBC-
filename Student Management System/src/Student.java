/**
 * Student.java
 * Model class representing a single student record.
 * Follows the standard JavaBean pattern (private fields + getters/setters).
 */
public class Student {

    private int    id;
    private String name;
    private String rollNo;
    private String course;

    // ── Constructors ────────────────────────────────────────────────────────

    /** Used when creating a new student (id not yet assigned by DB). */
    public Student(String name, String rollNo, String course) {
        this.name   = name;
        this.rollNo = rollNo;
        this.course = course;
    }

    /** Used when reading a student back from the database (id is known). */
    public Student(int id, String name, String rollNo, String course) {
        this.id     = id;
        this.name   = name;
        this.rollNo = rollNo;
        this.course = course;
    }

    // ── Getters ─────────────────────────────────────────────────────────────

    public int    getId()     { return id;     }
    public String getName()   { return name;   }
    public String getRollNo() { return rollNo; }
    public String getCourse() { return course; }

    // ── Setters ─────────────────────────────────────────────────────────────

    public void setId(int id)          { this.id     = id;     }
    public void setName(String name)   { this.name   = name;   }
    public void setRollNo(String rn)   { this.rollNo = rn;     }
    public void setCourse(String c)    { this.course = c;      }

    // ── Utility ─────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', rollNo='" + rollNo
                + "', course='" + course + "'}";
    }
}
