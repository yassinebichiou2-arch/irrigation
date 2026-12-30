import { HttpErrorResponse } from '@angular/common/http';

/** Texte lisible : "detail" envoye par le back-end, sinon un message selon le statut. */
export function messageErreur(erreur: unknown): string {
  if (!(erreur instanceof HttpErrorResponse)) {
    return 'Erreur inattendue.';
  }
  if (erreur.error?.detail) {
    return erreur.error.detail;
  }
  if (erreur.status === 0 || erreur.status === 504) {
    return 'La Gateway ne répond pas. Vérifiez que gateway-service est démarré.';
  }
  if (erreur.status === 503) {
    return 'Le service demandé est indisponible pour le moment.';
  }
  return `Erreur ${erreur.status}.`;
}
