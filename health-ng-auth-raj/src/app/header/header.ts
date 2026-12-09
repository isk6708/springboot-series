import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-header',
  imports: [],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class HeaderComponent {
  appName = 'HeiTech Health';
  // subtitle = 'Patient & Clinical Management System';
  subtitle = signal('Patient & Clinical Management System');
}
