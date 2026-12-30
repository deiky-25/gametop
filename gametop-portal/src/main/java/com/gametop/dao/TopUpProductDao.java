package com.gametop.dao;

import com.gametop.model.TopUpProduct;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface TopUpProductDao extends CrudDao<TopUpProduct, Long> {
    List<TopUpProduct> findByGame(Long gameId, boolean activeOnly);
    /** Harga termurah per game: key = gameId. */
    Map<Long, BigDecimal> findStartingPrices();
    long countActive();
}
