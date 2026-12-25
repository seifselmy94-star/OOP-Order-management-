public class CardPayment implements PaymentMethod {

    private final String cardHolderName;
    private final String cardNumber;
    private double availableLimit;

    public CardPayment(String cardHolderName, String cardNumber, double availableLimit) {
        if (cardHolderName == null || cardHolderName.isBlank()) {
            throw new IllegalArgumentException("Card holder name must not be null or blank");
        }
        if (cardNumber == null || cardNumber.length() != 16 || !isAllDigits(cardNumber)) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        }
        if (availableLimit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than 0");
        }
        this.cardHolderName = cardHolderName;
        this.cardNumber = cardNumber;
        this.availableLimit = availableLimit;
    }

    @Override
    public String getName() {
        return "Card ending " + cardNumber.substring(12);
    }

    @Override
    public double calculateFee(double orderTotal) {
        return orderTotal * 0.02;
    }

    @Override
    public boolean pay(double amount) {
        if (availableLimit >= amount) {
            availableLimit -= amount;
            return true;
        }
        return false;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public double getAvailableLimit() {
        return availableLimit;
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
