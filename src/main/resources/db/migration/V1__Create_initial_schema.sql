CREATE TABLE IF NOT EXISTS users (
    id       BIGSERIAL PRIMARY KEY,
    email    VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS client (
    id    BIGSERIAL PRIMARY KEY,
    name  VARCHAR(255),
    email VARCHAR(255),
    phone VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS provider (
    id      BIGSERIAL PRIMARY KEY,
    name    VARCHAR(255),
    email   VARCHAR(255),
    phone   VARCHAR(255),
    service VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS service_offering (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    price       NUMERIC(10,2) NOT NULL,
    provider_id BIGINT NOT NULL REFERENCES provider(id)
);

CREATE TABLE IF NOT EXISTS booking (
    id         BIGSERIAL PRIMARY KEY,
    service_id BIGINT NOT NULL REFERENCES service_offering(id),
    client_id  BIGINT NOT NULL REFERENCES client(id),
    status     VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6) WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_service_offering_provider ON service_offering(provider_id);
CREATE INDEX IF NOT EXISTS idx_booking_service ON booking(service_id);
CREATE INDEX IF NOT EXISTS idx_booking_client ON booking(client_id);
