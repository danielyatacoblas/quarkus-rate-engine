package com.portfolio.rates.domain;

import com.portfolio.rates.domain.RateModels.RateQuote;
import com.portfolio.rates.domain.RateModels.RateRequest;
import com.portfolio.rates.domain.RateModels.RateRule;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class RateCalculator {
    public RateQuote calculate(RateRequest request, List<RateRule> rules) {
        var started = System.nanoTime();
        var rule = rules.stream().filter(candidate -> candidate.matches(request)).findFirst()
                .orElseThrow(() -> new NoMatchingRuleException(request.product()));
        var fee = request.baseAmount().multiply(rule.multiplier()).add(rule.fixedFee())
                .setScale(2, RoundingMode.HALF_UP);
        var total = request.baseAmount().add(fee).setScale(2, RoundingMode.HALF_UP);
        var explanation = List.of(
                "Selected highest-priority matching rule: " + rule.name(),
                "fee = baseAmount × " + rule.multiplier().stripTrailingZeros().toPlainString()
                        + " + " + rule.fixedFee().setScale(2, RoundingMode.HALF_UP),
                "Matched product=" + value(rule.product()) + ", tier=" + value(rule.customerTier())
                        + ", risk=" + value(rule.riskBand()));
        return new RateQuote(UUID.randomUUID(), request.baseAmount().setScale(2, RoundingMode.HALF_UP), fee,
                total, request.currency(), rule.id(), rule.version(), explanation,
                (System.nanoTime() - started) / 1_000, Instant.now());
    }

    private static String value(Object value) { return value == null ? "ANY" : value.toString(); }

    public static final class NoMatchingRuleException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        public NoMatchingRuleException(String product) { super("No active rate rule matches product " + product); }
    }
}
