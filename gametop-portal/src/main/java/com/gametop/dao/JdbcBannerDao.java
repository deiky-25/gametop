package com.gametop.dao;

import com.gametop.model.Banner;
import com.gametop.model.BannerTheme;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;

@Repository
public class JdbcBannerDao extends AbstractJdbcDao<Banner> implements BannerDao {

    private static final String SELECT = "SELECT id, tag, title, highlight, description, button_text, link_url, image_url, "
            + "theme, sort_order, active, created_at FROM banners";

    public JdbcBannerDao(DataSource dataSource) { super(dataSource); }

    @Override protected String tableName() { return "banners"; }
    @Override protected String baseSelect() { return SELECT; }
    @Override protected String idColumn() { return "id"; }
    @Override protected String defaultOrder() { return "sort_order, id"; }

    @Override
    protected RowMapper<Banner> rowMapper() {
        return rs -> {
            Banner b = new Banner();
            b.setId(rs.getLong("id"));
            b.setTag(rs.getString("tag"));
            b.setTitle(rs.getString("title"));
            b.setHighlight(rs.getString("highlight"));
            b.setDescription(rs.getString("description"));
            b.setButtonText(rs.getString("button_text"));
            b.setLinkUrl(rs.getString("link_url"));
            b.setImageUrl(rs.getString("image_url"));
            b.setTheme(BannerTheme.valueOf(rs.getString("theme")));
            b.setSortOrder(rs.getInt("sort_order"));
            b.setActive(rs.getBoolean("active"));
            b.setCreatedAt(Mappers.dateTime(rs, "created_at"));
            return b;
        };
    }

    @Override
    protected Banner insert(Banner b) {
        long id = insertAndReturnKey("""
                INSERT INTO banners (tag, title, highlight, description, button_text, link_url, image_url, theme, sort_order, active)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                b.getTag(), b.getTitle(), b.getHighlight(), b.getDescription(), b.getButtonText(), b.getLinkUrl(),
                b.getImageUrl(), b.getTheme(), b.getSortOrder(), b.isActive());
        b.setId(id);
        return b;
    }

    @Override
    protected Banner update(Banner b) {
        executeUpdate("""
                UPDATE banners SET tag = ?, title = ?, highlight = ?, description = ?, button_text = ?, link_url = ?,
                image_url = ?, theme = ?, sort_order = ?, active = ? WHERE id = ?""",
                b.getTag(), b.getTitle(), b.getHighlight(), b.getDescription(), b.getButtonText(), b.getLinkUrl(),
                b.getImageUrl(), b.getTheme(), b.getSortOrder(), b.isActive(), b.getId());
        return b;
    }

    @Override
    public List<Banner> findActive() {
        return queryList(SELECT + " WHERE active = TRUE ORDER BY sort_order, id", rowMapper());
    }
}
