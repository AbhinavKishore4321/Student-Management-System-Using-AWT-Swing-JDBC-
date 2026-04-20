import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * StudentDAO.java  (DAO = Data Access Object)
 *
 * Contains all database operations for the Student entity.
 * Uses PreparedStatement throughout to prevent SQL injection.
 * Each method opens and closes its own connection — safe and simple
 * for a desktop Swing application.
 */
public class StudentDAO {

    // ── CREATE ───────────────────────────────────────────────────────────────

    /**
     * Inserts a new student record into the database.
     * @return true if the insert succeeded, false otherwise.
     */
    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (name, roll_no, course) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, student.getName());
            pst.setString(2, student.getRollNo());
            pst.setString(3, student.getCourse());

            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("addStudent error: " + e.getMessage());
            return false;
        }
    }

    // ── READ (all) ───────────────────────────────────────────────────────────

    /**
     * Fetches every student from the database.
     * @return a List of Student objects (empty list if none found).
     */
    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT id, name, roll_no, course FROM students ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("roll_no"),
                        rs.getString("course")
                ));
            }

        } catch (SQLException e) {
            System.err.println("getAllStudents error: " + e.getMessage());
        }
        return list;
    }

    // ── READ (by roll number) ────────────────────────────────────────────────

    /**
     * Searches for a student by roll number.
     * @return the matching Student, or null if not found.
     */
    public Student getStudentByRollNo(String rollNo) {
        String sql = "SELECT id, name, roll_no, course FROM students WHERE roll_no = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, rollNo);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("roll_no"),
                            rs.getString("course")
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("getStudentByRollNo error: " + e.getMessage());
        }
        return null; // not found
    }

    // ── UPDATE ───────────────────────────────────────────────────────────────

    /**
     * Updates name and course for the student matching the given roll number.
     * @return true if at least one row was updated, false otherwise.
     */
    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET name = ?, course = ? WHERE roll_no = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, student.getName());
            pst.setString(2, student.getCourse());
            pst.setString(3, student.getRollNo());

            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("updateStudent error: " + e.getMessage());
            return false;
        }
    }

    // ── DELETE ───────────────────────────────────────────────────────────────

    /**
     * Deletes the student with the given roll number from the database.
     * @return true if at least one row was deleted, false otherwise.
     */
    public boolean deleteStudent(String rollNo) {
        String sql = "DELETE FROM students WHERE roll_no = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, rollNo);

            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("deleteStudent error: " + e.getMessage());
            return false;
        }
    }
}
