import { Component } from '@angular/core';

@Component({
  selector: 'app-header',
  imports: [],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header {
  appName = 'HeiTech Health';
  isMenuOpen = false;
  activeLink = 'patients';

  toggleMenu(): void {
    this.isMenuOpen = !this.isMenuOpen;
  }

  selectLink(link: string, event: Event): void {
    event.preventDefault();
    this.activeLink = link;
    this.isMenuOpen = false;
  }
}
