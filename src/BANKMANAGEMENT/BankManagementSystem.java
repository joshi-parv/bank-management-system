package BANKMANAGEMENT;

import java.sql.*;
import java.util.InputMismatchException;
import java.util.Scanner;

public class BankManagementSystem {

    static Scanner sc = new Scanner(System.in);

    public static void createaccount(Connection con) throws Exception {
        System.out.println("Enter Name");
        String name = sc.nextLine();
        System.out.println("Enter initial balance");
        double balance = getTransermoney();
        String query = "insert into account(name,balance) values (?,?);";
        try (PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setDouble(2, balance);
            int ra = ps.executeUpdate();
            if (ra == 1) {
                System.out.println("Account created successfully");
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    System.out.println("Id : " + rs.getInt(1));
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            } else {
                System.out.println("Failed");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public static void view(Connection con) throws Exception {
        String query = "Select * from account";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            if (!rs.next()) {
                System.out.println("No Account present");
            } else {
                try (Statement st2 = con.createStatement(); ResultSet rs2 = st2.executeQuery(query)) {
                    while (rs2.next()) {
                        int id = rs2.getInt("id");
                        String name = rs2.getString("name");
                        double balance = rs2.getDouble("balance");
                        System.out.println("ID : " + id + "  ||  Name : " + name + "  ||  Balance : " + balance);
                        System.out.println();
                    }
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public static void deposit(Connection con) throws Exception {
        System.out.println("Enter Account id");
        int id;
        while (true) {
            try {
                id = sc.nextInt();
                break;
            } catch (InputMismatchException e) {
                System.out.println("Enter id correctly");
                sc.nextLine();
                continue;
            }
        }
        boolean found = search(con, id);
        if (found) {
            System.out.println("Enter amount to Deposit");
            double depositmoney;
            while(true){
                try {
                    depositmoney=sc.nextDouble();
                    break;
                } catch (InputMismatchException e) {
                    System.out.println("Enter the amount carefully");
                    sc.nextLine();
                    continue;
                }
            }
            if (depositmoney > 0) {
                String addmoney = "update account set balance=balance + ? where id= ?;";
                try (PreparedStatement ps = con.prepareStatement(addmoney)) {
                    ps.setDouble(1, depositmoney);
                    ps.setInt(2, id);
                    int ra = ps.executeUpdate();
                    if (ra == 1) {
                        System.out.println("Deposited successfully ");
                    } else {
                        System.out.println("Failed");
                    }
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            } else {
                System.out.println("Cannot deposit 0 or less then 0");
            }
        } else {
            System.out.println("Account not present");
        }

    }

    public static void withdraw(Connection con) throws Exception {
        System.out.println("Enter Account id");
        int id;
        while (true) {
            try {
                id = sc.nextInt();
                break;
            } catch (InputMismatchException e) {
                System.out.println("Enter id carefully");
                sc.nextLine();
                continue;
            }
        }
        boolean found = search(con, id);
        if (found) {
            System.out.println("Enter amount to withdraw.");
            double withdrawmoney;
            while (true) {
                try {
                    withdrawmoney = sc.nextDouble();
                    if (withdrawmoney <= 0) {
                        System.out.println("Enter money again, not negative");
                        continue;
                    }
                    break;
                } catch (InputMismatchException e) {
                    System.out.println("Enter amount carefully");
                    sc.nextLine();
                    continue;
                }
            }

            boolean check = checkmoney(con, withdrawmoney, id);
            if (check) {
                String cutmoney = "update account set balance=balance - ? where id= ?;";
                try (PreparedStatement ps = con.prepareStatement(cutmoney)) {
                    ps.setDouble(1, withdrawmoney);
                    ps.setInt(2, id);
                    int ra = ps.executeUpdate();
                    if (ra == 1) {
                        System.out.println("Withdraw successful");
                    } else {
                        System.out.println("Failed");
                    }
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            } else {
                System.out.println("Insufficient Balance");
            }
        } else {
            System.out.println("Account not present");
        }
    }

    public static void transfermoney(Connection con) throws Exception {
        System.out.println("Enter sender Account Id :");
        int senderid;
        while (true) {
            try {
                senderid = sc.nextInt();
                break;
            } catch (InputMismatchException e) {
                System.out.println("Enter Sender Id carefully");
                sc.nextLine();
                continue;
            }
        }
        boolean senderexist = search(con, senderid);
        if (senderexist) {
            System.out.println("Enter receiver Account id");
            int receiverid;
            while (true) {
                try {
                    receiverid = sc.nextInt();
                    break;
                } catch (InputMismatchException e) {
                    System.out.println("Enter Receiver id carefully");
                    sc.nextLine();
                    continue;
                }
            }
            if (senderid == receiverid) {
                System.out.println("Cannot Transfer money to same Account.");
            } else {
                boolean receiverexist = search(con, receiverid);
                if (receiverexist) {
                    System.out.println("Enter amount to transfer");
                    double transermoney = getTransermoney();
                    boolean checkmoney = checkmoney(con, transermoney, senderid);
                    if (checkmoney) {
                        con.setAutoCommit(false);
                        String deposit = "update account set balance=balance + ? where id= ?;";
                        String withDraw = "update account set balance=balance - ? where id= ?;";
                        try (PreparedStatement depo = con.prepareStatement(deposit); PreparedStatement withd = con.prepareStatement(withDraw)) {
                            depo.setDouble(1, transermoney);
                            depo.setInt(2, receiverid);
                            withd.setDouble(1, transermoney);
                            withd.setInt(2, senderid);
                            int rad = depo.executeUpdate();
                            int raw = withd.executeUpdate();
                            if (rad == 1 && raw == 1) {
                                con.commit();
                                System.out.println("Transfer done successfully");
                            } else {
                                System.out.println("Failed");
                                con.rollback();
                            }

                        } catch (Exception e) {
                            System.out.println(e.getMessage());
                            con.rollback();
                        }
                        con.setAutoCommit(true);
                    } else {
                        System.out.println("Insufficient balance");
                    }

                } else {
                    System.out.println("Receiver Id doesn't exist");
                }
            }
        } else {
            System.out.println("Sender Id doesn't exist");
        }
    }

    public static void delete(Connection con) throws Exception {
        System.out.println("Enter the id to delete");
        int id;
        while(true) {
            try {
                id = sc.nextInt();
                break;
            } catch (InputMismatchException e) {
                System.out.println("Enter id carefully");
                sc.nextLine();
                continue;
            }
        }
        boolean found = search(con, id);
        if (found) {
            String deletequery = "delete from account where id=?;";
            try (PreparedStatement ps = con.prepareStatement(deletequery)) {
                ps.setInt(1, id);
                int ra = ps.executeUpdate();
                if (ra == 1) System.out.println("Account deleted");
                else System.out.println("Failed");
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        } else {
            System.out.println("Account not present");
        }
    }

    public static void main(String[] args) throws Exception {

        String url = "jdbc:mysql://localhost:3306/Databasename";
        String username = "root";
        String pass = "Databasepassword";
        try (Connection con = DriverManager.getConnection(url, username, pass)) {
            boolean choicebool = true;
            while (choicebool) {
                try {
                    System.out.println("Press 1 for Creating account");
                    System.out.println("Press 2 for Viewing account");
                    System.out.println("Press 3 for Deposit Money ");
                    System.out.println("Press 4 for Withdraw Money");
                    System.out.println("Press 5 for Money Transfer");
                    System.out.println("Press 6 for Deleting account");
                    System.out.println("Press 7 for exit");
                    int choice = sc.nextInt();
                    sc.nextLine();
                    switch (choice) {
                        case 1:
                            createaccount(con);
                            break;
                        case 2:
                            view(con);
                            break;
                        case 3:
                            deposit(con);
                            break;
                        case 4:
                            withdraw(con);
                            break;
                        case 5:
                            transfermoney(con);
                            break;
                        case 6:
                            delete(con);
                            break;
                        case 7:
                            choicebool = false;
                            System.out.println("Thank You for using Banking system");
                            break;

                        default:
                            System.out.println("Invalid choice");
                            break;
                    }
                } catch (InputMismatchException e) {
                    System.out.println("Enter choice carefully");
                    sc.nextLine();
                    continue;
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        sc.close();
    }

    public static boolean search(Connection con, int id) throws Exception {
        String Searchquery = "select * from account where id=?;";
        boolean found = false;
        try (PreparedStatement ps = con.prepareStatement(Searchquery);) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) found = true;
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return found;
    }

    public static double getTransermoney() {
        double transermoney;
        while (true) {
            try {
                while (true) {
                    transermoney = sc.nextDouble();
                    if (transermoney <= 0) {
                        System.out.println("Amount cannot be negative or 0.");
                        continue;
                    }
                    break;
                }
                break;
            } catch (InputMismatchException e) {
                System.out.println("Enter Amount correctly");
                sc.nextLine();
                continue;
            }
        }
        return transermoney;
    }

    public static boolean checkmoney(Connection con, double withdrawmoney, int id) throws Exception {
        String query = "select balance from account where id = ? ;";
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double balance = rs.getDouble("balance");
                    return (balance >= withdrawmoney);
                }

            } catch (Exception e) {
                System.out.println(e.getMessage());
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
}
