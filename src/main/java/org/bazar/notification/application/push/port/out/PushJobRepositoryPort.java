package org.bazar.notification.application.push.port.out;

import org.bazar.notification.domain.push.PushJob;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PushJobRepositoryPort {

    /**
     * Queues the job unless one with the same {@code (userId, dedupeKey)} exists.
     *
     * @return the stored job with its id, or empty if it is a duplicate
     */
    Optional<PushJob> insertIfAbsent(PushJob job);

    /**
     * Jobs with {@code nextAttemptAt <= now}, oldest first, locked until the current transaction ends.
     * Rows locked by another replica are skipped, so each job is taken by one sender only.
     */
    List<PushJob> lockDue(Instant now, int limit);

    /** Stores {@code updatedAt} and {@code nextAttemptAt} of a stored job. */
    void reschedule(PushJob job);

    /** Removes a sent or expired job. */
    void deleteById(long id);

    /** Removes jobs queued before {@code threshold} (i.e. expired), whether due or not; returns how many. */
    int deleteCreatedBefore(Instant threshold);
}
