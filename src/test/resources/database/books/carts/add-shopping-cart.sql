INSERT INTO users (id, email, password, first_name, last_name)
VALUES (2, 'cart.user@example.com', '$2a$10$encodedPasswordPlaceholder', 'Cart', 'User');

INSERT INTO users_roles (user_id, role_id)
VALUES (2, (SELECT id FROM roles WHERE name = 'USER'));

INSERT INTO shopping_carts (id, is_deleted)
VALUES (2, false);

INSERT INTO cart_items (id, shopping_cart_id, book_id, quantity)
VALUES (1, 2, 2, 2);