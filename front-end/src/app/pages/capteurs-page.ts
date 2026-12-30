import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { CapteursApi } from '../api/capteurs-api';
import { Capteur, CapteurRequest, EtatCapteur, Mesure, TypeCapteur } from '../api/modeles';
import { messageErreur } from '../shared/message-erreur';

const AUJOURD_HUI = new Date().toLocaleDateString('en-CA'); // format AAAA-MM-JJ

@Component({
  selector: 'app-capteurs-page',
  imports: [DatePipe, DecimalPipe, ReactiveFormsModule],
  templateUrl: './capteurs-page.html',
})
export class CapteursPage {
  private readonly api = inject(CapteursApi);
  private readonly fb = inject(FormBuilder).nonNullable;

  protected readonly types: Record<TypeCapteur, string> = { HUMIDITE: 'Humidité', TEMPERATURE: 'Température' };
  protected readonly etats: Record<EtatCapteur, string> = {
    ACTIF: 'Actif',
    INACTIF: 'Inactif',
    EN_PANNE: 'En panne',
  };
  protected readonly aujourdhui = AUJOURD_HUI;

  protected readonly capteurs = signal<Capteur[] | null>(null);
  protected readonly enEdition = signal<Capteur | null>(null);
  protected readonly selection = signal<Capteur | null>(null);
  protected readonly mesures = signal<Mesure[]>([]);
  protected readonly erreur = signal<string | null>(null);

  protected readonly form = this.fb.group({
    type: this.fb.control<TypeCapteur>('HUMIDITE'),
    localisation: ['', [Validators.required, Validators.pattern(/\S/)]],
    etat: this.fb.control<EtatCapteur>('ACTIF'),
    dateInstallation: [AUJOURD_HUI, Validators.required],
  });
  protected readonly formMesure = this.fb.group({ valeur: [40, Validators.required] });

  constructor() {
    this.charger();
  }

  private charger() {
    this.api.lister().subscribe({ next: (liste) => this.capteurs.set(liste), error: this.echec });
  }

  protected enregistrer() {
    const capteur: CapteurRequest = this.form.getRawValue();
    const edite = this.enEdition();
    const appel = edite ? this.api.modifier(edite.id, capteur) : this.api.creer(capteur);
    appel.subscribe({
      next: () => {
        this.annuler();
        this.charger();
      },
      error: this.echec,
    });
  }

  protected modifier(capteur: Capteur) {
    this.enEdition.set(capteur);
    this.form.reset(capteur);
  }

  protected annuler() {
    this.enEdition.set(null);
    this.erreur.set(null);
    this.form.reset();
  }

  protected supprimer(capteur: Capteur) {
    if (!confirm(`Supprimer le capteur « ${capteur.localisation} » et toutes ses mesures ?`)) {
      return;
    }
    this.api.supprimer(capteur.id).subscribe({
      next: () => {
        if (this.selection()?.id === capteur.id) {
          this.selection.set(null);
        }
        if (this.enEdition()?.id === capteur.id) {
          this.annuler();
        }
        this.charger();
      },
      error: this.echec,
    });
  }

  protected voirMesures(capteur: Capteur) {
    this.selection.set(capteur);
    this.mesures.set([]);
    this.chargerMesures(capteur.id);
  }

  private chargerMesures(id: number) {
    this.api.mesures(id).subscribe({
      next: (liste) => {
        this.mesures.set(liste.slice(0, 10));
        this.erreur.set(null);
      },
      error: this.echec,
    });
  }

  protected envoyerMesure(capteur: Capteur) {
    this.api.envoyerMesure(capteur.id, this.formMesure.getRawValue().valeur).subscribe({
      next: () => this.chargerMesures(capteur.id),
      error: this.echec,
    });
  }

  private readonly echec = (e: unknown) => this.erreur.set(messageErreur(e));
}
