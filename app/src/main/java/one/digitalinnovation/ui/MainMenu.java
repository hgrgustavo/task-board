package one.digitalinnovation.ui;

import static one.digitalinnovation.persistence.config.ConnectionConfig.getConnection;
import static one.digitalinnovation.persistence.entity.BoardColumnKind.CANCEL;
import static one.digitalinnovation.persistence.entity.BoardColumnKind.FINAL;
import static one.digitalinnovation.persistence.entity.BoardColumnKind.INITIAL;
import static one.digitalinnovation.persistence.entity.BoardColumnKind.PENDING;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import one.digitalinnovation.persistence.config.ConnectionConfig;
import one.digitalinnovation.persistence.entity.Board;
import one.digitalinnovation.persistence.entity.BoardColumn;
import one.digitalinnovation.persistence.entity.BoardColumnKind;
import one.digitalinnovation.service.BoardQueryService;
import one.digitalinnovation.service.BoardService;

public class MainMenu {
	private final Scanner scanner = new Scanner(System.in).useDelimiter("\n");
	
	public void execute() throws SQLException {
		System.out.println("Bem vindo ao gerenciador de boards, escolha a opção desejada");
		var option = -1;
		while(true) {
			System.out.println("[1] - Criar um novo board");
			System.out.println("[2] - Selecionar board existente");
			System.out.println("[3] - Excluir um board");
			System.out.println("[4] - Desbloquear um card");
			System.out.println("[5] - Sair");
			option = scanner.nextInt();
			
			switch(option) {
				case 1 -> createBoard();
				case 2 -> selectBoard();
				case 3 -> deleteBoard();
				case 4 -> System.exit(0);
				default -> System.out.println("Opção inválida");
			}
		}
	}

	private void selectBoard() throws SQLException {
		System.out.println("Informe o id do board que deseja selecionar");
		var id = scanner.nextLong();
		try(var connection = ConnectionConfig.getConnection()) {
			var queryService = new BoardQueryService(connection);
			var optional = queryService.findById(id);
			optional.ifPresentOrElse(
					bm -> new BoardMenu(bm).execute(), 
					() -> System.out.printf("Não foi encontrado board com id %s\n", id)
			);
		}
	}

	private void createBoard() throws SQLException {
		var entity = new Board();
		System.out.println("Informe o nome do seu board");
		entity.setName(scanner.next());
		
		System.out.print("Seu board terá colunas além das 3 padrões? Se sim, informe quantas, senão digite 0");
		var additionalColumns = scanner.nextInt();
		
		List<BoardColumn> columns = new ArrayList<>();
		System.out.println("Informe o nome da coluna iniial do board");
		var initialColumnName = scanner.next();
		
		var initialColumn = createColumn(initialColumnName, INITIAL, 0);
		columns.add(initialColumn);
		
		for(int i = 0; i < additionalColumns; i++) {
			System.out.println("Informe o nome da coluna de tarefa pendente");
			var pendingColumnName = scanner.next();
			var pendingColumn = createColumn(initialColumnName, PENDING, i+1);
			columns.add(initialColumn);
		}
		
		System.out.println("Informe o nome da coluna final");
		var finalColumnName = scanner.next();
		var finalColumn = createColumn(finalColumnName, FINAL, additionalColumns + 1);
		columns.add(finalColumn);
		
		System.out.println("Informe o nome da coluna final");
		var cancelColumnName = scanner.next();
		var cancelColumn = createColumn(cancelColumnName, CANCEL, additionalColumns + 1);
		columns.add(cancelColumn);
		
		entity.setBoardColumns(columns);
		
		try(var connection = ConnectionConfig.getConnection()) {
			var service = new BoardService(connection);
			service.insert(entity);
		}
	}

	private BoardColumn createColumn(final String name, final BoardColumnKind kind, final int order) {
		var boardColumn = new BoardColumn();
		boardColumn.setName(name);
		boardColumn.setOrder(order);
		boardColumn.setKind(kind);
		return boardColumn;
	}

	private void deleteBoard() throws SQLException {
		System.out.println("Informe o id do board que será excluido");
		var id = scanner.nextLong();
		
		try(var connection = getConnection()) {
			var service = new BoardService(connection);
			service.delete(id);
		}
	}

}
