package com.gametop.dao;

import com.gametop.model.SupportTicket;
import com.gametop.model.TicketStatus;

import java.util.List;

public interface SupportTicketDao extends CrudDao<SupportTicket, Long> {
    List<SupportTicket> findByUser(Long userId);
    List<SupportTicket> findByStatus(TicketStatus status);
    long countByStatus(TicketStatus status);
}
