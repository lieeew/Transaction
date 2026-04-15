create  database if not exists `transaction`;

use `transaction`;

CREATE TABLE IF NOT EXISTS tx_record (
    id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    scene        VARCHAR(128) NOT NULL COMMENT '场景标识',
    propagation  VARCHAR(32)  NOT NULL COMMENT '声明的传播级别',
    remark       VARCHAR(512) NULL,
    created_at   DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    KEY idx_tx_record_scene (scene)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
