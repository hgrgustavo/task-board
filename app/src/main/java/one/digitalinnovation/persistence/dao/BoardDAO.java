package one.digitalinnovation.persistence.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import java.util.stream.Stream;

import org.postgresql.jdbc.PgStatement;

import lombok.AllArgsConstructor;
import one.digitalinnovation.persistence.entity.Board;

@AllArgsConstructor
public class BoardDAO {
	public final Connection connection;
	
	public void insert(final Board entity) throws SQLException {
		var sql = "INSERT INTO board (name) VALUES(?)";
		
		try(var statement = connection.prepareStatement(sql)) {
			statement.setString(1, entity.getName());
			statement.executeUpdate();
			
			if(statement instanceof PgStatement impl)
				entity.setId(impl.getLastOID());
		}
	}
	
	public void delete(final Long id) throws SQLException {
		var sql = "DELETE FROM board WHERE id = ?";
		
		try(var statement = connection.prepareStatement(sql)) {
			statement.setLong(1, id);
			statement.executeUpdate();
		}
	}
	
	public Optional<Board> findById(final Long id) throws SQLException {
		var sql = "SELECT id, name FROM board WHERE id = ?";
		
		try(var statement = connection.prepareStatement(sql)) {
			statement.setLong(1, id);
			statement.executeQuery();
			var resultSet = statement.getResultSet();
			
			if(resultSet.next()) {
				var entity = new Board();
				entity.setId(resultSet.getLong("id"));
				entity.setName(resultSet.getString("name"));
				return Optional.of(entity);
			}
			return Optional.empty();
		}
	}
	
	public boolean exists(final Long id) throws SQLException {
		var sql = "SELECT 1 FROM board WHERE id = ?";
		
		try(var statement = connection.prepareStatement(sql)) {
			statement.setLong(1, id);
			statement.executeQuery();
			return statement.getResultSet()
							.next();
		}
	}
}
