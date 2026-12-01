package com.sportradar.scoreboard.rest;

import com.sportradar.scoreboard.Match;
import com.sportradar.scoreboard.MatchStatus;
import java.time.Instant;
import java.util.UUID;

final class MatchFixtures {

    private static final Instant STARTED_AT = Instant.parse("2026-06-11T18:00:00Z");

    private MatchFixtures() {
    }

    static Match inProgress(UUID id, int homeScore, int awayScore) {
        return new Match(id, "Mexico", "Canada", homeScore, awayScore, MatchStatus.IN_PROGRESS, STARTED_AT);
    }

    static Match finished(UUID id, int homeScore, int awayScore) {
        return new Match(id, "Mexico", "Canada", homeScore, awayScore, MatchStatus.FINISHED, STARTED_AT);
    }
}
