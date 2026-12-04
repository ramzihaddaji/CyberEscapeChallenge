package com.cyberescape.entity;

import com.cyberescape.entity.enums.PuzzleType;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "puzzles")
@Getter
@Setter
@NoArgsConstructor
public class Puzzle {

    public static final String HINT_SEPARATOR = "||";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.BINARY)
    private UUID id;

    @Column(nullable = false, unique = true)
    private int level;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PuzzleType type;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    /** Extrait de code, message chiffré ou logs présentés au joueur. */
    @Column(nullable = false, length = 4000)
    private String content;

    /** SECRET : ne doit jamais être mappé vers un DTO. */
    @Column(nullable = false, length = 500)
    private String solution;

    @Column(length = 2000)
    private String hints;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public List<String> getHintList() {
        if (hints == null || hints.isBlank()) {
            return List.of();
        }
        return Arrays.stream(hints.split("\\|\\|")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
