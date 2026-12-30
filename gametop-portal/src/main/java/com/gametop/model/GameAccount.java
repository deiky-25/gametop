package com.gametop.model;

import com.gametop.exception.ValidationException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** GameAccount — informasi akun game tujuan sebuah pesanan. */
public class GameAccount implements Identifiable<Long>, Validatable {

    private static final String PLAYER_ID_PATTERN = "^[A-Za-z0-9#._-]{3,30}$";
    private static final String SERVER_ID_PATTERN = "^[A-Za-z0-9 ._-]{1,30}$";

    private Long id;
    private Game game;
    private String playerId;
    private String serverId;
    private String nickname;
    private LocalDateTime createdAt;

    public GameAccount() {
        this.createdAt = LocalDateTime.now();
    }

    public GameAccount(Game game, String playerId, String serverId, String nickname) {
        this();
        this.game = game;
        updateAccountInfo(playerId, serverId, nickname);
    }

    public void updateAccountInfo(String playerId, String serverId, String nickname) {
        this.playerId = playerId == null ? null : playerId.trim();
        this.serverId = (serverId == null || serverId.isBlank()) ? null : serverId.trim();
        this.nickname = (nickname == null || nickname.isBlank()) ? null : nickname.trim();
    }

    /** true bila seluruh data akun valid. */
    @Override
    public boolean validateData() {
        return collectErrors().isEmpty();
    }

    /** Validasi yang melempar ValidationException beserta detail per-field. */
    public void validateOrThrow() {
        Map<String, String> errors = collectErrors();
        if (!errors.isEmpty()) throw new ValidationException(errors);
    }

    private Map<String, String> collectErrors() {
        Map<String, String> errors = new LinkedHashMap<>();
        if (game == null) errors.put("game", "Game tujuan tidak ditemukan.");
        if (playerId == null || playerId.isBlank()) errors.put("playerId", "Player ID wajib diisi.");
        else if (!playerId.matches(PLAYER_ID_PATTERN)) errors.put("playerId", "Player ID 3-30 karakter (huruf, angka, # . _ -).");
        if (serverId != null && !serverId.matches(SERVER_ID_PATTERN)) errors.put("serverId", "Server ID tidak valid.");
        if (nickname != null && nickname.length() > 100) errors.put("nickname", "Nickname maksimal 100 karakter.");
        return errors;
    }

    /** Teks tujuan yang ringkas, mis. "12345678 (2001)". */
    public String getDisplayTarget() {
        return serverId == null ? playerId : playerId + " (" + serverId + ")";
    }

    // ===== getter & setter =====
    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }
    public String getPlayerId() { return playerId; }
    public void setPlayerId(String playerId) { this.playerId = playerId; }
    public String getServerId() { return serverId; }
    public void setServerId(String serverId) { this.serverId = serverId; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
