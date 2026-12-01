package com.sportradar.scoreboard.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class ScoreboardApiIntegrationTest {

    private static final String TEAM_PLACEHOLDER = "{teamName}";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldFollowLinksFromEntryPointToUpdatedScore() throws Exception {
        // Arrange
        String entryPoint = body(mockMvc.perform(get("/api")).andExpect(status().isOk()).andReturn());
        URI createMatch = link(entryPoint, "create-match");
        String created = createMatch(createMatch, "Atlantis", "Lemuria");
        URI updateScore = link(created, "update-score");

        // Act
        putJson(updateScore, "{\"homeScore\": 2, \"awayScore\": 1}");
        String score = body(mockMvc.perform(get(link(created, "score"))).andExpect(status().isOk()).andReturn());

        // Assert
        assertThat(JsonPath.<Integer>read(score, "$.homeScore")).isEqualTo(2);
        assertThat(JsonPath.<Integer>read(score, "$.awayScore")).isEqualTo(1);
    }

    @Test
    void shouldReflectScoreCorrectionDownwards() throws Exception {
        // Arrange
        String created = createMatch(link(entryPoint(), "create-match"), "Mu", "Hyperborea");
        URI updateScore = link(created, "update-score");
        putJson(updateScore, "{\"homeScore\": 3, \"awayScore\": 2}");

        // Act
        putJson(updateScore, "{\"homeScore\": 2, \"awayScore\": 2}");
        String score = body(mockMvc.perform(get(link(created, "score"))).andReturn());

        // Assert
        assertThat(JsonPath.<Integer>read(score, "$.homeScore")).isEqualTo(2);
    }

    @Test
    void shouldHideUpdateAffordanceOnceMatchIsFinished() throws Exception {
        // Arrange
        String created = createMatch(link(entryPoint(), "create-match"), "Thule", "Avalon");
        URI finish = link(created, "finish");

        // Act
        mockMvc.perform(put(finish).contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"FINISHED\"}"))
                .andExpect(status().isOk());
        String finished = body(mockMvc.perform(get(link(created, "self"))).andReturn());

        // Assert
        assertThat(hasLink(finished, "update-score")).isFalse();
    }

    @Test
    void shouldRejectScoreUpdateAfterMatchIsFinished() throws Exception {
        // Arrange
        String created = createMatch(link(entryPoint(), "create-match"), "Shangri-La", "Elysium");
        URI updateScore = link(created, "update-score");
        mockMvc.perform(put(link(created, "finish")).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"FINISHED\"}"));

        // Act
        var result = mockMvc.perform(put(updateScore).contentType(MediaType.APPLICATION_JSON)
                .content("{\"homeScore\": 1, \"awayScore\": 0}"));

        // Assert
        result.andExpect(status().isConflict());
    }

    @Test
    void shouldReportGoalsOfTeamThroughTemplatedLink() throws Exception {
        // Arrange
        String entryPoint = entryPoint();
        String created = createMatch(link(entryPoint, "create-match"), "Camelot", "Asgard");
        putJson(link(created, "update-score"), "{\"homeScore\": 4, \"awayScore\": 0}");
        String template = JsonPath.read(entryPoint, "$._links['team-goals'].href");
        URI teamGoals = URI.create(template.replace(TEAM_PLACEHOLDER, "Camelot"));

        // Act
        String goals = body(mockMvc.perform(get(teamGoals)).andExpect(status().isOk()).andReturn());

        // Assert
        assertThat(JsonPath.<Integer>read(goals, "$.goals")).isEqualTo(4);
    }

    @Test
    void shouldListNewMatchThroughCollectionLink() throws Exception {
        // Arrange
        String entryPoint = entryPoint();
        String created = createMatch(link(entryPoint, "create-match"), "Narnia", "Oz");

        // Act
        String collection = body(mockMvc.perform(get(link(entryPoint, "matches"))).andReturn());

        // Assert
        String createdId = JsonPath.read(created, "$.id");
        assertThat(JsonPath.<List<String>>read(collection, "$._embedded.matches[*].id"))
                .contains(createdId);
    }

    private String entryPoint() throws Exception {
        return body(mockMvc.perform(get("/api")).andReturn());
    }

    private String createMatch(URI createMatch, String homeTeam, String awayTeam) throws Exception {
        var result = mockMvc.perform(post(createMatch)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"homeTeam\": \"%s\", \"awayTeam\": \"%s\"}".formatted(homeTeam, awayTeam)))
                .andExpect(status().isCreated())
                .andReturn();
        assertThat(result.getResponse().getHeader(HttpHeaders.LOCATION)).isNotBlank();
        return body(result);
    }

    private void putJson(URI uri, String json) throws Exception {
        mockMvc.perform(put(uri).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
    }

    private static URI link(String json, String relation) {
        String href = JsonPath.read(json, "$._links['%s'].href".formatted(relation));
        return URI.create(href);
    }

    private static boolean hasLink(String json, String relation) {
        Map<String, Object> links = JsonPath.read(json, "$._links");
        return links.containsKey(relation);
    }

    private static String body(MvcResult result) throws Exception {
        return result.getResponse().getContentAsString();
    }
}
