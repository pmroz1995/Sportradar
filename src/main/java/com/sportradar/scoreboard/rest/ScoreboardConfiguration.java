package com.sportradar.scoreboard.rest;

import com.sportradar.scoreboard.Scoreboard;
import com.sportradar.scoreboard.ScoreboardService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ScoreboardConfiguration {

    @Bean
    public Scoreboard scoreboard() {
        return new ScoreboardService();
    }
}
