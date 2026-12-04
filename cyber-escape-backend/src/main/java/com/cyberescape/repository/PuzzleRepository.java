package com.cyberescape.repository;

import com.cyberescape.entity.Puzzle;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PuzzleRepository extends JpaRepository<Puzzle, UUID> {
    boolean existsByLevel(int level);

    List<Puzzle> findAllByOrderByLevelAsc();
}
