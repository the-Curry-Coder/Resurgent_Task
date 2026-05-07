import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Task1 {

    public List<LoanAccount> getOverdueLoans(List<LoanAccount> accounts) {

        // FIX: was null, NPE on .add()
        List<LoanAccount> result = new ArrayList<>();

        // FIX: guard against null input list
        if (accounts == null) return result;

        Date now = new Date();

        for (LoanAccount account : accounts) {
            // FIX: dueDate can be null for restructured accounts (per field comment) -> NPE on .before()
            if (account.getDueDate() == null) continue;

            if (account.getDueDate().before(now)
                    && account.getOutstandingBalance() > 0) {
                result.add(account);
            }
        }
        return result;
    }

    // stub so file compiles standalone
    static class LoanAccount {
        private Date dueDate;
        private double outstandingBalance;
        private String accountId;

        public Date getDueDate() { return dueDate; }
        public double getOutstandingBalance() { return outstandingBalance; }
        public String getAccountId() { return accountId; }
    }
}
