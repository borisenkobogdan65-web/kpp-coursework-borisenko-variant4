DROP DATABASE IF EXISTS library;

CREATE DATABASE library CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE library;

CREATE TABLE edition (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    title            VARCHAR(200) NOT NULL,
    author           VARCHAR(160) NOT NULL,
    publication_year INT          NOT NULL,
    total_copies     INT          NOT NULL,
    available_copies INT          NOT NULL,
    demand_score     DECIMAL(5,2) NOT NULL
);

CREATE TABLE reader (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    card_number VARCHAR(40)  NOT NULL UNIQUE,
    full_name   VARCHAR(160) NOT NULL,
    email       VARCHAR(160)
);

CREATE TABLE reservation (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    edition_id     BIGINT       NOT NULL,
    reader_id      BIGINT       NOT NULL,
    state          VARCHAR(20)  NOT NULL,
    waiting_days   INT          NOT NULL,
    f1             DECIMAL(5,2) NOT NULL,
    f2             DECIMAL(5,2) NOT NULL,
    f3             DECIMAL(5,2) NOT NULL,
    priority_index DECIMAL(5,2) NOT NULL,
    FOREIGN KEY (edition_id) REFERENCES edition(id),
    FOREIGN KEY (reader_id)  REFERENCES reader(id)
);

CREATE TABLE loan (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    reservation_id BIGINT NOT NULL,
    issue_date     DATE   NOT NULL,
    due_date       DATE   NOT NULL,
    FOREIGN KEY (reservation_id) REFERENCES reservation(id)
);

INSERT INTO edition (title, author, publication_year, total_copies, available_copies, demand_score) VALUES
('Тіні забутих предків', 'М. Коцюбинський', 2012, 5, 1, 80),
('Clean Code', 'Robert Martin', 2008, 4, 3, 55);

INSERT INTO reader (card_number, full_name, email) VALUES
('LIB-0001', 'Шевченко Олена Петрівна', 'olena.shevchenko@example.com'),
('LIB-0002', 'Мельник Андрій Ігорович', 'andrii.melnyk@example.com');

INSERT INTO reservation (edition_id, reader_id, state, waiting_days, f1, f2, f3, priority_index) VALUES
(1, 1, 'CREATED',   4, 40.00, 80.00, 80.00, 64.00),
(2, 2, 'COMPLETED', 10, 100.00, 55.00, 25.00, 65.50);

INSERT INTO loan (reservation_id, issue_date, due_date) VALUES
(2, '2026-11-02', '2026-11-16');
