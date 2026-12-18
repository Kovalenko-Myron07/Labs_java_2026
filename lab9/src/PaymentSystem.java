public class PaymentSystem {
    public boolean sendFunds(Wallet sender, Wallet receiver, long sum) {
        if (sender == null || receiver == null) {
            throw new IllegalArgumentException("Некоректні дані рахунків");
        }
        if (sum <= 0 || sender.getAccountNumber() == receiver.getAccountNumber()) {
            return false;
        }

        Wallet first = sender.getAccountNumber() < receiver.getAccountNumber() ? sender : receiver;
        Wallet second = sender.getAccountNumber() < receiver.getAccountNumber() ? receiver : sender;

        first.getLocker().lock();
        try {
            second.getLocker().lock();
            try {
                if (sender.getMoney() >= sum) {
                    sender.debit(sum);
                    receiver.credit(sum);
                    return true;
                }
                return false;
            } finally {
                second.getLocker().unlock();
            }
        } finally {
            first.getLocker().unlock();
        }
    }
}
