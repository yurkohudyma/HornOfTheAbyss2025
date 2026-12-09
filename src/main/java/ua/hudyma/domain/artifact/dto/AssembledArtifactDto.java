package ua.hudyma.domain.artifact.dto;

import ua.hudyma.domain.artifact.AssembledArtifact;

public record AssembledArtifactDto(
        AssembledArtifact assembledArtifact,
        boolean isBodyInventory
) {
}
