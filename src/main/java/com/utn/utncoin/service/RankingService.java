package com.utn.utncoin.service;

import com.utn.utncoin.dto.RankingItemResponse;

import java.util.List;

public interface RankingService {
    // HU15
    List<RankingItemResponse> obtenerRanking();
}
