package service;

import interfaces.FineStrategy;
import model.Loan;

import java.util.HashMap;
import java.util.Map;

/** Member 1 (SRP) - Selects the calculator for a loan using Member 2's OCP strategies. */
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
        // A grace flag only changes the rate for a category with a grace policy.
        if (loan.hasGracePeriod()) {
            calculator = grace.getOrDefault(type, calculator);
        }
        if (calculator == null) {
            throw new IllegalArgumentException("No fine policy for " + type);
        }
        return calculator;
    }
}
