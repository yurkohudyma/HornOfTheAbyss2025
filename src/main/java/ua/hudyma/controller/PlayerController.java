package ua.hudyma.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.hudyma.domain.players.dto.PlayerReqDto;
import ua.hudyma.domain.players.dto.PlayerRespDto;
import ua.hudyma.domain.players.dto.ResourcesReqDto;
import ua.hudyma.domain.resource.enums.MineType;
import ua.hudyma.domain.resource.enums.ResourceType;
import ua.hudyma.service.PlayerService;
import ua.hudyma.service.RandomService;
import ua.hudyma.service.ResourceService;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/players")
public class PlayerController {

    private final PlayerService playerService;
    private final ResourceService resourceService;
    private final RandomService randomService;

    @GetMapping("/getMostTownsPossessor")
    public ResponseEntity<String> getMostTownsPossessor (){
        return ResponseEntity.ok(playerService.getMostTownsPossessor());
    }

    @GetMapping("/getPlayersTownPossessionMap")
    public ResponseEntity<Map<String, Integer>> getPlayersTownPossessionMap(){
        return ResponseEntity.ok(playerService.getPlayersTownPossessionMap());
    }

    @GetMapping("/generateRandom")
    public ResponseEntity<List<PlayerRespDto>> generateRandom
            (@RequestParam Integer qty){
        return ResponseEntity.ok(randomService
                .generateRandomPlayers(qty));
    }

    @GetMapping("/mines")
    public ResponseEntity<Map<MineType, Integer>> getMines (
            @RequestParam Long playerId){
        return ResponseEntity.ok(resourceService.getMines(playerId));
    }

    @GetMapping("/addMine")
    public ResponseEntity<String> addMine(
            @RequestParam MineType mineType, @RequestParam Long playerId){
        return ResponseEntity.ok(resourceService.addMine(mineType, playerId));
    }

    @GetMapping("/minesWeeklyIncome")
    public ResponseEntity<Map<ResourceType, Integer>> getMinesWeeklyReport
            (@RequestParam Long playerId){
        return ResponseEntity.ok(resourceService
                .getMinesWeeklyIncome(playerId));
    }

    @PostMapping
    public ResponseEntity<String> createPlayer (
            @RequestBody PlayerReqDto dto){
        return ResponseEntity.ok(playerService
                .createPlayer(dto));
    }
    @GetMapping("/resources")
    public ResponseEntity<Map<ResourceType, Integer>>
    fetchResources (
            @RequestParam Long playerId){
        return ResponseEntity.ok(playerService
                .fetchResource(playerId));
    }

    @PostMapping("/addResources")
    public ResponseEntity<String> addResources (@RequestBody
                                ResourcesReqDto dto){
        return ResponseEntity.ok(playerService
                .addResources(dto));
    }
    @GetMapping("/calcIncome")
    public ResponseEntity<Integer> calcDailyIncome (
            @RequestParam Long playerId){
        return ResponseEntity.ok(playerService
                .calcDailyIncome(playerId));
    }

    @GetMapping
    public ResponseEntity<PlayerRespDto> fetchPlayer(
            @RequestParam Long playerId){
        return ResponseEntity.ok(playerService
                .fetchPlayer(playerId));
    }

    @GetMapping("/initTreasuryIncome")
    public ResponseEntity<String> initTreasuryIncome (){
        return ResponseEntity.ok(playerService
                .calculateTreasuriesWeeklyInterestIncomeIfAny());
    }
}
