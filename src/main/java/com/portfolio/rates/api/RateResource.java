package com.portfolio.rates.api;

import com.portfolio.rates.domain.RateModels.RateRequest;
import com.portfolio.rates.domain.RateService;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/v1/rates")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class RateResource {
    private final RateService service;
    public RateResource(RateService service) { this.service=service; }
    @POST @Path("/quote")
    public Object quote(@Valid RateRequest request) { return service.quote(request); }
}
