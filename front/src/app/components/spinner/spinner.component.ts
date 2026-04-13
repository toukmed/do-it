import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-spinner',
  standalone: true,
  host: { '[class]': 'centered ? "spinner-centered" : "spinner-inline"' },
  styles: [`
    .spinner-centered {
      display: flex;
      justify-content: center;
      padding: 48px 0;
    }
    .spinner-inline {
      display: inline-flex;
    }
    svg {
      animation: spin 0.8s linear infinite;
      color: var(--color-primary);
    }
    @keyframes spin { to { transform: rotate(360deg); } }
  `],
  template: `
    <svg [style.width]="sizePx" [style.height]="sizePx"
         xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
      <circle style="opacity:.25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
      <path style="opacity:.75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"></path>
    </svg>
  `
})
export class SpinnerComponent {
  @Input() size: 'sm' | 'md' | 'lg' = 'lg';
  @Input() centered = false;

  get sizePx(): string {
    const map: Record<string, string> = { sm: '16px', md: '20px', lg: '32px' };
    return map[this.size];
  }
}
