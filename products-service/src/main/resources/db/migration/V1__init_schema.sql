-- Створення таблиці типів продуктів
CREATE TABLE IF NOT EXISTS tc_product_types (
                                                id_product_type BIGSERIAL PRIMARY KEY,
                                                product_type_name VARCHAR(50) NOT NULL
    );

-- Створення таблиці продуктів
CREATE TABLE IF NOT EXISTS t_products (
                                          id_product BIGSERIAL PRIMARY KEY,
                                          product_type_id BIGINT NOT NULL,
                                          product_name VARCHAR(100) NOT NULL,
    product_description VARCHAR(500),
    CONSTRAINT fk_product_type
    FOREIGN KEY (product_type_id)
    REFERENCES tc_product_types(id_product_type)
    );

-- Створення індексів для оптимізації
CREATE INDEX idx_products_type_id ON t_products(product_type_id);
CREATE INDEX idx_products_name ON t_products(product_name);