/** Montants en FCFA entiers (AGENTS.md, section 6). */
export function formaterFcfa(montant: number): string {
  return `${new Intl.NumberFormat('fr-FR').format(montant)} FCFA`
}

/** Loyer annuel = loyer mensuel × 12 (EF-18). */
export function loyerAnnuel(mensuel: number): number {
  return mensuel * 12
}
