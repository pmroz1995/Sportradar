package com.sportradar.scoreboard.rest;

import com.sportradar.scoreboard.Match;
import com.sportradar.scoreboard.MatchStatus;
import java.time.Instant;
import java.util.UUID;
import org.springframework.hateoas.server.core.Relation;

@Relation(itemRelation = LinkRelations.MATCH, collectionRelation = LinkRelations.MATCHES)
public record MatchResponse(
        UUID id,
        String homeTeam,
        String awayTeam,
        int homeScore,
        int awayScore,
        MatchStatus status,
        Instant startedAt) {

    static MatchResponse from(Match match) {
        return new MatchResponse(
                match.id(),
                match.homeTeam(),
                match.awayTeam(),
                match.homeScore(),
                match.awayScore(),
                match.status(),
                match.startedAt());
    }
}
