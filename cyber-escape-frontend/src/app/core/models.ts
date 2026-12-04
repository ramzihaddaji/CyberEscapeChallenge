// Miroir des DTO du backend (package com.cyberescape.dto).
export type SessionStatus = 'IN_PROGRESS' | 'COMPLETED' | 'ABANDONED';
export type ProgressStatus = 'LOCKED' | 'UNLOCKED' | 'COMPLETED';
export type PuzzleType =
  | 'SQL_INJECTION'
  | 'CAESAR_CIPHER'
  | 'DIGITAL_FORENSICS'
  | 'XSS_ANALYSIS'
  | 'ENCODING_DECODE'
  | 'HASH_CRACKING'
  | 'PHISHING_ANALYSIS';

export interface StartGameResponse {
  sessionId: string;
  sessionToken: string;
  nickname: string;
  status: SessionStatus;
  currentLevel: number;
  totalLevels: number;
  startedAt: string;
}

export interface Progress {
  level: number;
  title: string;
  type: PuzzleType;
  status: ProgressStatus;
  attempts: number;
  hintsUsed: number;
  pointsAwarded: number;
}

export interface GameState {
  sessionId: string;
  nickname: string;
  status: SessionStatus;
  currentLevel: number;
  score: number;
  hintsUsed: number;
  startedAt: string;
  finishedAt: string | null;
  progress: Progress[];
}

export interface Puzzle {
  id: string;
  level: number;
  type: PuzzleType;
  title: string;
  description: string;
  content: string;
  attempts: number;
  maxAttempts: number;
  hintsUsed: number;
  maxHints: number;
}

export interface SubmitAnswerResponse {
  correct: boolean;
  message: string;
  attemptsUsed: number;
  attemptsRemaining: number;
  pointsAwarded: number;
  score: number;
  nextLevelUnlocked: boolean;
  gameCompleted: boolean;
}

export interface HintResponse {
  level: number;
  hintNumber: number;
  hint: string;
  hintsRemaining: number;
  penalty: number;
  score: number;
}

export interface GameResult {
  sessionId: string;
  nickname: string;
  status: SessionStatus;
  score: number;
  solvedPuzzles: number;
  totalPuzzles: number;
  hintsUsed: number;
  durationSeconds: number | null;
  startedAt: string;
  finishedAt: string | null;
}

export interface LeaderboardEntry {
  rank: number;
  nickname: string;
  score: number;
  durationSeconds: number;
  finishedAt: string;
}

/** Erreur normalisée renvoyée par l'intercepteur HTTP. */
export interface ApiFailure {
  status: number;
  message: string;
  violations?: { field: string; message: string }[];
  retryAfter?: number;
}
