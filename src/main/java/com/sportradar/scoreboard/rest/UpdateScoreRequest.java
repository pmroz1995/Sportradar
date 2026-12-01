package com.sportradar.scoreboard.rest;

import jakarta.validation.constraints.NotNull;

public record UpdateScoreRequest(@NotNull Integer homeScore, @NotNull Integer awayScore) {
}
