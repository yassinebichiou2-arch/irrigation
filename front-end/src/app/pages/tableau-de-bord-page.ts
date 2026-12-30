import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, exhaustMap, forkJoin, map, of, switchMap, timer } from 'rxjs';

import { IrrigationApi } from '../api/irrigation-api';
import { ActionIrrigation, EtatCircuit, MesureLue, Parcelle } from '../api/modeles';
import { messageErreur } from '../shared/message-erreur';

interface EtatParcelle {
  parcelle: Parcelle;
  mesure: MesureLue | null;
  erreurMesure: string | null;
  derniereAction: ActionIrrigation | null;
}

const PERIODE_MS = 5000;

@Component({
  selector: 'app-tableau-de-bord-page',
  imports: [DatePipe, DecimalPipe, RouterLink],
  templateUrl: './tableau-de-bord-page.html',
})
export class TableauDeBordPage {
  private readonly api = inject(IrrigationApi);

  protected readonly parcelles = signal<EtatParcelle[] | null>(null);
  protected readonly circuit = signal<EtatCircuit | null>(null);
  protected readonly erreur = signal<string | null>(null);
  protected readonly miseAJour = signal<Date | null>(null);

  constructor() {
    // Rafraichissement periodique ; exhaustMap attend la fin d'un chargement avant le suivant.
    timer(0, PERIODE_MS)
      .pipe(
        exhaustMap(() => this.charger()),
        takeUntilDestroyed(),
      )
      .subscribe();
  }

  private charger() {
    return this.api.lister().pipe(
      switchMap((liste) => (liste.length ? forkJoin(liste.map((p) => this.chargerParcelle(p))) : of([]))),
      switchMap((parcelles) => this.api.circuit().pipe(map((circuit) => ({ parcelles, circuit })))),
      map(({ parcelles, circuit }) => {
        this.parcelles.set(parcelles);
        this.circuit.set(circuit);
        this.erreur.set(null);
        this.miseAJour.set(new Date());
      }),
      catchError((e) => {
        this.erreur.set(messageErreur(e));
        return of(undefined);
      }),
    );
  }

  private chargerParcelle(parcelle: Parcelle) {
    return forkJoin({
      lecture: this.api.derniereMesure(parcelle.id).pipe(
        map((mesure) => ({ mesure, erreurMesure: null })),
        catchError((e) => of({ mesure: null, erreurMesure: messageErreur(e) })),
      ),
      actions: this.api.actions(parcelle.id),
    }).pipe(
      map(({ lecture, actions }): EtatParcelle => ({ parcelle, ...lecture, derniereAction: actions[0] ?? null })),
    );
  }
}
