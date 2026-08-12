package com.portfolio.rates.api;

import com.portfolio.rates.domain.RateCalculator.NoMatchingRuleException;
import com.portfolio.rates.infra.RateRuleRepository.RuleNotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.net.URI;
import java.time.Instant;
import java.util.Map;

@Provider
public class ApiExceptionMapper implements ExceptionMapper<RuntimeException> {
    @Override public Response toResponse(RuntimeException exception) {
        var notFound=exception instanceof NoMatchingRuleException || exception instanceof RuleNotFoundException;
        var status=notFound?404:500;
        var body=Map.of("type",URI.create("https://portfolio.local/problems/rate-engine"),"title",
                notFound?"Rate rule not found":"Rate engine failure","status",status,"detail",
                exception.getMessage()==null?"Unexpected rate engine failure":exception.getMessage(),"timestamp",Instant.now());
        return Response.status(status).type(MediaType.APPLICATION_JSON).entity(body).build();
    }
}
