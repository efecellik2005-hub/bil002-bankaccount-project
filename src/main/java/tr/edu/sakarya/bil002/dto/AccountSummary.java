package tr.edu.sakarya.bil002.dto;

public class AccountSummary {

    private final double totalDeposited;
    private final double totalWithdrawn;
    private final long transactionCount;

    public AccountSummary(double totalDeposited, double totalWithdrawn, long transactionCount) {
        this.totalDeposited = totalDeposited;
        this.totalWithdrawn = totalWithdrawn;
        this.transactionCount = transactionCount;
    }

    public double getTotalDeposited() {
        return totalDeposited;
    }

    public double getTotalWithdrawn() {
        return totalWithdrawn;
    }

    public long getTransactionCount() {
        return transactionCount;
    }
}
