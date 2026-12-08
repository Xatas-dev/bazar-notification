package org.bazar.notification.domain.shared;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public final class DateTimeHelper {

    private DateTimeHelper() {
    }

    /** Current time at Postgres {@code timestamp with time zone} precision, so a stored value reads back equal. */
    public static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }
}
