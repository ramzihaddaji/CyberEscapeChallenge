import { Routes } from '@angular/router';
import { sessionGuard } from './core/session.guard';
import { GameComponent } from './pages/game/game.component';
import { HomeComponent } from './pages/home/home.component';
import { LeaderboardComponent } from './pages/leaderboard/leaderboard.component';
import { ResultComponent } from './pages/result/result.component';

export const routes: Routes = [
  { path: '', component: HomeComponent, title: 'Cyber Escape Challenge' },
  { path: 'play', component: GameComponent, canActivate: [sessionGuard], title: 'En mission — Cyber Escape' },
  { path: 'result', component: ResultComponent, canActivate: [sessionGuard], title: 'Résultat — Cyber Escape' },
  { path: 'leaderboard', component: LeaderboardComponent, title: 'Classement — Cyber Escape' },
  { path: '**', redirectTo: '' },
];
