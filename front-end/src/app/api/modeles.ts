export type TypeCapteur = 'HUMIDITE' | 'TEMPERATURE';
export type EtatCapteur = 'ACTIF' | 'INACTIF' | 'EN_PANNE';

export interface CapteurRequest {
  type: TypeCapteur;
  localisation: string;
  etat: EtatCapteur;
  dateInstallation: string;
}

export interface Capteur extends CapteurRequest {
  id: number;
}

export interface Mesure {
  id: number;
  capteurId: number;
  valeur: number;
  unite: string;
  dateMesure: string;
}

export interface ParcelleRequest {
  nom: string;
  superficie: number;
  seuilHumiditeMin: number;
  seuilHumiditeMax: number;
  capteurId: number;
}

export interface Parcelle extends ParcelleRequest {
  id: number;
}

/** DERNIERE_CONNUE : le service Capteurs est en panne, valeur memorisee par Irrigation. */
export interface MesureLue {
  capteurId: number;
  valeur: number;
  unite: string;
  dateMesure: string;
  source: 'CAPTEURS' | 'DERNIERE_CONNUE';
}

export interface ActionIrrigation {
  id: number;
  parcelleId: number;
  dateDebut: string;
  duree: number | null;
  volumeEau: number | null;
  statut: 'EN_COURS' | 'TERMINEE';
}

export interface EtatCircuit {
  nom: string;
  etat: 'CLOSED' | 'OPEN' | 'HALF_OPEN';
}
