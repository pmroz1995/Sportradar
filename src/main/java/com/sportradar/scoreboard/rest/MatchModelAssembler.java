package com.sportradar.scoreboard.rest;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.sportradar.scoreboard.Match;
import java.util.List;
import java.util.UUID;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.stereotype.Component;

@Component
class MatchModelAssembler {

    EntityModel<MatchResponse> matchModel(Match match) {
        EntityModel<MatchResponse> model = EntityModel.of(
                MatchResponse.from(match),
                matchLink(match.id()).withSelfRel(),
                scoreLink(match.id()).withRel(LinkRelations.SCORE),
                matchesLink());
        if (match.isInProgress()) {
            model.add(scoreLink(match.id()).withRel(LinkRelations.UPDATE_SCORE));
            model.add(statusLink(match.id()).withRel(LinkRelations.FINISH));
        }
        return model;
    }

    EntityModel<ScoreResponse> scoreModel(Match match) {
        EntityModel<ScoreResponse> model = EntityModel.of(
                ScoreResponse.from(match),
                scoreLink(match.id()).withSelfRel(),
                matchLink(match.id()).withRel(LinkRelations.MATCH),
                matchesLink());
        if (match.isInProgress()) {
            model.add(scoreLink(match.id()).withRel(LinkRelations.UPDATE_SCORE));
        }
        return model;
    }

    CollectionModel<EntityModel<MatchResponse>> matchesModel(List<Match> matches) {
        List<EntityModel<MatchResponse>> items = matches.stream().map(this::matchModel).toList();
        return CollectionModel.of(items, matchesLink().withSelfRel(), createMatchLink());
    }

    private static WebMvcLinkBuilder matchLink(UUID matchId) {
        return linkTo(methodOn(MatchController.class).getMatch(matchId));
    }

    private static WebMvcLinkBuilder scoreLink(UUID matchId) {
        return linkTo(methodOn(ScoreController.class).getScore(matchId));
    }

    private static WebMvcLinkBuilder statusLink(UUID matchId) {
        return linkTo(methodOn(MatchStatusController.class).updateStatus(matchId, null));
    }

    private static Link matchesLink() {
        return linkTo(methodOn(MatchController.class).getMatches()).withRel(LinkRelations.MATCHES);
    }

    private static Link createMatchLink() {
        return linkTo(methodOn(MatchController.class).startMatch(null)).withRel(LinkRelations.CREATE_MATCH);
    }
}
