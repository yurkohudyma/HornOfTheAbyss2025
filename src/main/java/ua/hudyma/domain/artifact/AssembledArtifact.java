package ua.hudyma.domain.artifact;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Set;

import static ua.hudyma.domain.artifact.Artifact.*;
import static ua.hudyma.domain.artifact.ArtifactAction.MAP_MODIFIER;
import static ua.hudyma.domain.artifact.ArtifactSlot.*;

@Getter
@RequiredArgsConstructor
public enum AssembledArtifact {

    ADMIRAL_HAT(HELMET, //initialArtifactSlot
            Set.of( //artifactSet
                    SEA_CAPTAINS_HAT,
                    NECKLACE_OF_OCEAN_GUIDANCE),
            MAP_MODIFIER,
            Set.of( //artifactSlotSet
                    HELMET,
                    NECKLACE)), //In addition to the regular bonuses, the Admiral's Hat gives these advantages:
    //No penalty when boarding / disembarking from a boat.
    //Converts Movement points between land and sea.
    //Component effects: Hero sea movement + 1500; expert spells Summon Boat and Scuttle Boat; protects army in whirlpools.

    //todo populate all COMBO artifacts

    ANGELIC_ALLIANCE(ArtifactSlot.HAND_WEAPON,
            Set.of(
            HELM_OF_HEAVENLY_ENLIGHTENMENT,
            CELESTIAL_NECKLACE_OF_BLISS,
            ARMOR_OF_WONDER,
            SANDALS_OF_THE_SAINT,
            SWORD_OF_JUDGEMENT,
            LION_SHIELD_OF_COURAGE
    ), MAP_MODIFIER, Set.of(
            ArtifactSlot.HELMET,
            ArtifactSlot.NECKLACE,
            ArtifactSlot.TORSO,
            ArtifactSlot.FEET,
            ArtifactSlot.HAND_SHIELD)), //In addition to the regular bonuses (a total of +21 to all primary skills), the Angelic Alliance allows the wearer to mix creatures from towns of Good and Neutral Alignment without incurring a Morale penalty. At the beginning of each combat (when a creature stack first becomes active), the Angelic Alliance will cast Expert Prayer. The Angelic Alliance gives the highest boost to primary skills out of all combination artifacts in the game, handily outclassing even the Power of the Dragon Father despite filling less artifact slots (6 as opposed to 9 for Power of the Dragon Father).

    ARMOR_OF_THE_DAMNED(_NOT_DEFINED_, Set.of(), null, Set.of()),
    BOW_OF_THE_SHARPSHOOTER(_NOT_DEFINED_, Set.of(), null, Set.of()),
    CLOAK_OF_THE_UNDEAD_KING(_NOT_DEFINED_, Set.of(), null, Set.of()),
    CORNUCOPIA(_NOT_DEFINED_, Set.of(), null, Set.of()),
    DIPLOMAT_CLOAK(_NOT_DEFINED_, Set.of(), null, Set.of()),
    ELIXIR_OF_LIFE(_NOT_DEFINED_, Set.of(), null, Set.of()),
    IRONFIST_OF_THE_OGRE(_NOT_DEFINED_, Set.of(), null, Set.of()),
    GOLDEN_GOOSE(_NOT_DEFINED_, Set.of(), null, Set.of()),
    PENDANT_OF_REFLECTION(_NOT_DEFINED_, Set.of(), null, Set.of()),
    POWER_OF_THE_DRAGON_FATHER(_NOT_DEFINED_, Set.of(), null, Set.of()),
    RING_OF_THE_MAGI(_NOT_DEFINED_, Set.of(), null, Set.of()),
    STATUE_OF_LEGION(_NOT_DEFINED_, Set.of(), null, Set.of()),
    TITAN_THUNDER(_NOT_DEFINED_, Set.of(), null, Set.of()),
    WIZARD_WELL(_NOT_DEFINED_, Set.of(), null, Set.of()),
    _NONE_(_NOT_DEFINED_, Set.of(), null, Set.of());
    private final ArtifactSlot initialArtifactSlot;
    private final Set<Artifact> artifactSet;
    private final ArtifactAction artifactAction;
    private final Set<ArtifactSlot> artifactSlotSet;


}
