package one.digitalinnovation.service;

import static one.digitalinnovation.persistence.entity.BoardColumnKind.CANCEL;
import static one.digitalinnovation.persistence.entity.BoardColumnKind.FINAL;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import lombok.AllArgsConstructor;
import one.digitalinnovation.dto.BoardColumnInfoDTO;
import one.digitalinnovation.dto.CardDetailsDTO;
import one.digitalinnovation.exception.CardBlockedException;
import one.digitalinnovation.exception.CardFinishedException;
import one.digitalinnovation.exception.EntityNotFoundException;
import one.digitalinnovation.persistence.dao.BlockDAO;
import one.digitalinnovation.persistence.dao.CardDAO;
import one.digitalinnovation.persistence.entity.BoardColumnKind;
import one.digitalinnovation.persistence.entity.Card;

@AllArgsConstructor
public class CardService {
	private final Connection connection;

	public Card insert(final Card entity) throws SQLException {
		try {
			var dao = new CardDAO(connection);
			dao.insert(entity);
			connection.commit();
			return entity;
		} catch(SQLException e) {
			connection.rollback();
			throw e;
		}
	}

	public void moveToNextColumn(final Long cardId, final List<BoardColumnInfoDTO> boardColumnInfoDTO) throws SQLException {
		try {
			var dao = new CardDAO(connection);
			var optional = dao.findById(cardId);

			var dto = optional.orElseThrow(
				() -> new EntityNotFoundException("O card de id %s não foi encontrado"
						.formatted(cardId))
			);

			if(dto.blocked()) {
				throw new CardBlockedException(
						"O card %s está bloqueado, é necessário desbloquea-lo novamente para mover"
							.formatted(cardId));
			}

			var boardColumn = boardColumnInfoDTO.stream()
				.filter(bc -> bc.id().equals(dto.boardColumnId()))
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("Este card pertence a outro board"));

			if(boardColumn.kind().equals(BoardColumnKind.FINAL)) {
				throw new CardFinishedException("O card ja foi finalizado");
			}

			var nextColumn = boardColumnInfoDTO
				.stream()
				.filter(bc -> bc.order() == boardColumn.order() + 1)
				.findFirst()
				.orElseThrow();

			dao.moveToColumn(nextColumn.id(), cardId);
		} catch(SQLException e) {
			connection.rollback();
			throw e;
		}
	}

	public void cancel(final Long cardId, final Long cancelColumnId, final List<BoardColumnInfoDTO> boardColumnInfoDTO) throws SQLException {
		try {
			var dao = new CardDAO(connection);
			var optional = dao.findById(cardId);
			var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId)));

			if(dto.blocked()) {
				var message = "O card %s está bloqueado, é necessário desbloquea-lo para mover".formatted(cardId);
				throw new CardBlockedException(message);
			}
			
			var currentColumn = boardColumnInfoDTO.stream()
					.filter(bc -> bc.id().equals(dto.boardColumnId()))
					.findFirst()
					.orElseThrow(() -> new IllegalStateException("Este card pertence a outro board"));
				
			if(currentColumn.kind().equals(BoardColumnKind.FINAL))
				throw new CardFinishedException("O card ja foi finalizado");

			var nextColumn = boardColumnInfoDTO
					.stream()
					.filter(bc -> bc.order() == currentColumn.order() + 1)
					.findFirst()
					.orElseThrow(() -> new IllegalStateException("O card está cancelado"));	
			dao.moveToColumn(cardId, cancelColumnId);
		} catch(SQLException e) {
			connection.rollback();
			throw e;
		}
	}

	public void checkIfCanBeMoved(final CardDetailsDTO cardDetailsDTO, final List<BoardColumnInfoDTO> boardColumnInfoDTO) {
		if(cardDetailsDTO.blocked()) {
			var message = "O card %s está bloqueado, é necessário desbloquea-lo para mover".formatted(cardDetailsDTO.id());
			throw new CardBlockedException(message);
		}
	}
	
	public void block(final Long id, final String reason, List<BoardColumnInfoDTO> boardColumnInfoDTO) throws SQLException {
		try {
			var dao = new CardDAO(connection);
			var optional = dao.findById(id);
			var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não "
					+ "foi encontrado".formatted(id)));

			if(dto.blocked()) {
				var message = "O card %s está bloqueado".formatted(id);
				throw new CardBlockedException(message);
			}
			
			var currentColumn = boardColumnInfoDTO.stream()
					.filter(bc -> bc.id().equals(dto.boardColumnId()))
					.findFirst()
					.orElseThrow(() -> new IllegalStateException("Este card pertence a outro board"));
			
			if(currentColumn.kind().equals(FINAL) || currentColumn.equals(CANCEL)) {
				var message = "O card está em uma coluna do tipo %s e não pode ser bloqueado".
						formatted(currentColumn.kind());
				throw new IllegalStateException(message);
			}
			
			var blockDAO = new BlockDAO(connection);
			blockDAO.block(dto.id(), dto.blockReason());
			connection.commit();
		} catch(SQLException e) {
			connection.rollback();
			throw e;
		}
	}
	
	public void unblock(final Long id, final String reason) throws SQLException {
		try {
			var dao = new CardDAO(connection);
			var optional = dao.findById(id);
			var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não "
					+ "foi encontrado".formatted(id)));

			if(dto.blocked()) {
				var message = "O card %s está bloqueado".formatted(id);
				throw new CardBlockedException(message);
			}
			
			var blockDAO = new BlockDAO(connection);
			blockDAO.unblock(dto.id(), dto.blockReason());
			
			connection.commit();
		} catch(SQLException e) {
			connection.rollback();
			throw e;
		}
	}
}



















