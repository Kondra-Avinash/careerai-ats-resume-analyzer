import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./features/home/home.component').then((m) => m.HomeComponent),
    title: 'AI ATS Resume Analyzer | CareerAI',
  },
  {
    path: 'analyze',
    loadComponent: () =>
      import('./features/resume-analyzer/pages/analyzer-page/analyzer-page.component').then(
        (m) => m.AnalyzerPageComponent
      ),
    title: 'Analyze My Resume | CareerAI',
  },
  { path: '**', redirectTo: '' },
];
