import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

const MIN_LENGTH = 50;

@Component({
  selector: 'app-job-description-input',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './job-description-input.component.html',
  styleUrl: './job-description-input.component.scss',
})
export class JobDescriptionInputComponent {
  @Input() value = '';
  @Output() valueChange = new EventEmitter<string>();

  readonly minLength = MIN_LENGTH;
  touched = false;

  onInput(next: string): void {
    this.value = next;
    this.valueChange.emit(next);
  }

  onBlur(): void {
    this.touched = true;
  }

  get isTooShort(): boolean {
    return this.value.trim().length > 0 && this.value.trim().length < MIN_LENGTH;
  }

  get isEmpty(): boolean {
    return this.value.trim().length === 0;
  }
}
