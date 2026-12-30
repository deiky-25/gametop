package com.gametop.service;

import com.gametop.dao.OrderDao;
import com.gametop.dao.SupportTicketDao;
import com.gametop.exception.ResourceNotFoundException;
import com.gametop.exception.ValidationException;
import com.gametop.model.Order;
import com.gametop.model.SupportTicket;
import com.gametop.model.TicketStatus;
import com.gametop.model.TicketTopic;
import com.gametop.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Fitur Bantuan: pengguna mengirim tiket, Admin membalas dan menutupnya. */
@Service
public class SupportService {

    private final SupportTicketDao ticketDao;
    private final OrderDao orderDao;

    public SupportService(SupportTicketDao ticketDao, OrderDao orderDao) {
        this.ticketDao = ticketDao;
        this.orderDao = orderDao;
    }

    @Transactional
    public SupportTicket create(User user, TicketTopic topic, String orderCode, String message) {
        SupportTicket ticket = new SupportTicket(user, topic, orderCode, message);
        if (ticket.getOrderCode() != null) {
            Order order = orderDao.findByCode(ticket.getOrderCode())
                    .orElseThrow(() -> new ValidationException("orderCode", "Kode pesanan tidak ditemukan."));
            if (!user.isAdmin() && !order.isOwnedBy(user)) {
                throw new ValidationException("orderCode", "Kode pesanan ini bukan milik akunmu.");
            }
        }
        return ticketDao.save(ticket);
    }

    public List<SupportTicket> forUser(User user) {
        return ticketDao.findByUser(user.getId());
    }

    public List<SupportTicket> list(TicketStatus status) {
        return ticketDao.findByStatus(status);
    }

    public Map<TicketStatus, Long> countByStatus() {
        Map<TicketStatus, Long> counts = new EnumMap<>(TicketStatus.class);
        for (TicketStatus s : TicketStatus.values()) counts.put(s, ticketDao.countByStatus(s));
        return counts;
    }

    public SupportTicket get(Long id) {
        return ticketDao.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tiket", id));
    }

    @Transactional
    public SupportTicket reply(Long id, String text) {
        SupportTicket t = get(id);
        t.reply(text);
        return ticketDao.save(t);
    }

    @Transactional
    public SupportTicket close(Long id, User actor) {
        SupportTicket t = get(id);
        if (!actor.isAdmin() && !t.isOwnedBy(actor)) throw new ResourceNotFoundException("Tiket", id);
        t.close();
        return ticketDao.save(t);
    }
}
