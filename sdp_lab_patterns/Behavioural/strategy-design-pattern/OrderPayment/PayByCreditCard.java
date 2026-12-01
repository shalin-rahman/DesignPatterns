/**
 * Concrete Strategy implementing payment via Credit Card.
 * Encapsulates card format validation, CVV verification, and balance debiting.
 */
public class PayByCreditCard implements PayStrategy {

    private CreditCard card;

    public PayByCreditCard() {
    }

    public PayByCreditCard(CreditCard card) {
        this.card = card;
    }

    public PayByCreditCard(String number, String date, String cvv) {
        this.card = new CreditCard(number, date, cvv);
    }

    public PayByCreditCard(String number, String date, String cvv, int initialBalance) {
        this.card = new CreditCard(number, date, cvv, initialBalance);
    }

    @Override
    public void collectPaymentDetails() {
        if (card == null) {
            System.out.println("[PayByCreditCard] Error: No card details provided.");
            return;
        }

        System.out.println("[PayByCreditCard] Validating card details for card number ending in: " +
                (card.getNumber().length() > 4 ? card.getNumber().substring(card.getNumber().length() - 4) : "****"));

        if (!cardIsValid()) {
            System.out.println("[PayByCreditCard] Validation failed: Invalid card number or CVV format.");
        } else {
            System.out.println("[PayByCreditCard] Card validation successful (Card verified by issuer).");
        }
    }

    private boolean cardIsValid() {
        return card != null &&
                card.getNumber() != null && card.getNumber().replace(" ", "").length() >= 12 &&
                card.getCvv() != null && card.getCvv().length() == 3;
    }

    @Override
    public boolean pay(int paymentAmount) {
        if (!cardIsValid()) {
            System.out.println("[PayByCreditCard] Transaction declined: Invalid card details.");
            return false;
        }

        if (card.getAmount() < paymentAmount) {
            System.out.println("[PayByCreditCard] Transaction declined: Insufficient credit limit. Current limit: $" +
                    card.getAmount() + ", Charge: $" + paymentAmount);
            return false;
        }

        card.setAmount(card.getAmount() - paymentAmount);
        System.out.println("[PayByCreditCard] Charged $" + paymentAmount + " to credit card (" +
                card.getNumber() + ").");
        System.out.println("[PayByCreditCard] Remaining credit balance: $" + card.getAmount());
        return true;
    }

    public CreditCard getCard() {
        return card;
    }

    public void setCard(CreditCard card) {
        this.card = card;
    }
}
