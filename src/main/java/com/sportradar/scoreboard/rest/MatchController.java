package com.sportradar.scoreboard.rest;

import com.sportradar.scoreboard.Match;
import com.sportradar.scoreboard.Scoreboard;
import java.util.UUID;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.MATCHES)
public class MatchController {

    private final Scoreboard scoreboard;
    private final MatchLookup matchLookup;
    private final MatchModelAssembler assembler;

    MatchController(Scoreboard scoreboard, MatchLookup matchLookup, MatchModelAssembler assembler) {
        this.scoreboard = scoreboard;
        this.matchLookup = matchLookup;
        this.assembler = assembler;
    }

    @PostMapping
    public ResponseEntity<EntityModel<MatchResponse>> startMatch(@RequestBody StartMatchRequest request) {
        Match match = scoreboard.startMatch(request.homeTeam(), request.awayTeam());
        EntityModel<MatchResponse> model = assembler.matchModel(match);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<MatchResponse>>> getMatches() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .body(assembler.matchesModel(scoreboard.getSummary()));
    }

    @GetMapping(ApiPaths.MATCH_ID)
    public ResponseEntity<EntityModel<MatchResponse>> getMatch(@PathVariable UUID matchId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .body(assembler.matchModel(matchLookup.require(matchId)));
    }
}
