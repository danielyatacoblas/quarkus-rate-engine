package com.portfolio.rates.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

@QuarkusTest
class RateResourceTest {
    @Test void evaluatesSeededRuleAndExposesExplanation() {
        given().contentType("application/json").body("""
                {"product":"EXPRESS","customerTier":"PLATINUM","riskBand":"LOW","baseAmount":100,"currency":"PEN"}
                """).when().post("/api/v1/rates/quote").then().statusCode(200)
                .body("fee",equalTo(1.00f)).body("total",equalTo(101.00f))
                .body("appliedRuleId",equalTo("00000000-0000-0000-0000-000000000101"))
                .body("explanation",hasSize(3));
    }
    @Test void validatesInput() {
        given().contentType("application/json").body("""
                {"product":"","customerTier":"STANDARD","riskBand":"LOW","baseAmount":0,"currency":"pen"}
                """).when().post("/api/v1/rates/quote").then().statusCode(400);
    }
}
