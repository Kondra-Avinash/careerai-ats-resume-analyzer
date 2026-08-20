import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ResumeUploadComponent } from './resume-upload.component';

function makeFile(name: string, sizeBytes: number, type = 'application/pdf'): File {
  const blob = new Blob([new Uint8Array(sizeBytes)], { type });
  return new File([blob], name, { type });
}

describe('ResumeUploadComponent', () => {
  let fixture: ComponentFixture<ResumeUploadComponent>;
  let component: ResumeUploadComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ResumeUploadComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(ResumeUploadComponent);
    component = fixture.componentInstance;
  });

  it('accepts a valid PDF under 5MB', () => {
    const file = makeFile('resume.pdf', 1024);
    (component as any).handleFile(file);
    expect(component.file).toBe(file);
    expect(component.errorMessage).toBeNull();
  });

  it('rejects an unsupported file type', () => {
    const file = makeFile('resume.txt', 1024, 'text/plain');
    (component as any).handleFile(file);
    expect(component.file).toBeNull();
    expect(component.errorMessage).toContain('PDF or DOCX');
  });

  it('rejects a file larger than 5MB', () => {
    const file = makeFile('resume.pdf', 6 * 1024 * 1024);
    (component as any).handleFile(file);
    expect(component.file).toBeNull();
    expect(component.errorMessage).toContain('5 MB');
  });

  it('emits null and clears state when the file is removed', () => {
    const file = makeFile('resume.pdf', 1024);
    (component as any).handleFile(file);

    let emitted: File | null | undefined;
    component.fileSelected.subscribe((value) => (emitted = value));
    component.removeFile();

    expect(component.file).toBeNull();
    expect(emitted).toBeNull();
  });
});
