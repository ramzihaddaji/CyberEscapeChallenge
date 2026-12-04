import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  GameResult, GameState, HintResponse, LeaderboardEntry, Puzzle, StartGameResponse, SubmitAnswerResponse,
} from './models';
import { SessionService } from './session.service';

export const SESSION_TOKEN_HEADER = 'X-Session-Token';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly session = inject(SessionService);
  private readonly base = environment.apiUrl;

  start(nickname: string): Observable<StartGameResponse> {
    return this.http.post<StartGameResponse>(`${this.base}/game/start`, { nickname });
  }

  getState(): Observable<GameState> {
    return this.http.get<GameState>(`${this.base}/game/${this.id()}`, this.auth());
  }

  useHint(): Observable<HintResponse> {
    return this.http.post<HintResponse>(`${this.base}/game/${this.id()}/hint`, {}, this.auth());
  }

  finish(): Observable<GameResult> {
    return this.http.post<GameResult>(`${this.base}/game/${this.id()}/finish`, {}, this.auth());
  }

  getResult(): Observable<GameResult> {
    return this.http.get<GameResult>(`${this.base}/game/${this.id()}/result`, this.auth());
  }

  getPuzzle(level: number): Observable<Puzzle> {
    const params = new HttpParams().set('sessionId', this.id());
    return this.http.get<Puzzle>(`${this.base}/puzzles/${level}`, { ...this.auth(), params });
  }

  submit(puzzleId: string, answer: string): Observable<SubmitAnswerResponse> {
    return this.http.post<SubmitAnswerResponse>(
      `${this.base}/puzzles/${puzzleId}/submit`,
      { sessionId: this.id(), answer },
      this.auth(),
    );
  }

  leaderboard(limit = 20): Observable<LeaderboardEntry[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<LeaderboardEntry[]>(`${this.base}/leaderboard`, { params });
  }

  private id(): string {
    return this.session.sessionId() ?? '';
  }

  private auth(): { headers: HttpHeaders } {
    return { headers: new HttpHeaders({ [SESSION_TOKEN_HEADER]: this.session.token() ?? '' }) };
  }
}
