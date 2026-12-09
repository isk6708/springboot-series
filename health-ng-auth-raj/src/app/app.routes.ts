import { Routes } from '@angular/router';
import { PatientList } from './pages/patient-list/patient-list';
import { LoginComponent } from './pages/login/login';
import { PatientFormComponent } from './pages/patient-form/patient-form';
import { authGuard } from './guards/auth-guard';

export const routes: Routes = [

  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'patients', component: PatientList, canActivate: [authGuard] },
  { path: 'patients/new', component: PatientFormComponent, canActivate: [authGuard] },
  { path: 'patients/edit/:id', component: PatientFormComponent, canActivate: [authGuard] },
  { path: '**', redirectTo: 'login' }
];