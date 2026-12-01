package com.sportradar.scoreboard.rest;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.Link;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ROOT)
public class ApiRootController {

    @GetMapping
    public RepresentationModel<?> root() {
        RepresentationModel<?> root = new RepresentationModel<>();
        root.add(
                linkTo(methodOn(ApiRootController.class).root()).withSelfRel(),
                linkTo(methodOn(MatchController.class).getMatches()).withRel(LinkRelations.MATCHES),
                linkTo(methodOn(MatchController.class).startMatch(null)).withRel(LinkRelations.CREATE_MATCH),
                teamGoalsLink());
        return root;
    }

    private static Link teamGoalsLink() {
        String teamsUri = linkTo(TeamGoalsController.class).toUri().toString();
        return Link.of(teamsUri + ApiPaths.TEAM_GOALS, LinkRelations.TEAM_GOALS);
    }
}
