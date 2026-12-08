import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Patient, PatientAdmin } from '../../models/patient.model';
import { PatientService } from '../../apis/patient-api';

@Component({
  selector: 'app-patient-form',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './patient-form.html',
  styleUrl: './patient-form.css'
})
export class PatientFormComponent implements OnChanges {
  private patientService = inject(PatientService);

  // Pass a PatientAdmin object here when editing; leave null when creating
  @Input() patientToEdit: PatientAdmin | null = null;

  // Notifies the parent component when save/update finishes or user clicks Cancel
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  patient: Patient = {
    fullname: '',
    idno: '',
    details: ''
  };

  isEditMode = false;
  isSubmitting = false;
  successMessage = '';
  errorMessage = '';

  // Automatically populates the form whenever patientToEdit changes
  ngOnChanges(changes: SimpleChanges): void {
    if (changes['patientToEdit']) {
      if (this.patientToEdit) {
        this.isEditMode = true;
        this.patient = {
          fullname: this.patientToEdit.fullname,
          idno: this.patientToEdit.idno,
          details: this.patientToEdit.details || ''
        };
      } else {
        this.resetToCreateMode();
      }
      this.successMessage = '';
      this.errorMessage = '';
    }
  }

  onSubmit(form: NgForm): void {
    if (form.invalid) return;

    this.isSubmitting = true;
    this.successMessage = '';
    this.errorMessage = '';

    if (this.isEditMode && this.patientToEdit) {
      // UPDATE existing patient (PUT /api/patients/{id})
      this.patientService.updatePatient(this.patientToEdit.id, this.patient).subscribe({
        next: (updated) => {
          this.isSubmitting = false;
          this.successMessage = `Patient "${updated.fullname}" updated successfully!`;
          this.saved.emit();
        },
        error: (err) => {
          this.isSubmitting = false;
          this.errorMessage = err.error?.message || 'Failed to update patient.';
        }
      });
    } else {
      // CREATE new patient (POST /api/patients)
      this.patientService.createPatient(this.patient).subscribe({
        next: (created) => {
          this.isSubmitting = false;
          this.successMessage = `Patient "${created.fullname}" registered successfully!`;
          form.resetForm();
          this.saved.emit();
        },
        error: (err) => {
          this.isSubmitting = false;
          this.errorMessage = err.error?.message || 'Failed to register patient.';
        }
      });
    }
  }

  onCancel(form: NgForm): void {
    form.resetForm();
    this.resetToCreateMode();
    this.cancelled.emit();
  }

  private resetToCreateMode(): void {
    this.isEditMode = false;
    this.patientToEdit = null;
    this.patient = { fullname: '', idno: '', details: '' };
  }
}