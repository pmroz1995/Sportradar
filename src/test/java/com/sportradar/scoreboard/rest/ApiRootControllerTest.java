package com.sportradar.scoreboard.rest;

import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sportradar.scoreboard.Scoreboard;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ApiRootController.class)
class ApiRootControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Scoreboard scoreboard;

    @Test
    void shouldAdvertiseEntryPointLinks() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(get("/api"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").value(endsWith("/api")))
                .andExpect(jsonPath("$._links.matches.href").value(endsWith("/api/matches")))
                .andExpect(jsonPath("$._links['create-match'].href").value(endsWith("/api/matches")));
    }

    @Test
    void shouldAdvertiseTeamGoalsAsTemplatedLink() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(get("/api"));

        // Assert
        result.andExpect(jsonPath("$._links['team-goals'].href").value(endsWith("/api/teams/{teamName}/goals")))
                .andExpect(jsonPath("$._links['team-goals'].templated").value(true));
    }
}
