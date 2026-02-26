package one.digitalinnovation.persistence.entity;

import java.time.OffsetDateTime;

import lombok.Data;

@Data
public class Block {
	private Long id;
	private String blockReason;
	private OffsetDateTime blockedAt;
	private String unblockReason;
	private String unblockedAt;
}