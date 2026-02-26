package one.digitalinnovation.service;

import java.sql.Connection;
import java.sql.SQLException;

import lombok.AllArgsConstructor;
import one.digitalinnovation.persistence.dao.BoardColumnDAO;
import one.digitalinnovation.persistence.dao.BoardDAO;
import one.digitalinnovation.persistence.entity.Board;

@AllArgsConstructor
public class BoardService {
	private final Connection connection;
	
	public void delete(final Long id) throws SQLException {
		var dao = new BoardDAO(connection);
		
		try {
			dao.delete(id);
			connection.commit();
		} catch(SQLException e) {
			connection.rollback();
			throw e;
		}
	}
	
	public void insert(final Board entity) throws SQLException {
		var dao = new BoardDAO(connection);
		var boardColumnDAO = new BoardColumnDAO(connection);
		
		try {
			dao.insert(entity);
			var columns = entity.getBoardColumns()
				.stream()
				.map(column -> { 
					column.setBoard(entity);
					return column;
				}).toList();
			
			for(var column: columns) {
				boardColumnDAO.insert(column);
			}
			
			connection.commit();
			
		} catch(SQLException e) {
			connection.rollback();
			throw e;
		}
	}

}
