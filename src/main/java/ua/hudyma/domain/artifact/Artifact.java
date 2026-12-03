package ua.hudyma.domain.artifact;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import static ua.hudyma.domain.artifact.ArtifactAction.*;
import static ua.hudyma.domain.creatures.enums.CreatureProperty.*;
import static ua.hudyma.domain.creatures.enums.MovementType.FLYING;
import static ua.hudyma.domain.heroes.enums.PrimarySkill.*;
import static ua.hudyma.domain.resource.enums.ResourceType.GOLD;

@Getter
@RequiredArgsConstructor
public enum Artifact {

    HELM_OF_HEAVENLY_ENLIGHTENMENT(BOOST,Map.of(
            ATTACK.name(), 6,
            DEFENSE.name(), 6,
            POWER.name(), 6,
            KNOWLEDGE.name(), 6),
            6000),
    CELESTIAL_NECKLACE_OF_BLISS (BOOST, Map.of(
            ATTACK.name(), 3,
            DEFENSE.name(), 3,
            POWER.name(), 3,
            KNOWLEDGE.name(), 3),
            3000),
    ARMOR_OF_WONDER (BOOST, Map.of(
            ATTACK.name(), 1,
            DEFENSE.name(), 1,
            POWER.name(), 1,
            KNOWLEDGE.name(), 1),
            3000),
    SWORD_OF_JUDGEMENT (BOOST, Map.of(
            ATTACK.name(), 5,
            DEFENSE.name(), 5,
            POWER.name(), 5,
            KNOWLEDGE.name(), 5),
            6000),
    TOME_OF_EARTH_MAGIC(ALL_EARTH_SPELLS, Map.of(), 6000),
    TOME_OF_FIRE_MAGIC(ALL_FIRE_SPELLS, Map.of(), 6000),
    TOME_OF_WATER_MAGIC(ALL_WATER_SPELLS, Map.of(), 6000),
    TOME_OF_AIR_MAGIC(ALL_AIR_SPELLS, Map.of(), 6000),


    ADMIRAL_HAT(MAP_MODIFIER, Map.of(),
            6000), //No boarding or unboarding penalty for boats. Converts movement points between land and water movement. +1500 movement points on water. Gain Summon Boat and Scuttle Boat while equipped.Protects army in whirlpools.
    SLEEPKEEPER(BOOST_OTH_PARAM, Map.of(), 6000), //Immunity to mind spells.
    HORN_OF_THE_ABYSS(BOOST_OTH_PARAM, Map.of(), 6000), //After a stack of living creatures is slain, a stack of Fangarms will rise in their stead and will stay loyal to the hero after the battle concludes




    THUNDER_HELMET(BOOST, Map.of(
            POWER.name(), -2,
            KNOWLEDGE.name(), 10),
            6000),
    PENDANT_OF_COURAGE(BOOST_OTH_PARAM, Map.of(
            LUCK.name(), 3,
            MORALE.name(), 3),
            6000),
    SANDALS_OF_THE_SAINT(BOOST, Map.of(
            ATTACK.name(), 2,
            DEFENSE.name(), 2,
            POWER.name(), 2,
            KNOWLEDGE.name(), 2),
            6000),

    SENTINEL_SHIELD(BOOST,
            Map.of(
                    ATTACK.name(), -3,
                    DEFENSE.name(), 12),
            6000),
    LION_SHIELD_OF_COURAGE(BOOST,
    Map.of(
            ATTACK.name(), 6,
            DEFENSE.name(), 6,
            POWER.name(), 6,
            KNOWLEDGE.name(), 6),
            6000),
    TITAN_CUIRASS(BOOST, Map.of(
            POWER.name(), 10,
            KNOWLEDGE.name(), -2),
            6000),
    ANGEL_WINGS(MODIFIER,
            Map.of(MOVEMENT.name(), FLYING),
            6000),
    EQUESTRIAN_GLOVES(BOOST, Map.of(), 6000), //HeroMovementModifiers override
    BOOTS_OF_SPEED(BOOST, //HeroMovementModifiers override
            Map.of(), 6000),
    NECKLACE_OF_OCEAN_GUIDANCE (BOOST, //HeroMovementModifiers override
            Map.of(), 6000),
    SEA_CAPTAINS_HAT(BOOST, //HeroMovementModifiers override
            Map.of(), 6000),
    STILL_EYE_OF_THE_DRAGON(BOOST_OTH_PARAM, Map.of(
            LUCK.name(), 1,
            MORALE.name(), 1), 3000),
    TITAN_GLADIUS(BOOST,
            Map.of(
                    ATTACK.name(), 12,
                    DEFENSE.name(), -3), 6000),
    //misc
    ORB_OF_VULNERABILITY(ENEMY_DEBOOST, Map.of(), 3000), //Negate natural magic resistance, magic immunity and chances to resist spells of all creatures on the battlefield. Does not affect the limitations on applicability stated in spell descriptions as well as the immunities given by artifacts.
    SHAMAN_PUPPET(ENEMY_DEBOOST, Map.of(LUCK.name(), -2)
            , 1500),
    SPECULUM(VISIBILITY, Map.of(VISIBILITY.name(), 1), 1500),
    GOLDEN_BOW(BOOST_OTH_PARAM, Map.of(), 3000), //No range penalty. No obstacle penalty.
    SHACKLES_OF_WAR(ENEMY_DEBOOST, Map.of(), 3000), //Neither hero may retreat or surrender in combat.

    //backpack_inventory:

    GRAIL(BOOST_TOWN, Map.of(
            GOLD.name(), 5000,
            "ALL_DWELLING_BOOST", 0.5), 6000);
    private final ArtifactAction artifactAction;
    private final Map<String, Object> actionData;
    private final int expirienceValue;
}
