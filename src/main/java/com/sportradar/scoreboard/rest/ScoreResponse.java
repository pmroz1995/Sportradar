package com.sportradar.scoreboard.rest;

import com.sportradar.scoreboard.Match;
import com.sportradar.scoreboard.MatchStatus;
import java.util.UUID;

public record ScoreResponse(
        UUID matchId,
        String homeTeam,
        String awayTeam,
        int homeScore,
        int awayScore,
        MatchStatus status) {

    static ScoreResponse from(Match match) {
        return new ScoreResponse(
                match.id(),
                match.homeTeam(),
                match.awayTeam(),
                match.homeScore(),
                match.awayScore(),
                match.status());
    }
}
