-- ===== AUTHORS =====
INSERT INTO authors (id, first_name, last_name) VALUES (1, 'George', 'Orwell');
INSERT INTO authors (id, first_name, last_name) VALUES (2, 'J.K.', 'Rowling');
INSERT INTO authors (id, first_name, last_name) VALUES (3, 'Isaac', 'Asimov');
INSERT INTO authors (id, first_name, last_name) VALUES (4, 'Agatha', 'Christie');

-- ===== BOOKS =====
INSERT INTO books (id, title, isbn, description, published_date, total_copies, available_copies)
VALUES
    (1, '1984', '9780451524935', 'Dystopian novel about surveillance and control.', '1949-06-08', 5, 4),
    (2, 'Harry Potter and the Philosopher''s Stone', '9780747532699', 'Fantasy novel about a young wizard.', '1997-06-26', 10, 9),
    (3, 'Foundation', '9780553293357', 'Classic sci-fi novel about the fall of a galactic empire.', '1951-06-01', 8, 7),
    (4, 'Murder on the Orient Express', '9780007119318', 'Detective mystery featuring Hercule Poirot.', '1934-01-01', 6, 6);

-- ===== BOOK GENRES (New Section) =====
-- 1984 (ID 1)
INSERT INTO book_genres (book_id, genre) VALUES (1, 'SCIENCE_FICTION');
INSERT INTO book_genres (book_id, genre) VALUES (1, 'FICTION');

-- Harry Potter (ID 2)
INSERT INTO book_genres (book_id, genre) VALUES (2, 'FANTASY');
INSERT INTO book_genres (book_id, genre) VALUES (2, 'CHILDREN');

-- Foundation (ID 3)
INSERT INTO book_genres (book_id, genre) VALUES (3, 'SCIENCE_FICTION');

-- Murder on the Orient Express (ID 4)
INSERT INTO book_genres (book_id, genre) VALUES (4, 'MYSTERY');
INSERT INTO book_genres (book_id, genre) VALUES (4, 'FICTION');

-- ===== MANY-TO-MANY (BOOK ↔ AUTHOR) =====
-- References the explicit IDs we set above
INSERT INTO book_author (book_id, author_id) VALUES (1, 1);
INSERT INTO book_author (book_id, author_id) VALUES (2, 2);
INSERT INTO book_author (book_id, author_id) VALUES (3, 3);
INSERT INTO book_author (book_id, author_id) VALUES (4, 4);

-- ===== USERS =====
INSERT INTO users (id, username, email, password, role, first_name, last_name)
VALUES
    (3, 'john_doe', 'john@example.com', 'password', 'ROLE_MEMBER', 'John', 'Doe'),
    (4, 'emma_reader', 'emma@example.com', 'password', 'ROLE_MEMBER', 'Emma', 'Reader'),
    (5, 'charles_b', 'charles@example.com', 'password', 'ROLE_MEMBER', 'Charles', 'Bookman'),
    (6, 'luna_l', 'luna@example.com', 'password', 'ROLE_MEMBER', 'Luna', 'Lovebooks');

-- ===== COMMENTS =====
INSERT INTO comments (id, text, created_at, user_id, book_id)
VALUES
    (1, 'A timeless classic that still feels relevant today.', CURRENT_TIMESTAMP, 3, 1),
    (2, 'Absolutely loved the magical world of Hogwarts!', CURRENT_TIMESTAMP, 4, 2),
    (3, 'Brilliant writing and deep philosophical ideas.', CURRENT_TIMESTAMP, 5, 3),
    (4, 'The ending completely surprised me — a true masterpiece.', CURRENT_TIMESTAMP, 6, 4),
    (5, '1984 makes me appreciate freedom more than ever.', CURRENT_TIMESTAMP, 6, 1);

-- ===== ORDERS =====
INSERT INTO orders (id, borrow_date, due_date, return_date, user_id, book_id)
VALUES
    (1, '2025-11-01', '2025-11-15', NULL, 3, 1),
    (2, '2025-11-05', '2025-11-19', NULL, 4, 2),
    (3, '2025-11-07', '2025-11-21', NULL, 5, 3),
    (4, '2025-10-01', '2025-10-15', '2025-10-14', 6, 2),
    (5, '2025-10-10', '2025-10-24', '2025-10-23', 3, 1),
    (6, '2025-09-15', '2025-09-29', '2025-09-28', 4, 4);


SELECT setval('authors_seq', 4);
SELECT setval('books_seq', 4);
SELECT setval('users_seq', 6);
SELECT setval('comments_seq', 5);
SELECT setval('orders_seq', 6);