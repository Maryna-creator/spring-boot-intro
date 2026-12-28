DELETE FROM books_categories
WHERE category_id IN (SELECT id FROM categories WHERE name = 'Programming');

DELETE FROM categories
WHERE name = 'Programming';