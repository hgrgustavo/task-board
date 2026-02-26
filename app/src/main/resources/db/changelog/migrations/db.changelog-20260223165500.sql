--liquibase formatted sql
--changeset hgrgustavo:20260223165500
--comment: creating board table

CREATE TABLE board(
	id BIGSERIAL PRIMARY KEY,
	name VARCHAR(100) NOT NULL
);

--rollback DROP TABLE board