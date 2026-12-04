create table players (
    id          binary(16)  not null primary key,
    nickname    varchar(30) not null,
    created_at  datetime(6) not null
) engine=InnoDB;

create table puzzles (
    id          binary(16)    not null primary key,
    level       integer       not null,
    type        varchar(30)   not null,
    title       varchar(150)  not null,
    description varchar(2000) not null,
    content     varchar(4000) not null,
    solution    varchar(500)  not null,
    hints       varchar(2000),
    created_at  datetime(6)   not null,
    constraint uk_puzzles_level unique (level)
) engine=InnoDB;

create table game_sessions (
    id               binary(16)  not null primary key,
    player_id        binary(16)  not null,
    token_hash       varchar(64) not null,
    status           varchar(20) not null,
    current_level    integer     not null,
    score            integer     not null,
    hints_used       integer     not null,
    started_at       datetime(6) not null,
    finished_at      datetime(6),
    duration_seconds bigint,
    version          bigint      not null,
    created_at       datetime(6) not null,
    updated_at       datetime(6) not null,
    constraint fk_sessions_player foreign key (player_id) references players (id)
) engine=InnoDB;

create index idx_sessions_leaderboard on game_sessions (status, score desc, duration_seconds asc);
create index idx_sessions_status_started on game_sessions (status, started_at);

create table player_progress (
    id             binary(16)  not null primary key,
    session_id     binary(16)  not null,
    puzzle_id      binary(16)  not null,
    status         varchar(20) not null,
    attempts       integer     not null,
    hints_used     integer     not null,
    points_awarded integer     not null,
    completed_at   datetime(6),
    version        bigint      not null,
    created_at     datetime(6) not null,
    updated_at     datetime(6) not null,
    constraint fk_progress_session foreign key (session_id) references game_sessions (id),
    constraint fk_progress_puzzle foreign key (puzzle_id) references puzzles (id),
    constraint uk_progress_session_puzzle unique (session_id, puzzle_id)
) engine=InnoDB;

create table puzzle_attempts (
    id          binary(16)   not null primary key,
    progress_id binary(16)   not null,
    answer      varchar(200) not null,
    correct     boolean      not null,
    created_at  datetime(6)  not null,
    constraint fk_attempts_progress foreign key (progress_id) references player_progress (id)
) engine=InnoDB;

create index idx_attempts_progress on puzzle_attempts (progress_id);
