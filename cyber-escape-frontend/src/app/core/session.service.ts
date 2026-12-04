import { Injectable, signal } from '@angular/core';
import { StartGameResponse } from './models';

interface StoredSession {
  sessionId: string;
  token: string;
  nickname: string;
  /** Indices déjà révélés par niveau (l'API ne les renvoie qu'une fois). */
  hints: Record<number, string[]>;
}

const KEY = 'cyber-escape.session';

/** Conserve sessionId + jeton secret (affiché une seule fois par le backend). */
@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly data = signal<StoredSession | null>(this.read());

  /** Message à afficher sur l'accueil (ex. session expirée). */
  readonly notice = signal<string | null>(null);

  readonly nickname = () => this.data()?.nickname ?? null;
  readonly hasSession = () => this.data() !== null;
  readonly sessionId = () => this.data()?.sessionId ?? null;
  readonly token = () => this.data()?.token ?? null;

  start(res: StartGameResponse): void {
    this.write({ sessionId: res.sessionId, token: res.sessionToken, nickname: res.nickname, hints: {} });
  }

  hintsFor(level: number): string[] {
    return this.data()?.hints[level] ?? [];
  }

  addHint(level: number, hint: string): void {
    const cur = this.data();
    if (!cur) return;
    const list = [...(cur.hints[level] ?? []), hint];
    this.write({ ...cur, hints: { ...cur.hints, [level]: list } });
  }

  clear(): void {
    this.data.set(null);
    try {
      localStorage.removeItem(KEY);
    } catch {
      /* stockage indisponible */
    }
  }

  private write(value: StoredSession): void {
    this.data.set(value);
    try {
      localStorage.setItem(KEY, JSON.stringify(value));
    } catch {
      /* mode privé / quota : la session reste en mémoire */
    }
  }

  private read(): StoredSession | null {
    try {
      const raw = localStorage.getItem(KEY);
      if (!raw) return null;
      const v = JSON.parse(raw) as StoredSession;
      return v?.sessionId && v?.token ? { ...v, hints: v.hints ?? {} } : null;
    } catch {
      return null;
    }
  }
}
