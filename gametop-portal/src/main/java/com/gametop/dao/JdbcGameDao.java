package com.gametop.dao;

import com.gametop.model.Game;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JdbcGameDao extends AbstractJdbcDao<Game> implements GameDao {

    private static final String SELECT = "SELECT " + Mappers.cols("g", Mappers.GAME) + " FROM games g";

    public JdbcGameDao(DataSource dataSource) { super(dataSource); }

    @Override protected String tableName() { return "games"; }
    @Override protected String baseSelect() { return SELECT; }
    @Override protected String idColumn() { return "g.id"; }
    @Override protected String defaultOrder() { return "g.name ASC"; }
    @Override protected RowMapper<Game> rowMapper() { return rs -> Mappers.game(rs, "g"); }

    @Override
    protected Game insert(Game g) {
        long id = insertAndReturnKey("""
                INSERT INTO games (name, publisher, category, description, image_url, currency_name, currency_icon, active)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
                g.getName(), g.getPublisher(), g.getCategory(), g.getDescription(), g.getImageUrl(),
                g.getCurrencyName(), g.getCurrencyIcon(), g.isActive());
        g.setId(id);
        return g;
    }

    @Override
    protected Game update(Game g) {
        executeUpdate("""
                UPDATE games SET name = ?, publisher = ?, category = ?, description = ?, image_url = ?,
                                 currency_name = ?, currency_icon = ?, active = ?
                WHERE id = ?""",
                g.getName(), g.getPublisher(), g.getCategory(), g.getDescription(), g.getImageUrl(),
                g.getCurrencyName(), g.getCurrencyIcon(), g.isActive(), g.getId());
        return g;
    }

    /** Pencarian dinamis: query dirakit sesuai filter, parameter tetap lewat PreparedStatement. */
    @Override
    public List<Game> search(String keyword, String category, boolean activeOnly) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (activeOnly) sql.append(" AND g.active = TRUE");
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(g.name) LIKE ? OR LOWER(g.publisher) LIKE ?)");
            params.add(like(keyword));
            params.add(like(keyword));
        }
        if (category != null && !category.isBlank()) {
            sql.append(" AND g.category = ?");
            params.add(category);
        }
        sql.append(" ORDER BY g.name ASC");
        return queryList(sql.toString(), rowMapper(), params.toArray());
    }

    @Override
    public List<String> findCategories() {
        return queryList("SELECT DISTINCT category FROM games WHERE active = TRUE ORDER BY category", rs -> rs.getString(1));
    }

    /** Game terpopuler berdasarkan jumlah pesanan (LEFT JOIN + GROUP BY). */
    @Override
    public List<Game> findPopular(int limit) {
        return queryList(SELECT + " " + """
                 LEFT JOIN topup_products p ON p.game_id = g.id
                 LEFT JOIN orders o ON o.product_id = p.id AND o.status <> 'CANCELLED'
                 WHERE g.active = TRUE
                 GROUP BY g.id, g.name, g.publisher, g.category, g.description, g.image_url, g.currency_name, g.currency_icon, g.active
                 ORDER BY COUNT(o.id) DESC, g.name ASC
                 LIMIT ?""", rowMapper(), limit);
    }

    @Override
    public long countActive() {
        return queryLong("SELECT COUNT(*) FROM games WHERE active = TRUE");
    }

    @Override
    public boolean existsByName(String name, Long excludeId) {
        return queryLong("SELECT COUNT(*) FROM games WHERE LOWER(name) = ? AND id <> ?",
                name.trim().toLowerCase(), excludeId == null ? -1L : excludeId) > 0;
    }
}
