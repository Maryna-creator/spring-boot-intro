DELETE FROM books_categories
WHERE book_id IN (SELECT id FROM books WHERE isbn = '9780132350895');

DELETE FROM books
WHERE isbn = '9780132350895';