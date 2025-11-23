package ru.mipt.bit.platformer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.mipt.bit.platformer.util.GameService;

@Configuration
public class GameConfig {

    @Bean
    public GameService gameService() {
        return new GameService();
    }
}
