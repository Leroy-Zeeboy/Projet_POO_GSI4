import * as Crypto from 'expo-crypto'

/** Clé d'idempotence d'un paiement (en-tête Idempotency-Key). */
export function nouvelleCle(): string {
  return Crypto.randomUUID()
}
