import { Component } from '@angular/core';

@Component({
  selector: 'app-footer',
  standalone: true,
  template: `
    <footer class="footer">
      <div class="container footer__row">
        <div>
          <div class="footer__brand">CareerAI</div>
          <p class="footer__tag">ATS-style resume analysis, without the guesswork.</p>
        </div>
        <p class="footer__legal">
          &copy; {{ year }} CareerAI. Scores are estimates and may not reflect any specific
          employer's actual ATS system.
        </p>
      </div>
    </footer>
  `,
  styles: [
    `
      .footer {
        border-top: 1px solid var(--border);
        margin-top: 96px;
        padding: 40px 0;
      }
      .footer__row {
        display: flex;
        justify-content: space-between;
        align-items: flex-end;
        flex-wrap: wrap;
        gap: 16px;
      }
      .footer__brand {
        font-family: var(--font-display);
        font-weight: 700;
        color: var(--ink);
      }
      .footer__tag {
        margin: 4px 0 0;
        font-size: 14px;
      }
      .footer__legal {
        font-size: 13px;
        color: var(--ink-faint);
        margin: 0;
        max-width: 420px;
        text-align: right;
      }
      @media (max-width: 640px) {
        .footer__legal { text-align: left; }
      }
    `,
  ],
})
export class FooterComponent {
  year = new Date().getFullYear();
}
