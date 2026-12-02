package ua.hudyma.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.hudyma.domain.artifact.ArtifactProperties;
import ua.hudyma.domain.artifact.ArtifactSlotDisposition;
import ua.hudyma.domain.creatures.dto.CreatureSlot;
import ua.hudyma.domain.creatures.dto.ModifiableData;
import ua.hudyma.domain.creatures.enums.ModifiableSkill;
import ua.hudyma.domain.heroes.Hero;
import ua.hudyma.domain.heroes.HeroParams;
import ua.hudyma.domain.heroes.enums.ArtifactSlot;
import ua.hudyma.domain.heroes.enums.PrimarySkill;
import ua.hudyma.domain.heroes.enums.SecondarySkill;
import ua.hudyma.domain.heroes.enums.SkillLevel;
import ua.hudyma.domain.spells.AbstractSpellSchool;
import ua.hudyma.domain.spells.converter.SpellRegistry;
import ua.hudyma.domain.spells.enums.*;
import ua.hudyma.domain.towns.Town;
import ua.hudyma.enums.Faction;
import ua.hudyma.exception.*;
import ua.hudyma.repository.HeroRepository;
import ua.hudyma.util.FixedSizeMap;

import java.security.SecureRandom;
import java.util.*;
import java.util.stream.Collectors;

import static ua.hudyma.domain.artifact.ArtifactProperties.*;
import static ua.hudyma.domain.heroes.HeroParams.CUR_SPELL_POINTS;
import static ua.hudyma.domain.heroes.HeroParams.MAX_SPELL_POINTS;
import static ua.hudyma.domain.heroes.enums.SecondarySkill.*;
import static ua.hudyma.domain.heroes.enums.SkillLevel.BASIC;
import static ua.hudyma.domain.heroes.enums.SkillLevel.EXPERT;
import static ua.hudyma.domain.spells.converter.SpellRegistry.resolveAllLevelSpells;
import static ua.hudyma.domain.towns.enums.CommonBuildingType.MAGE_GUILD;
import static ua.hudyma.service.HeroService.getIntelligenceLevel;
import static ua.hudyma.service.HeroService.getKnowledgeLevel;
import static ua.hudyma.util.MessageProcessor.getExceptionSupplier;

@Service
@RequiredArgsConstructor
@Log4j2
public class SpellService {
    private final TownService townService;
    //private final HeroService heroService; circular
    private final SecureRandom random = new SecureRandom();
    private static final Map<Integer, Integer> SPELL_QTY_PER_LEVEL = Map.of(
            1, 5,
            2, 4,
            3, 3,
            4, 2,
            5, 1
    );

    private final HeroRepository heroRepository;

