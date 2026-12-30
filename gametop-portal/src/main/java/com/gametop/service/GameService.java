package com.gametop.service;

import com.gametop.dao.GameDao;
import com.gametop.dao.TopUpProductDao;
import com.gametop.exception.DuplicateDataException;
import com.gametop.exception.ResourceNotFoundException;
import com.gametop.model.Game;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Katalog & pengelolaan Game (KF-02, KF-03, KF-17 s.d. KF-20). */
@Service
public class GameService {

    private final GameDao gameDao;
    private final TopUpProductDao productDao;

    public GameService(GameDao gameDao, TopUpProductDao productDao) {
        this.gameDao = gameDao;
        this.productDao = productDao;
    }

    public List<Game> findAll() { return gameDao.findAll(); }

    public List<Game> searchActive(String keyword, String category) {
        return gameDao.search(keyword, category, true);
    }

    public List<Game> searchAll(String keyword) {
        return gameDao.search(keyword, null, false);
    }

    /** Game aktif dikelompokkan per kategori (TreeMap -> kategori terurut alfabetis). */
    public Map<String, List<Game>> groupByCategory() {
        return gameDao.search(null, null, true).stream()
                .collect(Collectors.groupingBy(Game::getCategory, TreeMap::new, Collectors.toList()));
    }

    public List<String> categories() { return gameDao.findCategories(); }

    public List<Game> popular(int limit) { return gameDao.findPopular(limit); }


    public Map<Long, BigDecimal> startingPrices() { return productDao.findStartingPrices(); }

    public Game getById(Long id) {
        return gameDao.findById(id).orElseThrow(() -> new ResourceNotFoundException("Game", id));
    }

    /** Untuk Customer: game nonaktif dianggap tidak ditemukan. */
    public Game getAvailable(Long id) {
        Game game = getById(id);
        if (!game.isAvailable()) throw new ResourceNotFoundException("Game", id);
        game.setProducts(productDao.findByGame(id, true));
        return game;
    }

    @Transactional
    public Game save(Long id, String name, String publisher, String category, String description, String imageUrl,
                     String currencyName, String currencyIcon, boolean active) {
        Game game = id == null ? new Game() : getById(id);
        game.updateDetails(name, publisher, category, description, imageUrl);
        game.updateCurrency(currencyName, currencyIcon);
        if (gameDao.existsByName(game.getName(), id)) {
            throw new DuplicateDataException("Game dengan nama '" + game.getName() + "' sudah ada.");
        }
        if (active) game.activate(); else game.deactivate();
        return gameDao.save(game);
    }

    @Transactional
    public Game toggle(Long id) {
        Game game = getById(id);
        game.toggleActive();
        return gameDao.save(game);
    }

    @Transactional
    public void delete(Long id) {
        getById(id);
        gameDao.deleteById(id);
    }

    /** Ringkasan jumlah game per kategori untuk admin. */
    public Map<String, Long> countPerCategory() {
        return gameDao.findAll().stream()
                .collect(Collectors.groupingBy(Game::getCategory, LinkedHashMap::new, Collectors.counting()));
    }
}
