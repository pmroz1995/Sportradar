package com.sportradar.scoreboard.rest;

final class ApiPaths {

    static final String ROOT = "/api";
    static final String MATCHES = ROOT + "/matches";
    static final String MATCH_ID = "/{matchId}";
    static final String MATCH_SCORE = MATCHES + MATCH_ID + "/score";
    static final String MATCH_STATUS = MATCHES + MATCH_ID + "/status";
    static final String TEAMS = ROOT + "/teams";
    static final String TEAM_GOALS = "/{teamName}/goals";

    private ApiPaths() {
    }
}
