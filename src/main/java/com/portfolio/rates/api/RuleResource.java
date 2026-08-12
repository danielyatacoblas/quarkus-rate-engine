package com.portfolio.rates.api;

import com.portfolio.rates.domain.RateModels.RuleDefinition;
import com.portfolio.rates.domain.RuleCatalog;
import com.portfolio.rates.infra.RateRuleRepository;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.UUID;

@Path("/api/v1/rules")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class RuleResource {
    private final RateRuleRepository repository;
    private final RuleCatalog catalog;
    public RuleResource(RateRuleRepository repository,RuleCatalog catalog) { this.repository=repository;this.catalog=catalog; }

    @GET public Object all() { return repository.findAll(); }
    @POST public Response create(@Valid RuleDefinition definition) {
        var rule=repository.create(definition);catalog.invalidate();return Response.status(201).entity(rule).build();
    }
    @DELETE @Path("/{id}") public Response deactivate(@PathParam("id") UUID id) {
        repository.deactivate(id);catalog.invalidate();return Response.noContent().build();
    }
}
