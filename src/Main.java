import java.util.Scanner;

public class Main {

    public static void printMenu() {
        System.out.println("\n===== Food Allergen Management System =====");
        System.out.println("1. Insert Student");
        System.out.println("2. View All Students");
        System.out.println("3. Update Student");
        System.out.println("4. Delete Student");
        System.out.println("5. Find Allergens for a Food Item");
        System.out.println("6. Find Unsafe Foods for a Student");
        System.out.println("7. Find Safe Foods for a Student");
        System.out.println("8. Exit");    
        System.out.print("Enter your choice: ");
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        StudentDAO studentDAO = new StudentDAO();
        AllergyQueryService queryService = new AllergyQueryService();

        boolean running = true;
        while (running) {
            printMenu();

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter student name: ");
                    String name = scanner.nextLine();

                    System.out.print("Enter hostel: ");
                    String hostel = scanner.nextLine();

                    System.out.print("Enter contact: ");
                    String contact = scanner.nextLine();

                    Student student = new Student(name, hostel, contact);
                    studentDAO.insertStudent(student);
                }
                case 2 -> studentDAO.viewAllStudents();
                case 3 -> {
                    System.out.print("Enter student ID to update: ");
                    int studentId = Integer.parseInt(scanner.nextLine());

                    System.out.print("Enter new name: ");
                    String newName = scanner.nextLine();

                    System.out.print("Enter new hostel: ");
                    String newHostel = scanner.nextLine();

                    System.out.print("Enter new contact: ");
                    String newContact = scanner.nextLine();

                    studentDAO.updateStudent(studentId, newName, newHostel, newContact);
                }
                case 4 -> {
                    System.out.print("Enter student ID to delete: ");
                    int studentId = Integer.parseInt(scanner.nextLine());
                    studentDAO.deleteStudent(studentId);
                }
                case 5 -> {
                    System.out.print("Enter food name: ");
                    String foodName = scanner.nextLine();
                    queryService.findAllergensForFood(foodName);
                }
                case 6 -> {
                    System.out.print("Enter student ID: ");
                    int studentId = Integer.parseInt(scanner.nextLine());
                    queryService.findUnsafeFoodsForStudent(studentId);
                }
                case 7 -> {
                    System.out.print("Enter student ID: ");
                    int studentId = Integer.parseInt(scanner.nextLine());
                    queryService.findSafeFoodsForStudent(studentId);
                }
                case 8 -> {
                    running = false;
                    System.out.println("Exiting program. Goodbye!");
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }

        scanner.close();
    }
}
