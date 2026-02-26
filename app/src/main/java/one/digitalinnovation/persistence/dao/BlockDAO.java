package one.digitalinnovation.persistence.dao;

import static java.time.OffsetDateTime.now;
import static one.digitalinnovation.persistence.converter.OffsetDateTimeConverter.toTimestamp;

import java.sql.Connection;
import java.sql.SQLException;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class BlockDAO {
	private final Connection connection;
	
	public void block(final Long cardId, final String reason) throws SQLException {
		var sql = "INSERT INTO block (blocked_at, block_reason, card_id) VALUES (?, ?, ?);";
		
		try(var statement = connection.prepareStatement(sql)) {
			var i = 1;
			statement.setTimestamp(i++, toTimestamp(now()));
			statement.setString(i++, reason);
			statement.setLong(i, cardId);
			statement.executeUpdate();
		}
	}
	
	public void unblock(final Long cardId, final String reason) throws SQLException {
		var sql = "UPDATE block SET unblocked_at = ?, unblock_reason = ? WHERE card_id = ? AND unblock_reason IS NULL;";
		
		try(var statement = connection.prepareStatement(sql)) {
			var i = 1;
			statement.setTimestamp(i++, toTimestamp(now()));
			statement.setString(i++, reason);
			statement.setLong(i, cardId);
			statement.executeUpdate();
		}
	}
}
