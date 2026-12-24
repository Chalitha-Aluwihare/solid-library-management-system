package service;

import interfaces.FineStrategy;
import model.Loan;

import java.util.HashMap;
import java.util.Map;

/** Selects a calculator using the borrower category and the grace period on the loan. */
public class FinePolicies {
    private final Map<String, FineCalculator> standard = new HashMap<>();
    private final Map<String, FineCalculator> grace = new HashMap<>();

    public void register(String memberType, FineStrategy strategy) {
        standard.put(memberType, new FineCalculator(strategy));
    }

    public void registerGracePeriod(String memberType, FineStrategy strategy) {
        grace.put(memberType, new FineCalculator(strategy));
    }

    public FineCalculator forLoan(Loan loan) {
        String type = loan.getMember().getType();
        FineCalculator calculator = standard.get(type);
        // Keep the standard rate if this category has no grace policy.
        if (loan.hasGracePeriod()) {
            calculator = grace.getOrDefault(type, calculator);
        }
        if (calculator == null) {
            throw new IllegalArgumentException("No fine policy for " + type);
        }
        return calculator;
    }
}
