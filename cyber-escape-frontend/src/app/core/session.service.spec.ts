import { TestBed } from '@angular/core/testing';
import { SessionService } from './session.service';

describe('SessionService', () => {
  let service: SessionService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({});
    service = TestBed.inject(SessionService);
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('starts without an active session', () => {
    expect(service.hasSession()).toBeFalse();
    expect(service.sessionId()).toBeNull();
    expect(service.token()).toBeNull();
    expect(service.nickname()).toBeNull();
  });

  it('stores session credentials and hints, then clears them', () => {
    service.start({
      sessionId: 'sess-1',
      sessionToken: 'tok-secret',
      nickname: 'Alice',
      status: 'IN_PROGRESS',
      currentLevel: 1,
      totalLevels: 7,
      startedAt: '2026-01-01T00:00:00Z',
    });

    expect(service.hasSession()).toBeTrue();
    expect(service.sessionId()).toBe('sess-1');
    expect(service.token()).toBe('tok-secret');
    expect(service.nickname()).toBe('Alice');

    service.addHint(1, 'Premier indice');
    expect(service.hintsFor(1)).toEqual(['Premier indice']);
    expect(service.hintsFor(2)).toEqual([]);

    service.clear();
    expect(service.hasSession()).toBeFalse();
    expect(service.hintsFor(1)).toEqual([]);
  });
});
