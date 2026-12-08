import { Component } from '@angular/core';

@Component({
  selector: 'app-header',
  imports: [],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header {
  appName = 'HeiTech Health';
  subtitle = 'Patient & Clinical Management System';
}
