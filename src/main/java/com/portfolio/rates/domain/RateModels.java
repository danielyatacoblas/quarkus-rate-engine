package com.portfolio.rates.domain;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class RateModels {
    private RateModels() { }

    public record RateRequest(
            @NotBlank @Size(max=40) String product,
            @NotNull CustomerTier customerTier,
            @NotNull RiskBand riskBand,
            @NotNull @DecimalMin("0.01") BigDecimal baseAmount,
            @NotBlank @Pattern(regexp="[A-Z]{3}") String currency) { }

    public record RateQuote(UUID quoteId, BigDecimal baseAmount, BigDecimal fee, BigDecimal total,
                            String currency, UUID appliedRuleId, long ruleVersion,
                            List<String> explanation, long evaluationMicros, Instant evaluatedAt) { }

    public record RuleDefinition(
            @NotBlank @Size(max=80) String name,
            @Size(max=40) String product,
            CustomerTier customerTier,
            RiskBand riskBand,
            @NotNull @DecimalMin("0.0000") BigDecimal multiplier,
            @NotNull @DecimalMin("0.00") BigDecimal fixedFee,
            int priority) { }

    public record RateRule(UUID id, String name, String product, CustomerTier customerTier,
                           RiskBand riskBand, BigDecimal multiplier, BigDecimal fixedFee,
                           int priority, long version, boolean active, Instant createdAt) {
        public boolean matches(RateRequest request) {
            return (product == null || product.equalsIgnoreCase(request.product()))
                    && (customerTier == null || customerTier == request.customerTier())
                    && (riskBand == null || riskBand == request.riskBand());
        }
    }

    public enum CustomerTier { STANDARD, GOLD, PLATINUM }
    public enum RiskBand { LOW, MEDIUM, HIGH }
}
