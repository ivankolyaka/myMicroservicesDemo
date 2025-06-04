-- Створення таблиці споживачів
CREATE TABLE IF NOT EXISTS t_consumers (
                                           id_consumer BIGSERIAL PRIMARY KEY,
                                           consumer_type_id BIGINT NOT NULL,
                                           consumer_name VARCHAR(100) NOT NULL,
    consumer_description VARCHAR(500)
    );

-- Створення копії таблиці продуктів
CREATE TABLE IF NOT EXISTS t_products_copy (
                                               id_product BIGINT PRIMARY KEY,
                                               product_type_id BIGINT NOT NULL,
                                               product_name VARCHAR(100) NOT NULL,
    product_description VARCHAR(500)
    );

-- Створення таблиці зв'язків продукт-споживач
CREATE TABLE IF NOT EXISTS tx_products_consumers (
                                                     product_id BIGINT NOT NULL,
                                                     consumer_id BIGINT NOT NULL,
                                                     date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                                     PRIMARY KEY (product_id, consumer_id),
    CONSTRAINT fk_product
    FOREIGN KEY (product_id)
    REFERENCES t_products_copy(id_product),
    CONSTRAINT fk_consumer
    FOREIGN KEY (consumer_id)
    REFERENCES t_consumers(id_consumer)
    );

-- Створення індексів для оптимізації
CREATE INDEX idx_consumers_type_id ON t_consumers(consumer_type_id);
CREATE INDEX idx_consumers_name ON t_consumers(consumer_name);
CREATE INDEX idx_tx_product_id ON tx_products_consumers(product_id);
CREATE INDEX idx_tx_consumer_id ON tx_products_consumers(consumer_id);
