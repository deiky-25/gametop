package com.gametop.dao;

import com.gametop.model.TopUpProduct;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class JdbcTopUpProductDao extends AbstractJdbcDao<TopUpProduct> implements TopUpProductDao {

    private static final String SELECT = "SELECT " + Mappers.cols("p", Mappers.PRODUCT) + ", " + Mappers.cols("g", Mappers.GAME)
            + " FROM topup_products p JOIN games g ON g.id = p.game_id";

    public JdbcTopUpProductDao(DataSource dataSource) { super(dataSource); }

    @Override protected String tableName() { return "topup_products"; }
    @Override protected String baseSelect() { return SELECT; }
    @Override protected String idColumn() { return "p.id"; }
    @Override protected String defaultOrder() { return "g.name ASC, p.variant ASC, p.price ASC"; }
    @Override protected RowMapper<TopUpProduct> rowMapper() {
        return rs -> Mappers.product(rs, "p", Mappers.game(rs, "g"));
    }

    @Override
    protected TopUpProduct insert(TopUpProduct p) {
        long id = insertAndReturnKey("""
                INSERT INTO topup_products (game_id, variant, product_name, nominal, price, description, icon_url, active)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
                p.getGame().getId(), p.getVariant(), p.getProductName(), p.getNominal(), p.getPrice(), p.getDescription(),
                p.getIconUrl(), p.isActive());
        p.setId(id);
        return p;
    }

    @Override
    protected TopUpProduct update(TopUpProduct p) {
        executeUpdate("""
                UPDATE topup_products SET game_id = ?, variant = ?, product_name = ?, nominal = ?, price = ?, description = ?,
                                          icon_url = ?, active = ?
                WHERE id = ?""",
                p.getGame().getId(), p.getVariant(), p.getProductName(), p.getNominal(), p.getPrice(), p.getDescription(),
                p.getIconUrl(), p.isActive(), p.getId());
        return p;
    }

    @Override
    public List<TopUpProduct> findByGame(Long gameId, boolean activeOnly) {
        return queryList(SELECT + " WHERE p.game_id = ?" + (activeOnly ? " AND p.active = TRUE" : "")
                + " ORDER BY p.price ASC", rowMapper(), gameId);
    }

    @Override
    public Map<Long, BigDecimal> findStartingPrices() {
        Map<Long, BigDecimal> prices = new HashMap<>();
        queryList("SELECT game_id, MIN(price) FROM topup_products WHERE active = TRUE GROUP BY game_id", rs -> {
            prices.put(rs.getLong(1), rs.getBigDecimal(2));
            return null;
        });
        return prices;
    }

    @Override
    public long countActive() {
        return queryLong("SELECT COUNT(*) FROM topup_products WHERE active = TRUE");
    }
}
