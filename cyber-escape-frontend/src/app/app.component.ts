import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ToastContainerComponent } from './shared/toast-container.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ToastContainerComponent],
  template: `
    <a class="skip-link" href="#main-content">Aller au contenu principal</a>
    <header class="topbar">
      <a routerLink="/" class="brand" aria-label="Accueil Cyber Escape">
        <span class="brand-mark">&gt;_</span> CYBER<span class="accent">ESCAPE</span>
      </a>
      <nav aria-label="Navigation principale">
        <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Accueil</a>
        <a routerLink="/leaderboard" routerLinkActive="active">Classement</a>
      </nav>
    </header>
    <main id="main-content" class="container" tabindex="-1">
      <router-outlet />
    </main>
    <footer class="footer">Nuit de l'Info · AMAN Technologies</footer>
    <app-toast-container />
  `,
})
export class AppComponent {}
