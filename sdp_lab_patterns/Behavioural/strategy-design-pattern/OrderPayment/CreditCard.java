/**
 * Domain entity model representing a credit card with cardholder details and balance.
 */
public class CreditCard {

    private final String number;
    private final String date;
    private final String cvv;
    private int amount;

    public CreditCard(String number, String date, String cvv) {
        this(number, date, cvv, 100_000);
    }

    public CreditCard(String number, String date, String cvv, int amount) {
        this.number = number;
        this.date = date;
        this.cvv = cvv;
        this.amount = amount;
    }

    public String getNumber() {
        return number;
    }

    public String getDate() {
        return date;
    }

    public String getCvv() {
        return cvv;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
