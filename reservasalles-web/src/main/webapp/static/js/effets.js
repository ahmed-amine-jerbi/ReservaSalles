/*
 * RéservaSalles : effets qui suivent la souris (JavaScript sans bibliothèque).
 *
 *   1. Boutons aimantés : un bouton important se laisse attirer par la souris,
 *      puis revient à sa place avec un petit rebond quand elle s'en va.
 *   2. Lumière sous la souris : le quadrillage du fond (le plan du campus) s'éclaire
 *      autour du pointeur, et les cartes s'éclairent là où passe la souris.
 *   3. Cartes inclinées : les petits panneaux penchent doucement vers la souris.
 *
 * Partage du travail : ce fichier ne fait que MESURER la position de la souris et l'écrire
 * dans des variables CSS (--aimant-x, --souris-x, --incl-x...). C'est style.css
 * qui DESSINE à partir de ces variables : déplacement, dégradé, rotation (partie 10).
 *
 * Seulement avec une vraie souris (sur un écran tactile il n'y a pas de survol), et pas si
 * l'utilisateur a demandé à son système de réduire les animations. Dans ces deux cas, ce
 * fichier ne fait rien et la page reste exactement la même, sans les effets.
 */
(function () {
    const sourisPrecise = window.matchMedia('(hover: hover) and (pointer: fine)').matches;
    const reduire = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (!sourisPrecise || reduire) return;

    // style.css n'active les effets que sous cette classe : sans ce fichier, rien ne change.
    document.documentElement.classList.add('effets');

    boutonsAimantes();
    lumiere();
    cartesInclinees();

    /** Garde une valeur entre -max et +max. */
    function limiter(valeur, max) {
        return Math.max(-max, Math.min(max, valeur));
    }

    /* ------------------------------------------------------------------ */
    /* 1. Boutons aimantés                                                 */
    /* ------------------------------------------------------------------ */
    function boutonsAimantes() {
        // Les boutons d'action des pages et de la fenêtre de confirmation...
        const BOUTONS = 'main .bouton, main button, dialog button';
        // ...sauf les petits boutons intégrés (fermer, tri, afficher, − / +, boutons des tableaux).
        const EXCLUS = '.fermer, .tri, .afficher, .compteur, td.boutons';
        const ATTIRANCE_X = 0.3;   // le bouton suit 30 % du chemin de la souris en largeur
        const ATTIRANCE_Y = 0.4;
        const ECART_MAX_X = 10;    // en pixels : le bouton ne quitte jamais vraiment sa place
        const ECART_MAX_Y = 6;

        document.querySelectorAll(BOUTONS).forEach(bouton => {
            if (bouton.closest(EXCLUS)) return;
            bouton.classList.add('aimant');
            let zone;   // position du bouton au repos, mesurée à l'entrée de la souris

            bouton.addEventListener('pointerenter', () => {
                zone = bouton.getBoundingClientRect();
            });
            // pointermove arrive au plus une fois par image affichée : pas besoin de le limiter.
            bouton.addEventListener('pointermove', evenement => {
                if (!zone) return;
                const centreX = zone.left + zone.width / 2;
                const centreY = zone.top + zone.height / 2;
                const x = limiter((evenement.clientX - centreX) * ATTIRANCE_X, ECART_MAX_X);
                const y = limiter((evenement.clientY - centreY) * ATTIRANCE_Y, ECART_MAX_Y);
                bouton.style.setProperty('--aimant-x', x.toFixed(1) + 'px');
                bouton.style.setProperty('--aimant-y', y.toFixed(1) + 'px');
            });
            // En partant, on efface les variables : le CSS ramène le bouton avec un rebond.
            bouton.addEventListener('pointerleave', () => {
                bouton.style.removeProperty('--aimant-x');
                bouton.style.removeProperty('--aimant-y');
            });
        });
    }

    /* ------------------------------------------------------------------ */
    /* 2. Lumière sous la souris : sur le fond et sur les cartes           */
    /* ------------------------------------------------------------------ */
    function lumiere() {
        const decor = document.querySelector('.decor');
        // Les mêmes panneaux que dans style.css, partie 10
        const CARTES = '.carte, .resultats li, .chiffres > div, .tableau-hall, .vide, .tableau, .planning';

        document.addEventListener('pointermove', evenement => {
            // On mesure d'abord, puis on écrit : lire une position après avoir modifié
            // un style obligerait le navigateur à recalculer la page une fois de plus.
            const carte = evenement.target.closest(CARTES);
            const zone = carte && carte.getBoundingClientRect();

            if (decor) {
                decor.style.setProperty('--x', evenement.clientX + 'px');
                decor.style.setProperty('--y', evenement.clientY + 'px');
                decor.classList.add('allume');
            }
            if (carte) {
                carte.style.setProperty('--souris-x', (evenement.clientX - zone.left) + 'px');
                carte.style.setProperty('--souris-y', (evenement.clientY - zone.top) + 'px');
            }
        });
        // La souris quitte la fenêtre : la lumière du fond s'éteint.
        document.documentElement.addEventListener('pointerleave', () => {
            if (decor) decor.classList.remove('allume');
        });
    }

    /* ------------------------------------------------------------------ */
    /* 3. Cartes inclinées                                                 */
    /* ------------------------------------------------------------------ */
    function cartesInclinees() {
        // Seulement les petits panneaux : un grand formulaire qui penche gênerait la saisie.
        const CARTES = '.chiffres > div, .tableau-hall, .page-erreur .code';
        const ANGLE_MAX = 4;          // degrés, au bord d'une carte de 480 px ou moins
        const TAILLE_PLEINE = 480;    // une carte plus grande penche moins, à proportion

        document.querySelectorAll(CARTES).forEach(carte => {
            carte.classList.add('incline');
            let zone;     // mesurée à l'entrée : une fois penchée, la carte change de forme à l'écran
            let angle;

            carte.addEventListener('pointerenter', () => {
                zone = carte.getBoundingClientRect();
                angle = ANGLE_MAX * Math.min(1, TAILLE_PLEINE / Math.max(zone.width, zone.height));
            });
            carte.addEventListener('pointermove', evenement => {
                if (!zone) return;
                // Position de la souris dans la carte, de -0,5 (bord gauche / haut) à +0,5.
                const px = (evenement.clientX - zone.left) / zone.width - 0.5;
                const py = (evenement.clientY - zone.top) / zone.height - 0.5;
                // Le côté sous la souris s'enfonce : en haut -> rotateX positif, à droite -> rotateY positif.
                carte.style.setProperty('--incl-x', (-py * 2 * angle).toFixed(2) + 'deg');
                carte.style.setProperty('--incl-y', (px * 2 * angle).toFixed(2) + 'deg');
            });
            carte.addEventListener('pointerleave', () => {
                carte.style.removeProperty('--incl-x');
                carte.style.removeProperty('--incl-y');
            });
        });
    }
})();
