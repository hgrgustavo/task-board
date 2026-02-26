package one.digitalinnovation.persistence.dao;

import static java.util.Objects.isNull;
import static one.digitalinnovation.persistence.entity.BoardColumnKind.findByName;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.postgresql.jdbc.PgStatement;

import lombok.RequiredArgsConstructor;
import one.digitalinnovation.dto.BoardColumnDTO;
import one.digitalinnovation.persistence.entity.BoardColumn;
import one.digitalinnovation.persistence.entity.Card;

@RequiredArgsConstructor
public class BoardColumnDAO {
	private final Connection connection;
	
	public void insert(final BoardColumn entity) throws SQLException {
		var sql = "INSERT INTO board_column(name, 'order', kind, board_id) VALUES(?, ?, ?, ?);";
		
		try(var statement = connection.prepareStatement(sql)) {
			var i = 1;
			statement.setString(i++, entity.getName());
			statement.setInt(i++, entity.getOrder());
			statement.setString(i++, entity.getKind().name());
			statement.setLong(i, entity.getBoard().getId());
			
			if(statement instanceof PgStatement impl)
				entity.setId(impl.getLastOID());
		}
	}

	public List<BoardColumn> findByBoardId(final Long id) throws SQLException {
		List<BoardColumn> entityList = new ArrayList<>();
		var sql = "SELECT id, name 'order' FROM board_column WHERE board_id = ? ORDER BY 'order';";
		
		try(var statement = connection.prepareStatement(sql)) {
			statement.setLong(1, id);
			statement.executeQuery();
			var resultSet = statement.getResultSet();
			
			while(resultSet.next()) {
				var entity = new BoardColumn();
				entity.setId(resultSet.getLong("id"));
				entity.setName(resultSet.getString("name"));
				entity.setOrder(resultSet.getInt("order"));
				entity.setKind(findByName(resultSet.getString("kind")));
				entityList.add(entity);
			}
		}
		return entityList;
	}
	
	public List<BoardColumnDTO> findByBoardIdWithDetails(final Long id) throws SQLException {
		List<BoardColumnDTO> dtos = new ArrayList<>();
		
		var sql = 
				"""
				SELECT bc.id, 
					   bc.name, 
					   bc.kind, 
					   COUNT(SELECT c.id 
					   		   FROM card c
					   		  WHERE c.board_column_id = bc.id) cards_amount
				FROM board_column bc
				WHERE board_id = ?
				ORDER BY 'order';
				""";
		
		try(var statement = connection.prepareStatement(sql)) {
			statement.setLong(1, id);
			statement.executeQuery();
			var resultSet = statement.getResultSet();
			
			while(resultSet.next()) {
				var dto = new BoardColumnDTO(
						resultSet.getLong("bc.id"),
						resultSet.getString("bc.name"),
						findByName(resultSet.getString("bc.kind")),
						resultSet.getInt("bc.cards_amount")
				);
				dtos.add(dto);
			}
		}
		return dtos;
	}
	
	public Optional<BoardColumn> findById(final Long id) throws SQLException {
		List<BoardColumnDTO> dtos = new ArrayList<>();
		
		var sql = 
				"""
				SELECT bc.name, 
					   bc.kind,
					   c.id,
					   c.description, 
				  FROM board_column bc
				 INNER JOIN card c
				 	ON c.board_column_id = bc.id
				 WHERE bc.id = ?
				 ORDER BY c.title;
				""";
		
		try(var statement = connection.prepareStatement(sql)) {
			statement.setLong(1, id);
			statement.executeQuery();
			var resultSet = statement.getResultSet();
			
			if(resultSet.next()) {
				var entity = new BoardColumn();
				entity.setName(resultSet.getString("bc.name"));
				entity.setKind(findByName(resultSet.getString("bc.kind")));
				
				do {
					if(isNull(resultSet.getString("c.title")))
						break;
					
					var card = new Card();
					card.setId(resultSet.getLong("c.id"));
					card.setTitle(resultSet.getString("c.title"));
					card.setDescription(resultSet.getString("c.description"));
					entity.getCard().add(card);
				} while(resultSet.next());
			}
		}
		return Optional.empty();
	}
}























