package com.portfolio.rates.domain;

import com.portfolio.rates.domain.RateModels.CustomerTier;
import com.portfolio.rates.domain.RateModels.RateRequest;
import com.portfolio.rates.domain.RateModels.RateRule;
import com.portfolio.rates.domain.RateModels.RiskBand;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RateCalculatorTest {
    private final RateCalculator calculator=new RateCalculator();
    @Test void choosesFirstMatchingPriorityAndRoundsMoney() {
        var preferred=new RateRule(UUID.randomUUID(),"preferred",null,CustomerTier.PLATINUM,RiskBand.LOW,
                new BigDecimal("0.005"),new BigDecimal("0.50"),100,3,true,Instant.now());
        var fallback=new RateRule(UUID.randomUUID(),"fallback",null,null,null,
                new BigDecimal("0.02"),BigDecimal.ONE,1,1,true,Instant.now());
        var request=new RateRequest("EXPRESS",CustomerTier.PLATINUM,RiskBand.LOW,new BigDecimal("100.00"),"PEN");
        var quote=calculator.calculate(request,List.of(preferred,fallback));
        assertThat(quote.fee()).isEqualByComparingTo("1.00");
        assertThat(quote.total()).isEqualByComparingTo("101.00");
        assertThat(quote.appliedRuleId()).isEqualTo(preferred.id());
    }
}
