import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { HeaderComponent } from './header/header';
import { Navbar } from './navbar/navbar';
import { PatientList } from './pages/patient-list/patient-list';
import { PatientFormComponent } from './pages/patient-form/patient-form';
import { PatientAdmin } from './models/patient.model';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet,HeaderComponent,Navbar,PatientList, PatientFormComponent], 
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('health-ng-raj');
  selectedPatient: PatientAdmin | null = null;

  showForm = false;

  onAddPatient(): void {
    this.selectedPatient = null;
    this.showForm = true;
  }

  onEditPatient(patient: PatientAdmin): void {
    this.selectedPatient = patient;
    this.showForm = true;
  }

  onFormClosed(): void {
    this.selectedPatient = null;
    this.showForm = false;
  }
}
