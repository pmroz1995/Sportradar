package com.sportradar.scoreboard.rest;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.sportradar.scoreboard.Scoreboard;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.TEAMS)
public class TeamGoalsController {

    private final Scoreboard scoreboard;

    TeamGoalsController(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    @GetMapping(ApiPaths.TEAM_GOALS)
    public ResponseEntity<EntityModel<TeamGoalsResponse>> getGoals(@PathVariable String teamName) {
        long goals = scoreboard.getGoalsScoredByTeam(teamName);
        EntityModel<TeamGoalsResponse> model = EntityModel.of(
                new TeamGoalsResponse(teamName.trim(), goals),
                linkTo(methodOn(TeamGoalsController.class).getGoals(teamName)).withSelfRel(),
                linkTo(methodOn(ApiRootController.class).root()).withRel(LinkRelations.ROOT));
        return ResponseEntity.ok().cacheControl(CacheControl.noCache()).body(model);
    }
}
