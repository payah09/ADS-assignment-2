import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;
import java.util.Stack;

public class BankingSystem {
    static LinkedList<BankAccount> accounts = new LinkedList<>();
    static Stack<Transaction> history = new Stack<>();
    static Queue<String> billQueue = new LinkedList<>();
    static Scanner sc = new Scanner(System.in);
    static Queue<BankAccount> accountRequest = new LinkedList<>();
    public static void main(String[] args) {
        BankAccount[] accountsPhys = new BankAccount[3];
        accountsPhys[0] = new BankAccount("101", "Ali", 150000.0);
        accountsPhys[1] = new BankAccount("102", "Sara", 220000.0);
        accountsPhys[2] = new BankAccount("103", "Rauan", 50000.0);
        System.out.println("--- Predefined Array Account List ---");
        for (int i = 0; i < accountsPhys.length; i++) {
            System.out.println((i + 1) + ". " + accountsPhys[i]);
        }
        int choice;
        do {
            System.out.println("\n---- Banking System Menu ----");
            System.out.println("1. Enter Bank\n2. Enter ATM\n3. Admin Area\n4. Exit");
            System.out.print("Choice: ");
            choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1:
                    bankMenu();
                    break;
                case 2:
                    atmMenu();
                    break;
                case 3:
                    adminMenu();
                    break;
                case 4:
                    System.out.println("Exiting system...");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 4);
        sc.close();
    }

    public static void bankMenu() {
        int choice;
        do {
            System.out.println("--- Bank ---");
            System.out.println("1. Request New Account\n2. Deposit\n3. Withdraw\n4. Back");
            System.out.print("Choice: ");
            choice = sc.nextInt(); sc.nextLine();
            switch (choice) {
                case 1:
                    System.out.print("Enter Account Number: ");
                    String accNum = sc.nextLine();
                    System.out.print("Enter Username: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Initial Balance: ");
                    double bal = sc.nextDouble();
                    submitRequest(new BankAccount(accNum, name, bal));
                    break;
                case 2:
                case 3:
                    transactionHandling(choice == 2 ? "Deposit" : "Withdraw");
                    break;
                case 4:
                    System.out.println("Exiting menu...");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        } while(choice != 4);
    }

    public static void atmMenu() {
        System.out.println("--- ATM Menu ---");
        System.out.print("\nEnter Username: ");
        String search = sc.nextLine();
        BankAccount acc = searchByUsername(search);
        if(acc == null) {
            System.out.println("Username not found!");
            return;
        }
        int choice;
        do {
            System.out.println("1. Check Balance\n2. Withdraw\n3. Back");
            System.out.print("Choice: ");
            choice = sc.nextInt(); sc.nextLine();
            switch (choice) {
                case 1:
                    System.out.print("Balance: " +  acc.getBalance());
                    break;
                case 2:
                    System.out.print("Amount: ");
                    double a = sc.nextDouble();
                    if (acc.withdraw(a)) {
                        history.push(new Transaction(search, a, "Withdraw"));
                        System.out.println("Success.");
                    } else System.out.println("Failed.");
                    break;
                case 3:
                    System.out.println("Exiting menu...");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        } while(choice != 3);
    }

    public static void adminMenu() {
        int choice;
        do {
            System.out.println("--- Admin Menu ---");
            System.out.println("1. Process Account Request\n2. View Bill Queue\n3. Back");
            System.out.print("Choice: ");
            choice = sc.nextInt(); sc.nextLine();
            switch (choice) {
                case 1:
                    processRequest();
                    displayPending();
                    break;
                case 2:
                    displayQueue();
                    break;
                case 3:
                    System.out.println("Exiting menu...");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }while(choice != 3);
    }


    public static void submitRequest(BankAccount acc) {
        accountRequest.add(acc);
        System.out.println("Request submitted!");
    }

    public static void processRequest() {
        if (!accountRequest.isEmpty()) {
            BankAccount req = accountRequest.poll();
            accounts.add(req);

            System.out.println("Processed: " + req.getUsername() + " is now an active member.");
        } else {
            System.out.println("No pending requests to process.");
        }
    }

    public static void displayPending() {
        if (accountRequest.isEmpty()) {
            System.out.println("No pending requests.");
        } else {
            System.out.println("Pending Approval:");
            for (BankAccount req : accountRequest) {
                System.out.println(req);
            }
        }
    }

    public static BankAccount searchByUsername(String username) {
        for (BankAccount a : accounts) {
            if (a.getUsername().equals(username)) {
                return a;
            }
        }
        return null;
    }

    public static void displayAccounts() {
        System.out.println("\nAccounts list:");
        if (accounts.isEmpty()) {
            System.out.println("No accounts have been added!");
        }
        else {
            int count = 1;
            for (BankAccount a : accounts) {
                System.out.println(count + ". " + a);
                count++;
            }
        }
    }

    public static void transactionHandling(String type) {
        System.out.print("Enter username: ");
        String name = sc.nextLine();
        BankAccount acc = searchByUsername(name);
        if(acc == null) {
            System.out.println("Username not found!");
            return;
        }
        System.out.print(type + ": ");
        double amt = sc.nextDouble();
        boolean success = true;
        if (type.equals("Deposit")) {
            acc.deposit(amt);
        } else {
            success = acc.withdraw(amt);
        }
        if (success) {
            history.push(new Transaction(name, amt, type));
            System.out.println(type + " Successful! New Balance: " + acc.getBalance());
        } else {
            System.out.println("Transaction Failed: Insufficient funds.");
        }
        return;
    }

    public static void viewLastTransaction() {
        if (!history.isEmpty()) {
            Transaction t = history.peek();
            System.out.println("Last Action: " + t.type + " of " + t.amount + " by " + t.username);
        } else {
            System.out.println("No history found.");
        }
    }

    public static void undoLastTransaction() {
        if (!history.isEmpty()) {
            Transaction last = history.pop();
            BankAccount acc = searchByUsername(last.username);
            if (last.type.equals("Deposit")) {
                acc.withdraw(last.amount);
            } else {
                acc.deposit(last.amount);
            }
            System.out.println("Undo → " + last.type + " removed ");
            System.out.println("Current Balance: " + acc);
        } else {
            System.out.println("Nothing to undo.");
        }
    }

    public static void addBill() {
        System.out.print("Enter bill name: ");
        String bill = sc.nextLine();
        billQueue.add(bill);
        System.out.println("Added: " + bill + " Bill");
    }

    public static void processBill() {
        if (!billQueue.isEmpty()) {
            String processed = billQueue.poll();
            System.out.println("Processing: " + processed + " Bill");
        } else {
            System.out.println("No bills in the queue to process.");
        }
    }

    public static  void displayQueue() {
        System.out.println("remaining: ");
        for (String bill : billQueue) {
            System.out.println(bill + " Bill");
        }
    }
}
