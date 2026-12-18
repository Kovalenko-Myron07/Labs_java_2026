import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;

public class TransferStressTest {
    public static void main(String[] args) throws InterruptedException {
        final int TOTAL_WALLETS = 150;
        final int TOTAL_THREADS = 3000;
        final int MAX_BALANCE = 15_000;

        PaymentSystem system = new PaymentSystem();
        List<Wallet> wallets = new ArrayList<>(TOTAL_WALLETS);

        for (int i = 0; i < TOTAL_WALLETS; i++) {
            long randomBalance = ThreadLocalRandom.current().nextLong(MAX_BALANCE + 1);
            wallets.add(new Wallet(i + 1, randomBalance));
        }

        long sumBefore = computeOverallMoney(wallets);
        System.out.println("Загальний баланс ДО переказів:    " + sumBefore);

        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch doneSignal = new CountDownLatch(TOTAL_THREADS);

        for (int i = 0; i < TOTAL_THREADS; i++) {
            Thread worker = new Thread(() -> {
                try {
                    startSignal.await(); 
                    ThreadLocalRandom rnd = ThreadLocalRandom.current();
                    Wallet from = wallets.get(rnd.nextInt(TOTAL_WALLETS));
                    Wallet to = wallets.get(rnd.nextInt(TOTAL_WALLETS));
                    long amount = rnd.nextLong(1, 700);
                    system.sendFunds(from, to, amount);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneSignal.countDown();
                }
            });
            worker.start();
        }

        startSignal.countDown(); 
        doneSignal.await();     

        long sumAfter = computeOverallMoney(wallets);
        boolean negativeExists = wallets.stream().anyMatch(w -> w.getMoney() < 0);

        System.out.println("Загальний баланс ПІСЛЯ переказів: " + sumAfter);
        System.out.println("Виявлено від'ємний баланс:        " + negativeExists);
        System.out.println("Цілісність коштів збережено:      " + (sumBefore == sumAfter));
    }

    private static long computeOverallMoney(List<Wallet> list) {
        long total = 0;
        for (Wallet w : list) {
            total += w.getMoney();
        }
        return total;
    }
}
