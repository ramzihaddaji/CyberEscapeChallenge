import { Component, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { formatDuration } from '../../core/format';
import { ApiFailure, GameResult } from '../../core/models';
import { SessionService } from '../../core/session.service';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-result',
  standalone: true,
  imports: [RouterLink],
  template: `
    @if (error(); as e) {
      <p class="banner banner-error" role="alert">{{ e }}</p>
    } @else {
      @if (result(); as r) {
        <section class="hero" [class.victory-hero]="r.status === 'COMPLETED'">
          @if (r.status === 'COMPLETED') {
            <div class="victory-badge" aria-hidden="true">MISSION ACCOMPLIE</div>
          }
          <p class="eyebrow">// {{ r.status === 'COMPLETED' ? 'Mission accomplie' : 'Mission interrompue' }}</p>
          <h1>
            @if (r.status === 'COMPLETED') { Réseau <span class="accent">sécurisé</span> } @else { Partie terminée }
          </h1>
          <p class="lead">Bien joué, <strong>{{ r.nickname }}</strong>.</p>
        </section>

        <section class="stats" aria-label="Statistiques">
          <div class="stat"><span class="stat-value accent">{{ r.score }}</span><span>Score</span></div>
          <div class="stat"><span class="stat-value">{{ r.solvedPuzzles }}/{{ r.totalPuzzles }}</span><span>Énigmes</span></div>
          <div class="stat"><span class="stat-value">{{ r.hintsUsed }}</span><span>Indices</span></div>
          <div class="stat"><span class="stat-value">{{ duration(r.durationSeconds) }}</span><span>Durée</span></div>
        </section>

        @if (r.status !== 'COMPLETED') {
          <p class="muted">
            Seules les parties terminées avec les {{ r.totalPuzzles }} énigmes résolues apparaissent au classement.
          </p>
        }

        <div class="actions">
          <a routerLink="/leaderboard" class="btn btn-primary">Voir le classement</a>
          <button type="button" class="btn" (click)="copyResult(r)">Copier le résultat</button>
          <button type="button" class="btn" (click)="again()">Rejouer</button>
        </div>
      } @else {
        <div class="skeleton-group" aria-live="polite" aria-label="Chargement du résultat">
          <div class="skeleton skeleton-title"></div>
          <div class="stats">
            <div class="skeleton skeleton-stat"></div>
            <div class="skeleton skeleton-stat"></div>
            <div class="skeleton skeleton-stat"></div>
            <div class="skeleton skeleton-stat"></div>
          </div>
        </div>
      }
    }
  `,
})
export class ResultComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly session = inject(SessionService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  readonly result = signal<GameResult | null>(null);
  readonly error = signal<string | null>(null);
  readonly duration = formatDuration;

  ngOnInit(): void {
    this.api.getResult().subscribe({
      next: (r) => {
        if (r.status === 'IN_PROGRESS') {
          void this.router.navigateByUrl('/play');
        } else {
          this.result.set(r);
        }
      },
      error: (e: ApiFailure) => {
        this.error.set(e.message);
        this.toast.error(e.message);
      },
    });
  }

  async copyResult(r: GameResult): Promise<void> {
    const summary = `Cyber Escape Challenge — ${r.nickname} : ${r.score} pts (${r.solvedPuzzles}/${r.totalPuzzles} énigmes, ${this.duration(r.durationSeconds)})`;
    try {
      await navigator.clipboard.writeText(summary);
      this.toast.success('Résultat copié dans le presse-papiers !');
    } catch {
      this.toast.error('Impossible de copier automatiquement.');
    }
  }

  again(): void {
    this.session.clear();
    void this.router.navigateByUrl('/');
  }
}
