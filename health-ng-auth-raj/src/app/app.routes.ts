import { Routes } from '@angular/router';
import { PatientList } from './pages/patient-list/patient-list';
import { LoginComponent } from './pages/login/login';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },  
  { path: 'patients', component: PatientList },
  { path: '**', redirectTo: 'patients' }
];