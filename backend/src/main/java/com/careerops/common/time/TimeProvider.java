package com.careerops.common.time;

import java.time.Instant;

public interface TimeProvider {

    Instant now();
}
