package one.digitalinnovation.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import lombok.AllArgsConstructor;
import one.digitalinnovation.dto.BoardColumnDTO;
import one.digitalinnovation.dto.BoardDetailDTO;
import one.digitalinnovation.persistence.dao.BoardColumnDAO;
import one.digitalinnovation.persistence.dao.BoardDAO;
import one.digitalinnovation.persistence.entity.Board;

@AllArgsConstructor
public class BoardQueryService {
	private final Connection connection;
	
	public Optional<Board> findById(final Long id) throws SQLException {
		var dao = new BoardDAO(connection);
		var boardColumnDAO = new BoardColumnDAO(connection);
		var optional = dao.findById(id);
		
		if(optional.isPresent()) {
			var entity = optional.get();
			entity.setBoardColumns(boardColumnDAO.findByBoardId(entity.getId()));
			return Optional.of(entity);
		}
		 
		return Optional.empty();
	}
	
	public Optional<BoardDetailDTO> showBoardDetails(final Long id) throws SQLException {
		var dao = new BoardDAO(connection);
		var boardColumnDAO = new BoardColumnDAO(connection);
		var optional = dao.findById(id);
		
		if(optional.isPresent()) {
			var entity = optional.get();
			entity.setBoardColumns(boardColumnDAO.findByBoardId(entity.getId()));
			List<BoardColumnDTO> columns = boardColumnDAO.findByBoardIdWithDetails(entity.getId());
			var dto = new BoardDetailDTO(entity.getId(), entity.getName(), columns);
			return Optional.of(dto);
		}
		return Optional.empty();
	}
}










