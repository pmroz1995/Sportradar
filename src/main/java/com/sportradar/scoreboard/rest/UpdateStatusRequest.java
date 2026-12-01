package com.sportradar.scoreboard.rest;

import com.sportradar.scoreboard.MatchStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(@NotNull MatchStatus status) {
}
