package com.gametop.dao;

import com.gametop.model.GameAccount;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;

@Repository
public class JdbcGameAccountDao extends AbstractJdbcDao<GameAccount> implements GameAccountDao {

    private static final String SELECT = "SELECT " + Mappers.cols("a", Mappers.ACCOUNT) + ", " + Mappers.cols("g", Mappers.GAME)
            + " FROM game_accounts a JOIN games g ON g.id = a.game_id";

    public JdbcGameAccountDao(DataSource dataSource) { super(dataSource); }

    @Override protected String tableName() { return "game_accounts"; }
    @Override protected String baseSelect() { return SELECT; }
    @Override protected String idColumn() { return "a.id"; }
    @Override protected String defaultOrder() { return "a.created_at DESC"; }
    @Override protected RowMapper<GameAccount> rowMapper() {
        return rs -> Mappers.account(rs, "a", Mappers.game(rs, "g"));
    }

    @Override
    protected GameAccount insert(GameAccount a) {
        long id = insertAndReturnKey("""
                INSERT INTO game_accounts (game_id, player_id, server_id, nickname, created_at)
                VALUES (?, ?, ?, ?, ?)""",
                a.getGame().getId(), a.getPlayerId(), a.getServerId(), a.getNickname(), a.getCreatedAt());
        a.setId(id);
        return a;
    }

    @Override
    protected GameAccount update(GameAccount a) {
        executeUpdate("UPDATE game_accounts SET player_id = ?, server_id = ?, nickname = ? WHERE id = ?",
                a.getPlayerId(), a.getServerId(), a.getNickname(), a.getId());
        return a;
    }

    @Override
    public List<GameAccount> findSavedByCustomer(Long customerId, Long gameId, int limit) {
        return queryList("""
                SELECT a.player_id, a.server_id, MAX(a.nickname) AS nickname, MAX(o.created_at) AS last_used
                FROM orders o
                JOIN game_accounts a ON a.id = o.game_account_id
                JOIN topup_products p ON p.id = o.product_id
                WHERE o.customer_id = ? AND p.game_id = ?
                GROUP BY a.player_id, a.server_id
                ORDER BY last_used DESC
                LIMIT ?""",
                rs -> {
                    GameAccount acc = new GameAccount();
                    acc.setPlayerId(rs.getString("player_id"));
                    acc.setServerId(rs.getString("server_id"));
                    acc.setNickname(rs.getString("nickname"));
                    return acc;
                }, customerId, gameId, limit);
    }
}
