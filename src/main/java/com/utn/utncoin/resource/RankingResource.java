package com.utn.utncoin.resource;

import com.utn.utncoin.dto.RankingItemResponse;
import com.utn.utncoin.service.RankingService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/ranking")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class RankingResource {

    @Inject
    RankingService rankingService;

    // HU15
    @GET
    public List<RankingItemResponse> obtenerRanking() {
        return rankingService.obtenerRanking();
    }
}
