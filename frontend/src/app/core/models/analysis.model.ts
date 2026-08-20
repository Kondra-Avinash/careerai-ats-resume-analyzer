export type SkillImportance = 'REQUIRED' | 'PREFERRED';

export interface SkillItem {
  name: string;
  importance: SkillImportance;
}

export interface ScoreBreakdown {
  overallScore: number;
  skillsMatch: number;
  keywordMatch: number;
  experienceMatch: number;
  jobTitleMatch: number;
  structureScore: number;
  formattingScore: number;
}

export type IssueSeverity = 'HIGH' | 'MEDIUM' | 'LOW';

export interface FormattingIssue {
  issue: string;
  severity: IssueSeverity;
  certain: boolean;
}

export type RecommendationPriority = 'High' | 'Medium' | 'Low';

export interface Recommendation {
  priority: RecommendationPriority;
  issue: string;
  recommendation: string;
  example: string;
}

export interface JobDescriptionSummary {
  targetRole: string;
  requiredSkills: string[];
  preferredSkills: string[];
  experienceRequirement: string;
  keyResponsibilities: string[];
}

export interface AnalyzeResponse {
  scores: ScoreBreakdown;
  matchedSkills: SkillItem[];
  missingSkills: SkillItem[];
  matchedKeywords: string[];
  missingKeywords: string[];
  formattingIssues: FormattingIssue[];
  structureIssues: string[];
  jobDescriptionSummary: JobDescriptionSummary;
  jobTitleGuidance: string;
  aiAvailable: boolean;
  aiSummary: string | null;
  aiStrengths: string[];
  aiWeaknesses: string[];
  recommendations: Recommendation[];
  scoreDisclaimer: string;
}

export interface ApiErrorResponse {
  message: string;
  code: string;
  timestamp: string;
}
