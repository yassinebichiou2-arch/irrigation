import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <header class="entete">
      <span class="marque">Irrigation</span>
      <nav>
        <a routerLink="/" routerLinkActive="actif" [routerLinkActiveOptions]="{ exact: true }">Tableau de bord</a>
        <a routerLink="/capteurs" routerLinkActive="actif">Capteurs</a>
        <a routerLink="/parcelles" routerLinkActive="actif">Parcelles</a>
      </nav>
    </header>
    <main><router-outlet /></main>
  `,
})
export class App {}
