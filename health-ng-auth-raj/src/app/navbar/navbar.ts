import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthApi } from '../apis/auth-api';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css'
})
export class Navbar {
  private auth = inject(AuthApi);

  // Read-only signal from AuthApi — updates automatically on login/logout
  currentUser = this.auth.currentUser;
  isMenuOpen = signal(false);

  toggleMenu(): void {
    this.isMenuOpen.update((open) => !open);
  }

  closeMenu(): void {
    this.isMenuOpen.set(false);
  }

  onDummyLinkClick(event: Event): void {
    event.preventDefault();
    this.closeMenu();
  }

  onLogout(): void {
    this.closeMenu();
    this.auth.logout(true); // Clears token & redirects to /login
  }
}