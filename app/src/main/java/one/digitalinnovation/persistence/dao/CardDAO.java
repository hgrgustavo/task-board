package one.digitalinnovation.persistence.dao;

import static java.util.Objects.nonNull;
import static java.util.Optional.empty;
import static java.util.Optional.of;
import static one.digitalinnovation.persistence.converter.OffsetDateTimeConverter.toOffsetDateTime;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

import org.postgresql.jdbc.PgStatement;

import lombok.AllArgsConstructor;
import one.digitalinnovation.dto.CardDetailsDTO;
import one.digitalinnovation.persistence.entity.Card;

@AllArgsConstructor
public class CardDAO {
	private Connection connection;
	
	public Card insert(final Card entity) throws SQLException {
		var sql = "INSERT INTO card (title, description, board_column_id) VALUES (?, ?, ?);";
		try(var statement = connection.prepareStatement(sql)) {
			var i = 1;
			statement.setString(i++, entity.getTitle());
			statement.setString(i++, entity.getDescription());
			statement.setLong(i, entity.getBoardColumn().getId());
			
			if(statement instanceof PgStatement impl)
				entity.setId(impl.getLastOID());
		}
		return entity;
	}
	
	public Optional<CardDetailsDTO> findById(final Long id) throws SQLException {
		var sql = 
				""" 
				SELECT c.id,
					   c.title,
				       c.description,
				       b.blocked_at,
				       b.block_reason,
				       c.board_column_id,
				       bc.name AS column_name,
					   -- Subquery para contar os bloqueios de forma independente
				       (SELECT COUNT(c.id) 
						  FROM blocks sub_b 
				         WHERE sub_b.card_id = c.id) AS blocks_amount
				 FROM card c
				INNER JOIN board_column bc 
				   ON bc.id = c.board_column_id
				 LEFT JOIN blocks b 
				   ON c.id = b.card_id 
				  AND b.unblocked_at IS NULL -- Aqui pegamos o bloqueio ATUAL (ativo)
				WHERE c.id = ?
				""";
		
		try(var statement = connection.prepareStatement(sql)) {
			statement.setLong(1, id);
			statement.executeQuery();
			var resultSet = statement.getResultSet();
			
			if(resultSet.next()) {
				var dto = new CardDetailsDTO(
						resultSet.getLong("c.id"),
						resultSet.getString("c.title"),
						resultSet.getString("c.description"),
						nonNull(resultSet.getString("b.block_reason")),
						toOffsetDateTime(resultSet.getTimestamp("b.blocked_at")),
						resultSet.getString("b.block_reason"),
						resultSet.getInt("blocks_amount"),
						resultSet.getLong("c.board_column_id"),
						resultSet.getString("bc.name")
				);
				return of(dto);
			}
		}
		return empty();
	}
	
	public void moveToColumn(final Long cardId, final Long columnId) throws SQLException {
		var sql = "UPDATE card SET board_column = ? WHERE id = ?;";
		
		try(var statement = connection.prepareStatement(sql)) {
			var i = 1;
			statement.setLong(i++, columnId);
			statement.setLong(i, cardId);
			statement.executeUpdate();
		}
	}
}








