package com.careerops.common.time;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class SystemTimeProviderTest {

    @Test
    void returnsInstantFromInjectedClock() {
        Instant instant = Instant.parse("2026-06-11T12:00:00Z");
        SystemTimeProvider timeProvider = new SystemTimeProvider(Clock.fixed(instant, ZoneOffset.UTC));

        assertThat(timeProvider.now()).isEqualTo(instant);
    }
}
