CREATE TABLE psh_dispatch
(
    id           BIGINT AUTO_INCREMENT    NOT NULL,
    status       ENUM ('WAITING', 'SENT') NOT NULL,
    source       VARCHAR(50)              NOT NULL,
    source_id    BIGINT                   NOT NULL,
    phone_number BIGINT                   NOT NULL,
    message      VARCHAR(1000)            NOT NULL,
    retry_count  TINYINT                  NOT NULL,
    created_at   DATETIME(6)              NULL,
    updated_at   DATETIME(6)              NULL,
    PRIMARY KEY (id)
);
