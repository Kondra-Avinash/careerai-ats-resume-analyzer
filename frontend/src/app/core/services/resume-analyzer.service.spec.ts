import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ResumeAnalyzerService } from './resume-analyzer.service';
import { AnalyzeResponse } from '../models/analysis.model';

describe('ResumeAnalyzerService', () => {
  let service: ResumeAnalyzerService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ResumeAnalyzerService],
    });
    service = TestBed.inject(ResumeAnalyzerService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('posts multipart form data and returns the parsed response on success', () => {
    const file = new File(['content'], 'resume.pdf', { type: 'application/pdf' });
    const mockResponse = { scores: { overallScore: 82 } } as unknown as AnalyzeResponse;

    let result: AnalyzeResponse | undefined;
    service.analyze(file, 'a job description that is long enough').subscribe((r) => (result = r));

    const req = httpMock.expectOne('/api/resume/analyze');
    expect(req.request.method).toBe('POST');
    expect(req.request.body instanceof FormData).toBeTrue();
    req.flush(mockResponse);

    expect(result).toEqual(mockResponse);
  });

  it('maps a backend error response to its friendly message', () => {
    const file = new File(['content'], 'resume.pdf', { type: 'application/pdf' });
    let errorMessage: string | undefined;

    service.analyze(file, 'a job description that is long enough').subscribe({
      error: (err) => (errorMessage = err),
    });

    const req = httpMock.expectOne('/api/resume/analyze');
    req.flush(
      { message: 'Please upload a PDF or DOCX file.', code: 'INVALID_FILE', timestamp: '' },
      { status: 400, statusText: 'Bad Request' }
    );

    expect(errorMessage).toBe('Please upload a PDF or DOCX file.');
  });

  it('falls back to a generic message when the server is unreachable', () => {
    const file = new File(['content'], 'resume.pdf', { type: 'application/pdf' });
    let errorMessage: string | undefined;

    service.analyze(file, 'a job description that is long enough').subscribe({
      error: (err) => (errorMessage = err),
    });

    const req = httpMock.expectOne('/api/resume/analyze');
    req.error(new ProgressEvent('network error'), { status: 0 });

    expect(errorMessage).toContain("couldn't reach the server");
  });
});
