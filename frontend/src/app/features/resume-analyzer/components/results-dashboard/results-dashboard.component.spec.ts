import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ResultsDashboardComponent } from './results-dashboard.component';
import { AnalyzeResponse } from '../../../../core/models/analysis.model';

const SAMPLE_RESULT: AnalyzeResponse = {
  scores: {
    overallScore: 82,
    skillsMatch: 88,
    keywordMatch: 76,
    experienceMatch: 91,
    jobTitleMatch: 70,
    structureScore: 85,
    formattingScore: 95,
  },
  matchedSkills: [{ name: 'java', importance: 'REQUIRED' }],
  missingSkills: [{ name: 'docker', importance: 'REQUIRED' }],
  matchedKeywords: ['java', 'backend'],
  missingKeywords: ['kubernetes'],
  formattingIssues: [],
  structureIssues: [],
  jobDescriptionSummary: {
    targetRole: 'Senior Java Developer',
    requiredSkills: ['java', 'spring boot'],
    preferredSkills: ['kafka'],
    experienceRequirement: '5+ years',
    keyResponsibilities: ['Build backend services'],
  },
  jobTitleGuidance: 'Your resume closely matches the target role.',
  aiAvailable: true,
  aiSummary: 'Strong overall fit for this role.',
  aiStrengths: ['Strong Java background'],
  aiWeaknesses: ['Missing Docker experience'],
  recommendations: [
    { priority: 'High', issue: 'Missing Docker', recommendation: 'Add Docker experience if applicable.', example: '' },
    { priority: 'Low', issue: 'Minor formatting', recommendation: 'Tidy up spacing.', example: '' },
  ],
  scoreDisclaimer: 'This is an estimate.',
};

describe('ResultsDashboardComponent', () => {
  let fixture: ComponentFixture<ResultsDashboardComponent>;
  let component: ResultsDashboardComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ResultsDashboardComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(ResultsDashboardComponent);
    component = fixture.componentInstance;
    component.result = SAMPLE_RESULT;
    fixture.detectChanges();
  });

  it('renders the overall score', () => {
    const text = fixture.nativeElement.textContent as string;
    expect(text).toContain('Your ATS Score');
  });

  it('renders matched and missing skill badges', () => {
    const text = fixture.nativeElement.textContent as string;
    expect(text).toContain('java');
    expect(text).toContain('docker');
  });

  it('sorts recommendations by priority (High before Low)', () => {
    const sorted = component.sortedRecommendations;
    expect(sorted[0].priority).toBe('High');
    expect(sorted[sorted.length - 1].priority).toBe('Low');
  });

  it('shows a fallback message when AI commentary is unavailable', () => {
    component.result = { ...SAMPLE_RESULT, aiAvailable: false, aiSummary: null };
    fixture.detectChanges();
    const text = fixture.nativeElement.textContent as string;
    expect(text).toContain("isn't available right now");
  });
});
