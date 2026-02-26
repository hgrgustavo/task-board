package one.digitalinnovation.persistence.entity;

import static one.digitalinnovation.persistence.entity.BoardColumnKind.CANCEL;
import static one.digitalinnovation.persistence.entity.BoardColumnKind.INITIAL;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
public class Board {
	private Long id;
	private String name;
	
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private List<BoardColumn> boardColumns = new ArrayList<>();
	
	public BoardColumn getInitialColumn() {
		return getFilteredColumn(bc -> bc.getKind().equals(INITIAL));
	}
	
	public BoardColumn getCancelColumn() {
		return getFilteredColumn(bc -> bc.getKind().equals(CANCEL));
	}
	
	private BoardColumn getFilteredColumn(Predicate<BoardColumn> filter) {
		return boardColumns.stream()
				.filter(filter)
				.findFirst()
				.orElseThrow();
	}
}
