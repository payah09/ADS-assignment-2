public class BankAccount {
    private String accountNumber;
    private String username;
    private Double balance;

    public BankAccount(String accountNumber, String username, Double balance) {
        this.accountNumber = accountNumber;
        this.username = username;
        this.balance = balance;
    }
    public void deposit(Double amount) {
        if (amount > 0) {
            this.balance += amount;
        }
        else {
            System.out.println("Invalid amount!");
        }
    }
    public boolean withdraw(Double amount) {
        if (amount > 0 && balance >= amount) {
            this.balance -= amount;
            return true;
        }
        return false;
    }
    public String getUsername() {
        return username;
    }
    public Double getBalance() {
        return balance;
    }
    @Override
    public String toString() {
        return username + " – Balance: " + balance;
    }
}
