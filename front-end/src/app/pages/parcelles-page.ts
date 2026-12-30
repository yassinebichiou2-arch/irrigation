import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { CapteursApi } from '../api/capteurs-api';
import { IrrigationApi } from '../api/irrigation-api';
import { ActionIrrigation, Capteur, Parcelle, ParcelleRequest } from '../api/modeles';
import { messageErreur } from '../shared/message-erreur';

function seuilsCoherents(groupe: AbstractControl) {
  const { seuilHumiditeMin: min, seuilHumiditeMax: max } = groupe.value;
  return min < max ? null : { seuils: true };
}

@Component({
  selector: 'app-parcelles-page',
  imports: [DatePipe, DecimalPipe, ReactiveFormsModule],
  templateUrl: './parcelles-page.html',
})
export class ParcellesPage {
  private readonly api = inject(IrrigationApi);
  private readonly fb = inject(FormBuilder).nonNullable;

  protected readonly parcelles = signal<Parcelle[] | null>(null);
  protected readonly capteurs = signal<Capteur[]>([]);
  protected readonly capteursHumidite = computed(() => this.capteurs().filter((c) => c.type === 'HUMIDITE'));
  protected readonly enEdition = signal<Parcelle | null>(null);
  protected readonly selection = signal<Parcelle | null>(null);
  protected readonly actions = signal<ActionIrrigation[]>([]);
  protected readonly erreur = signal<string | null>(null);

  protected readonly form = this.fb.group(
    {
      nom: ['', [Validators.required, Validators.pattern(/\S/)]],
      superficie: [100, [Validators.required, Validators.min(0.1)]],
      seuilHumiditeMin: [30, [Validators.required, Validators.min(0), Validators.max(100)]],
      seuilHumiditeMax: [60, [Validators.required, Validators.min(0), Validators.max(100)]],
      capteurId: [0, Validators.min(1)],
    },
    { validators: seuilsCoherents },
  );

  constructor() {
    this.charger();
    inject(CapteursApi)
      .lister()
      .subscribe({ next: (liste) => this.capteurs.set(liste), error: (e) => this.echec(e) });
  }

  private charger() {
    this.api.lister().subscribe({ next: (liste) => this.parcelles.set(liste), error: (e) => this.echec(e) });
  }

  protected nomCapteur(id: number) {
    const capteur = this.capteurs().find((c) => c.id === id);
    return capteur ? `${id} - ${capteur.localisation}` : `${id}`;
  }

  protected enregistrer() {
    const parcelle: ParcelleRequest = this.form.getRawValue();
    const editee = this.enEdition();
    const appel = editee ? this.api.modifier(editee.id, parcelle) : this.api.creer(parcelle);
    appel.subscribe({
      next: () => {
        this.annuler();
        this.charger();
      },
      error: (e) => this.echec(e),
    });
  }

  protected modifier(parcelle: Parcelle) {
    this.enEdition.set(parcelle);
    this.form.reset(parcelle);
  }

  protected annuler() {
    this.enEdition.set(null);
    this.erreur.set(null);
    this.form.reset();
  }

  protected supprimer(parcelle: Parcelle) {
    if (!confirm(`Supprimer la parcelle « ${parcelle.nom} » et son historique ?`)) {
      return;
    }
    this.api.supprimer(parcelle.id).subscribe({
      next: () => {
        if (this.selection()?.id === parcelle.id) {
          this.selection.set(null);
        }
        if (this.enEdition()?.id === parcelle.id) {
          this.annuler();
        }
        this.charger();
      },
      error: (e) => this.echec(e),
    });
  }

  protected voirHistorique(parcelle: Parcelle) {
    this.selection.set(parcelle);
    this.actions.set([]);
    this.api.actions(parcelle.id).subscribe({
      next: (liste) => this.actions.set(liste),
      error: (e) => this.echec(e),
    });
  }

  private echec(e: unknown) {
    this.erreur.set(messageErreur(e));
  }
}
