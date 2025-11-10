-- Добавление авторов (если таблицы пустые)
INSERT INTO authors (first_name, last_name, middle_name)
SELECT 'Лев', 'Толстой', 'Николаевич'
    WHERE NOT EXISTS (SELECT 1 FROM authors WHERE first_name = 'Лев' AND last_name = 'Толстой');

INSERT INTO authors (first_name, last_name, middle_name)
SELECT 'Федор', 'Достоевский', 'Михайлович'
    WHERE NOT EXISTS (SELECT 1 FROM authors WHERE first_name = 'Федор' AND last_name = 'Достоевский');

INSERT INTO authors (first_name, last_name, middle_name)
SELECT 'Антон', 'Чехов', 'Павлович'
    WHERE NOT EXISTS (SELECT 1 FROM authors WHERE first_name = 'Антон' AND last_name = 'Чехов');

INSERT INTO authors (first_name, last_name)
SELECT 'Александр', 'Пушкин'
    WHERE NOT EXISTS (SELECT 1 FROM authors WHERE first_name = 'Александр' AND last_name = 'Пушкин');

INSERT INTO authors (first_name, last_name)
SELECT 'Николай', 'Гоголь'
    WHERE NOT EXISTS (SELECT 1 FROM authors WHERE first_name = 'Николай' AND last_name = 'Гоголь');

-- Добавление книг (если таблицы пустые)
INSERT INTO books (title, publish_year, author_id)
SELECT 'Война и мир', 1869, id
FROM authors
WHERE first_name = 'Лев' AND last_name = 'Толстой'
  AND NOT EXISTS (SELECT 1 FROM books WHERE title = 'Война и мир');

INSERT INTO books (title, publish_year, author_id)
SELECT 'Анна Каренина', 1877, id
FROM authors
WHERE first_name = 'Лев' AND last_name = 'Толстой'
  AND NOT EXISTS (SELECT 1 FROM books WHERE title = 'Анна Каренина');

INSERT INTO books (title, publish_year, author_id)
SELECT 'Преступление и наказание', 1866, id
FROM authors
WHERE first_name = 'Федор' AND last_name = 'Достоевский'
  AND NOT EXISTS (SELECT 1 FROM books WHERE title = 'Преступление и наказание');

INSERT INTO books (title, publish_year, author_id)
SELECT 'Идиот', 1869, id
FROM authors
WHERE first_name = 'Федор' AND last_name = 'Достоевский'
  AND NOT EXISTS (SELECT 1 FROM books WHERE title = 'Идиот');

INSERT INTO books (title, publish_year, author_id)
SELECT 'Вишневый сад', 1904, id
FROM authors
WHERE first_name = 'Антон' AND last_name = 'Чехов'
  AND NOT EXISTS (SELECT 1 FROM books WHERE title = 'Вишневый сад');

INSERT INTO books (title, publish_year, author_id)
SELECT 'Чайка', 1896, id
FROM authors
WHERE first_name = 'Антон' AND last_name = 'Чехов'
  AND NOT EXISTS (SELECT 1 FROM books WHERE title = 'Чайка');

INSERT INTO books (title, publish_year, author_id)
SELECT 'Евгений Онегин', 1833, id
FROM authors
WHERE first_name = 'Александр' AND last_name = 'Пушкин'
  AND NOT EXISTS (SELECT 1 FROM books WHERE title = 'Евгений Онегин');

INSERT INTO books (title, publish_year, author_id)
SELECT 'Мертвые души', 1842, id
FROM authors
WHERE first_name = 'Николай' AND last_name = 'Гоголь'
  AND NOT EXISTS (SELECT 1 FROM books WHERE title = 'Мертвые души');

INSERT INTO books (title, publish_year, author_id)
SELECT 'Ревизор', 1836, id
FROM authors
WHERE first_name = 'Николай' AND last_name = 'Гоголь'
  AND NOT EXISTS (SELECT 1 FROM books WHERE title = 'Ревизор');