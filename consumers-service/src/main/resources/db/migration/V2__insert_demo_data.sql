-- Вставка демо-даних для споживачів
INSERT INTO t_consumers (consumer_type_id, consumer_name, consumer_description) VALUES
                                                                                    (1, 'Tech Company A', 'Large technology company specializing in software development'),
                                                                                    (2, 'Retail Store B', 'National retail chain with focus on electronics'),
                                                                                    (3, 'Individual Customer C', 'Premium individual customer with high purchase volume'),
                                                                                    (1, 'Startup D', 'Innovative startup in the AI sector'),
                                                                                    (2, 'Online Shop E', 'E-commerce platform for various products');

-- Вставка демо-даних для копій продуктів (мають відповідати Products Service)
INSERT INTO t_products_copy (id_product, product_type_id, product_name, product_description) VALUES
                                                                                                 (1, 1, 'Laptop Dell XPS 15', 'High-performance laptop with Intel Core i7 processor'),
                                                                                                 (2, 1, 'iPhone 14 Pro', 'Latest Apple smartphone with advanced camera system'),
                                                                                                 (3, 2, 'Organic Milk', 'Fresh organic whole milk from local farms'),
                                                                                                 (4, 3, 'Cotton T-Shirt', 'Comfortable 100% cotton t-shirt in various colors'),
                                                                                                 (5, 4, 'Office Chair', 'Ergonomic office chair with lumbar support');

-- Вставка демо-даних для зв'язків продукт-споживач
INSERT INTO tx_products_consumers (product_id, consumer_id) VALUES
                                                                (1, 1), -- Tech Company A споживає Laptop
                                                                (1, 2), -- Retail Store B споживає Laptop
                                                                (2, 2), -- Retail Store B споживає iPhone
                                                                (2, 3), -- Individual Customer C споживає iPhone
                                                                (3, 3), -- Individual Customer C споживає Milk
                                                                (4, 2), -- Retail Store B споживає T-Shirt
                                                                (5, 1), -- Tech Company A споживає Office Chair
                                                                (5, 4); -- Startup D споживає Office Chair