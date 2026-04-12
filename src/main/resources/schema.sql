CREATE TABLE IF NOT EXISTS expense (
                                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                       title VARCHAR(255),
    amount DOUBLE,
    category VARCHAR(255),
    date DATE
    );