import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { formatDuration } from '../../core/format';
import { ApiFailure, GameState, Puzzle, PuzzleType, SubmitAnswerResponse } from '../../core/models';
import { SessionService } from '../../core/session.service';
import { ToastService } from '../../core/toast.service';
import { CaesarToolComponent } from '../../shared/caesar-tool.component';

@Component({
  selector: 'app-game',
  standalone: true,
  imports: [ReactiveFormsModule, CaesarToolComponent],
  template: `
    @if (loading() && !puzzle()) {
      <div class="skeleton-group" aria-live="polite" aria-label="Chargement de la mission">
        <div class="hud">
          <div class="skeleton skeleton-hud"></div>
          <div class="skeleton skeleton-hud"></div>
          <div class="skeleton skeleton-hud"></div>
          <div class="skeleton skeleton-hud"></div>
        </div>
        <div class="panel">
          <div class="skeleton skeleton-title"></div>
          <div class="skeleton skeleton-line"></div>
          <div class="skeleton skeleton-code"></div>
        </div>
      </div>
    }

    @if (state(); as s) {
      <section class="hud" aria-label="Tableau de bord">
        <div><span class="hud-label">Agent</span><strong>{{ s.nickname }}</strong></div>
        <div><span class="hud-label">Score</span><strong class="accent">{{ score() }}</strong></div>
        <div><span class="hud-label">Indices</span><strong>{{ s.hintsUsed }}</strong></div>
        <div><span class="hud-label">Temps</span><strong>{{ elapsed() }}</strong></div>
      </section>

      <ol class="stepper" aria-label="Niveaux">
        @for (p of levels(); track p.level) {
          <li [class.done]="p.status === 'COMPLETED'"
              [class.current]="p.level === s.currentLevel && p.status !== 'COMPLETED'"
              [class.locked]="p.status === 'LOCKED'"
              [attr.aria-current]="p.level === s.currentLevel && p.status !== 'COMPLETED' ? 'step' : null">
            <span class="step-dot" aria-hidden="true">{{ p.status === 'COMPLETED' ? '✓' : p.status === 'LOCKED' ? '🔒' : p.level }}</span>
            <span class="step-label">{{ p.title }}</span>
          </li>
        }
      </ol>
    }

    @if (puzzle(); as p) {
      <article class="panel panel-enter">
        <h1 class="puzzle-title">{{ p.title }}</h1>
        <p>{{ p.description }}</p>
        <pre class="code" tabindex="0" aria-label="Énoncé de l'énigme">{{ p.content }}</pre>

        @if (p.type === 'CAESAR_CIPHER') {
          <app-caesar-tool [text]="p.content" />
        }

        <div class="meta">
          <span>Niveau : {{ p.level }}/{{ levels().length }}</span>
          <span>Tentatives : {{ p.attempts }}/{{ p.maxAttempts }}</span>
          <span>Indices : {{ p.hintsUsed }}/{{ p.maxHints }}</span>
        </div>

        @if (hints().length) {
          <ul class="hints" aria-label="Indices obtenus" aria-live="polite">
            @for (h of hints(); track $index) {
              <li><span class="accent">Indice {{ $index + 1 }} :</span> {{ h }}</li>
            }
          </ul>
        }
        @if (p.hintsUsed > hints().length) {
          <p class="muted small">
            {{ p.hintsUsed - hints().length }} indice(s) déjà utilisé(s) ne sont pas affichés sur cet appareil.
          </p>
        }

        @if (solved(); as r) {
          <div class="banner banner-ok" role="status" aria-live="polite">
            <strong>{{ r.message }}</strong> +{{ r.pointsAwarded }} pts
          </div>
          <button type="button" class="btn btn-primary" (click)="next(r)">
            {{ r.gameCompleted ? 'Voir le résultat' : 'Niveau suivant →' }}
          </button>
        } @else {
          <form (ngSubmit)="submit()" novalidate>
            <label for="answer">Votre réponse</label>
            @if (isMultiLine(p.type)) {
              <textarea id="answer" rows="3" [formControl]="answer" maxlength="500"
                        [placeholder]="placeholderFor(p.type)"></textarea>
            } @else {
              <input id="answer" type="text" [formControl]="answer" maxlength="500" autocomplete="off"
                     [placeholder]="placeholderFor(p.type)" />
            }

            @if (feedback(); as f) {
              <p class="banner banner-error" role="alert" aria-live="assertive">{{ f }}</p>
            }
            @if (error(); as e) {
              <p class="banner banner-warn" role="alert" aria-live="assertive">{{ e }}</p>
            }

            <div class="actions">
              <button type="submit" class="btn btn-primary" [disabled]="busy() || exhausted() || answer.invalid">
                {{ busy() ? 'Vérification…' : 'Valider' }}
              </button>
              <button type="button" class="btn" (click)="hint()"
                      [disabled]="busy() || p.hintsUsed >= p.maxHints">
                💡 Indice (−20 pts)
              </button>
            </div>
            @if (exhausted()) {
              <p class="muted small">Tentatives épuisées pour cette énigme : vous pouvez terminer la partie.</p>
            }
          </form>
        }
      </article>

      <section class="finish">
        @if (confirmFinish()) {
          <span>Terminer maintenant ? Le score actuel sera figé.</span>
          <button type="button" class="btn btn-danger" (click)="finish()" [disabled]="busy()">Confirmer</button>
          <button type="button" class="btn" (click)="confirmFinish.set(false)">Annuler</button>
        } @else {
          <button type="button" class="btn btn-link" (click)="confirmFinish.set(true)">Terminer la partie</button>
        }
      </section>
    }

    @if (!puzzle() && !loading() && error(); as e) {
      <p class="banner banner-error" role="alert">{{ e }}</p>
      <button type="button" class="btn" (click)="load()">Réessayer</button>
    }
  `,
})
export class GameComponent implements OnInit, OnDestroy {
  private readonly api = inject(ApiService);
  private readonly session = inject(SessionService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  readonly state = signal<GameState | null>(null);
  readonly puzzle = signal<Puzzle | null>(null);
  readonly score = signal(0);
  readonly loading = signal(true);
  readonly busy = signal(false);
  readonly error = signal<string | null>(null);
  readonly feedback = signal<string | null>(null);
  readonly solved = signal<SubmitAnswerResponse | null>(null);
  readonly confirmFinish = signal(false);
  private readonly now = signal(Date.now());
  private timer?: ReturnType<typeof setInterval>;

  readonly answer = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.maxLength(500)],
  });

  readonly levels = computed(() => [...(this.state()?.progress ?? [])].sort((a, b) => a.level - b.level));
  readonly hints = computed(() => {
    const p = this.puzzle();
    return p ? this.session.hintsFor(p.level) : [];
  });
  readonly exhausted = computed(() => {
    const p = this.puzzle();
    return !!p && p.attempts >= p.maxAttempts;
  });
  readonly elapsed = computed(() => {
    const s = this.state();
    return s ? formatDuration(Math.max(0, (this.now() - Date.parse(s.startedAt)) / 1000)) : '—';
  });

  ngOnInit(): void {
    this.timer = setInterval(() => this.now.set(Date.now()), 1000);
    this.load();
  }

  ngOnDestroy(): void {
    clearInterval(this.timer);
  }

  isMultiLine(type: PuzzleType): boolean {
    return type === 'SQL_INJECTION' || type === 'XSS_ANALYSIS';
  }

  placeholderFor(type: PuzzleType): string {
    switch (type) {
      case 'SQL_INJECTION':
        return 'Nom de la faille + correction à appliquer';
      case 'XSS_ANALYSIS':
        return 'Nom de la faille (ex. XSS) + protection à appliquer';
      case 'CAESAR_CIPHER':
        return 'Message en clair';
      case 'DIGITAL_FORENSICS':
        return 'Identifiant du compte compromis';
      case 'ENCODING_DECODE':
        return 'Texte décodé';
      case 'HASH_CRACKING':
        return 'Mot de passe en clair';
      case 'PHISHING_ANALYSIS':
        return 'Domaine réel de l’expéditeur';
    }
  }

  /** Recharge l'état de la partie puis l'énigme du niveau en cours. */
  load(): void {
    this.loading.set(true);
    this.api.getState().subscribe({
      next: (state) => {
        this.state.set(state);
        this.score.set(state.score);
        if (state.status !== 'IN_PROGRESS') {
          void this.router.navigateByUrl('/result');
          return;
        }
        this.api.getPuzzle(state.currentLevel).subscribe({
          next: (p) => {
            this.puzzle.set(p);
            this.error.set(null);
            this.feedback.set(null);
            this.answer.reset();
            this.loading.set(false);
          },
          error: (e: ApiFailure) => this.fail(e),
        });
      },
      error: (e: ApiFailure) => this.fail(e),
    });
  }

  submit(): void {
    const p = this.puzzle();
    if (!p || this.answer.invalid || this.busy() || this.exhausted()) return;
    this.busy.set(true);
    this.error.set(null);
    this.feedback.set(null);
    this.api.submit(p.id, this.answer.value.trim()).subscribe({
      next: (r) => {
        this.busy.set(false);
        this.score.set(r.score);
        this.puzzle.update((cur) => (cur ? { ...cur, attempts: r.attemptsUsed } : cur));
        if (r.correct) {
          this.solved.set(r);
        } else {
          this.feedback.set(r.message);
        }
      },
      error: (e: ApiFailure) => {
        this.busy.set(false);
        const msg = e.retryAfter ? `${e.message} (réessayez dans ${e.retryAfter} s)` : e.message;
        this.error.set(msg);
        this.toast.error(msg);
        if (e.status === 409) this.load();
      },
    });
  }

  hint(): void {
    if (this.busy()) return;
    this.busy.set(true);
    this.error.set(null);
    this.api.useHint().subscribe({
      next: (h) => {
        this.busy.set(false);
        this.session.addHint(h.level, h.hint);
        this.score.set(h.score);
        this.puzzle.update((p) => (p ? { ...p, hintsUsed: h.hintNumber } : p));
        this.state.update((s) => (s ? { ...s, hintsUsed: s.hintsUsed + 1 } : s));
        this.toast.info(`Indice ${h.hintNumber} révélé (−${h.penalty} pts)`);
      },
      error: (e: ApiFailure) => {
        this.busy.set(false);
        this.error.set(e.message);
        this.toast.error(e.message);
      },
    });
  }

  next(r: SubmitAnswerResponse): void {
    this.solved.set(null);
    if (r.gameCompleted) {
      void this.router.navigateByUrl('/result');
    } else {
      this.load();
    }
  }

  finish(): void {
    this.busy.set(true);
    this.api.finish().subscribe({
      next: () => void this.router.navigateByUrl('/result'),
      error: (e: ApiFailure) => {
        this.busy.set(false);
        this.confirmFinish.set(false);
        this.error.set(e.message);
        this.toast.error(e.message);
        if (e.status === 409) void this.router.navigateByUrl('/result');
      },
    });
  }

  private fail(e: ApiFailure): void {
    this.loading.set(false);
    this.error.set(e.message);
    this.toast.error(e.message);
  }
}
