import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StudentDAO {

    public void insertStudent(Student student) {
        String sql = "INSERT INTO Student (name, hostel, contact) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getHostel());
            pstmt.setString(3, student.getContact());

            int rows = pstmt.executeUpdate();
            System.out.println(rows + " student inserted successfully.");
        } catch (SQLException e) {
            System.out.println("Error inserting student: " + e.getMessage());
        }
    }

    public void viewAllStudents() {
        String sql = "SELECT student_id, name, hostel, contact FROM Student ORDER BY student_id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("\n--- Student List ---");
            System.out.printf("%-10s %-20s %-12s %-15s%n", "ID", "Name", "Hostel", "Contact");
            System.out.println("---------------------------------------------------------------");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.printf("%-10d %-20s %-12s %-15s%n",
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("hostel"),
                        rs.getString("contact"));
            }

            if (!hasData) {
                System.out.println("No students found.");
            }
        } catch (SQLException e) {
            System.out.println("Error viewing students: " + e.getMessage());
        }
    }

    public void updateStudent(int studentId, String newName, String newHostel, String newContact) {
        String sql = "UPDATE Student SET name = ?, hostel = ?, contact = ? WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newName);
            pstmt.setString(2, newHostel);
            pstmt.setString(3, newContact);
            pstmt.setInt(4, studentId);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Student updated successfully.");
            } else {
                System.out.println("Student ID not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error updating student: " + e.getMessage());
        }
    }

    public void deleteStudent(int studentId) {
        String sql = "DELETE FROM Student WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                System.out.println("Student deleted successfully.");
            } else {
                System.out.println("Student ID not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error deleting student: " + e.getMessage());
        }
    }
}
