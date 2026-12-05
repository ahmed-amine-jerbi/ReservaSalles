/*
 * RéservaSalles : animations d'entrée des pages, avec la bibliothèque GSAP
 * (static/vendor/gsap.min.js, licence standard gratuite de GreenSock).
 *
 * Une seule animation orchestrée par page, qui montre d'où vient le contenu :
 * le tableau du hall qui « s'affiche » comme un panneau de gare, les réservations
 * qui se déplient sur le planning, les chiffres des rapports qui défilent.
 *
 * Si GSAP n'est pas chargé, ou si l'utilisateur a demandé à son système de réduire
 * les animations, ce fichier ne fait rien : la page s'affiche directement.
 */
(function () {
    const reduire = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (typeof gsap === 'undefined' || reduire) return;

    // Réglages communs : départ rapide, arrivée douce (power3.out)
    gsap.defaults({ ease: 'power3.out', duration: 0.5 });

    // L'animation de chaque page commence après l'en-tête.
    // clearProps : à la fin de chaque apparition, GSAP retire le transform qu'il a écrit
    // sur l'élément. Sinon ce style resterait et bloquerait les effets de souris (effets.js),
    // qui passent eux aussi par transform (bouton aimanté, carte inclinée).
    const page = gsap.timeline({ defaults: { clearProps: 'transform' } });
    page.from('.entete-page > *, .page-erreur > *', { y: 14, opacity: 0, stagger: 0.07 });

    tableauDuHall(page);
    planning(page);
    listes(page);
    chiffres(page);

    // Filet de sécurité : si le navigateur ne dessine pas d'images (onglet en arrière-plan,
    // navigateur sans écran...), l'animation ne doit jamais laisser le contenu invisible.
    setTimeout(() => page.progress(1), 3000);

    /* Connexion : la présentation et le formulaire montent l'un après l'autre, les lignes du
       tableau arrivent ensuite, puis l'état de chaque salle s'écrit lettre par lettre
       (effet panneau de gare). */
    function tableauDuHall(tl) {
        const hall = document.querySelector('.tableau-hall');
        if (!hall) return;
        tl.from('.accueil-gauche > *', { y: 18, opacity: 0, stagger: 0.08, duration: 0.6 }, 0)
          .from(hall, { y: 20, opacity: 0, duration: 0.6 }, 0.1)
          .from('.tableau-hall h3, .tableau-hall li', { x: -12, opacity: 0, stagger: 0.04, duration: 0.4 }, 0.3);

        document.querySelectorAll('.tableau-hall .etat').forEach((etat, i) => {
            tl.add(() => afficherCommePanneau(etat), 0.45 + i * 0.05);
        });
    }

    /* Remplace le texte par des lettres au hasard qui se fixent de gauche à droite. */
    function afficherCommePanneau(element) {
        const final = element.textContent;
        const lettres = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789:';
        const etat = { avance: 0 };
        gsap.to(etat, {
            avance: final.length,
            duration: 0.6,
            ease: 'none',
            onUpdate: () => {
                const fixees = Math.floor(etat.avance);
                let texte = final.slice(0, fixees);
                for (let i = fixees; i < final.length; i++) {
                    texte += final[i] === ' ' ? ' ' : lettres[Math.floor(Math.random() * lettres.length)];
                }
                element.textContent = texte;
            },
            onComplete: () => { element.textContent = final; }
        });
    }

    /* Planning : les plaques glissent, puis chaque réservation se déplie depuis son heure de début. */
    function planning(tl) {
        if (!document.querySelector('.planning')) return;
        tl.from('.legende span', { opacity: 0, stagger: 0.05, duration: 0.3 }, 0.1)
          .from('.planning .nom-salle .plaque', { x: -16, opacity: 0, stagger: 0.04, duration: 0.4 }, 0.15)
          .from('.bloc.CONFIRMEE, .bloc.EN_ATTENTE', {
              scaleX: 0, opacity: 0, transformOrigin: 'left center',
              stagger: 0.03, duration: 0.55
          }, 0.3);
    }

    /* Listes, tableaux, panneaux : apparition en cascade (seulement les 20 premières lignes). */
    function listes(tl) {
        const lignes = Array.from(document.querySelectorAll('.resultats li, .tableau tbody tr:not(.cache)')).slice(0, 20);
        if (lignes.length) {
            tl.from(lignes, { y: 10, opacity: 0, stagger: 0.03, duration: 0.35 }, 0.15);
        }
        const panneaux = document.querySelectorAll('main > .carte, .barre-outils, .chiffres > div, .recapitulatif, .reservation > .carte');
        if (panneaux.length) {
            tl.from(panneaux, { y: 14, opacity: 0, stagger: 0.06, duration: 0.45 }, 0.1);
        }
    }

    /* Rapports : les chiffres défilent de 0 à leur valeur (format français : 12,5). */
    function chiffres(tl) {
        document.querySelectorAll('.chiffre[data-valeur]').forEach(element => {
            const cible = Number(element.dataset.valeur);
            const suffixe = element.dataset.suffixe || '';
            const decimales = Number.isInteger(cible) ? 0 : 1;
            const compteur = { valeur: 0 };
            tl.to(compteur, {
                valeur: cible,
                duration: 1.1,
                ease: 'power2.out',
                onUpdate: () => {
                    element.textContent = compteur.valeur.toLocaleString('fr-FR', {
                        minimumFractionDigits: decimales, maximumFractionDigits: decimales
                    }) + suffixe;
                }
            }, 0.25);
        });
    }
})();
