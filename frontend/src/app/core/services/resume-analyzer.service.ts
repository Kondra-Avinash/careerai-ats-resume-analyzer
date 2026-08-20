import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, catchError, throwError } from 'rxjs';
import { AnalyzeResponse, ApiErrorResponse } from '../models/analysis.model';

/**
 * Talks to POST /api/resume/analyze. Kept as a single, small service so the
 * feature components stay focused on presentation rather than HTTP details.
 */
@Injectable({ providedIn: 'root' })
export class ResumeAnalyzerService {
  private readonly analyzeUrl = '/api/resume/analyze';

  constructor(private http: HttpClient) {}

  analyze(resumeFile: File, jobDescription: string): Observable<AnalyzeResponse> {
    const formData = new FormData();
    formData.append('resume', resumeFile);
    formData.append('jobDescription', jobDescription);

    return this.http
      .post<AnalyzeResponse>(this.analyzeUrl, formData)
      .pipe(catchError((err) => throwError(() => this.toFriendlyMessage(err))));
  }

  private toFriendlyMessage(err: HttpErrorResponse): string {
    const body = err.error as ApiErrorResponse | undefined;
    if (body?.message) {
      return body.message;
    }
    if (err.status === 0) {
      return "We couldn't reach the server. Please check your connection and try again.";
    }
    return 'Something went wrong while analyzing your resume. Please try again in a moment.';
  }
}
