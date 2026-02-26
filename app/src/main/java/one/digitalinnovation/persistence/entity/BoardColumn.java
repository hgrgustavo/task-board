package one.digitalinnovation.persistence.entity;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
public class BoardColumn {
	private Long id;
	private String name;
	private int order;
	private BoardColumnKind kind;
	private Board board = new Board();
	
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private List<Card> card = new ArrayList<>();
}
