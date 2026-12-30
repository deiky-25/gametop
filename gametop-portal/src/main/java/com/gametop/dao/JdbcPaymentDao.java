package com.gametop.dao;

import com.gametop.model.BankTransferPayment;
import com.gametop.model.EWalletPayment;
import com.gametop.model.Payment;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Optional;

@Repository
public class JdbcPaymentDao extends AbstractJdbcDao<Payment> implements PaymentDao {

    private static final String SELECT = "SELECT " + Mappers.cols("pay", Mappers.PAYMENT) + " FROM payments pay";

    public JdbcPaymentDao(DataSource dataSource) { super(dataSource); }

    @Override protected String tableName() { return "payments"; }
    @Override protected String baseSelect() { return SELECT; }
    @Override protected String idColumn() { return "pay.id"; }
    @Override protected String defaultOrder() { return "pay.id DESC"; }
    @Override protected RowMapper<Payment> rowMapper() { return rs -> Mappers.payment(rs, "pay", null); }

    @Override
    protected Payment insert(Payment p) {
        long id = insertAndReturnKey("""
                INSERT INTO payments (payment_code, order_id, payment_type, amount, status, paid_at, expires_at,
                                      reference_number, provider_name, bank_name, phone_number,
                                      proof_image, submitted_at, review_note, reviewed_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                p.getPaymentCode(), p.getOrder().getId(), p.getPaymentType(), p.getAmount(), p.getStatus(),
                p.getPaidAt(), p.getExpiresAt(), p.getReferenceNumber(), providerOf(p), bankOf(p), phoneOf(p),
                p.getProofImage(), p.getSubmittedAt(), p.getReviewNote(), p.getReviewedAt());
        p.setId(id);
        return p;
    }

    @Override
    protected Payment update(Payment p) {
        executeUpdate("""
                UPDATE payments SET payment_code = ?, payment_type = ?, amount = ?, status = ?, paid_at = ?, expires_at = ?,
                                    reference_number = ?, provider_name = ?, bank_name = ?, phone_number = ?,
                                    proof_image = ?, submitted_at = ?, review_note = ?, reviewed_at = ?
                WHERE id = ?""",
                p.getPaymentCode(), p.getPaymentType(), p.getAmount(), p.getStatus(), p.getPaidAt(), p.getExpiresAt(),
                p.getReferenceNumber(), providerOf(p), bankOf(p), phoneOf(p),
                p.getProofImage(), p.getSubmittedAt(), p.getReviewNote(), p.getReviewedAt(), p.getId());
        return p;
    }

    /** E-wallet, minimarket, dan QRIS menyimpan nama kanal di provider_name; virtual account di bank_name. */
    private static String providerOf(Payment p) {
        return p instanceof BankTransferPayment ? null : p.getChannelName();
    }

    private static String phoneOf(Payment p) {
        return p instanceof EWalletPayment ew ? ew.getPhoneNumber() : null;
    }

    private static String bankOf(Payment p) {
        return p instanceof BankTransferPayment bt ? bt.getBankName() : null;
    }

    @Override
    public Optional<Payment> findByOrderId(Long orderId) {
        return queryOne(SELECT + " WHERE pay.order_id = ?", rowMapper(), orderId);
    }
}
