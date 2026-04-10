import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AllergyQueryService {

    public void findAllergensForFood(String foodName) {
        String sql = """
                SELECT f.food_name, a.allergen_name
                FROM Food_Item f
                JOIN Food_Allergen fa ON f.food_id = fa.food_id
                JOIN Allergen a ON fa.allergen_id = a.allergen_id
                WHERE f.food_name = ?
                ORDER BY a.allergen_name
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, foodName);
            try (ResultSet rs = pstmt.executeQuery()) {
                System.out.println("\nAllergens in food: " + foodName);
                boolean hasData = false;

                while (rs.next()) {
                    hasData = true;
                    System.out.println("- " + rs.getString("allergen_name"));
                }

                if (!hasData) {
                    System.out.println("No allergens found (or food name does not exist in mapping).");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching allergens for food: " + e.getMessage());
        }
    }

    public void findUnsafeFoodsForStudent(int studentId) {
        String sql = """
                SELECT DISTINCT s.name AS student_name, f.food_name, a.allergen_name
                FROM Student s
                JOIN Student_Allergy sa ON s.student_id = sa.student_id
                JOIN Allergen a ON sa.allergen_id = a.allergen_id
                JOIN Food_Allergen fa ON a.allergen_id = fa.allergen_id
                JOIN Food_Item f ON fa.food_id = f.food_id
                WHERE s.student_id = ?
                ORDER BY f.food_name, a.allergen_name
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                System.out.println("\nUnsafe foods for student ID: " + studentId);
                boolean hasData = false;

                while (rs.next()) {
                    hasData = true;
                    System.out.printf("- %-25s (contains: %s)%n",
                            rs.getString("food_name"),
                            rs.getString("allergen_name"));
                }

                if (!hasData) {
                    System.out.println("No unsafe foods found, or student has no listed allergies.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching unsafe foods: " + e.getMessage());
        }
    }

    public void findSafeFoodsForStudent(int studentId) {
        String sql = """
                SELECT f.food_name, f.category
                FROM Food_Item f
                WHERE f.food_id NOT IN (
                    SELECT fa.food_id
                    FROM Food_Allergen fa
                    JOIN Student_Allergy sa ON fa.allergen_id = sa.allergen_id
                    WHERE sa.student_id = ?
                )
                ORDER BY f.food_name
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                System.out.println("\nSafe food options for student ID: " + studentId);
                boolean hasData = false;

                while (rs.next()) {
                    hasData = true;
                    System.out.printf("- %-25s [%s]%n",
                            rs.getString("food_name"),
                            rs.getString("category"));
                }

                if (!hasData) {
                    System.out.println("No safe foods found.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching safe foods: " + e.getMessage());
        }
    }
}
