import { Routes } from '@angular/router';

import { CapteursPage } from './pages/capteurs-page';
import { ParcellesPage } from './pages/parcelles-page';
import { TableauDeBordPage } from './pages/tableau-de-bord-page';

export const routes: Routes = [
  { path: '', component: TableauDeBordPage, title: 'Tableau de bord - Irrigation' },
  { path: 'capteurs', component: CapteursPage, title: 'Capteurs - Irrigation' },
  { path: 'parcelles', component: ParcellesPage, title: 'Parcelles - Irrigation' },
  { path: '**', redirectTo: '' },
];
