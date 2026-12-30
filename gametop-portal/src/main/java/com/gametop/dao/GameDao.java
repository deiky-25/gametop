package com.gametop.dao;

import com.gametop.model.Game;

import java.util.List;

public interface GameDao extends CrudDao<Game, Long> {
    List<Game> search(String keyword, String category, boolean activeOnly);
    List<String> findCategories();
    List<Game> findPopular(int limit);
    long countActive();
    boolean existsByName(String name, Long excludeId);
}
