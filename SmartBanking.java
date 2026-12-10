import java.util.*;

class BankAccount {
    int balance = 10000;

    void depositWithoutSync(int amount) {
        int currentBalance = balance;

        Thread.yield();

        balance = currentBalance + amount;
    }

    void withdrawWithoutSync(int amount) {
        int currentBalance = balance;

        Thread.yield();

        if (currentBalance >= amount) {
            balance = currentBalance - amount;
        }
    }

    synchronized void depositWithSync(int amount) {
        balance = balance + amount;
    }

    synchronized void withdrawWithSync(int amount) {
        if (balance >= amount) {
            balance = balance - amount;
        }
    }
}

class Customer extends Thread {
    BankAccount account;
    boolean deposit;
    boolean useSynchronization;

    Customer(BankAccount account, boolean deposit, boolean useSynchronization) {
        this.account = account;
        this.deposit = deposit;
        this.useSynchronization = useSynchronization;
    }

    public void run() {
        for (int i = 0; i < 1000; i++) {
            if (useSynchronization) {
                if (deposit) {
                    account.depositWithSync(1);
                } else {
                    account.withdrawWithSync(1);
                }
            } else {
                if (deposit) {
                    account.depositWithoutSync(1);
                } else {
                    account.withdrawWithoutSync(1);
                }
            }
        }
    }
}

public class SmartBanking {

    static void runTest(boolean useSynchronization)
            throws InterruptedException {

        BankAccount account = new BankAccount();

        Customer customer1 = new Customer(account, true, useSynchronization);
        Customer customer2 = new Customer(account, true, useSynchronization);
        Customer customer3 = new Customer(account, false, useSynchronization);
        Customer customer4 = new Customer(account, false, useSynchronization);

        customer1.start();
        customer2.start();
        customer3.start();
        customer4.start();

        customer1.join();
        customer2.join();
        customer3.join();
        customer4.join();

        System.out.println("Final Balance: Rs. " + account.balance);
        System.out.println("Expected Balance: Rs. 10000");
    }

    public static void main(String[] args) throws InterruptedException {
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== SMART BANKING SIMULATOR =====");
            System.out.println("1. Run Without Synchronization");
            System.out.println("2. Run With Synchronization");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.println("\nWithout Synchronization:");
                    runTest(false);
                    System.out.println("The final balance may be incorrect "
                            + "because of a race condition.");
                    break;

                case 2:
                    System.out.println("\nWith Synchronization:");
                    runTest(true);
                    System.out.println("Synchronization protects the shared balance.");
                    break;

                case 3:
                    System.out.println("Exiting Smart Banking Simulator.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 3);

        sc.close();
    }
}
