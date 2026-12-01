package com.sportradar.scoreboard.rest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MatchStatusController.class)
@Import({MatchModelAssembler.class, MatchLookup.class})
class MatchStatusControllerTest {

    private static final String FINISHED_BODY = "{\"status\": \"FINISHED\"}";

    private final UUID matchId = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Scoreboard scoreboard;

    @Test
    void shouldFinishMatchAndReturnFinalRepresentation() throws Exception {
        // Arrange
        when(scoreboard.getMatchById(matchId)).thenReturn(Optional.of(MatchFixtures.finished(matchId, 2, 1)));

        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/status", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(FINISHED_BODY));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINISHED"))
                .andExpect(jsonPath("$.homeScore").value(2))
                .andExpect(jsonPath("$._links['update-score']").doesNotExist())
                .andExpect(jsonPath("$._links.finish").doesNotExist());
        verify(scoreboard).finishMatch(matchId);
    }

    @Test
    void shouldRejectStatusOtherThanFinished() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/status", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"IN_PROGRESS\"}"));

        // Assert
        result.andExpect(status().isBadRequest());
        verify(scoreboard, never()).finishMatch(any());
    }

    @Test
    void shouldRejectUnknownStatusValue() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/status", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"CANCELLED\"}"));

        // Assert
        result.andExpect(status().isBadRequest());
        verify(scoreboard, never()).finishMatch(any());
    }

    @Test
    void shouldRejectMissingStatus() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/status", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"));

        // Assert
        result.andExpect(status().isBadRequest());
        verify(scoreboard, never()).finishMatch(any());
    }

    @Test
    void shouldReturnNotFoundWhenFinishingUnknownMatch() throws Exception {
        // Arrange
        doThrow(new NoSuchElementException("Match not found: " + matchId)).when(scoreboard).finishMatch(matchId);

        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/status", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(FINISHED_BODY));

        // Assert
        result.andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnConflictWhenFinishingTwice() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Match " + matchId + " has already finished"))
                .when(scoreboard).finishMatch(matchId);

        // Act
        var result = mockMvc.perform(put("/api/matches/{id}/status", matchId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(FINISHED_BODY));

        // Assert
        result.andExpect(status().isConflict());
    }

    @Test
    void shouldRejectUnsupportedMethod() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(get("/api/matches/{id}/status", matchId));

        // Assert
        result.andExpect(status().isMethodNotAllowed());
    }
}
