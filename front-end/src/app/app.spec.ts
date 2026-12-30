import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { CapteursPage } from './pages/capteurs-page';
import { ParcellesPage } from './pages/parcelles-page';
import { TableauDeBordPage } from './pages/tableau-de-bord-page';

const parcelle = { id: 1, nom: 'Parcelle Nord', superficie: 100, seuilHumiditeMin: 30, seuilHumiditeMax: 60, capteurId: 1 };
const mesure = { capteurId: 1, valeur: 45, unite: '%', dateMesure: '2026-12-30T13:12:40Z' };

describe('Pages', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
  });

  it('signale la panne de Capteurs et la derniere mesure connue', async () => {
    const page = TestBed.createComponent(TableauDeBordPage);
    await new Promise((fin) => setTimeout(fin)); // premier rafraichissement
    http.expectOne('/api/parcelles').flush([parcelle]);
    http.expectOne('/api/parcelles/1/mesure').flush({ ...mesure, source: 'DERNIERE_CONNUE' });
    http.expectOne('/api/parcelles/1/actions').flush([]);
    http.expectOne('/api/resilience').flush({ nom: 'capteurs', etat: 'OPEN' });
    await page.whenStable();

    const texte = page.nativeElement.textContent;
    expect(texte).toContain('Parcelle Nord');
    expect(texte).toContain('Dernière connue');
    expect(texte).toContain('Service Capteurs indisponible');
    page.destroy();
  });

  it('cree un capteur avec le formulaire', async () => {
    const page = TestBed.createComponent(CapteursPage);
    http.expectOne('/api/capteurs').flush([]);
    await page.whenStable();
    const bouton: HTMLButtonElement = page.nativeElement.querySelector('button[type=submit]');
    expect(bouton.disabled).toBe(true);

    const champ: HTMLInputElement = page.nativeElement.querySelector('input[formControlName=localisation]');
    champ.value = 'Serre';
    champ.dispatchEvent(new Event('input'));
    await page.whenStable();
    bouton.click();

    const requete = http.expectOne({ method: 'POST', url: '/api/capteurs' });
    expect(requete.request.body).toMatchObject({ type: 'HUMIDITE', localisation: 'Serre', etat: 'ACTIF' });
  });

  it('envoie une mesure', async () => {
    const page = TestBed.createComponent(CapteursPage);
    http.expectOne('/api/capteurs').flush([
      { id: 1, type: 'HUMIDITE', localisation: 'Serre', etat: 'ACTIF', dateInstallation: '2026-01-15' },
    ]);
    await page.whenStable();
    page.nativeElement.querySelector('td.boutons button').click(); // bouton Mesures
    http.expectOne('/api/capteurs/1/mesures').flush([]);
    await page.whenStable();
    page.nativeElement.querySelector('form.ligne button').click();

    const requete = http.expectOne({ method: 'POST', url: '/api/capteurs/1/mesures' });
    expect(requete.request.body).toEqual({ valeur: 40 });
  });

  it('refuse un seuil min superieur au seuil max', async () => {
    const page = TestBed.createComponent(ParcellesPage);
    http.expectOne('/api/parcelles').flush([]);
    http.expectOne('/api/capteurs').flush([]);
    await page.whenStable();
    const champ: HTMLInputElement = page.nativeElement.querySelector('input[formControlName=seuilHumiditeMin]');
    champ.value = '80';
    champ.dispatchEvent(new Event('input'));
    await page.whenStable();
    expect(page.nativeElement.textContent).toContain('Le seuil min doit être inférieur au seuil max.');
  });
});
