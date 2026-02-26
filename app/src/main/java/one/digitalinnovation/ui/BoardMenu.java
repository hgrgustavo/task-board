package one.digitalinnovation.ui;

import static one.digitalinnovation.persistence.config.ConnectionConfig.getConnection;

import java.sql.SQLException;
import java.util.Scanner;

import lombok.AllArgsConstructor;
import one.digitalinnovation.dto.BoardColumnInfoDTO;
import one.digitalinnovation.persistence.entity.Board;
import one.digitalinnovation.persistence.entity.BoardColumn;
import one.digitalinnovation.persistence.entity.Card;
import one.digitalinnovation.service.BoardColumnQueryService;
import one.digitalinnovation.service.BoardQueryService;
import one.digitalinnovation.service.CardQueryService;
import one.digitalinnovation.service.CardService;

@AllArgsConstructor
public class BoardMenu {
	private final Scanner scanner = new Scanner(System.in).useDelimiter("\n");
	private final Board entity;
	
	public void execute() throws SQLException {
		System.out.printf("Bem vindo ao board %s, selecione a opção desejada\n", entity.getId());
		var option = -1;
		
		while(true) {
			System.out.println("[1] - Criar um novo card");
			System.out.println("[2] - Mover um card");
			System.out.println("[3] - Bloquear um card");
			System.out.println("[4] - Desbloquear um card");
			System.out.println("[5] - Cancelar um card");
			System.out.println("[6] - Ver board");
			System.out.println("[7] - Ver coluna com cards");
			System.out.println("[8] - Ver card");
			System.out.println("[9] - Voltar para o menu anterior um card");
			System.out.println("[10] - Sair");
			option = scanner.nextInt();
			
			switch(option) {
				case 1 -> createCard();
				case 2 -> moveToNextColumn();
				case 3 -> blockCard();
				case 4 -> unblockCard();
				case 5 -> cancelCard();
				case 6 -> showBoard();
				case 7 -> showColumn();
				case 8 -> showCard();
				case 10 -> System.exit(0);
				default -> System.out.println("Opção inválida");
			}
		}
	}

	private void unblockCard() throws SQLException {
		System.out.println("Informe o id do card que será desbloqueado");
		var cardId = scanner.nextLong();
		
		System.out.println("Informe o motivo de bloqueio");
		var reason = scanner.next();
		
		try(var connection = getConnection()) {
			new CardService(connection).unblock(cardId, reason);
		}
	}

	private void blockCard() throws SQLException {
		System.out.println("Informe o id do card que será bloqueado");
		var cardId = scanner.nextLong();
		
		System.out.println("Informe o motivo de bloqueio");
		var reason = scanner.next();
		
		var boardColumnsInfo = entity.getBoardColumns()
				.stream()
				.map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind()))
				.toList();
		
		try(var connection = getConnection()) {
			new CardService(connection).block(cardId, reason, boardColumnsInfo);
		}

	}

	private void cancelCard() {
		System.out.println("Informe o id do card que deseja mover para a coluna de cancelamento");
		var cardId = scanner.nextLong();
		var cancelColumn = entity.getCancelColumn();
	}

	private void moveToNextColumn() {
		System.out.println("Informe o id do card que deseja mover para a próxima coluna");
		var cardId = scanner.nextLong();
		var boardColumnsInfo = entity.getBoardColumns()
				.stream()
				.map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind()))
				.toList();
	}

	private void createCard() throws SQLException {
		var card = new Card();
		
		System.out.println("Informe o título do card");
		card.setTitle(scanner.next());
		
		System.out.println("Informe a descrição do card");
		card.setDescription(scanner.next());
		
		BoardColumn initialColumn = entity.getInitialColumn();
		card.setBoardColumn(initialColumn);
		
		try(var connection = getConnection()) {
			new CardService(connection).insert(card);
		}
	}

	private void showCard() throws SQLException {
		System.out.println("Informe o id que deseja visualizar");
		var selectedCardId = scanner.nextLong();
		
		try(var connection = getConnection()) {
			new CardQueryService(connection).findById(selectedCardId)
				.ifPresentOrElse(c -> {
					System.out.printf("Card %s - %S.\n", c.id(), c.title());
					System.out.printf("Descrição: $s\n", c.description());
					System.out.printf(c.blocked() 
							? "Está bloqueado. Motivo: %s" 
							: "Não está bloqueado",
							c.blockReason()
					);
					
					System.out.printf("Já foi bloqueado %s vezes", c.blocksAmount());
					System.out.printf("Está no momento na coluna %s - %s", 
							c.boardColumnId(), c.boardColumnName());
				}, 
				() -> System.out.printf("Não existe um card com o id %s\n", selectedCardId)
			);
		}
	}

	private void showColumn() throws SQLException {
		System.out.printf("Escolha uma coluna do board %s\n", entity.getName());
		
		var columnIdList = entity.getBoardColumns()
				.stream()
				.map(BoardColumn::getId)
				.toList();
		
		var selectedColumn = -1L;
		
		while(!columnIdList.contains(selectedColumn)) {
			entity.getBoardColumns()
				.forEach(c -> 
					System.out.printf("%s - %s [%s]\n", c.getId(), c.getName(), c.getId())
			    );
			
			selectedColumn = scanner.nextLong();
		}
		
		try(var connection = getConnection()) {
			var column = new BoardColumnQueryService(connection).findById(selectedColumn);
			
			column.ifPresent(c -> {
				System.out.printf("Coluna %s tipo %s\n", c.getName(), c.getKind());
				
				c.getCard()
				 	.forEach(card -> 
						System.out.printf(
								"Card %s - %s\nDescrição: %s", 
								card.getId(), card.getTitle(), card.getDescription()
						)
					);
			});
		}
	}

	public void showBoard() throws SQLException {
		try(var connection = getConnection()) {
			var optional = new BoardQueryService(connection).showBoardDetails(entity.getId());
			
			optional.ifPresent(b -> {
				System.out.printf("Board [%s,%s]\n", b.id(), b.name());
				
				b.columns().forEach(column -> 
					System.out.printf(
							"Coluna [%s] tipo: [%s] tem %s cards", 
							column.name(), column.kind(), column.cardsAmount()
					)
				);
			});
		}
	}
	
	
}












