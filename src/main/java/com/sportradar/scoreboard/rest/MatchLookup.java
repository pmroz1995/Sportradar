package com.sportradar.scoreboard.rest;

import com.sportradar.scoreboard.Match;
import com.sportradar.scoreboard.Scoreboard;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class MatchLookup {

    private static final String MATCH_NOT_FOUND_MESSAGE = "Match not found: %s";

    private final Scoreboard scoreboard;

    MatchLookup(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    Match require(UUID matchId) {
        return scoreboard.getMatchById(matchId)
                .orElseThrow(() -> new NoSuchElementException(MATCH_NOT_FOUND_MESSAGE.formatted(matchId)));
    }
}
