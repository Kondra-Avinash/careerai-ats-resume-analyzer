import { Component, Input, computed, signal, OnChanges } from '@angular/core';
import { CommonModule } from '@angular/common';

/**
 * The recurring "ATS dial" visual: a conic-gradient ring with tick marks,
 * used for the overall score and every breakdown score so the whole results
 * page reads as one instrument rather than a grab-bag of progress bars.
 */
@Component({
  selector: 'app-score-ring',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './score-ring.component.html',
  styleUrl: './score-ring.component.scss',
})
export class ScoreRingComponent implements OnChanges {
  @Input({ required: true }) score = 0;
  @Input() size: 'lg' | 'md' | 'sm' = 'md';
  @Input() label = '';

  animatedScore = signal(0);

  color = computed(() => {
    const s = this.score;
    if (s >= 75) return 'var(--accent)';
    if (s >= 50) return 'var(--warn)';
    return 'var(--danger)';
  });

  ngOnChanges(): void {
    const target = Math.max(0, Math.min(100, Math.round(this.score)));
    const start = 0;
    const duration = 700;
    const startTime = performance.now();

    const step = (now: number) => {
      const progress = Math.min(1, (now - startTime) / duration);
      const eased = 1 - Math.pow(1 - progress, 3);
      this.animatedScore.set(Math.round(start + (target - start) * eased));
      if (progress < 1) {
        requestAnimationFrame(step);
      }
    };
    requestAnimationFrame(step);
  }

  get ringStyle(): Record<string, string> {
    const pct = Math.max(0, Math.min(100, this.score));
    return {
      background: `conic-gradient(${this.color()} ${pct * 3.6}deg, var(--surface-alt) ${pct * 3.6}deg)`,
    };
  }
}
