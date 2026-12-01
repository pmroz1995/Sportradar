package com.sportradar.scoreboard.rest;

import com.sportradar.scoreboard.MatchStatus;
import com.sportradar.scoreboard.Scoreboard;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.MATCH_STATUS)
public class MatchStatusController {

    private static final String UNSUPPORTED_STATUS_MESSAGE = "Only the %s status can be requested, but was: %s";

    private final Scoreboard scoreboard;
    private final MatchLookup matchLookup;
    private final MatchModelAssembler assembler;

    MatchStatusController(Scoreboard scoreboard, MatchLookup matchLookup, MatchModelAssembler assembler) {
        this.scoreboard = scoreboard;
        this.matchLookup = matchLookup;
        this.assembler = assembler;
    }

    @PutMapping
    public ResponseEntity<EntityModel<MatchResponse>> updateStatus(
            @PathVariable UUID matchId, @Valid @RequestBody UpdateStatusRequest request) {
        requireFinished(request.status());
        scoreboard.finishMatch(matchId);
        return ResponseEntity.ok(assembler.matchModel(matchLookup.require(matchId)));
    }

    private static void requireFinished(MatchStatus status) {
        if (status != MatchStatus.FINISHED) {
            throw new IllegalArgumentException(
                    UNSUPPORTED_STATUS_MESSAGE.formatted(MatchStatus.FINISHED, status));
        }
    }
}
