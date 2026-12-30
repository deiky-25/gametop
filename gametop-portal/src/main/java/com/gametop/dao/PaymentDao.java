package com.gametop.dao;

import com.gametop.model.Payment;

import java.util.Optional;

public interface PaymentDao extends CrudDao<Payment, Long> {
    Optional<Payment> findByOrderId(Long orderId);
}
