import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize } from 'rxjs';

import { ResumeUploadComponent } from '../../components/resume-upload/resume-upload.component';
import { JobDescriptionInputComponent } from '../../components/job-description-input/job-description-input.component';
import { ResultsDashboardComponent } from '../../components/results-dashboard/results-dashboard.component';
import { ResumeAnalyzerService } from '../../../../core/services/resume-analyzer.service';
import { AnalyzeResponse } from '../../../../core/models/analysis.model';

type ViewState = 'form' | 'loading' | 'results' | 'error';

const MIN_JD_LENGTH = 50;

@Component({
  selector: 'app-analyzer-page',
  standalone: true,
  imports: [CommonModule, ResumeUploadComponent, JobDescriptionInputComponent, ResultsDashboardComponent],
  templateUrl: './analyzer-page.component.html',
  styleUrl: './analyzer-page.component.scss',
})
export class AnalyzerPageComponent {
  state: ViewState = 'form';

  resumeFile: File | null = null;
  jobDescription = '';
  result: AnalyzeResponse | null = null;
  errorMessage = '';
  jdTouched = false;

  constructor(private resumeAnalyzerService: ResumeAnalyzerService) {}

  onFileSelected(file: File | null): void {
    this.resumeFile = file;
  }

  onJobDescriptionChange(value: string): void {
    this.jobDescription = value;
  }

  get canAnalyze(): boolean {
    return !!this.resumeFile && this.jobDescription.trim().length >= MIN_JD_LENGTH && this.state !== 'loading';
  }

  analyze(): void {
    this.jdTouched = true;
    if (!this.resumeFile) {
      this.errorMessage = 'Please upload a resume file.';
      return;
    }
    if (this.jobDescription.trim().length < MIN_JD_LENGTH) {
      this.errorMessage = 'Please paste the complete job description before analyzing.';
      return;
    }
    if (this.state === 'loading') {
      return; // guard against duplicate submissions
    }

    this.state = 'loading';
    this.errorMessage = '';

    this.resumeAnalyzerService
      .analyze(this.resumeFile, this.jobDescription)
      .pipe(
        finalize(() => {
          if (this.state === 'loading') {
            this.state = 'form';
          }
        })
      )
      .subscribe({
        next: (response) => {
          this.result = response;
          this.state = 'results';
        },
        error: (message: string) => {
          this.errorMessage = message;
          this.state = 'error';
        },
      });
  }

  startOver(): void {
    this.state = 'form';
    this.result = null;
    this.resumeFile = null;
    this.jobDescription = '';
    this.jdTouched = false;
    this.errorMessage = '';
  }
}
