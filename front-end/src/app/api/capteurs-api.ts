import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Capteur, CapteurRequest, Mesure } from './modeles';

/** Toutes les URL commencent par /api : elles passent par la Gateway. */
@Injectable({ providedIn: 'root' })
export class CapteursApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/capteurs';

  lister() {
    return this.http.get<Capteur[]>(this.url);
  }

  creer(capteur: CapteurRequest) {
    return this.http.post<Capteur>(this.url, capteur);
  }

  modifier(id: number, capteur: CapteurRequest) {
    return this.http.put<Capteur>(`${this.url}/${id}`, capteur);
  }

  supprimer(id: number) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  mesures(id: number) {
    return this.http.get<Mesure[]>(`${this.url}/${id}/mesures`);
  }

  envoyerMesure(id: number, valeur: number) {
    return this.http.post<Mesure>(`${this.url}/${id}/mesures`, { valeur });
  }
}
