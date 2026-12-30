-- ======================================================
--  GameTop - skema database (MariaDB / MySQL)
--  6 tabel inti sesuai rancangan laporan Bab 3.9
--  + support_tickets untuk fitur Bantuan
-- ======================================================

CREATE TABLE IF NOT EXISTS users (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    phone_number   VARCHAR(20),
    role           VARCHAR(20)  NOT NULL,
    active         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_users_role CHECK (role IN ('CUSTOMER', 'ADMIN'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS games (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(100) NOT NULL UNIQUE,
    publisher    VARCHAR(100) NOT NULL,
    category     VARCHAR(50)  NOT NULL,
    description  TEXT,
    image_url    VARCHAR(255),
    currency_name VARCHAR(50)  NOT NULL DEFAULT 'Diamonds',
    currency_icon VARCHAR(255),
    active       BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS topup_products (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    game_id       BIGINT        NOT NULL,
    variant       VARCHAR(50)   NOT NULL DEFAULT 'Diamonds',
    product_name  VARCHAR(100)  NOT NULL,
    nominal       VARCHAR(50)   NOT NULL,
    price         DECIMAL(12,2) NOT NULL,
    description   TEXT,
    icon_url      VARCHAR(255),
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_products_game FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE,
    CONSTRAINT chk_products_price CHECK (price > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS game_accounts (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    game_id     BIGINT       NOT NULL,
    player_id   VARCHAR(100) NOT NULL,
    server_id   VARCHAR(100),
    nickname    VARCHAR(100),
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_accounts_game FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS orders (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_code       VARCHAR(50)   NOT NULL UNIQUE,
    customer_id      BIGINT        NOT NULL,
    product_id       BIGINT        NOT NULL,
    game_account_id  BIGINT        NOT NULL UNIQUE,
    amount           DECIMAL(12,2) NOT NULL,
    contact_phone    VARCHAR(20),
    status           VARCHAR(30)   NOT NULL,
    created_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_orders_product  FOREIGN KEY (product_id) REFERENCES topup_products(id) ON DELETE RESTRICT,
    CONSTRAINT fk_orders_account  FOREIGN KEY (game_account_id) REFERENCES game_accounts(id) ON DELETE RESTRICT,
    INDEX idx_orders_customer (customer_id),
    INDEX idx_orders_status (status),
    INDEX idx_orders_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS payments (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_code      VARCHAR(50)   NOT NULL UNIQUE,
    order_id          BIGINT        NOT NULL UNIQUE,
    payment_type      VARCHAR(30)   NOT NULL,
    amount            DECIMAL(12,2) NOT NULL,
    status            VARCHAR(20)   NOT NULL,
    paid_at           DATETIME,
    expires_at        DATETIME,
    reference_number  VARCHAR(255),
    provider_name     VARCHAR(50),
    bank_name         VARCHAR(50),
    phone_number      VARCHAR(20),
    proof_image       VARCHAR(255),
    submitted_at      DATETIME,
    review_note       VARCHAR(500),
    reviewed_at       DATETIME,
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS support_tickets (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_code  VARCHAR(20)  NOT NULL UNIQUE,
    user_id      BIGINT       NOT NULL,
    order_code   VARCHAR(50),
    topic        VARCHAR(30)  NOT NULL,
    message      TEXT         NOT NULL,
    status       VARCHAR(20)  NOT NULL,
    admin_reply  TEXT,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tickets_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_tickets_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Penanda versi katalog (dipakai DatabaseInitializer untuk menambah game baru tanpa menghapus data)
CREATE TABLE IF NOT EXISTS app_meta (
    meta_key    VARCHAR(50)  PRIMARY KEY,
    meta_value  VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Slide banner promo/event di halaman utama (dikelola Admin)
CREATE TABLE IF NOT EXISTS banners (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    tag          VARCHAR(40),
    title        VARCHAR(80)  NOT NULL,
    highlight    VARCHAR(60),
    description  VARCHAR(220),
    button_text  VARCHAR(30)  NOT NULL,
    link_url     VARCHAR(255) NOT NULL,
    image_url    VARCHAR(255),
    theme        VARCHAR(20)  NOT NULL DEFAULT 'UNGU',
    sort_order   INT          NOT NULL DEFAULT 0,
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
