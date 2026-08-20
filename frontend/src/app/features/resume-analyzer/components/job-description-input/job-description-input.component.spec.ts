import { ComponentFixture, TestBed } from '@angular/core/testing';
import { JobDescriptionInputComponent } from './job-description-input.component';

describe('JobDescriptionInputComponent', () => {
  let fixture: ComponentFixture<JobDescriptionInputComponent>;
  let component: JobDescriptionInputComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [JobDescriptionInputComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(JobDescriptionInputComponent);
    component = fixture.componentInstance;
  });

  it('flags empty input', () => {
    component.value = '';
    expect(component.isEmpty).toBeTrue();
    expect(component.isTooShort).toBeFalse();
  });

  it('flags input shorter than the minimum length', () => {
    component.value = 'Too short JD';
    expect(component.isTooShort).toBeTrue();
  });

  it('does not flag input at or above the minimum length', () => {
    component.value = 'x'.repeat(60);
    expect(component.isTooShort).toBeFalse();
    expect(component.isEmpty).toBeFalse();
  });

  it('emits the updated value on input', () => {
    let emitted = '';
    component.valueChange.subscribe((v) => (emitted = v));
    component.onInput('Senior Java Developer role...');
    expect(emitted).toBe('Senior Java Developer role...');
  });
});
