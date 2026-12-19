CREATE DATABASE IF NOT EXISTS ticket_management;
USE ticket_management;
CREATE TABLE IF NOT EXISTS support_tickets (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 title VARCHAR(120) NOT NULL,
 description VARCHAR(2000) NOT NULL,
 category VARCHAR(20) NOT NULL,
 priority VARCHAR(20) NOT NULL,
 status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
 requester_name VARCHAR(80) NOT NULL,
 requester_email VARCHAR(120) NOT NULL,
 assigned_engineer VARCHAR(80),
 created_at DATETIME NOT NULL,
 updated_at DATETIME NOT NULL
);
CREATE TABLE IF NOT EXISTS ticket_comments (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 comment VARCHAR(1000) NOT NULL,
 author VARCHAR(80) NOT NULL,
 ticket_id BIGINT NOT NULL,
 created_at DATETIME NOT NULL,
 CONSTRAINT fk_comment_ticket FOREIGN KEY (ticket_id) REFERENCES support_tickets(id) ON DELETE CASCADE
);
