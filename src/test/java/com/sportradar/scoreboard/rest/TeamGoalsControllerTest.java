package com.sportradar.scoreboard.rest;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sportradar.scoreboard.Scoreboard;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TeamGoalsController.class)
class TeamGoalsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Scoreboard scoreboard;

    @Test
    void shouldReturnGoalsScoredByTeam() throws Exception {
        // Arrange
        when(scoreboard.getGoalsScoredByTeam("Mexico")).thenReturn(5L);

        // Act
        var result = mockMvc.perform(get("/api/teams/{name}/goals", "Mexico"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.team").value("Mexico"))
                .andExpect(jsonPath("$.goals").value(5));
    }

    @Test
    void shouldReturnZeroGoalsForTeamWithoutMatchInProgress() throws Exception {
        // Arrange
        when(scoreboard.getGoalsScoredByTeam("Spain")).thenReturn(0L);

        // Act
        var result = mockMvc.perform(get("/api/teams/{name}/goals", "Spain"));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.goals").value(0));
    }

    @Test
    void shouldLinkToSelfAndRoot() throws Exception {
        // Arrange
        when(scoreboard.getGoalsScoredByTeam("Mexico")).thenReturn(5L);

        // Act
        var result = mockMvc.perform(get("/api/teams/{name}/goals", "Mexico"));

        // Assert
        result.andExpect(jsonPath("$._links.self.href").value(endsWith("/api/teams/Mexico/goals")))
                .andExpect(jsonPath("$._links.root.href").value(endsWith("/api")));
    }

    @Test
    void shouldRejectBlankTeamNameWithBadRequest() throws Exception {
        // Arrange
        when(scoreboard.getGoalsScoredByTeam(" "))
                .thenThrow(new IllegalArgumentException("Team name must not be blank"));

        // Act
        var result = mockMvc.perform(get("/api/teams/{name}/goals", " "));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Team name must not be blank"));
    }
}
