public class WalletPayment implements PaymentMethod {

    private final String phoneNumber;
    private double balance;

    public WalletPayment(String phoneNumber, double balance) {
        if (phoneNumber == null || phoneNumber.length() != 11 || !phoneNumber.startsWith("01") || !isAllDigits(phoneNumber)) {
            throw new IllegalArgumentException("Phone number must be 11 digits and start with 01.");
        }
        if (balance < 0) {
            throw new IllegalArgumentException("Balance must be 0 or more.");
        }
        this.phoneNumber = phoneNumber;
        this.balance = balance;
    }


    @Override
    public String getName() {
        return "Wallet " + phoneNumber;
    }

    @Override
    public double calculateFee(double orderTotal) {
        return 0.00;
    }

    @Override
    public boolean pay(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    private boolean isAllDigits(String s) {
        for (char c : s.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }
}
