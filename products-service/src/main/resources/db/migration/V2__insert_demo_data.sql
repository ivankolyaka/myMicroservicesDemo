--Вставка демо-даних для типів продуктів
INSERT INTO tc_product_types (product_type_name) VALUES
                                                     ('Electronics'),
                                                     ('Food'),
                                                     ('Clothing'),
                                                     ('Furniture'),
                                                     ('Books');

-- Вставка демо-даних для продуктів
INSERT INTO t_products (product_type_id, product_name, product_description) VALUES
         (1, 'Laptop Dell XPS 15', 'High-performance laptop with Intel Core i7 processor'),
         (1, 'iPhone 14 Pro', 'Latest Apple smartphone with advanced camera system'),
         (2, 'Organic Milk', 'Fresh organic whole milk from local farms'),
         (3, 'Cotton T-Shirt', 'Comfortable 100% cotton t-shirt in various colors'),
         (4, 'Office Chair', 'Ergonomic office chair with lumbar support')

