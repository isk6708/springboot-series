import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Patient, PatientAdmin } from '../models/patient.model';

@Injectable({
  providedIn: 'root'
})
export class PatientService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8007/api';

  // Admin endpoint (returns records WITH database 'id')
  getAdminPatients(): Observable<PatientAdmin[]> {
    return this.http.get<PatientAdmin[]>(`${this.baseUrl}/admin/patients`);
  }

  // Public endpoints (uses 'Patient' without 'id')
  getAllPatients(): Observable<Patient[]> {
    return this.http.get<Patient[]>(`${this.baseUrl}/patients`);
  }

  getPatientById(id: number): Observable<Patient> {
    return this.http.get<Patient>(`${this.baseUrl}/patients/${id}`);
  }

  getPatientByIdno(idno: string): Observable<Patient> {
    return this.http.get<Patient>(`${this.baseUrl}/patients/idno/${idno}`);
  }

  searchPatients(name: string): Observable<Patient[]> {
    return this.http.get<Patient[]>(`${this.baseUrl}/patients/search`, {
      params: { name }
    });
  }

  createPatient(patient: Patient): Observable<Patient> {
    return this.http.post<Patient>(`${this.baseUrl}/patients`, patient);
  }

  updatePatient(id: number, patient: Patient): Observable<Patient> {
    return this.http.put<Patient>(`${this.baseUrl}/patients/${id}`, patient);
  }

  deletePatient(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/patients/${id}`);
  }
}