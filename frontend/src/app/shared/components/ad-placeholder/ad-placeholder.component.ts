import { Component, Input } from '@angular/core';

/**
 * Reserves visual space for a future Google AdSense unit. Renders nothing
 * ad-like today -- just a labeled, correctly-sized placeholder -- so layout
 * won't shift once real ads are wired in later (see roadmap Phase 10).
 */
@Component({
  selector: 'app-ad-placeholder',
  standalone: true,
  template: `
    <div class="ad-placeholder" [style.minHeight.px]="minHeight">
      <span>Ad space reserved</span>
    </div>
  `,
  styles: [
    `
      .ad-placeholder {
        display: flex;
        align-items: center;
        justify-content: center;
        border: 1px dashed var(--border);
        border-radius: var(--radius-md);
        color: var(--ink-faint);
        font-size: 12px;
        font-family: var(--font-mono);
        letter-spacing: 0.04em;
        text-transform: uppercase;
        background: var(--surface-alt);
      }
    `,
  ],
})
export class AdPlaceholderComponent {
  @Input() minHeight = 100;
}
