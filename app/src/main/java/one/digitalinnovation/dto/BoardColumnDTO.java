package one.digitalinnovation.dto;

import one.digitalinnovation.persistence.entity.BoardColumnKind;

public record BoardColumnDTO(long id, String name, BoardColumnKind kind, int cardsAmount) {}
