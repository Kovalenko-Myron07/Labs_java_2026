import java.util.concurrent.locks.ReentrantLock;

public class Wallet {
    private final int accountNumber;
    private long money;
    private final ReentrantLock locker = new ReentrantLock();

    public Wallet(int accountNumber, long startMoney) {
        if (startMoney < 0) {
            throw new IllegalArgumentException("Баланс не може бути меншим за нуль");
        }
        this.accountNumber = accountNumber;
        this.money = startMoney;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public long getMoney() {
        return money;
    }

    public ReentrantLock getLocker() {
        return locker;
    }

    public void debit(long sum) {
        if (sum < 0 || money < sum) {
            throw new IllegalStateException("Помилка списання коштів з рахунку №" + accountNumber);
        }
        money -= sum;
    }

    public void credit(long sum) {
        if (sum < 0) {
            throw new IllegalArgumentException("Сума поповнення має бути додатною");
        }
        money += sum;
    }
}
