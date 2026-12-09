import { Component, EventEmitter, Input, OnInit, signal, SimpleChanges, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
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
export class PatientFormComponent implements OnInit {
  private patientService = inject(PatientService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  // Pass a PatientAdmin object here when editing; leave null when creating
  // @Input() patientToEdit: PatientAdmin | null = null;

  // Notifies the parent component when save/update finishes or user clicks Cancel
  // @Output() saved = new EventEmitter<void>();
  // @Output() cancelled = new EventEmitter<void>();

  patient: Patient = {
    fullname: '',
    idno: '',
    details: ''
  };

  // patientId: number | null = null;
  // isEditMode = false;
  // isLoadingData = false;
  // isSubmitting = false;
  // successMessage = '';
  // errorMessage = '';

  patientId = signal<number | null>(null);
  isEditMode = signal(false);
  isLoadingData = signal(false);
  isSubmitting = signal(false);
  errorMessage = signal('');

  ngOnInit(): void {
    // Subscribe to paramMap so it works both on initial load and route param changes
    this.route.paramMap.subscribe((params) => {
      const idParam = params.get('id');
      if (idParam) {
        const id = Number(idParam);
        this.patientId.set(id);
        this.isEditMode.set(true);
        this.loadPatient(id);
      }
    });
  }
  
  private loadPatient(id: number): void {
    this.isLoadingData.set(true);
    this.errorMessage.set('');

    this.patientService.getPatientById(id).subscribe({
      next: (data) => {
        this.patient = {
          fullname: data.fullname,
          idno: data.idno,
          details: data.details || ''
        };
        this.isLoadingData.set(false);
      },
      error: (err) => {
        console.error('Error loading patient:', err);
        this.errorMessage.set(
          err.status === 403 || err.status === 401
            ? 'Unauthorized: Check JWT token or Spring Security rules for GET /api/patients/{id}.'
            : 'Failed to load patient details.'
        );
        this.isLoadingData.set(false);
      }
    });
  }

  onSubmit(form: NgForm): void {
    if (form.invalid) return;

    this.isSubmitting.set(true);
    this.errorMessage.set('');

    const currentId = this.patientId();
    if (this.isEditMode() && currentId !== null) {
      this.patientService.updatePatient(currentId, this.patient).subscribe({
        next: () => {
          this.isSubmitting.set(false);
          this.router.navigate(['/patients']);
        },
        error: (err) => {
          this.isSubmitting.set(false);
          this.errorMessage.set(err.error?.message || 'Failed to update patient.');
        }
      });
    } else {
      this.patientService.createPatient(this.patient).subscribe({
        next: () => {
          this.isSubmitting.set(false);
          this.router.navigate(['/patients']);
        },
        error: (err) => {
          this.isSubmitting.set(false);
          this.errorMessage.set(err.error?.message || 'Failed to register patient.');
        }
      });
    }
  }

  onCancel(): void {
    this.router.navigate(['/patients']);
  }
}