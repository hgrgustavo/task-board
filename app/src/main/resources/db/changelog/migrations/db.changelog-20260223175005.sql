--liquibase formatted sql
--changeset hgrgustavo:20260223171150
--comment: creating card table

CREATE TABLE card(
	id BIGSERIAL PRIMARY KEY,
	title VARCHAR(100) NOT NULL,
	description INT NOT NULL,
	"order" INT NOT NULL,	
	board_column_id BIGINT NOT NULL,
	
	CONSTRAINT fk_board_column_card
		FOREIGN KEY(board_column_id) 
		REFERENCES board_column(id)
		ON DELETE CASCADE
);

--rollback DROP TABLE card