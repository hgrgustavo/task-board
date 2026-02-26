package one.digitalinnovation.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

import lombok.AllArgsConstructor;
import one.digitalinnovation.persistence.dao.BoardColumnDAO;
import one.digitalinnovation.persistence.entity.BoardColumn;

@AllArgsConstructor
public class BoardColumnQueryService {
	private final Connection connection;
	
	public Optional<BoardColumn> findById(final Long id) throws SQLException {
		var dao = new BoardColumnDAO(connection);
		return dao.findById(id);
	}
}