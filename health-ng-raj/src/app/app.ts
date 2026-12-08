import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { HeaderComponent } from './header/header';
import { Navbar } from './navbar/navbar';
import { PatientList } from './pages/patient-list/patient-list';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet,HeaderComponent,Navbar,PatientList], 
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('health-ng-raj');
}
