import { Component, computed, input, signal } from '@angular/core';

/** Petit outil d'aide pour le niveau « César » : applique un décalage inverse au texte intercepté. */
@Component({
  selector: 'app-caesar-tool',
  standalone: true,
  template: `
    <section class="tool" aria-label="Outil de déchiffrement César">
      <h3>🔧 Outil de déchiffrement</h3>
      <label for="shift">Décalage : <strong>{{ shift() }}</strong></label>
      <input id="shift" type="range" min="0" max="25" [value]="shift()" (input)="onShift($event)" />
      <pre class="code" aria-live="polite">{{ output() }}</pre>
    </section>
  `,
})
export class CaesarToolComponent {
  readonly text = input.required<string>();
  readonly shift = signal(0);

  readonly output = computed(() => {
    const cipher = this.text().replace(/^[^:]*:\s*/, '');
    const k = this.shift();
    return cipher.replace(/[A-Za-z]/g, (c) => {
      const base = c <= 'Z' ? 65 : 97;
      return String.fromCharCode(((c.charCodeAt(0) - base - k + 26) % 26) + base);
    });
  });

  onShift(e: Event): void {
    this.shift.set(Number((e.target as HTMLInputElement).value));
  }
}
