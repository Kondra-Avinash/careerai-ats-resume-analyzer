import { Component, EventEmitter, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

const ALLOWED_EXTENSIONS = ['pdf', 'docx'];
const MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024;

@Component({
  selector: 'app-resume-upload',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './resume-upload.component.html',
  styleUrl: './resume-upload.component.scss',
})
export class ResumeUploadComponent {
  @Output() fileSelected = new EventEmitter<File | null>();

  file: File | null = null;
  isDragOver = false;
  errorMessage: string | null = null;

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    this.isDragOver = true;
  }

  onDragLeave(): void {
    this.isDragOver = false;
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    this.isDragOver = false;
    const dropped = event.dataTransfer?.files?.[0];
    if (dropped) {
      this.handleFile(dropped);
    }
  }

  onFileInputChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    const selected = input.files?.[0];
    if (selected) {
      this.handleFile(selected);
    }
    input.value = '';
  }

  removeFile(): void {
    this.file = null;
    this.errorMessage = null;
    this.fileSelected.emit(null);
  }

  private handleFile(candidate: File): void {
    const extension = candidate.name.split('.').pop()?.toLowerCase() ?? '';

    if (!ALLOWED_EXTENSIONS.includes(extension)) {
      this.errorMessage = 'Please upload a PDF or DOCX file.';
      this.file = null;
      this.fileSelected.emit(null);
      return;
    }

    if (candidate.size > MAX_FILE_SIZE_BYTES) {
      this.errorMessage = 'File size must be less than 5 MB.';
      this.file = null;
      this.fileSelected.emit(null);
      return;
    }

    this.errorMessage = null;
    this.file = candidate;
    this.fileSelected.emit(candidate);
  }

  formatSize(bytes: number): string {
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(0)} KB`;
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  }

  extensionOf(name: string): string {
    return name.split('.').pop()?.toUpperCase() ?? '';
  }
}
