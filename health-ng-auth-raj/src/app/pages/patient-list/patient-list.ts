// import { Component } from '@angular/core';
import { Component, OnInit, computed, inject, signal, Output, EventEmitter } from '@angular/core';
import type { PatientAdmin } from '../../models/patient.model';
// import { HttpClient } from '@angular/common/http';
import {Router} from '@angular/router';
import { PatientService } from '../../apis/patient-api';

@Component({
  selector: 'app-patient-list',
  imports: [],
  templateUrl: './patient-list.html',
  styleUrl: './patient-list.css',
})
export class PatientList implements OnInit {
  // @Output() edit = new EventEmitter<PatientAdmin>();
  // @Output() add = new EventEmitter<void>();
  // private http = inject(HttpClient);
  private patientService = inject(PatientService);
  // private apiUrl = 'http://localhost:8007/api';
  private router = inject(Router);

  // Reactive state with Signals
  patients = signal<PatientAdmin[]>([]);
  searchTerm = signal('');
  isLoading = signal(false);
  errorMessage = signal<string | null>(null);

  // Automatically recalculates whenever patients() or searchTerm() changes
  filteredPatients = computed(() => {
    const term = this.searchTerm().toLowerCase().trim();
    if (!term) return this.patients();

    return this.patients().filter(
      (p) =>
        p.fullname.toLowerCase().includes(term) ||
        p.idno.toLowerCase().includes(term)
    );
  });

  ngOnInit(): void {
    this.loadPatients();
  }

  loadPatients(): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.patientService.getAdminPatients().subscribe({
      next: (data) => {
        this.patients.set(data);
        this.isLoading.set(false);
      },
      error: (err) => {
        this.errorMessage.set('Failed to load patients. Is Spring Boot running on port 8007?');
        this.isLoading.set(false);
        console.error(err);
      }
    });
  }

  onSearch(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.searchTerm.set(value);
  }

  goToAdd(): void {
    this.router.navigate(['/patients/new']);
  }

  goToEdit(id: number): void {
    this.router.navigate(['/patients/edit', id]);
  }

  deletePatient(id: number): void {
    if (!confirm('Are you sure you want to delete this patient?')) return;

    this.patientService.deletePatient(id).subscribe({
      next: () => {
        // Update signal state immediately without reloading the page
        this.patients.update((list) => list.filter((p) => p.id !== id));
      },
      error: (err) => {
        alert('Error deleting patient.');
        console.error(err);
      }
    });
  }
}
