package com.cyberescape.repository;

import com.cyberescape.entity.PlayerProgress;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PlayerProgressRepository extends JpaRepository<PlayerProgress, UUID> {

    @Query("select p from PlayerProgress p join fetch p.puzzle "
            + "where p.session.id = :sessionId order by p.puzzle.level asc")
    List<PlayerProgress> findAllBySessionId(@Param("sessionId") UUID sessionId);

    @Query("select p from PlayerProgress p join fetch p.puzzle "
            + "where p.session.id = :sessionId and p.puzzle.level = :level")
    Optional<PlayerProgress> findBySessionIdAndLevel(@Param("sessionId") UUID sessionId, @Param("level") int level);
}
