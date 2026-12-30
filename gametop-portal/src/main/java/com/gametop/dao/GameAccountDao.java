package com.gametop.dao;

import com.gametop.model.GameAccount;

import java.util.List;

public interface GameAccountDao extends CrudDao<GameAccount, Long> {

    /** ID game yang pernah dipakai customer untuk game tertentu (terbaru dulu, tanpa duplikat). */
    List<GameAccount> findSavedByCustomer(Long customerId, Long gameId, int limit);
}
