package ua.hudyma.domain.artifact;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ua.hudyma.domain.heroes.enums.EntityField;

import static ua.hudyma.domain.heroes.enums.EntityField.*;

@Getter
@RequiredArgsConstructor
public enum ArtifactSlot {
    _NOT_DEFINED_ (NOT_DEFINED),
    _LOCKED_SLOT (LOCKED),
    AMMO (PROPRIETORY),
    CAPE(BODY),
    CATAPULT(PROPRIETORY),
    FEET(BODY),
    FIRST_AID(PROPRIETORY),
    HAND_SHIELD(BODY),
    HAND_WEAPON(BODY),
    HELMET(BODY),
    INVENTORY(BACKPACK),
    MISC_A(MISC),
    MISC_B(MISC),
    MISC_C(MISC),
    MISC_D(MISC),
    MISC_E(MISC),
    MISC_ANY(MISC),
    NECKLACE(BODY),
    RING_LEFT(BODY),
    RING_RIGHT(BODY),
    RING_ANY(BODY),
    SPELLBOOK(PROPRIETORY),
    TORSO(BODY),
    WARMACHINE(PROPRIETORY); // BALLISTA CANNON
    private final EntityField entityField;
}
