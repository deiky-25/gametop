package com.gametop.dao;

import com.gametop.model.Admin;
import com.gametop.model.BankTransferPayment;
import com.gametop.model.Customer;
import com.gametop.model.EWalletPayment;
import com.gametop.model.Game;
import com.gametop.model.GameAccount;
import com.gametop.model.Order;
import com.gametop.model.OrderStatus;
import com.gametop.model.Payment;
import com.gametop.model.PaymentStatus;
import com.gametop.model.PaymentType;
import com.gametop.model.QrisPayment;
import com.gametop.model.RetailPayment;
import com.gametop.model.TopUpProduct;
import com.gametop.model.User;
import com.gametop.model.UserRole;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Pemetaan ResultSet -> objek model. Setiap kolom diberi alias "prefix_kolom" agar
 * query JOIN banyak tabel tidak bentrok nama kolomnya.
 */
final class Mappers {

    static final String[] USER = {"id", "full_name", "email", "password_hash", "phone_number", "role", "active", "created_at"};
    static final String[] GAME = {"id", "name", "publisher", "category", "description", "image_url", "currency_name", "currency_icon", "active"};
    static final String[] PRODUCT = {"id", "game_id", "variant", "product_name", "nominal", "price", "description", "icon_url", "active"};
    static final String[] ACCOUNT = {"id", "game_id", "player_id", "server_id", "nickname", "created_at"};
    static final String[] ORDER = {"id", "order_code", "customer_id", "product_id", "game_account_id", "amount", "contact_phone", "status", "created_at", "updated_at"};
    static final String[] PAYMENT = {"id", "payment_code", "order_id", "payment_type", "amount", "status", "paid_at", "expires_at", "reference_number", "provider_name", "bank_name", "phone_number", "proof_image", "submitted_at", "review_note", "reviewed_at"};

    private Mappers() { }

    /** Menghasilkan "a.id AS a_id, a.name AS a_name, ..." */
    static String cols(String alias, String[] columns) {
        return Arrays.stream(columns).map(c -> alias + "." + c + " AS " + alias + "_" + c).collect(Collectors.joining(", "));
    }

    static LocalDateTime dateTime(ResultSet rs, String col) throws SQLException {
        Timestamp ts = rs.getTimestamp(col);
        return ts == null ? null : ts.toLocalDateTime();
    }

    /** Factory polimorfik: role di database menentukan subclass User yang dibuat. */
    static User user(ResultSet rs, String a) throws SQLException {
        UserRole role = UserRole.valueOf(rs.getString(a + "_role"));
        User u = role == UserRole.ADMIN ? new Admin() : new Customer();
        u.setId(rs.getLong(a + "_id"));
        u.setFullName(rs.getString(a + "_full_name"));
        u.setEmail(rs.getString(a + "_email"));
        u.setPasswordHash(rs.getString(a + "_password_hash"));
        u.setPhoneNumber(rs.getString(a + "_phone_number"));
        u.setActive(rs.getBoolean(a + "_active"));
        u.setCreatedAt(dateTime(rs, a + "_created_at"));
        return u;
    }

    static Game game(ResultSet rs, String a) throws SQLException {
        Game g = new Game();
        g.setId(rs.getLong(a + "_id"));
        g.setName(rs.getString(a + "_name"));
        g.setPublisher(rs.getString(a + "_publisher"));
        g.setCategory(rs.getString(a + "_category"));
        g.setDescription(rs.getString(a + "_description"));
        g.setImageUrl(rs.getString(a + "_image_url"));
        g.setCurrencyName(rs.getString(a + "_currency_name"));
        g.setCurrencyIcon(rs.getString(a + "_currency_icon"));
        g.setActive(rs.getBoolean(a + "_active"));
        return g;
    }

    static TopUpProduct product(ResultSet rs, String a, Game game) throws SQLException {
        TopUpProduct p = new TopUpProduct();
        p.setId(rs.getLong(a + "_id"));
        p.setGame(game);
        p.setVariant(rs.getString(a + "_variant"));
        p.setIconUrl(rs.getString(a + "_icon_url"));
        p.setProductName(rs.getString(a + "_product_name"));
        p.setNominal(rs.getString(a + "_nominal"));
        p.setPrice(rs.getBigDecimal(a + "_price"));
        p.setDescription(rs.getString(a + "_description"));
        p.setActive(rs.getBoolean(a + "_active"));
        return p;
    }

    static GameAccount account(ResultSet rs, String a, Game game) throws SQLException {
        GameAccount acc = new GameAccount();
        acc.setId(rs.getLong(a + "_id"));
        acc.setGame(game);
        acc.setPlayerId(rs.getString(a + "_player_id"));
        acc.setServerId(rs.getString(a + "_server_id"));
        acc.setNickname(rs.getString(a + "_nickname"));
        acc.setCreatedAt(dateTime(rs, a + "_created_at"));
        return acc;
    }

    /** Factory polimorfik: payment_type menentukan subclass Payment. */
    static Payment payment(ResultSet rs, String a, Order order) throws SQLException {
        PaymentType type = PaymentType.valueOf(rs.getString(a + "_payment_type"));
        String provider = rs.getString(a + "_provider_name");
        Payment p = switch (type) {
            case QRIS -> new QrisPayment();
            case BANK_TRANSFER -> {
                BankTransferPayment bt = new BankTransferPayment();
                bt.setBankName(rs.getString(a + "_bank_name"));
                yield bt;
            }
            case EWALLET -> {
                EWalletPayment ew = new EWalletPayment();
                ew.setProviderName(provider);
                ew.setPhoneNumber(rs.getString(a + "_phone_number"));
                yield ew;
            }
            case RETAIL -> {
                RetailPayment rp = new RetailPayment();
                rp.setStoreName(provider);
                yield rp;
            }
        };
        p.setId(rs.getLong(a + "_id"));
        p.setPaymentCode(rs.getString(a + "_payment_code"));
        p.setOrder(order);
        p.setAmount(rs.getBigDecimal(a + "_amount"));
        p.setStatus(PaymentStatus.valueOf(rs.getString(a + "_status")));
        p.setPaidAt(dateTime(rs, a + "_paid_at"));
        p.setExpiresAt(dateTime(rs, a + "_expires_at"));
        p.setReferenceNumber(rs.getString(a + "_reference_number"));
        p.setProofImage(rs.getString(a + "_proof_image"));
        p.setSubmittedAt(dateTime(rs, a + "_submitted_at"));
        p.setReviewNote(rs.getString(a + "_review_note"));
        p.setReviewedAt(dateTime(rs, a + "_reviewed_at"));
        return p;
    }

    static Order order(ResultSet rs, String a) throws SQLException {
        Order o = new Order();
        o.setId(rs.getLong(a + "_id"));
        o.setOrderCode(rs.getString(a + "_order_code"));
        o.setAmount(rs.getBigDecimal(a + "_amount"));
        o.setContactPhone(rs.getString(a + "_contact_phone"));
        o.setStatus(OrderStatus.valueOf(rs.getString(a + "_status")));
        o.setCreatedAt(dateTime(rs, a + "_created_at"));
        o.setUpdatedAt(dateTime(rs, a + "_updated_at"));
        return o;
    }
}
