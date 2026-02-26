--liquibase formatted sql
--changeset hgrgustavo:20260225212620
--comment: set unblock_reason nullable

ALTER TABLE block
	ALTER COLUMN unblock_reason SET DATA TYPE TEXT;
	ALTER COLUMN unblock_reason DROP NOT NULL;

--rollback DROP TABLE block