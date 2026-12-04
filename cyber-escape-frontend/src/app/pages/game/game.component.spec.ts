import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { GameState, Puzzle, SubmitAnswerResponse } from '../../core/models';
import { SessionService } from '../../core/session.service';
import { GameComponent } from './game.component';

describe('GameComponent', () => {
  let fixture: ComponentFixture<GameComponent>;
  let component: GameComponent;
  let apiSpy: jasmine.SpyObj<ApiService>;

  const mockState: GameState = {
    sessionId: 's-1',
    nickname: 'Alice',
    status: 'IN_PROGRESS',
    currentLevel: 1,
    score: 0,
    hintsUsed: 0,
    startedAt: new Date().toISOString(),
    finishedAt: null,
    progress: [
      { level: 1, title: 'Niveau 1', type: 'SQL_INJECTION', status: 'UNLOCKED', attempts: 0, hintsUsed: 0, pointsAwarded: 0 },
      { level: 2, title: 'Niveau 2', type: 'CAESAR_CIPHER', status: 'LOCKED', attempts: 0, hintsUsed: 0, pointsAwarded: 0 },
    ],
  };

  const mockPuzzle: Puzzle = {
    id: 'p-1',
    level: 1,
    type: 'SQL_INJECTION',
    title: 'Niveau 1 - SQLi',
    description: 'Trouvez la faille',
    content: 'SELECT * FROM users',
    attempts: 0,
    maxAttempts: 10,
    hintsUsed: 0,
    maxHints: 2,
  };

  beforeEach(async () => {
    apiSpy = jasmine.createSpyObj('ApiService', ['getState', 'getPuzzle', 'submit', 'useHint', 'finish']);
    apiSpy.getState.and.returnValue(of(mockState));
    apiSpy.getPuzzle.and.returnValue(of(mockPuzzle));

    await TestBed.configureTestingModule({
      imports: [GameComponent],
      providers: [
        provideRouter([]),
        { provide: ApiService, useValue: apiSpy },
        SessionService,
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(GameComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('loads game state and current puzzle on init', () => {
    expect(apiSpy.getState).toHaveBeenCalled();
    expect(apiSpy.getPuzzle).toHaveBeenCalledWith(1);
    expect(component.puzzle()?.title).toBe('Niveau 1 - SQLi');
    expect(component.levels().length).toBe(2);
  });

  it('submits an answer and updates solved state when correct', () => {
    const response: SubmitAnswerResponse = {
      correct: true,
      message: 'Bravo !',
      attemptsUsed: 1,
      attemptsRemaining: 9,
      pointsAwarded: 100,
      score: 100,
      nextLevelUnlocked: true,
      gameCompleted: false,
    };
    apiSpy.submit.and.returnValue(of(response));

    component.answer.setValue('SQL injection PreparedStatement');
    component.submit();

    expect(apiSpy.submit).toHaveBeenCalledWith('p-1', 'SQL injection PreparedStatement');
    expect(component.solved()?.correct).toBeTrue();
    expect(component.score()).toBe(100);
  });
});
