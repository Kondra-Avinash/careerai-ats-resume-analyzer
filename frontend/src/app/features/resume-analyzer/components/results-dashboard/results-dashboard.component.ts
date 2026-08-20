import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AnalyzeResponse } from '../../../../core/models/analysis.model';
import { ScoreRingComponent } from '../../../../shared/components/score-ring/score-ring.component';
import { AdPlaceholderComponent } from '../../../../shared/components/ad-placeholder/ad-placeholder.component';

interface BreakdownRow {
  label: string;
  value: number;
}

@Component({
  selector: 'app-results-dashboard',
  standalone: true,
  imports: [CommonModule, ScoreRingComponent, AdPlaceholderComponent],
  templateUrl: './results-dashboard.component.html',
  styleUrl: './results-dashboard.component.scss',
})
export class ResultsDashboardComponent {
  @Input({ required: true }) result!: AnalyzeResponse;

  get breakdown(): BreakdownRow[] {
    const s = this.result.scores;
    return [
      { label: 'Skills Match', value: s.skillsMatch },
      { label: 'Keyword Match', value: s.keywordMatch },
      { label: 'Experience Match', value: s.experienceMatch },
      { label: 'Job Title Match', value: s.jobTitleMatch },
      { label: 'Resume Structure', value: s.structureScore },
      { label: 'ATS Formatting', value: s.formattingScore },
    ];
  }

  priorityRank(priority: string): number {
    return priority === 'High' ? 0 : priority === 'Medium' ? 1 : 2;
  }

  get sortedRecommendations() {
    return [...this.result.recommendations].sort(
      (a, b) => this.priorityRank(a.priority) - this.priorityRank(b.priority)
    );
  }
}
