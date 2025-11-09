import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class BankingApp {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/banking_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "Sonal@890";

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public static void createAccount(Scanner scanner) {
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Choose Account Number: ");
        String accNum = scanner.nextLine();
        System.out.print("Set a 4-digit PIN: ");
        String pin = scanner.nextLine();
        System.out.print("How much the deposit amount: ");
        Double amt = scanner.nextDouble();
        scanner.nextLine();

        String sql = "INSERT INTO accounts (accountNumber, ownerName, pin, balance) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, accNum);
            pstmt.setString(2, name);
            pstmt.setString(3, pin);
            pstmt.setDouble(4, amt);

            int success = pstmt.executeUpdate();
            if (success > 0) {
                System.out.println("Account created successfully.");
            }

        } catch (Exception e) {
            System.out.println("Error creating account. Account number might be taken or database is down.");
            e.printStackTrace();
        }
    }

    public static Account login(Scanner scanner) {
        System.out.print("Enter Account Number: ");
        String accNum = scanner.nextLine();
        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine();

        String sql = "SELECT * FROM accounts WHERE accountNumber = ? AND pin = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accNum);
            pstmt.setString(2, pin);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Account(
                    rs.getString("accountNumber"),
                    rs.getString("ownerName"),
                    rs.getString("pin"),
                    rs.getDouble("balance")
                );
            }

        } catch (Exception e) {
            System.out.println("Login Error. Database connection failed.");
        }
        System.out.println("Invalid credentials.");
        return null;
    }

    public static void updateBalance(Account account) {
        String sql = "UPDATE accounts SET balance = ? WHERE accountNumber = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, account.getBalance());
            pstmt.setString(2, account.getAccountNumber());
            pstmt.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error updating balance in database.");
        }
    }

    public static void accountMenu(Scanner scanner, Account account) {
        boolean loggedIn = true;
        System.out.println("\nWelcome back, " + account.getOwnerName());

        while (loggedIn) {
            System.out.println("\n1. Check Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Logout");
            System.out.print("Choose: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("Current Balance: $" + account.getBalance());
                    break;
                case 2:
                    System.out.print("Enter deposit amount: ");
                    double depAmount = scanner.nextDouble();
                    scanner.nextLine();
                    account.deposit(depAmount);
                    updateBalance(account);
                    break;
                case 3:
                    System.out.print("Enter withdraw amount: ");
                    double withAmount = scanner.nextDouble();
                    scanner.nextLine();
                    if (account.withdraw(withAmount)) {
                        updateBalance(account);
                    }
                    break;
                case 4:
                    loggedIn = false;
                    System.out.println("Logged out.");
                    break;
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n--- Banking System ---");
            System.out.println("1. Create Account");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");
            
            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();
                scanner.nextLine(); 

                switch (choice) {
                    case 1:
                        createAccount(scanner);
                        break;
                    case 2:
                        Account account = login(scanner);
                        if (account != null) {
                            accountMenu(scanner, account);
                        }
                        break;
                    case 3:
                        running = false;
                        break;
                }
            } else {
                scanner.nextLine(); 
            }
        }
        scanner.close();
        System.out.println("Thank you for using the banking system.");
    }
}