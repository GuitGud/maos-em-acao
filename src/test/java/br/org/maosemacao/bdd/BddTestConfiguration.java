package br.org.maosemacao.bdd;

import java.time.Clock;
import java.time.Instant;
import java.time.InstantSource;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
class BddTestConfiguration {
    @Bean ScenarioTime scenarioTime() {
        return new ScenarioTime();
    }

    @Bean @Primary Clock scenarioClock(ScenarioTime time) {
        return time.withZone(ZoneOffset.UTC);
    }

    static class ScenarioTime implements InstantSource {
        private final ThreadLocal<Instant> current = ThreadLocal.withInitial(() -> Instant.parse("2030-01-01T12:00:00Z"));

        @Override
        public Instant instant() {
            return current.get();
        }

        LocalDateTime now() {
            return LocalDateTime.ofInstant(instant(), ZoneOffset.UTC);
        }

        void advanceTo(LocalDateTime time) {
            current.set(time.toInstant(ZoneOffset.UTC));
        }

        void reset() {
            current.remove();
        }
    }
}
