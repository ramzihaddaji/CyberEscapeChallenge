package com.cyberescape.repository;

import com.cyberescape.entity.PuzzleAttempt;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PuzzleAttemptRepository extends JpaRepository<PuzzleAttempt, UUID> {}
