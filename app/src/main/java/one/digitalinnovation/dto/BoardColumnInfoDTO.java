package one.digitalinnovation.dto;

import one.digitalinnovation.persistence.entity.BoardColumnKind;

public record BoardColumnInfoDTO(Long id, int order, BoardColumnKind kind) {}
