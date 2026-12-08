package ua.hudyma.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.hudyma.domain.heroes.dto.HeroExperienceRespDto;
import ua.hudyma.domain.heroes.dto.HeroRespDto;
import ua.hudyma.domain.heroes.dto.SacrificeArtifactsReqDto;
import ua.hudyma.service.HeroService;

@RestController
@RequestMapping("/artifacts")
@RequiredArgsConstructor

public class ArtifactController {
    private final HeroService heroService;

    @GetMapping("/assemble")
    public ResponseEntity<String> assembleArtifact
            (@RequestParam String heroId){
        return ResponseEntity.ok(heroService
                .assembleArtifact(heroId));
    }

    @GetMapping("/disassemble")
    public ResponseEntity<String> disassembleArtifact
            (@RequestParam String heroId){
        return ResponseEntity.ok(heroService
                .disassembleArtifact(heroId));
    }

    @PostMapping("/sacrifice")
    public ResponseEntity<HeroExperienceRespDto>
    sacrificeSelectedArtifacts (@RequestBody SacrificeArtifactsReqDto dto){
        return ResponseEntity.ok(heroService
                .sacrificeArtifactsForExperience(dto));
    }

    @PatchMapping("/attach")
    public ResponseEntity<HeroRespDto>
    syncHeroSkillsUponArtifactAttachment(
            @RequestParam String heroId,
            @RequestParam String artifact) {
        return ResponseEntity.ok(heroService
                .syncHeroSkillsUponArtifactAttachment
                        (heroId, artifact));
    }

    @PatchMapping("/detach")
    public ResponseEntity<HeroRespDto>
    syncHeroSkillsUponArtifactDetachment(
            @RequestParam String heroId,
            @RequestParam String artifact) {
        return ResponseEntity.ok(heroService
                .syncHeroSkillsUponArtifactDetachment
                        (heroId, artifact));
    }

}
