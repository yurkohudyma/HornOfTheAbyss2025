package ua.hudyma.domain.artifact;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Set;

import static ua.hudyma.domain.artifact.Artifact.*;
import static ua.hudyma.domain.artifact.ArtifactAction.MAP_MODIFIER;

@Getter
@RequiredArgsConstructor
public enum ComboArtifact {

    Admiral_Hat (Set.of(
            HELM_OF_HEAVENLY_ENLIGHTENMENT,
            CELESTIAL_NECKLACE_OF_BLISS,
            ARMOR_OF_WONDER,
            SANDALS_OF_THE_SAINT,
            SWORD_OF_JUDGEMENT,
            LION_SHIELD_OF_COURAGE
    ), MAP_MODIFIER, Set.of()),


    //todo populate all COMBO artifacts

    Angelic_Alliance(Set.of(), null, Set.of()),
    Armor_of_the_Damned(Set.of(), null, Set.of()),
    Bow_of_the_Sharpshooter(Set.of(), null, Set.of()),
    Cloak_of_the_Undead_King(Set.of(), null, Set.of()),
    Cornucopia(Set.of(), null, Set.of()),
    Diplomat_Cloak(Set.of(), null, Set.of()),
    Elixir_of_Life(Set.of(), null, Set.of()),
    Ironfist_of_the_Ogre(Set.of(), null, Set.of()),
    Golden_Goose(Set.of(), null, Set.of()),
    Pendant_of_Reflection(Set.of(), null, Set.of()),
    Power_of_the_Dragon_Father(Set.of(), null, Set.of()),
    Ring_of_the_Magi(Set.of(), null, Set.of()),
    Statue_of_Legion(Set.of(), null, Set.of()),
    Titan_Thunder(Set.of(), null, Set.of()),
    Wizard_Well(Set.of(), null, Set.of());

    private final Set<Artifact> artifactSet;
    private final ArtifactAction artifactAction;
    private final Set<ArtifactSlot> artifactSlotSet;


}
