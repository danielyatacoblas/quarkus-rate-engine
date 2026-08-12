package com.portfolio.rates.domain;

import com.portfolio.rates.domain.RateModels.RateQuote;
import com.portfolio.rates.domain.RateModels.RateRequest;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RateService {
    private final RuleCatalog catalog;
    private final RateCalculator calculator;
    public RateService(RuleCatalog catalog,RateCalculator calculator) { this.catalog=catalog;this.calculator=calculator; }
    public RateQuote quote(RateRequest request) { return calculator.calculate(request,catalog.activeRules()); }
}
