import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { ActionIrrigation, EtatCircuit, MesureLue, Parcelle, ParcelleRequest } from './modeles';

/** Toutes les URL commencent par /api : elles passent par la Gateway. */
@Injectable({ providedIn: 'root' })
export class IrrigationApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/parcelles';

  lister() {
    return this.http.get<Parcelle[]>(this.url);
  }

  creer(parcelle: ParcelleRequest) {
    return this.http.post<Parcelle>(this.url, parcelle);
  }

  modifier(id: number, parcelle: ParcelleRequest) {
    return this.http.put<Parcelle>(`${this.url}/${id}`, parcelle);
  }

  supprimer(id: number) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  derniereMesure(id: number) {
    return this.http.get<MesureLue>(`${this.url}/${id}/mesure`);
  }

  actions(id: number) {
    return this.http.get<ActionIrrigation[]>(`${this.url}/${id}/actions`);
  }

  circuit() {
    return this.http.get<EtatCircuit>('/api/resilience');
  }
}
