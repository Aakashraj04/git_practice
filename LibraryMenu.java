package menus;

import database.DBConnection;
import operations.UserOperations;
import operations.BookOperations;
import operations.LibraryOperations;
import operations.ReportOperations;
import utilities.LibraryUtilities;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class LibraryMenu {
    private final Scanner sc = new Scanner(System.in);
    private final UserOperations userOperations = new UserOperations();
    private final BookOperations bookOperations = new BookOperations();
    private final LibraryOperations libraryOperations = new LibraryOperations();
    private final ReportOperations reportOperations = new ReportOperations();

    // Admin credentials
    private static final String ADMIN_USERNAME = "cdwlibraryadmin";
    private static final String ADMIN_PASSWORD = "cdwlibraryadmin@26";

    // Main Menu
    public void start() {
        while (true) {
            System.out.println("\n================================");
            System.out.println("     CDW COLLEGE LIBRARY updated by 149627");
            System.out.println("================================");
            System.out.println("1. Login");
            System.out.println("2. Exit");
            int choice = readChoice("Enter your choice: ");
            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    System.out.println("Thank you for visiting CDW College Library!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // Login
    private void login() {
        System.out.println("\n========== LOGIN ==========");
        System.out.print("Username: ");
        String username = sc.nextLine();
        System.out.print("Password: ");
        String password = sc.nextLine();
        // Admin login
        if (username.equals(ADMIN_USERNAME)&&password.equals(ADMIN_PASSWORD)) {
            System.out.println("\nAdmin Login Successful!");
            adminMenu();
            return;
        }
        // Other user login
        String query = "SELECT user_id, password_hash, role, " + "must_change_password, is_active " + "FROM users WHERE username = ?";
        try(Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query))
        {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Invalid username or password!");
                    return;
                }
                if (!rs.getBoolean("is_active")) {
                    System.out.println("Your account is inactive. Contact Admin.");
                    return;
                }
                String storedHash = rs.getString("password_hash");
                if (!LibraryUtilities.verifyPassword(password, storedHash)) {
                    System.out.println("Invalid username or password!");
                    return;
                }
                int userId = rs.getInt("user_id");
                String role = rs.getString("role");
                boolean mustChangePassword =
                        rs.getBoolean("must_change_password");
                System.out.println("\nLogin Successful!");
                // First login password change
                if (mustChangePassword) {
                    System.out.println("You must change your temporary password.");
                    if (!changePassword(userId)) {
                        System.out.println("Login cancelled.");
                        return;
                    }
                }
                // Open role-specific menu
                switch (role) {
                    case "STUDENT":
                        studentMenu(userId);
                        break;
                    case "FACULTY":
                        facultyMenu(userId);
                        break;
                    case "LIBRARIAN":
                        librarianMenu(userId);
                        break;
                    default:
                        System.out.println("Invalid user role!");
                }
            }
        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
        }
    }

    // CHANGE TEMPORARY PASSWORD
    private boolean changePassword(int userId) {

        System.out.println("\n========== CHANGE PASSWORD ==========");

        System.out.print("Enter New Password: ");
        String newPassword = sc.nextLine();

        if (newPassword.length() < 8) {
            System.out.println("Password must contain at least 8 characters!");
            return false;
        }

        System.out.print("Confirm New Password: ");
        String confirmPassword = sc.nextLine();

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("Passwords do not match!");
            return false;
        }

        try {

            String passwordHash =
                    LibraryUtilities.hashPassword(newPassword);

            String query =
                    "UPDATE users SET password_hash = ?, " +
                            "must_change_password = FALSE WHERE user_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(query)) {

                ps.setString(1, passwordHash);
                ps.setInt(2, userId);

                ps.executeUpdate();

                System.out.println("Password changed successfully!");
                return true;
            }

        } catch (Exception e) {
            System.out.println("Error changing password: " + e.getMessage());
            return false;
        }
    }


    // ADMIN MENU
    private void adminMenu() {

        while (true) {

            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("1. Add User");
            System.out.println("2. View All Users");
            System.out.println("3. Update User");
            System.out.println("4. Deactivate User");
            System.out.println("5. Manage Librarians");
            System.out.println("6. Manage Books");
            System.out.println("7. View Library Reports");
            System.out.println("8. Logout");

            int choice = readChoice("Enter your choice: ");

            switch (choice) {

                case 1:
                    addUserMenu();
                    break;

                case 2:
                    userOperations.viewAllUsers();
                    break;

                case 3:
                    userOperations.updateUser(sc);
                    break;

                case 4:
                    userOperations.deleteUser(sc);
                    break;

                case 5:
                    manageLibrariansMenu();
                    break;

                case 6:
                    manageBooksMenu();
                    break;

                case 7:
                    reportsMenu();
                    break;

                case 8:
                    System.out.println("Admin logged out successfully!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }


    // ADD USER MENU
    private void addUserMenu() {

        while (true) {

            System.out.println("\n========== ADD USER ==========");
            System.out.println("1. Add Student");
            System.out.println("2. Add Faculty");
            System.out.println("3. Add Librarian");
            System.out.println("4. Back");

            int choice = readChoice("Enter your choice: ");

            switch (choice) {

                case 1:
                    userOperations.createStudentAccount(sc);
                    break;

                case 2:
                    userOperations.createFacultyAccount(sc);
                    break;

                case 3:
                    userOperations.createLibrarianAccount(sc);
                    break;

                case 4:
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }


    // MANAGE LIBRARIANS MENU
    private void manageLibrariansMenu() {

        while (true) {

            System.out.println("\n========== MANAGE LIBRARIANS ==========");
            System.out.println("1. Add Librarian");
            System.out.println("2. View All Users");
            System.out.println("3. Update User");
            System.out.println("4. Deactivate User");
            System.out.println("5. Back");

            int choice = readChoice("Enter your choice: ");

            switch (choice) {

                case 1:
                    userOperations.createLibrarianAccount(sc);
                    break;

                case 2:
                    userOperations.viewAllUsers();
                    break;

                case 3:
                    userOperations.updateUser(sc);
                    break;

                case 4:
                    userOperations.deleteUser(sc);
                    break;

                case 5:
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }


    // MANAGE BOOKS MENU
    private void manageBooksMenu() {

        while (true) {

            System.out.println("\n========== MANAGE BOOKS ==========");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Update Book");
            System.out.println("4. Delete Book");
            System.out.println("5. Search Book");
            System.out.println("6. Back");

            int choice = readChoice("Enter your choice: ");

            switch (choice) {

                case 1:
                    bookOperations.addBook(sc);
                    break;

                case 2:
                    bookOperations.viewAllBooks();
                    break;

                case 3:
                    bookOperations.updateBook(sc);
                    break;

                case 4:
                    bookOperations.deleteBook(sc);
                    break;

                case 5:
                    bookOperations.searchBook(sc);
                    break;

                case 6:
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }


    // LIBRARY REPORTS MENU
    private void reportsMenu() {

        while (true) {

            System.out.println("\n========== LIBRARY REPORTS ==========");
            System.out.println("1. Library Summary");
            System.out.println("2. Book Inventory Report");
            System.out.println("3. Borrowing Report");
            System.out.println("4. Overdue Book Report");
            System.out.println("5. Most Borrowed Books");
            System.out.println("6. Fine Report");
            System.out.println("7. Reservation Report");
            System.out.println("8. Book Request Report");
            System.out.println("9. Back");

            int choice = readChoice("Enter your choice: ");

            switch (choice) {

                case 1:
                    reportOperations.viewLibrarySummary();
                    break;

                case 2:
                    reportOperations.viewBookInventoryReport();
                    break;

                case 3:
                    reportOperations.viewBorrowingReport();
                    break;

                case 4:
                    reportOperations.viewOverdueReport();
                    break;

                case 5:
                    reportOperations.viewPopularBooks();
                    break;

                case 6:
                    reportOperations.viewFineReport();
                    break;

                case 7:
                    reportOperations.viewReservationReport();
                    break;

                case 8:
                    reportOperations.viewBookRequestReport();
                    break;

                case 9:
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }


    // LIBRARIAN MENU
    private void librarianMenu(int userId) {

        while (true) {

            System.out.println("\n========== LIBRARIAN MENU ==========");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Update Book");
            System.out.println("4. Delete Book");
            System.out.println("5. Search Book");
            System.out.println("6. Issue Book");
            System.out.println("7. Return Book");
            System.out.println("8. Manage Reservations");
            System.out.println("9. View Overdue Books");
            System.out.println("10. View Member Details");
            System.out.println("11. Logout");

            int choice = readChoice("Enter your choice: ");

            switch (choice) {

                case 1:
                    bookOperations.addBook(sc);
                    break;

                case 2:
                    bookOperations.viewAllBooks();
                    break;

                case 3:
                    bookOperations.updateBook(sc);
                    break;

                case 4:
                    bookOperations.deleteBook(sc);
                    break;

                case 5:
                    bookOperations.searchBook(sc);
                    break;

                case 6:
                    libraryOperations.issueBook(sc, userId);
                    break;

                case 7:
                    libraryOperations.returnBookByLibrarian(sc, userId);
                    break;

                case 8:
                    libraryOperations.manageReservations(sc);
                    break;

                case 9:
                    libraryOperations.viewOverdueBooks();
                    break;

                case 10:
                    libraryOperations.viewMemberDetails(sc);
                    break;

                case 11:
                    System.out.println("Librarian logged out successfully!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }


    // STUDENT MENU
    private void studentMenu(int userId) {

        while (true) {

            System.out.println("\n========== STUDENT MENU ==========");
            System.out.println("1. View All Books");
            System.out.println("2. Search Book");
            System.out.println("3. Borrow Book");
            System.out.println("4. Return Book");
            System.out.println("5. Reserve Book");
            System.out.println("6. View My Borrowed Books");
            System.out.println("7. View Borrowing History");
            System.out.println("8. View Fine Details");
            System.out.println("9. Logout");

            int choice = readChoice("Enter your choice: ");

            switch (choice) {

                case 1:
                    bookOperations.viewAllBooks();
                    break;

                case 2:
                    bookOperations.searchBook(sc);
                    break;

                case 3:
                    libraryOperations.borrowBook(sc, userId);
                    break;

                case 4:
                    libraryOperations.returnBook(sc, userId);
                    break;

                case 5:
                    libraryOperations.reserveBook(sc, userId);
                    break;

                case 6:
                    libraryOperations.viewMyBorrowedBooks(userId);
                    break;

                case 7:
                    libraryOperations.viewBorrowingHistory(userId);
                    break;

                case 8:
                    libraryOperations.viewFineDetails(userId);
                    break;

                case 9:
                    System.out.println("Student logged out successfully!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }


    // FACULTY MENU
    private void facultyMenu(int userId) {

        while (true) {

            System.out.println("\n========== FACULTY MENU ==========");
            System.out.println("1. View All Books");
            System.out.println("2. Search Book");
            System.out.println("3. Borrow Book");
            System.out.println("4. Return Book");
            System.out.println("5. Reserve Book");
            System.out.println("6. View My Borrowed Books");
            System.out.println("7. View Borrowing History");
            System.out.println("8. Request New Book");
            System.out.println("9. View Fine Details");
            System.out.println("10. Logout");

            int choice = readChoice("Enter your choice: ");

            switch (choice) {

                case 1:
                    bookOperations.viewAllBooks();
                    break;

                case 2:
                    bookOperations.searchBook(sc);
                    break;

                case 3:
                    libraryOperations.borrowBook(sc, userId);
                    break;

                case 4:
                    libraryOperations.returnBook(sc, userId);
                    break;

                case 5:
                    libraryOperations.reserveBook(sc, userId);
                    break;

                case 6:
                    libraryOperations.viewMyBorrowedBooks(userId);
                    break;

                case 7:
                    libraryOperations.viewBorrowingHistory(userId);
                    break;

                case 8:
                    libraryOperations.requestNewBook(sc, userId);
                    break;

                case 9:
                    libraryOperations.viewFineDetails(userId);
                    break;

                case 10:
                    System.out.println("Faculty logged out successfully!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
    // READ MENU CHOICE
    private int readChoice(String message) {

        System.out.print(message);

        try {
            return Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
