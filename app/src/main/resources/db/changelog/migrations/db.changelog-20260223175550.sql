--liquibase formatted sql
--changeset hgrgustavo:20260223171150
--comment: creating block table

CREATE TABLE block(
	id BIGSERIAL PRIMARY KEY,
	
	block_reason TEXT,
	blocked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	
	unblock_reason TEXT,
	unblocked_at TIMESTAMP,
	
	card_id BIGINT NOT NULL,
	
	CONSTRAINT fk_card_block
		FOREIGN KEY(card_id) 
		REFERENCES card(id)
		ON DELETE CASCADE
);

--rollback DROP TABLE block