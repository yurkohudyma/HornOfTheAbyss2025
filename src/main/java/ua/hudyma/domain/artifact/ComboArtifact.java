package ua.hudyma.domain.artifact;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Set;

import static ua.hudyma.domain.artifact.Artifact.*;
import static ua.hudyma.domain.artifact.ArtifactAction.MAP_MODIFIER;
import static ua.hudyma.domain.artifact.ArtifactSlot._NOT_DEFINED_;

@Getter
@RequiredArgsConstructor
public enum ComboArtifact {

    Admiral_Hat(_NOT_DEFINED_,Set.of(), null, Set.of()), //In addition to the regular bonuses, the Admiral's Hat gives these advantages:
    //No penalty when boarding / disembarking from a boat.
    //Converts Movement points between land and sea.
    //Component effects: Hero sea movement + 1500; expert spells Summon Boat and Scuttle Boat; protects army in whirlpools.

    //todo populate all COMBO artifacts

    Angelic_Alliance(ArtifactSlot.HAND_WEAPON,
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

    Armor_of_the_Damned(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Bow_of_the_Sharpshooter(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Cloak_of_the_Undead_King(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Cornucopia(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Diplomat_Cloak(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Elixir_of_Life(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Ironfist_of_the_Ogre(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Golden_Goose(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Pendant_of_Reflection(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Power_of_the_Dragon_Father(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Ring_of_the_Magi(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Statue_of_Legion(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Titan_Thunder(_NOT_DEFINED_, Set.of(), null, Set.of()),
    Wizard_Well(_NOT_DEFINED_, Set.of(), null, Set.of()),
    _NONE_(_NOT_DEFINED_, Set.of(), null, Set.of());
    private final ArtifactSlot initialArtifactSlot;
    private final Set<Artifact> artifactSet;
    private final ArtifactAction artifactAction;
    private final Set<ArtifactSlot> artifactSlotSet;


}
