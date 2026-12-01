package com.sportradar.scoreboard.rest;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sportradar.scoreboard.Scoreboard;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MatchController.class)
@Import({MatchModelAssembler.class, MatchLookup.class})
class MatchControllerTest {

    private static final String START_BODY = "{\"homeTeam\": \"Mexico\", \"awayTeam\": \"Canada\"}";

    private final UUID matchId = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Scoreboard scoreboard;

    @Test
    void shouldCreateMatchAndReturnLocationOfNewResource() throws Exception {
        // Arrange
        when(scoreboard.startMatch("Mexico", "Canada")).thenReturn(MatchFixtures.inProgress(matchId, 0, 0));

        // Act
        var result = mockMvc.perform(post("/api/matches")
                .contentType(MediaType.APPLICATION_JSON)
                .content(START_BODY));

        // Assert
        result.andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, endsWith("/api/matches/" + matchId)))
                .andExpect(jsonPath("$.id").value(matchId.toString()))
                .andExpect(jsonPath("$.homeScore").value(0))
                .andExpect(jsonPath("$.awayScore").value(0))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void shouldOfferScoreUpdateAndFinishLinksForNewMatch() throws Exception {
        // Arrange
        when(scoreboard.startMatch("Mexico", "Canada")).thenReturn(MatchFixtures.inProgress(matchId, 0, 0));

        // Act
        var result = mockMvc.perform(post("/api/matches")
                .contentType(MediaType.APPLICATION_JSON)
                .content(START_BODY));

        // Assert
        result.andExpect(jsonPath("$._links.self.href").value(endsWith("/api/matches/" + matchId)))
                .andExpect(jsonPath("$._links.score.href").value(endsWith("/api/matches/" + matchId + "/score")))
                .andExpect(jsonPath("$._links['update-score'].href")
                        .value(endsWith("/api/matches/" + matchId + "/score")))
                .andExpect(jsonPath("$._links.finish.href").value(endsWith("/api/matches/" + matchId + "/status")))
                .andExpect(jsonPath("$._links.matches.href").value(endsWith("/api/matches")));
    }

    @Test
    void shouldRejectInvalidTeamsWithBadRequest() throws Exception {
        // Arrange
        when(scoreboard.startMatch("Mexico", "Mexico"))
                .thenThrow(new IllegalArgumentException("A team cannot play against itself: Mexico"));

        // Act
        var result = mockMvc.perform(post("/api/matches")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"homeTeam\": \"Mexico\", \"awayTeam\": \"Mexico\"}"));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PROBLEM_JSON_VALUE))
                .andExpect(jsonPath("$.detail").value("A team cannot play against itself: Mexico"));
    }

    @Test
    void shouldRejectMalformedStartBodyWithBadRequest() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(post("/api/matches")
                .contentType(MediaType.APPLICATION_JSON)
                .content("not json"));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnMatchWithScoreAndLinks() throws Exception {
        // Arrange
        when(scoreboard.getMatchById(matchId)).thenReturn(Optional.of(MatchFixtures.inProgress(matchId, 2, 1)));

        // Act
        var result = mockMvc.perform(get("/api/matches/{id}", matchId));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.homeTeam").value("Mexico"))
                .andExpect(jsonPath("$.awayTeam").value("Canada"))
                .andExpect(jsonPath("$.homeScore").value(2))
                .andExpect(jsonPath("$.awayScore").value(1))
                .andExpect(jsonPath("$._links.self.href").value(endsWith("/api/matches/" + matchId)));
    }

    @Test
    void shouldNotOfferLifecycleLinksForFinishedMatch() throws Exception {
        // Arrange
        when(scoreboard.getMatchById(matchId)).thenReturn(Optional.of(MatchFixtures.finished(matchId, 2, 1)));

        // Act
        var result = mockMvc.perform(get("/api/matches/{id}", matchId));

        // Assert
        result.andExpect(jsonPath("$.status").value("FINISHED"))
                .andExpect(jsonPath("$._links['update-score']").doesNotExist())
                .andExpect(jsonPath("$._links.finish").doesNotExist())
                .andExpect(jsonPath("$._links.score.href").exists());
    }

    @Test
    void shouldReturnNotFoundForUnknownMatch() throws Exception {
        // Arrange
        when(scoreboard.getMatchById(matchId)).thenReturn(Optional.empty());

        // Act
        var result = mockMvc.perform(get("/api/matches/{id}", matchId));

        // Assert
        result.andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnBadRequestForMalformedMatchId() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(get("/api/matches/{id}", "not-a-uuid"));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    @Test
    void shouldListMatchesInProgressInSummaryOrder() throws Exception {
        // Arrange
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        when(scoreboard.getSummary()).thenReturn(List.of(
                MatchFixtures.inProgress(first, 6, 6), MatchFixtures.inProgress(second, 0, 1)));

        // Act
        var result = mockMvc.perform(get("/api/matches"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.matches[0].id").value(first.toString()))
                .andExpect(jsonPath("$._embedded.matches[1].id").value(second.toString()));
    }

    @Test
    void shouldOfferCreateMatchLinkInCollection() throws Exception {
        // Arrange
        when(scoreboard.getSummary()).thenReturn(List.of());

        // Act
        var result = mockMvc.perform(get("/api/matches"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").value(endsWith("/api/matches")))
                .andExpect(jsonPath("$._links['create-match'].href").value(endsWith("/api/matches")));
    }
}