    public Map<Integer, Set<String>> convertListSpellMapIntoSetSpellMap(
            Map<Integer, List<String>> allSpellMap) {
        return allSpellMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> new HashSet<>(entry.getValue())
                ));
    }

    public Map<Integer, List<String>> convertSpellSetIntoSpellMap(Set<String> allSpellSet) {
        return allSpellSet
                .stream()
                .collect(Collectors
                        .groupingBy(this::retrieveSpellLevelFromEnum));
    }

    public Set<String> getAllSpells() {
        var spellSchools = SpellSchool.values();
        var spellSet = new HashSet<String>();
        for (SpellSchool school : spellSchools) {
            spellSet.addAll(getAllSchoolSpells(String.valueOf(school)));
        }
        return spellSet;
    }

    public Hero getHero(String heroCode) {
        return heroRepository.findByCode(heroCode)
                .orElseThrow(getExceptionSupplier(
                        Hero.class,
                        heroCode,
                        EntityNotFoundException::new, false));
    }

    @Transactional
    public String castSpell(String heroId, String spellName, String creatureSlotId) {
        var hero = getHero(heroId);
        var spellBook = hero.getSpellBook();
        var enumSchool = SpellRegistry.fromCode(spellName);
        var enumProperty = SpellRegistry.fromCodeProperty(spellName);
        var miscInvMap = HeroService.getOrCreateMiscInvMap(hero);
        checkSpellBookContainsSpell(
                spellName,
                enumProperty.getSpellSchool(),
                spellBook,
                hero.getName(),
                miscInvMap);
        var manaCost = enumSchool.getManaCost();
        var parametersMap = getOrCreateParamMap(hero);
        syncSpellPointsValues(parametersMap, hero);
        var currentSpellPoints = parametersMap.get(CUR_SPELL_POINTS);
        var secondarySkillMap = hero.getSecondarySkillMap();
        var manaCostModifier = getSecondarySkillManaCostModifier
                (enumSchool.getSpellLevel(),
                        secondarySkillMap,
                        enumProperty.getSpellSchool());
        int spellPointsLeft = currentSpellPoints - manaCost - manaCostModifier;
        if (spellPointsLeft < 0) throw new SpellPointsShortageException
                (hero.getName() + "'s spell points = " + currentSpellPoints + ", " +
                        "while spell cost = " + manaCost);
        parametersMap.put(CUR_SPELL_POINTS, spellPointsLeft);
        var spellAction = enumSchool.getSpellAction();
        var spellSchool = SpellRegistry.retrieveSpellSchoolBySpell(enumSchool);
        var secondarySkill = retrieveMagicwiseSecondarySchool(spellSchool);
        var skillLevel = secondarySkillMap.get(secondarySkill);
        if (skillLevel != null && spellAction == SpellAction.BUF){
            var modifiedValuesList = enumSchool.getModifiedValuesList();
            var skillLevelIndex = modifiedValuesList.get(skillLevel.ordinal());
            modifyHeroArmyCreaturesDataMap(hero.getArmyList(), skillLevelIndex, creatureSlotId, skillLevel);
        }
        return "Spell " + spellName + " HAS been succ cast";
    }

    private void modifyHeroArmyCreaturesDataMap(List<CreatureSlot> armyList, float skillLevelIndex,
                                                String creatureSlotId, SkillLevel skillLevel) {
        int skillLevelInteger = (int) skillLevelIndex;
        if (skillLevel == EXPERT) {
            armyList.forEach(creatureSlot -> {
                var modifiableDataMap = creatureSlot.getModifiableDataMap();
                applyModifiedValueToCreature(skillLevelInteger, modifiableDataMap);
            });
        }
        else {
            var modifiableDataMap = armyList
                    .stream()
                    .filter(creatureSlot -> creatureSlot
                            .getSlotId()
                            .equals(creatureSlotId))
                    .findFirst()
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Requested Creature Slot " + creatureSlotId + " not found in hero Army List"))
                    .getModifiableDataMap();
            applyModifiedValueToCreature(skillLevelInteger, modifiableDataMap);
        }
    }

    private static void applyModifiedValueToCreature(int skillLevelInteger, Map<ModifiableSkill, ModifiableData> modifiableDataMap) {
        modifiableDataMap.put(ModifiableSkill.ATTACK, new ModifiableData
                (modifiableDataMap.get(ModifiableSkill.ATTACK).getCurrentValue(),
                        modifiableDataMap.get(ModifiableSkill.ATTACK).getCurrentValue() + skillLevelInteger));
        modifiableDataMap.put(ModifiableSkill.DEFENSE, new ModifiableData
                (modifiableDataMap.get(ModifiableSkill.DEFENSE).getCurrentValue(),
                        modifiableDataMap.get(ModifiableSkill.DEFENSE).getCurrentValue() + skillLevelInteger));
        modifiableDataMap.put(ModifiableSkill.SPEED, new ModifiableData
                (modifiableDataMap.get(ModifiableSkill.SPEED).getCurrentValue(),
                        modifiableDataMap.get(ModifiableSkill.SPEED).getCurrentValue() + skillLevelInteger));
    }

    static void syncSpellPointsValues(Map<HeroParams, Integer> paramMap, Hero hero) {
        var intelligenceLevel = getIntelligenceLevel(hero);
        var knowledgeLevel = getKnowledgeLevel(hero);
        paramMap.put(MAX_SPELL_POINTS, (int) (knowledgeLevel * 10 * intelligenceLevel));
        paramMap.computeIfAbsent(CUR_SPELL_POINTS,
                value -> paramMap.get(MAX_SPELL_POINTS));
    }

    private static Map<HeroParams, Integer> getOrCreateParamMap(Hero hero) {
        if (hero.getParametersMap() == null) {
            var newMap = new FixedSizeMap<HeroParams, Integer>
                    (new HashMap<>(), 4);
            hero.setParametersMap(newMap);
            return hero.getParametersMap();
        }
        return hero.getParametersMap();
    }

    public Set<String> getAllSchoolSpells(String spellSchool) {
        var enumClass =
                resolveSpellSchoolEnumClass(spellSchool);
        return Arrays
                .stream(enumClass.getEnumConstants())
                .map(Enum::name)
                .collect(Collectors.toSet());
    }

    private static Class<? extends Enum<? extends AbstractSpellSchool>>
    resolveSpellSchoolEnumClass(String spellSchool) {
        return switch (spellSchool) {
            case "AIR" -> AirSpellSchool.class;
            case "EARTH" -> EarthSpellSchool.class;
            case "WATER" -> WaterSpellSchool.class;
            case "FIRE" -> FireSpellSchool.class;
            default -> throw new IllegalArgumentException("Unknown spell school " + spellSchool);
        };
    }

    /**
     * This method concerns learning single spell from town or any other source that demands
     * wisdom secondary skill
     *
     * @param heroId - String hero code
     * @param spell  - UPPERCASED spell townName
     * @return spellBook
     */
    @Transactional
    public Map<Integer, Set<String>> learnSpell(String heroId, String spell) {
        var hero = getHero(heroId);
        int spellLevel = retrieveSpellLevelFromEnum(spell);
        var heroWisdomlevel = getHeroMaxSpellLevel(hero
                .getSecondarySkillMap());
        if (spellLevel > heroWisdomlevel) throw new SpellCastException
                (hero.getName() + " is not wise enough to learn " + spell
                        + " spell's is " + spellLevel + ", while hero's " + heroWisdomlevel);
        var heroSpellBook = hero.getSpellBook();
        var spellSet = heroSpellBook.get(spellLevel);
        spellSet.add(spell);
        heroSpellBook.put(spellLevel, spellSet);
        return heroSpellBook;
    }

    private int retrieveSpellLevelFromEnum(String spell) {
        var enumSchool = SpellRegistry.fromCode(spell);
        return enumSchool.getSpellLevel();
    }

    private int getSecondarySkillManaCostModifier(
            int spellLevel,
            Map<SecondarySkill, SkillLevel> secondarySkillMap,
            SpellSchool spellSchool) {
        var secondarySkillName = convertSpellSchoolToSecondarySkill
                (spellSchool);
        if (secondarySkillMap.containsKey(secondarySkillName)) {
            return spellLevel;
        }
        return 0;
    }

    private static SecondarySkill convertSpellSchoolToSecondarySkill(
            SpellSchool spellSchool) {
        return switch (spellSchool) {
            case AIR -> AIR_MAGIC;
            case FIRE -> FIRE_MAGIC;
            case EARTH -> EARTH_MAGIC;
            case WATER -> WATER_MAGIC;
        };
    }

    private static void checkSpellBookContainsSpell(String spellName,
                                                    SpellSchool spellSchool,
                                                    Map<Integer, Set<String>> spellBook,
                                                    String heroName, Map<ArtifactSlot, ArtifactSlotDisposition> miscInventoryMap) {
        var specificTomeOfMagic = resolveTomeOfMagic(spellSchool);
        if (miscInventoryContainsSpecificTomeOfMagicBook(miscInventoryMap, specificTomeOfMagic)) return;
        for (Map.Entry<Integer, Set<String>> entry : spellBook.entrySet()) {
            var spellSet = entry.getValue();
            if (spellSet.contains(spellName)) return;
        }
        throw new SpellCastException(spellName + " HAS not been learnt by " + heroName + " yet");
    }

    private static boolean miscInventoryContainsSpecificTomeOfMagicBook(
            Map<ArtifactSlot, ArtifactSlotDisposition> miscInventoryMap,
            ArtifactProperties specificTomeOfMagic) {
        for (Map.Entry<ArtifactSlot, ArtifactSlotDisposition> entry : miscInventoryMap.entrySet()) {
            if (entry.getValue().name().equals(specificTomeOfMagic.name())) {
                return true;
            }
        }
        return false;
    }

    private static ArtifactProperties resolveTomeOfMagic(SpellSchool spellSchool) {
        return switch (spellSchool) {
            case EARTH -> TOME_OF_EARTH_MAGIC;
            case FIRE -> TOME_OF_FIRE_MAGIC;
            case WATER -> TOME_OF_WATER_MAGIC;
            case AIR -> TOME_OF_AIR_MAGIC;
        };
    }

    public Map<Integer, Set<String>> getHeroSpellbook(String heroId) {
        return getHero(heroId).getSpellBook();
    }

    public Map<Integer, Set<String>> getTownSpells(String townName) {
        return townService.getTown(townName).getMagicGuildSpellMap();
    }

    @Transactional
    public Map<Integer, Set<String>> learnTownSpells(
            String heroId, String townName) {
        var hero = getHero(heroId);
        var town = townService.getTown(townName);
        if (hero.getSpellBook() == null) {
            hero.setSpellBook(new HashMap<>());
        }
        var heroSecondarySkillMap = hero.getSecondarySkillMap();
        if (heroSecondarySkillMap == null || heroSecondarySkillMap.isEmpty()) {
            throw new IllegalArgumentException("Hero secondary skill MAP is NULL or Empty");
        }
        var heroMaxSpellLevel = getHeroMaxSpellLevel(heroSecondarySkillMap);
        var townSpells = town.getMagicGuildSpellMap();
        if (townSpells == null || townSpells.isEmpty()) {
            throw new IllegalArgumentException("Town spell Book is NULL or empty");
        }
        while (heroMaxSpellLevel > 0) {
            var allowedSpells = townSpells.get(heroMaxSpellLevel);
            hero.getSpellBook().put(heroMaxSpellLevel--, allowedSpells);
        }
        return hero.getSpellBook();
    }

    private int getHeroMaxSpellLevel(Map<SecondarySkill, SkillLevel> heroSecondarySkillMap) {
        return heroSecondarySkillMap
                .containsKey(WISDOM) ?
                getMaxSpellLevel(heroSecondarySkillMap.get(WISDOM)) : 2;
    }

    private int getMaxSpellLevel(SkillLevel skillLevel) {
        return switch (skillLevel) {
            case BASIC -> 3;
            case ADVANCED -> 4;
            case EXPERT -> 5;
            case CUSTOM -> throw new IllegalArgumentException("Not applicable for MaxSpellLevel definition");
        };
    }

    @Transactional
    public Set<String> randomiseSpellSet(String townName, int mageGuildLevel) {
        validateMageGuildLevel(mageGuildLevel);
        var town = townService.getTown(townName);
        validateMageGuildExists(town, mageGuildLevel);
        var spellMap = initOrValidateSpellMap(town, mageGuildLevel);
        var allLevelSpells = resolveAllLevelSpells(mageGuildLevel);
        int spellQtyPerLevel = SPELL_QTY_PER_LEVEL.get(mageGuildLevel);
        if (spellQtyPerLevel > allLevelSpells.size()) {
            throw new IllegalStateException(
                    "Not enough spells for Mage Guild level " + mageGuildLevel);
        }
        var generatedSpells = generateRandomSpells(allLevelSpells, spellQtyPerLevel, town.getFaction());
        spellMap.put(mageGuildLevel, generatedSpells);
        return Set.copyOf(generatedSpells);
    }

    private void validateMageGuildLevel(int level) {
        if (level < 1 || level > 5) {
            throw new IllegalArgumentException("Unsupported Mage Guild level: " + level);
        }
    }

    private void validateMageGuildExists(Town town, int level) {
        var buildings = town.getCommonBuildingMap();
        if (!buildings.containsKey(MAGE_GUILD) || buildings.get(MAGE_GUILD) < level) {
            throw new RequiredBuildingMissingException(
                    "Magic Guild of level " + level + " has NOT been built");
        }
    }

    private Map<Integer, Set<String>> initOrValidateSpellMap(Town town, int level) {
        var spellMap = town.getMagicGuildSpellMap();
        if (spellMap == null || spellMap.isEmpty()) {
            town.setMagicGuildSpellMap(new HashMap<>());
            return town.getMagicGuildSpellMap();
        } else if (spellMap.containsKey(level) && !spellMap.get(level).isEmpty()) {
            throw new TownSpellBookSetAlreadyGeneratedException(
                    "Spells for level " + level + " in " + town.getName() + " already generated");
        }
        return spellMap;
    }

    private Set<String> generateRandomSpells(List<String> allLevelSpells, int spellQtyPerLevel, Faction faction) {
        Set<Integer> indexes = new HashSet<>();
        var bannerSpellSet = Arrays.stream(TownBannedSpells
                        .values())
                .filter(constant -> constant.name().equals(faction.name()))
                .flatMap(t -> t.getBannedSpellsSet().stream())
                .map(String::valueOf)
                .collect(Collectors.toSet());
        while (indexes.size() < spellQtyPerLevel) {
            indexes.add(random.nextInt(allLevelSpells.size()));
        }
        return indexes.stream()
                .map(allLevelSpells::get)
                .filter(spell -> !bannerSpellSet.contains(spell))
                .collect(Collectors.toSet());
    }

    public int[] calcSpellDamage(String heroId, String spellName) {
        var spell = SpellRegistry.fromCode(spellName);
        var spellModifiers = spell.getModifiedValuesList();
        var spellAction = spell.getSpellAction();
        if (spellAction != SpellAction.DAMAGE) {
            throw new IllegalStateException(spellName + " has not a damaging spell action");
        }
        var spellDamage = 0;
        var hero = getHero(heroId);
        var primarySkillMap = getOrCreatePrimarySkillMap(hero);
        var spellPower = primarySkillMap.getOrDefault(PrimarySkill.POWER, 1);
        var secondarySkillMap = getOrCreateSecondarySkillMap(hero);
        var sorceryLevel = secondarySkillMap.getOrDefault(SORCERY, null);
        var sorcerySkillLevelModifier = 1f;
        if (sorceryLevel != null) {
            sorcerySkillLevelModifier = spellModifiers.get(sorceryLevel.ordinal());
        }
        var spellSpecificMagicSchoolSecondarySkill =
                retrieveMagicwiseSecondarySchool(spell.getClass());
        SkillLevel magicSchoolSecondarySkillLevel = BASIC;
        if (secondarySkillMap.containsKey(spellSpecificMagicSchoolSecondarySkill)) {
            magicSchoolSecondarySkillLevel = secondarySkillMap.get(spellSpecificMagicSchoolSecondarySkill);
        }
        var numberOfStrikes = 1;
        if (spell == AirSpellSchool.CHAIN_LIGHTNING) {
            numberOfStrikes = magicSchoolSecondarySkillLevel.ordinal() > 0 ? 5 : 4;
        }
        var damageModifier = spell
                .getModifiedValuesList().get(magicSchoolSecondarySkillLevel.ordinal());
        var modifierCoefficient = spell.getModifierCoefficient();
        spellDamage = (int) (damageModifier + (spellPower * modifierCoefficient));
        spellDamage += (int) (spellDamage * sorcerySkillLevelModifier);
        var damageArray = new int[numberOfStrikes];
        for (int i = 0; i < damageArray.length; i++) {
            damageArray[i] = spellDamage / 2;
            spellDamage = damageArray[i];
        }
        return damageArray;
    }


    private static SecondarySkill retrieveMagicwiseSecondarySchool(
            Class<?> spellMagicSchool) {
        if (spellMagicSchool == AirSpellSchool.class) {
            return AIR_MAGIC;
        } else if (spellMagicSchool == EarthSpellSchool.class) {
            return EARTH_MAGIC;
        } else if (spellMagicSchool == WaterSpellSchool.class) {
            return WATER_MAGIC;
        } else if (spellMagicSchool == FireSpellSchool.class) {
            return FIRE_MAGIC;
        }
        throw new IllegalStateException(
                "Unexpected value: " + spellMagicSchool);
    }

    @Transactional
    private Map<PrimarySkill, Integer> getOrCreatePrimarySkillMap(Hero hero) {
        var primarySkillMap = hero.getPrimarySkillMap();
        if (primarySkillMap == null) {
            primarySkillMap = new EnumMap<>(PrimarySkill.class);
            hero.setPrimarySkillMap(primarySkillMap);
        }
        return primarySkillMap;
    }

    @Transactional
    private Map<SecondarySkill, SkillLevel> getOrCreateSecondarySkillMap(Hero hero) {
        var secondarySkillMap = hero.getSecondarySkillMap();
        if (secondarySkillMap == null) {
            secondarySkillMap = new EnumMap<>(SecondarySkill.class);
            hero.setSecondarySkillMap(secondarySkillMap);
        }
        return secondarySkillMap;
    }

}
