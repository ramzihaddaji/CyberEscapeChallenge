import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { formatDuration } from '../../core/format';
import { ApiFailure, LeaderboardEntry } from '../../core/models';
import { SessionService } from '../../core/session.service';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-leaderboard',
  standalone: true,
  imports: [DatePipe, RouterLink],
  template: `
    <section class="hero">
      <p class="eyebrow">// Hall of fame</p>
      <h1>Classement</h1>
      <p class="lead">Score décroissant, puis temps le plus court.</p>
    </section>

    <div class="actions">
      <label for="limit" class="inline-label">Afficher</label>
      <select id="limit" (change)="onLimit($event)">
        @for (n of limits; track n) { <option [value]="n" [selected]="n === limit()">Top {{ n }}</option> }
      </select>
      <button type="button" class="btn" (click)="load()" [disabled]="loading()">Actualiser</button>
    </div>

    @if (error(); as e) {
      <p class="banner banner-error" role="alert">{{ e }}</p>
    } @else if (loading()) {
      <div class="skeleton-group" aria-live="polite" aria-label="Chargement du classement">
        <div class="skeleton skeleton-line"></div>
        <div class="skeleton skeleton-line"></div>
        <div class="skeleton skeleton-line"></div>
        <div class="skeleton skeleton-line"></div>
      </div>
    } @else if (!entries().length) {
      <p class="muted">Aucune partie terminée pour l'instant. <a routerLink="/">Soyez le premier !</a></p>
    } @else {
      <div class="table-wrap">
        <table>
          <caption class="sr-only">Classement des joueurs</caption>
          <thead>
            <tr><th scope="col">#</th><th scope="col">Joueur</th><th scope="col">Score</th>
                <th scope="col">Temps</th><th scope="col">Date</th></tr>
          </thead>
          <tbody>
            @for (e of entries(); track e.rank) {
              <tr [class.podium]="e.rank <= 3" [class.current-player]="isCurrentPlayer(e.nickname)">
                <td>{{ e.rank }}</td>
                <td>
                  {{ e.nickname }}
                  @if (isCurrentPlayer(e.nickname)) {
                    <span class="badge-you">Vous</span>
                  }
                </td>
                <td class="accent">{{ e.score }}</td>
                <td>{{ duration(e.durationSeconds) }}</td>
                <td>{{ e.finishedAt | date: 'dd/MM/yyyy HH:mm' }}</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class LeaderboardComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly session = inject(SessionService);
  private readonly toast = inject(ToastService);

  readonly limits = [10, 20, 50, 100];
  readonly limit = signal(20);
  readonly entries = signal<LeaderboardEntry[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly duration = formatDuration;

  ngOnInit(): void {
    this.load();
  }

  isCurrentPlayer(nickname: string): boolean {
    const current = this.session.nickname();
    return !!current && current.trim().toLowerCase() === nickname.trim().toLowerCase();
  }

  onLimit(e: Event): void {
    this.limit.set(Number((e.target as HTMLSelectElement).value));
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.leaderboard(this.limit()).subscribe({
      next: (list) => {
        this.entries.set(list);
        this.loading.set(false);
      },
      error: (e: ApiFailure) => {
        this.error.set(e.message);
        this.toast.error(e.message);
        this.loading.set(false);
      },
    });
  }
}
