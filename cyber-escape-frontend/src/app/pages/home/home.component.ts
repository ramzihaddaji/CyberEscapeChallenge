import { Component, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { ApiFailure } from '../../core/models';
import { SessionService } from '../../core/session.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <section class="hero">
      <p class="eyebrow">// Mission : s'échapper du réseau compromis</p>
      <h1>Cyber Escape <span class="accent">Challenge</span></h1>
      <p class="lead">
        Une série d'énigmes de cybersécurité à résoudre dans l'ordre :
        <strong>Web Security</strong>, <strong>Cryptographie</strong>, <strong>Encodage</strong>,
        <strong>Forensique</strong> et <strong>Phishing</strong>.
      </p>
      <ul class="rules">
        <li>100 pts par énigme résolue</li>
        <li>−20 pts par indice (2 max par niveau)</li>
        <li>10 tentatives max par énigme</li>
      </ul>
    </section>

    @if (session.notice(); as notice) {
      <p class="banner banner-warn" role="alert">{{ notice }}</p>
    }

    @if (session.hasSession()) {
      <section class="panel">
        <h2>Partie en cours</h2>
        <p>Vous jouez en tant que <strong>{{ session.nickname() }}</strong>.</p>
        <div class="actions">
          <a routerLink="/play" class="btn btn-primary">Reprendre la mission</a>
          <button type="button" class="btn" (click)="abandon()">Nouvelle partie</button>
        </div>
      </section>
    } @else {
      <section class="panel">
        <h2>Nouvelle partie</h2>
        <form (ngSubmit)="start()" novalidate>
          <label for="nickname">Pseudonyme</label>
          <input id="nickname" type="text" [formControl]="nickname" maxlength="30" autocomplete="nickname"
                 placeholder="ex. Alice" autofocus />
          @if (nickname.touched && nickname.invalid) {
            <p class="field-error" role="alert">
              @if (nickname.hasError('required')) { Le pseudonyme est obligatoire. }
              @else if (nickname.hasError('minlength')) { 2 caractères minimum. }
              @else { Caractères autorisés : lettres, chiffres, espace, _ . - }
            </p>
          }
          @if (error()) { <p class="banner banner-error" role="alert">{{ error() }}</p> }
          <button type="submit" class="btn btn-primary" [disabled]="loading()">
            {{ loading() ? 'Connexion…' : 'Lancer la mission' }}
          </button>
        </form>
      </section>
    }
  `,
})
export class HomeComponent {
  readonly session = inject(SessionService);
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);

  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  // Même règle que StartGameRequest côté backend.
  readonly nickname = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.minLength(2), Validators.maxLength(30),
      Validators.pattern(/^[\p{L}0-9 _.-]+$/u)],
  });

  start(): void {
    this.nickname.markAsTouched();
    if (this.nickname.invalid || this.loading()) return;
    this.loading.set(true);
    this.error.set(null);
    this.session.notice.set(null);
    this.api.start(this.nickname.value.trim()).subscribe({
      next: (res) => {
        this.session.start(res);
        void this.router.navigateByUrl('/play');
      },
      error: (e: ApiFailure) => {
        this.error.set(e.violations?.[0]?.message ?? e.message);
        this.loading.set(false);
      },
    });
  }

  abandon(): void {
    this.session.notice.set(null);
    this.session.clear();
  }
}
