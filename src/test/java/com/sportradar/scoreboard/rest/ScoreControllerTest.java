package com.sportradar.scoreboard.rest;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sportradar.scoreboard.Scoreboard;
import java.util.NoSuchElementException;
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

@WebMvcTest(ScoreController.class)
@Import({MatchModelAssembler.class, MatchLookup.class})
class ScoreControllerTest {

    private static final String JSON_BODY = "{\"homeScore\": 2, \"awayScore\": 1}";

    private final UUID matchId = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Scoreboard scoreboard;

    @Test
    void shouldReturnScoreOfMatchInProgress() throws Exception {
        // Arrange
        when(scoreboard.getMatchById(matchId)).thenReturn(Optional.of(MatchFixtures.inProgress(matchId, 2, 1)));

        // Act
        var result = mockMvc.perform(get("/api/matches/{id}/score", matchId));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.matchId").value(matchId.toString()))
                .andExpect(jsonPath("$.homeTeam").value("Mexico"))
                .andExpect(jsonPath("$.awayTeam").value("Canada"))
                .andExpect(jsonPath("$.homeScore").value(2))
                .andExpect(jsonPath("$.awayScore").value(1))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void shouldReturnFinalScoreOfFinishedMatch() throws Exception {
        // Arrange
        when(scoreboard.getMatchById(matchId)).thenReturn(Optional.of(MatchFixtures.finished(matchId, 3, 3)));

        // Act
        var result = mockMvc.perform(get("/api/matches/{id}/score", matchId));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.homeScore").value(3))
                .andExpect(jsonPath("$.status").value("FINISHED"));
    }

    @Test
    void shouldLinkToSelfAndMatchAndCollection() throws Exception {
        // Arrange
        when(scoreboard.getMatchById(matchId)).thenReturn(Optional.of(MatchFixtures.inProgress(matchId, 0, 0)));

        // Act
        var result = mockMvc.perform(get("/api/matches/{id}/score", matchId));

        // Assert
        result.andExpect(jsonPath("$._links.self.href").value(endsWith(
                        "/api/matches/" + matchId + "/score")))
                .andExpect(jsonPath("$._links.match.href").value(endsWith(
                        "/api/matches/" + matchId)))
                .andExpect(jsonPath("$._links.matches.href").value(endsWith("/api/matches")));
    }

    @Test
    void shouldOfferUpdateScoreLinkWhileMatchIsInProgress() throws Exception {
        // Arrange
        when(scoreboard.getMatchById(matchId)).thenReturn(Optional.of(MatchFixtures.inProgress(matchId, 0, 0)));

        // Act
        var result = mockMvc.perform(get("/api/matches/{id}/score", matchId));

        // Assert
        result.andExpect(jsonPath("$._links['update-score'].href").value(endsWith(
                "/api/matches/" + matchId + "/score")));
    }

    @Test
    void shouldNotOfferUpdateScoreLinkWhenMatchIsFinished() throws Exception {
        // Arrange
        when(scoreboard.getMatchById(matchId)).thenReturn(Optional.of(MatchFixtures.finished(matchId, 1, 0)));

        // Act
        var result = mockMvc.perform(get("/api/matches/{id}/score", matchId));

        // Assert
        result.andExpect(jsonPath("$._links['update-score']").doesNotExist());
    }

    @Test
    void shouldForbidCachingOfLiveScore() throws Exception {
        // Arrange
        when(scoreboard.getMatchById(matchId)).thenReturn(Optional.of(MatchFixtures.inProgress(matchId, 0, 0)));

        // Act
        var result = mockMvc.perform(get("/api/matches/{id}/score", matchId));

        // Assert
        result.andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-cache"));
    }

    @Test
    void shouldReturnNotFoundProblemForUnknownMatch() throws Exception {
        // Arrange
        when(scoreboard.getMatchById(matchId)).thenReturn(Optional.empty());

        // Act
        var result = mockMvc.perform(get("/api/matches/{id}/score", matchId));

        // Assert
        result.andExpect(status().isNotFound())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PROBLEM_JSON_VALUE))
                .andExpect(jsonPath("$.detail").value("Match not found: " + matchId));
    }

    @Test
    void shouldReturnBadRequestForMalformedMatchId() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(get("/api/matches/{id}/score", "not-a-uuid"));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateScoreAndReturnUpdatedRepresentation() throws Exception {
        // Arrange
        when(scoreboard.getMatchById(matchId)).thenReturn(Optional.of(MatchFixtures.inProgress(matchId, 2, 1)));

        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/score", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_BODY));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.homeScore").value(2))
                .andExpect(jsonPath("$.awayScore").value(1));
        verify(scoreboard).updateScore(matchId, 2, 1);
    }

    @Test
    void shouldRejectNegativeScoreWithBadRequest() throws Exception {
        // Arrange
        doThrow(new IllegalArgumentException("Scores must not be negative: -1 - 0"))
                .when(scoreboard).updateScore(matchId, -1, 0);

        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/score", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"homeScore\": -1, \"awayScore\": 0}"));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PROBLEM_JSON_VALUE))
                .andExpect(jsonPath("$.detail").value("Scores must not be negative: -1 - 0"));
    }

    @Test
    void shouldRejectMissingHomeScoreWithoutUpdatingTheMatch() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/score", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"awayScore\": 1}"));

        // Assert
        result.andExpect(status().isBadRequest());
        verify(scoreboard, never()).updateScore(any(), anyInt(), anyInt());
    }

    @Test
    void shouldRejectMissingAwayScoreWithoutUpdatingTheMatch() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/score", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"homeScore\": 1}"));

        // Assert
        result.andExpect(status().isBadRequest());
        verify(scoreboard, never()).updateScore(any(), anyInt(), anyInt());
    }

    @Test
    void shouldRejectMalformedJsonWithBadRequest() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/score", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"homeScore\": "));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingUnknownMatch() throws Exception {
        // Arrange
        doThrow(new NoSuchElementException("Match not found: " + matchId))
                .when(scoreboard).updateScore(matchId, 2, 1);

        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/score", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_BODY));

        // Assert
        result.andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnConflictWhenUpdatingFinishedMatch() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Match " + matchId + " has already finished"))
                .when(scoreboard).updateScore(matchId, 2, 1);

        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/score", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_BODY));

        // Assert
        result.andExpect(status().isConflict());
    }

    @Test
    void shouldRejectUnsupportedMediaType() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/score", matchId)
                .contentType(MediaType.TEXT_PLAIN)
                .content(JSON_BODY));

        // Assert
        result.andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void shouldRejectUnsupportedMethodAndAdvertiseAllowedOnes() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(delete("/api/matches/{id}/score", matchId));

        // Assert
        result.andExpect(status().isMethodNotAllowed())
                .andExpect(header().string(HttpHeaders.ALLOW, containsString("PUT")))
                .andExpect(header().string(HttpHeaders.ALLOW, containsString("GET")));
    }
}
