CREATE TABLE rate_rule (
    id UUID PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    product VARCHAR(40),
    customer_tier VARCHAR(20) CHECK (customer_tier IN ('STANDARD','GOLD','PLATINUM')),
    risk_band VARCHAR(20) CHECK (risk_band IN ('LOW','MEDIUM','HIGH')),
    multiplier NUMERIC(10,6) NOT NULL CHECK (multiplier >= 0),
    fixed_fee NUMERIC(12,2) NOT NULL CHECK (fixed_fee >= 0),
    priority INTEGER NOT NULL,
    version BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE(name,version)
);
CREATE INDEX idx_rate_rule_matching ON rate_rule(active,priority DESC,product,customer_tier,risk_band);

INSERT INTO rate_rule(id,name,product,customer_tier,risk_band,multiplier,fixed_fee,priority,version) VALUES
('00000000-0000-0000-0000-000000000101','PLATINUM_LOW_RISK',NULL,'PLATINUM','LOW',0.005,0.50,100,1),
('00000000-0000-0000-0000-000000000102','HIGH_RISK_SURCHARGE',NULL,NULL,'HIGH',0.035,2.00,90,1),
('00000000-0000-0000-0000-000000000103','EXPRESS_PRODUCT','EXPRESS',NULL,NULL,0.020,1.50,80,1),
('00000000-0000-0000-0000-000000000104','STANDARD_DEFAULT',NULL,NULL,NULL,0.015,1.00,1,1);
