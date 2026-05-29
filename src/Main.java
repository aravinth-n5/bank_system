import java.sql.*;
import java.util.Scanner;

public class Main {

    static Connection con;

    // ✅ DB Connection
    public static void connectDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/bank_db",
                "root",
                "welcome@123"   // 🔥 change if you have password
            );

            System.out.println("Database Connected ✅");

        } catch (Exception e) {
            System.out.println("❌ DB Connection Failed");
            e.printStackTrace();
        }
    }

    // ✅ Display Accounts
    public static void displayAccounts() {
        try {
            if (con == null) {
                System.out.println("❌ No DB Connection");
                return;
            }

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM accounts");

            System.out.println("\n--- Account List ---");

            while (rs.next()) {
                System.out.println(
                    rs.getInt("accNo") + " | " +
                    rs.getString("name") + " | " +
                    rs.getDouble("balance")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ Deposit
    public static void deposit(int accNo, double amount) {
        try {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE accounts SET balance = balance + ? WHERE accNo=?"
            );

            ps.setDouble(1, amount);
            ps.setInt(2, accNo);

            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Deposit Successful ✅");
            else
                System.out.println("Account Not Found ❌");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ Withdraw
    public static void withdraw(int accNo, double amount) {
        try {
            PreparedStatement check = con.prepareStatement(
                "SELECT balance FROM accounts WHERE accNo=?"
            );

            check.setInt(1, accNo);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                System.out.println("Account Not Found ❌");
                return;
            }

            double balance = rs.getDouble("balance");

            if (balance >= amount) {

                PreparedStatement ps = con.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE accNo=?"
                );

                ps.setDouble(1, amount);
                ps.setInt(2, accNo);
                ps.executeUpdate();

                System.out.println("Withdrawal Successful ✅");

            } else {
                System.out.println("Insufficient Balance ❌");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ MAIN METHOD
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        connectDB(); // 🔥 connect first

        while (true) {

            System.out.println("\n--- Bank Menu ---");
            System.out.println("1. Display Accounts");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Exit");

            System.out.print("Enter choice: ");
            int ch = sc.nextInt();

            switch (ch) {

                case 1:
                    displayAccounts();
                    break;

                case 2:
                    System.out.print("Enter Account No: ");
                    int dAcc = sc.nextInt();
                    System.out.print("Enter Amount: ");
                    double dAmt = sc.nextDouble();
                    deposit(dAcc, dAmt);
                    break;

                case 3:
                    System.out.print("Enter Account No: ");
                    int wAcc = sc.nextInt();
                    System.out.print("Enter Amount: ");
                    double wAmt = sc.nextDouble();
                    withdraw(wAcc, wAmt);
                    break;

                case 4:
                    System.out.println("Thank you ✅");
                    System.exit(0);

                default:
                    System.out.println("Invalid Choice ❌");
            }
        }
    }

    public static Connection getCon() {
        return con;
    }
}