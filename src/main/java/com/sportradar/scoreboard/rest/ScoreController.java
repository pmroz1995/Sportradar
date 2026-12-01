package com.sportradar.scoreboard.rest;

import com.sportradar.scoreboard.Scoreboard;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.MATCH_SCORE)
public class ScoreController {

    private final Scoreboard scoreboard;
    private final MatchLookup matchLookup;
    private final MatchModelAssembler assembler;

    ScoreController(Scoreboard scoreboard, MatchLookup matchLookup, MatchModelAssembler assembler) {
        this.scoreboard = scoreboard;
        this.matchLookup = matchLookup;
        this.assembler = assembler;
    }

    @GetMapping
    public ResponseEntity<EntityModel<ScoreResponse>> getScore(@PathVariable UUID matchId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .body(assembler.scoreModel(matchLookup.require(matchId)));
    }

    @PutMapping
    public ResponseEntity<EntityModel<ScoreResponse>> updateScore(
            @PathVariable UUID matchId, @Valid @RequestBody UpdateScoreRequest request) {
        scoreboard.updateScore(matchId, request.homeScore(), request.awayScore());
        return ResponseEntity.ok(assembler.scoreModel(matchLookup.require(matchId)));
    }
}
