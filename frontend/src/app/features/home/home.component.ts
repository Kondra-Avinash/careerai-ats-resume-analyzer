import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AdPlaceholderComponent } from '../../shared/components/ad-placeholder/ad-placeholder.component';
import { ScoreRingComponent } from '../../shared/components/score-ring/score-ring.component';

interface Feature {
  title: string;
  description: string;
}

interface Step {
  title: string;
  description: string;
}

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink, AdPlaceholderComponent, ScoreRingComponent],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss',
})
export class HomeComponent {
  readonly steps: Step[] = [
    { title: 'Upload your resume', description: 'Drop in a PDF or DOCX file -- nothing leaves your session until you click analyze.' },
    { title: 'Paste the job description', description: 'Add the full posting so the analysis has real requirements to compare against.' },
    { title: 'Get your ATS score', description: 'A deterministic engine scores keyword match, skills, experience, title fit, structure and formatting.' },
    { title: 'Improve your resume', description: 'Work through prioritized, specific recommendations grounded in your actual resume text.' },
  ];

  readonly features: Feature[] = [
    { title: 'ATS compatibility score', description: 'A transparent, reproducible 0-100 score built from six weighted checks.' },
    { title: 'Keyword matching', description: 'See exactly which job-description keywords appear in your resume, and which don\u2019t.' },
    { title: 'Skills analysis', description: 'Required vs. preferred skills, matched and missing, side by side.' },
    { title: 'Missing keywords', description: 'A clear list of terms recruiters and ATS filters may be searching for.' },
    { title: 'Experience relevance', description: 'Checks for stated years of experience and measurable, quantified achievements.' },
    { title: 'Resume improvement suggestions', description: 'Specific, actionable recommendations -- never generic advice.' },
    { title: 'Job description analysis', description: 'Target role, required and preferred skills, and key responsibilities, extracted automatically.' },
    { title: 'Formatting checks', description: 'Flags potential ATS parsing issues, clearly labeled as certain or potential.' },
  ];
}
