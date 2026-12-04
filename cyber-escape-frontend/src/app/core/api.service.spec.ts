import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../environments/environment';
import { ApiService, SESSION_TOKEN_HEADER } from './api.service';
import { SessionService } from './session.service';

describe('ApiService', () => {
  let api: ApiService;
  let session: SessionService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(ApiService);
    session = TestBed.inject(SessionService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('starts a game via POST /game/start', () => {
    api.start('Alice').subscribe((res) => {
      expect(res.sessionId).toBe('s-1');
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/game/start`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ nickname: 'Alice' });
    req.flush({
      sessionId: 's-1',
      sessionToken: 'tok-1',
      nickname: 'Alice',
      status: 'IN_PROGRESS',
      currentLevel: 1,
      totalLevels: 7,
      startedAt: '2026-01-01T00:00:00Z',
    });
  });

  it('attaches X-Session-Token header on authenticated requests', () => {
    session.start({
      sessionId: 's-1',
      sessionToken: 'tok-abc',
      nickname: 'Alice',
      status: 'IN_PROGRESS',
      currentLevel: 1,
      totalLevels: 7,
      startedAt: '2026-01-01T00:00:00Z',
    });

    api.getPuzzle(1).subscribe((p) => {
      expect(p.level).toBe(1);
    });

    const req = httpMock.expectOne((r) => r.url === `${environment.apiUrl}/puzzles/1`);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('sessionId')).toBe('s-1');
    expect(req.request.headers.get(SESSION_TOKEN_HEADER)).toBe('tok-abc');
    req.flush({
      id: 'p-1',
      level: 1,
      type: 'SQL_INJECTION',
      title: 'Niveau 1',
      description: 'Desc',
      content: 'Code',
      attempts: 0,
      maxAttempts: 10,
      hintsUsed: 0,
      maxHints: 2,
    });
  });

  it('fetches leaderboard with limit query parameter', () => {
    api.leaderboard(10).subscribe((entries) => {
      expect(entries.length).toBe(1);
    });

    const req = httpMock.expectOne((r) => r.url === `${environment.apiUrl}/leaderboard`);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('limit')).toBe('10');
    req.flush([{ rank: 1, nickname: 'Alice', score: 700, durationSeconds: 45, finishedAt: '2026-01-01T00:01:00Z' }]);
  });
});
