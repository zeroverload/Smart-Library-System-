-- =========================
-- USERS
-- =========================
CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     username VARCHAR(100) NOT NULL UNIQUE,
                                     password VARCHAR(255),
                                     name VARCHAR(100),
                                     role VARCHAR(20),
                                     status VARCHAR(20),
                                     contact VARCHAR(100),
                                     avatar VARCHAR(255),
                                     joined_date DATE
);

-- =========================
-- BOOKS
-- =========================
CREATE TABLE IF NOT EXISTS books (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     isbn VARCHAR(50),
                                     title VARCHAR(255),
                                     author VARCHAR(255),
                                     publisher VARCHAR(255),
                                     publish_date DATE,
                                     category VARCHAR(100),
                                     status VARCHAR(50),
                                     cover_url VARCHAR(1000),
                                     location VARCHAR(100),
                                     description VARCHAR(2000)
);

-- =========================
-- BORROW RECORDS
-- =========================
CREATE TABLE IF NOT EXISTS borrow_records (
                                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                              user_id BIGINT NOT NULL,
                                              book_id BIGINT NOT NULL,
                                              borrow_date DATE,
                                              due_date DATE,
                                              return_date DATE,
                                              status VARCHAR(50),
                                              fine DOUBLE
);

-- =========================
-- RESERVATIONS
-- =========================
CREATE TABLE IF NOT EXISTS reservation (
                                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                           user_id BIGINT NOT NULL,
                                           book_id BIGINT NOT NULL,
                                           reservation_time DATETIME,
                                           status VARCHAR(50)
);

-- =========================
-- REVIEWS
-- =========================
CREATE TABLE IF NOT EXISTS review (
                                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                      book_id BIGINT NOT NULL,
                                      user_id BIGINT NOT NULL,
                                      content VARCHAR(2000),
                                      rating INT,
                                      created_at DATETIME
);

-- =========================
-- SYSTEM SETTINGS（单例）
-- =========================
CREATE TABLE IF NOT EXISTS system_settings (
                                               id BIGINT PRIMARY KEY,
                                               daily_fine DOUBLE,
                                               max_borrow_limit INT,
                                               library_announcement VARCHAR(500),
                                               maintenance_mode BOOLEAN
);

ALTER TABLE users
    CONVERT TO CHARACTER SET utf8mb4
        COLLATE utf8mb4_unicode_ci;
ALTER TABLE books CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE system_settings CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;




-- USERS
INSERT INTO users (id, username, password, name, role, status, contact, avatar, joined_date)
VALUES
    (1, 'admin', '123456', '管理员', 'admin', 'active', 'admin@test.com', '', CURDATE()),
    (2, 'reader', '123456', '普通读者', 'reader', 'active', 'reader@test.com', '', CURDATE());

-- BOOKS
INSERT INTO books (id, isbn, title, author, publisher, publish_date, category, status, cover_url, location, description)
VALUES
    (1, '978730000001', 'Java 程序设计', '张三', '清华大学出版社', '2022-01-01', '计算机', 'available', '', 'A区-01', 'Java 基础教材'),
    (2, '978730000002', 'Spring Boot 实战', '李四', '机械工业出版社', '2023-03-01', '计算机', 'available', '', 'A区-02', 'Spring Boot 实战指南');

-- SYSTEM SETTINGS（必须 id=1）
INSERT INTO system_settings (id, daily_fine, max_borrow_limit, library_announcement, maintenance_mode)
VALUES
    (1, 1.0, 5, '欢迎使用图书馆系统', false);







