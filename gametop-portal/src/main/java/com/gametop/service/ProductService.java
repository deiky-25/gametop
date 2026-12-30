package com.gametop.service;

import com.gametop.dao.GameDao;
import com.gametop.dao.TopUpProductDao;
import com.gametop.exception.ResourceNotFoundException;
import com.gametop.exception.ValidationException;
import com.gametop.model.Game;
import com.gametop.model.TopUpProduct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Pengelolaan produk top-up (KF-04, KF-21 s.d. KF-24). */
@Service
public class ProductService {

    private final TopUpProductDao productDao;
    private final GameDao gameDao;

    public ProductService(TopUpProductDao productDao, GameDao gameDao) {
        this.productDao = productDao;
        this.gameDao = gameDao;
    }

    public List<TopUpProduct> findAll() { return productDao.findAll(); }

    public List<TopUpProduct> findByGame(Long gameId) { return productDao.findByGame(gameId, false); }

    public TopUpProduct getById(Long id) {
        return productDao.findById(id).orElseThrow(() -> new ResourceNotFoundException("Produk", id));
    }

    @Transactional
    public TopUpProduct save(Long id, Long gameId, String variant, String productName, String nominal, String priceText,
                             String description, String iconUrl, boolean active) {
        Game game = gameDao.findById(gameId).orElseThrow(() -> new ValidationException("gameId", "Pilih game terlebih dahulu."));
        BigDecimal price = parsePrice(priceText);

        TopUpProduct product = id == null ? new TopUpProduct() : getById(id);
        product.setGame(game);
        product.updateVariant(variant, iconUrl);
        product.updateDetails(productName, nominal, description);
        product.updatePrice(price);
        if (active) product.activate(); else product.deactivate();
        return productDao.save(product);
    }

    /** NumberFormatException diubah menjadi ValidationException yang ramah pengguna. */
    private BigDecimal parsePrice(String text) {
        try {
            String clean = text == null ? "" : text.replaceAll("[^0-9]", "");
            return new BigDecimal(clean);
        } catch (NumberFormatException e) {
            throw new ValidationException("price", "Harga harus berupa angka.");
        }
    }

    @Transactional
    public TopUpProduct toggle(Long id) {
        TopUpProduct p = getById(id);
        p.toggleActive();
        return productDao.save(p);
    }

    @Transactional
    public void delete(Long id) {
        getById(id);
        productDao.deleteById(id);
    }
}
