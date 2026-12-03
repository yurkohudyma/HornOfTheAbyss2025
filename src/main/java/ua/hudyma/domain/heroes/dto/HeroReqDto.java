package ua.hudyma.domain.heroes.dto;

import ua.hudyma.domain.artifact.ArtifactSlot;
import ua.hudyma.domain.artifact.ArtifactSlotDisposition;
import ua.hudyma.domain.heroes.HeroParams;
import ua.hudyma.domain.heroes.enums.*;

import java.util.List;
import java.util.Map;

public record HeroReqDto(
        String name,
        Long playerId,
        HeroFaction faction,
        HeroSubfaction subfaction,
        Map<PrimarySkill, Integer> primarySkillMap,
        Map<HeroParams, Integer> parametersMap,
        Map<SecondarySkill, SkillLevel> secondarySkillMap,
        Map<ArtifactSlot, ArtifactSlotDisposition> bodyInventoryMap,
        Map<ArtifactSlot, ArtifactSlotDisposition> miscInventoryMap,
        List<ArtifactSlotDisposition> backpackInventoryList
) {}
