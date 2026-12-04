package com.cyberescape.repository;

import com.cyberescape.entity.GameSession;
import com.cyberescape.entity.enums.SessionStatus;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GameSessionRepository extends JpaRepository<GameSession, UUID> {

    /** Verrou pessimiste : sérialise les soumissions/indices concurrents d'une même session. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from GameSession s where s.id = :id")
    Optional<GameSession> findByIdForUpdate(@Param("id") UUID id);

    @Query("select s from GameSession s join fetch s.player "
            + "where s.status = :status and s.durationSeconds is not null "
            + "order by s.score desc, s.durationSeconds asc, s.finishedAt asc")
    List<GameSession> findLeaderboard(@Param("status") SessionStatus status, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update GameSession s set s.status = :abandoned, s.finishedAt = :now, s.updatedAt = :now "
            + "where s.status = :inProgress and s.startedAt < :cutoff")
    int abandonStaleSessions(@Param("inProgress") SessionStatus inProgress,
                             @Param("abandoned") SessionStatus abandoned,
                             @Param("cutoff") Instant cutoff,
                             @Param("now") Instant now);
}
