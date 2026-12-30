package com.gametop.dao;

import com.gametop.model.SupportTicket;
import com.gametop.model.TicketStatus;
import com.gametop.model.TicketTopic;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;

@Repository
public class JdbcSupportTicketDao extends AbstractJdbcDao<SupportTicket> implements SupportTicketDao {

    private static final String[] TICKET = {"id", "ticket_code", "user_id", "order_code", "topic", "message", "status",
            "admin_reply", "created_at", "updated_at"};
    private static final String SELECT = "SELECT " + Mappers.cols("t", TICKET) + ", " + Mappers.cols("u", Mappers.USER)
            + " FROM support_tickets t JOIN users u ON u.id = t.user_id";

    public JdbcSupportTicketDao(DataSource dataSource) { super(dataSource); }

    @Override protected String tableName() { return "support_tickets"; }
    @Override protected String baseSelect() { return SELECT; }
    @Override protected String idColumn() { return "t.id"; }
    @Override protected String defaultOrder() { return "t.updated_at DESC"; }

    @Override
    protected RowMapper<SupportTicket> rowMapper() {
        return rs -> {
            SupportTicket t = new SupportTicket();
            t.setId(rs.getLong("t_id"));
            t.setTicketCode(rs.getString("t_ticket_code"));
            t.setUser(Mappers.user(rs, "u"));
            t.setOrderCode(rs.getString("t_order_code"));
            t.setTopic(TicketTopic.valueOf(rs.getString("t_topic")));
            t.setMessage(rs.getString("t_message"));
            t.setStatus(TicketStatus.valueOf(rs.getString("t_status")));
            t.setAdminReply(rs.getString("t_admin_reply"));
            t.setCreatedAt(Mappers.dateTime(rs, "t_created_at"));
            t.setUpdatedAt(Mappers.dateTime(rs, "t_updated_at"));
            return t;
        };
    }

    @Override
    protected SupportTicket insert(SupportTicket t) {
        long id = insertAndReturnKey("""
                INSERT INTO support_tickets (ticket_code, user_id, order_code, topic, message, status, admin_reply, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                t.getTicketCode(), t.getUser().getId(), t.getOrderCode(), t.getTopic(), t.getMessage(), t.getStatus(),
                t.getAdminReply(), t.getCreatedAt(), t.getUpdatedAt());
        t.setId(id);
        return t;
    }

    @Override
    protected SupportTicket update(SupportTicket t) {
        executeUpdate("UPDATE support_tickets SET status = ?, admin_reply = ?, updated_at = ? WHERE id = ?",
                t.getStatus(), t.getAdminReply(), t.getUpdatedAt(), t.getId());
        return t;
    }

    @Override
    public List<SupportTicket> findByUser(Long userId) {
        return queryList(SELECT + " WHERE t.user_id = ? ORDER BY t.updated_at DESC", rowMapper(), userId);
    }

    @Override
    public List<SupportTicket> findByStatus(TicketStatus status) {
        if (status == null) return queryList(SELECT + " ORDER BY FIELD(t.status, 'OPEN', 'ANSWERED', 'CLOSED'), t.updated_at DESC", rowMapper());
        return queryList(SELECT + " WHERE t.status = ? ORDER BY t.updated_at DESC", rowMapper(), status);
    }

    @Override
    public long countByStatus(TicketStatus status) {
        return queryLong("SELECT COUNT(*) FROM support_tickets WHERE status = ?", status);
    }
}
