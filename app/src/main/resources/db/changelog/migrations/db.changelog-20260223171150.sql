--liquibase formatted sql
--changeset hgrgustavo:20260223171150
--comment: creating board_column table

CREATE TABLE board_column(
	id BIGSERIAL PRIMARY KEY,
	name VARCHAR(100) NOT NULL,
	"order" INT NOT NULL,
	kind VARCHAR(7),
	board_id BIGINT NOT NULL,
	
	CONSTRAINT fk_board_board_column
		FOREIGN KEY(board_id) 
		REFERENCES board(id)
		ON DELETE CASCADE,
		
	CONSTRAINT unique_board_id_order
		UNIQUE(board_id, "order")
);

--rollback DROP TABLE board_column