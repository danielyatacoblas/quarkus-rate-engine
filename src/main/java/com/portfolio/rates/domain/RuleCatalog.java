package com.portfolio.rates.domain;

import com.portfolio.rates.domain.RateModels.RateRule;
import com.portfolio.rates.infra.RateRuleRepository;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class RuleCatalog {
    private final RateRuleRepository repository;
    public RuleCatalog(RateRuleRepository repository) { this.repository=repository; }

    @CacheResult(cacheName="rate-rules")
    public List<RateRule> activeRules() { return repository.findActive(); }

    @CacheInvalidateAll(cacheName="rate-rules")
    public void invalidate() { }
}
