package com.portfolio.rates.infra;

import com.portfolio.rates.domain.RateModels.CustomerTier;
import com.portfolio.rates.domain.RateModels.RateRule;
import com.portfolio.rates.domain.RateModels.RiskBand;
import io.agroal.api.AgroalDataSource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class RateRuleRepository {
    @Inject AgroalDataSource dataSource;

    public List<RateRule> findActive() {
        var rules = new ArrayList<RateRule>();
        try (var connection=dataSource.getConnection();
             var statement=connection.prepareStatement("""
                     SELECT id,name,product,customer_tier,risk_band,multiplier,fixed_fee,priority,version,active,created_at
                     FROM rate_rule WHERE active=true ORDER BY priority DESC, version DESC, id
                     """); var result=statement.executeQuery()) {
            while (result.next()) rules.add(map(result));
            return List.copyOf(rules);
        } catch (SQLException exception) { throw new IllegalStateException("Cannot load active rate rules", exception); }
    }

    public List<RateRule> findAll() {
        var rules = new ArrayList<RateRule>();
        try (var connection=dataSource.getConnection();
             var statement=connection.prepareStatement("""
                     SELECT id,name,product,customer_tier,risk_band,multiplier,fixed_fee,priority,version,active,created_at
                     FROM rate_rule ORDER BY name, version DESC
                     """); var result=statement.executeQuery()) {
            while (result.next()) rules.add(map(result));
            return List.copyOf(rules);
        } catch (SQLException exception) { throw new IllegalStateException("Cannot load rate rules", exception); }
    }

    @Transactional
    public RateRule create(com.portfolio.rates.domain.RateModels.RuleDefinition definition) {
        var id=UUID.randomUUID();
        try (var connection=dataSource.getConnection();
             var statement=connection.prepareStatement("""
                     INSERT INTO rate_rule(id,name,product,customer_tier,risk_band,multiplier,fixed_fee,priority,version,active)
                     VALUES (?,?,?,?,?,?,?,?,1,true)
                     """)) {
            statement.setObject(1,id); statement.setString(2,definition.name());
            nullable(statement,3,definition.product()); nullable(statement,4,definition.customerTier());
            nullable(statement,5,definition.riskBand()); statement.setBigDecimal(6,definition.multiplier());
            statement.setBigDecimal(7,definition.fixedFee()); statement.setInt(8,definition.priority());
            statement.executeUpdate();
            return find(id).orElseThrow();
        } catch (SQLException exception) { throw new IllegalStateException("Cannot create rate rule", exception); }
    }

    @Transactional
    public void deactivate(UUID id) {
        try (var connection=dataSource.getConnection();
             var statement=connection.prepareStatement("UPDATE rate_rule SET active=false WHERE id=?")) {
            statement.setObject(1,id);
            if (statement.executeUpdate()==0) throw new RuleNotFoundException(id);
        } catch (SQLException exception) { throw new IllegalStateException("Cannot deactivate rate rule", exception); }
    }

    public Optional<RateRule> find(UUID id) {
        try (var connection=dataSource.getConnection();
             var statement=connection.prepareStatement("""
                     SELECT id,name,product,customer_tier,risk_band,multiplier,fixed_fee,priority,version,active,created_at
                     FROM rate_rule WHERE id=?
                     """)) {
            statement.setObject(1,id);
            try (var result=statement.executeQuery()) { return result.next()?Optional.of(map(result)):Optional.empty(); }
        } catch (SQLException exception) { throw new IllegalStateException("Cannot find rate rule", exception); }
    }

    private static void nullable(java.sql.PreparedStatement statement,int index,Object value) throws SQLException {
        if (value==null) statement.setNull(index,Types.VARCHAR); else statement.setString(index,value.toString());
    }
    private static RateRule map(ResultSet result) throws SQLException {
        var tier=result.getString("customer_tier"); var risk=result.getString("risk_band");
        return new RateRule(result.getObject("id",UUID.class),result.getString("name"),result.getString("product"),
                tier==null?null:CustomerTier.valueOf(tier),risk==null?null:RiskBand.valueOf(risk),
                result.getBigDecimal("multiplier"),result.getBigDecimal("fixed_fee"),result.getInt("priority"),
                result.getLong("version"),result.getBoolean("active"),
                result.getObject("created_at",OffsetDateTime.class).toInstant());
    }

    public static final class RuleNotFoundException extends RuntimeException {
        private static final long serialVersionUID=1L;
        public RuleNotFoundException(UUID id) { super("Rate rule not found: "+id); }
    }
}
