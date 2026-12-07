import { afterEach } from 'vitest'
import { demonterTout } from './outils'

// jsdom n'implémente pas le défilement : le routeur remonte en haut de page à chaque navigation.
window.scrollTo = () => undefined

afterEach(() => demonterTout())
