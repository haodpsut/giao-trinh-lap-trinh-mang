-- Code 3.2: tao CSDL cua bai tap slide tr.176
-- Chay: mysql -u root -p < csdl.sql
CREATE DATABASE IF NOT EXISTS studentmanagement
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE studentmanagement;

CREATE TABLE IF NOT EXISTS Students (
  ID   INT PRIMARY KEY,
  Name VARCHAR(50) NOT NULL,
  Math INT, Phys INT, Chem INT,
  Aver DOUBLE
);

INSERT INTO Students VALUES (1, 'An', 9, 8, 8, 8.33),
                            (2, 'Bình', 7, 6, 8, 7.0);

-- tai khoan rieng cho ung dung, khong dung root
CREATE USER IF NOT EXISTS 'ltm'@'localhost' IDENTIFIED BY 'ltm2026';
GRANT SELECT, INSERT, UPDATE, DELETE ON studentmanagement.*
  TO 'ltm'@'localhost';
