/*
 * RéservaSalles : améliorations côté navigateur (JavaScript sans bibliothèque).
 *
 * Principe : chaque fonction cherche dans la page les éléments qu'elle sait améliorer
 * (repérés par une classe ou un attribut data-...) et ne fait rien s'il n'y en a pas.
 * Sans JavaScript, toutes les pages fonctionnent quand même : ces fonctions ne font
 * qu'ajouter du confort. Les règles métier restent vérifiées par le serveur (Java).
 *
 * Le fichier est chargé avec "defer" : la page HTML est déjà construite quand il s'exécute.
 */

notifications();
confirmations();      // doit être enregistrée avant envoiUnique (voir les commentaires)
envoiUnique();
filtresTableaux();
trisTableaux();
compteurs();
compteurCaracteres();
motDePasseVisible();
rechercheGarderDuree();
recapitulatifReservation();
masquerReservationsPassees();
planning();

/* ------------------------------------------------------------------ */
/* Outils                                                              */
/* ------------------------------------------------------------------ */

/** "10:30" -> 630 (minutes depuis minuit) */
function enMinutes(heure) {
    const [h, m] = heure.split(':').map(Number);
    return h * 60 + m;
}

/** 630 -> "10:30" */
function enHeure(minutes) {
    const h = String(Math.floor(minutes / 60)).padStart(2, '0');
    const m = String(minutes % 60).padStart(2, '0');
    return h + ':' + m;
}

/** 150 -> "2 h 30" */
function enDuree(minutes) {
    const h = Math.floor(minutes / 60);
    const m = minutes % 60;
    if (h === 0) return m + ' min';
    return m === 0 ? h + ' h' : h + ' h ' + String(m).padStart(2, '0');
}

/** Minuscules et sans accents, pour comparer "Équipement" et "equipement". */
function simplifier(texte) {
    return texte.toLowerCase().normalize('NFD').replace(/[̀-ͯ]/g, '');
}

/* ------------------------------------------------------------------ */
/* Messages : bouton de fermeture, disparition automatique des succès  */
/* ------------------------------------------------------------------ */
function notifications() {
    document.querySelectorAll('.notifications .message').forEach(message => {
        const fermer = document.createElement('button');
        fermer.type = 'button';
        fermer.className = 'fermer';
        fermer.setAttribute('aria-label', 'Fermer le message');
        fermer.textContent = '×';
        fermer.addEventListener('click', () => retirer(message));
        message.append(fermer);

        // Un succès se ferme seul ; une erreur reste jusqu'à ce qu'on la lise et la ferme.
        if (message.classList.contains('succes')) {
            setTimeout(() => retirer(message), 6000);
        }
    });

    function retirer(message) {
        message.classList.add('sortie');
        setTimeout(() => message.remove(), 200);
    }
}

/* ------------------------------------------------------------------ */
/* Confirmation avant une action importante                            */
/* <button data-confirmer="Supprimer la salle « Amphi A » ?">         */
/* ------------------------------------------------------------------ */
function confirmations() {
    const fenetre = document.getElementById('confirmation');
    if (!fenetre) return;
    const texte = document.getElementById('confirmation-texte');
    const ok = document.getElementById('confirmation-ok');

    document.addEventListener('submit', evenement => {
        const formulaire = evenement.target;
        const bouton = evenement.submitter;
        if (!bouton || !bouton.dataset.confirmer || formulaire.dataset.confirme) return;

        evenement.preventDefault();               // on attend la réponse de l'utilisateur
        texte.textContent = bouton.dataset.confirmer;
        ok.textContent = bouton.textContent.trim();
        ok.className = bouton.classList.contains('danger') ? 'danger' : '';
        fenetre.showModal();

        fenetre.addEventListener('close', () => {
            if (fenetre.returnValue === 'oui') {
                formulaire.dataset.confirme = 'oui';
                formulaire.requestSubmit(bouton);  // renvoie le formulaire avec le même bouton
            }
        }, { once: true });
    });
}

/* ------------------------------------------------------------------ */
/* Un formulaire ne part qu'une fois : le bouton cliqué affiche un     */
/* indicateur et les boutons sont désactivés (pas de double clic).     */
/* ------------------------------------------------------------------ */
function envoiUnique() {
    document.addEventListener('submit', evenement => {
        if (evenement.defaultPrevented) return;   // annulé (ex. confirmation en attente)
        const formulaire = evenement.target;
        if (formulaire.method === 'dialog') return; // la fenêtre de confirmation n'envoie rien au serveur
        const bouton = evenement.submitter;
        // setTimeout : on désactive APRÈS que le navigateur a lu les valeurs du formulaire,
        // sinon le nom du bouton cliqué (ex. action=valider) ne serait pas envoyé.
        setTimeout(() => {
            formulaire.querySelectorAll('button').forEach(b => b.disabled = true);
            if (bouton) bouton.classList.add('en-cours');
        }, 0);
    });

    // Retour arrière du navigateur : la page revient du cache, on réactive les boutons.
    window.addEventListener('pageshow', evenement => {
        if (!evenement.persisted) return;
        document.querySelectorAll('button:disabled').forEach(b => b.disabled = false);
        document.querySelectorAll('.en-cours').forEach(b => b.classList.remove('en-cours'));
    });
}

/* ------------------------------------------------------------------ */
/* Filtre instantané : <input data-filtre="id-du-tableau">            */
/* ------------------------------------------------------------------ */
function filtresTableaux() {
    document.querySelectorAll('input[data-filtre]').forEach(champ => {
        const tableau = document.getElementById(champ.dataset.filtre);
        const compte = document.querySelector('[data-compte="' + champ.dataset.filtre + '"]');
        const lignes = Array.from(tableau.tBodies[0].rows);

        champ.addEventListener('input', () => {
            const recherche = simplifier(champ.value.trim());
            let visibles = 0;
            lignes.forEach(ligne => {
                const trouve = simplifier(ligne.textContent).includes(recherche);
                ligne.classList.toggle('cache', !trouve);
                if (trouve) visibles++;
            });
            if (compte) {
                compte.textContent = recherche === '' ? ''
                    : visibles === 0 ? 'Aucun résultat'
                    : visibles + ' sur ' + lignes.length;
            }
        });
    });
}

/* ------------------------------------------------------------------ */
/* Tri par colonne : <table data-triable>. Un clic sur l'en-tête trie, */
/* un second clic inverse l'ordre. Une cellule peut donner sa valeur   */
/* de tri dans data-tri (ex. la date au format 2027-01-12T09:00).     */
/* ------------------------------------------------------------------ */
function trisTableaux() {
    document.querySelectorAll('table[data-triable]').forEach(tableau => {
        const entetes = Array.from(tableau.tHead.rows[0].cells);
        entetes.forEach((th, colonne) => {
            if (th.textContent.trim() === '') return;      // colonne des boutons : pas de tri
            const bouton = document.createElement('button');
            bouton.type = 'button';
            bouton.className = 'tri';
            bouton.textContent = th.textContent;
            th.textContent = '';
            th.append(bouton);
            bouton.addEventListener('click', () => trier(colonne, th));
        });

        function trier(colonne, th) {
            const croissant = th.getAttribute('aria-sort') !== 'ascending';
            entetes.forEach(e => e.removeAttribute('aria-sort'));
            th.setAttribute('aria-sort', croissant ? 'ascending' : 'descending');

            const corps = tableau.tBodies[0];
            const lignes = Array.from(corps.rows);
            const valeur = ligne => {
                const cellule = ligne.cells[colonne];
                return cellule.dataset.tri ?? cellule.textContent.trim();
            };
            const nombres = lignes.every(l => valeur(l) === '' || !isNaN(Number(valeur(l))));
            lignes.sort((a, b) => {
                const resultat = nombres
                    ? Number(valeur(a)) - Number(valeur(b))
                    : valeur(a).localeCompare(valeur(b), 'fr', { sensitivity: 'base' });
                return croissant ? resultat : -resultat;
            });
            corps.append(...lignes);     // append déplace les lignes existantes dans le nouvel ordre
        }
    });
}

/* ------------------------------------------------------------------ */
/* Boutons − et + autour d'un champ nombre : <input data-compteur>     */
/* ------------------------------------------------------------------ */
function compteurs() {
    document.querySelectorAll('input[data-compteur]').forEach(champ => {
        const moins = creerBouton('−', 'Retirer un', -1);
        const plus = creerBouton('+', 'Ajouter un', 1);
        champ.before(moins);
        champ.after(plus);
        champ.addEventListener('input', majBoutons);
        majBoutons();

        function creerBouton(symbole, libelle, pas) {
            const bouton = document.createElement('button');
            bouton.type = 'button';            // "button" : ne soumet pas le formulaire
            bouton.textContent = symbole;
            bouton.setAttribute('aria-label', libelle);
            bouton.addEventListener('click', () => {
                const min = Number(champ.min || 0);
                const max = champ.max === '' ? Infinity : Number(champ.max);
                champ.value = Math.min(max, Math.max(min, Number(champ.value || 0) + pas));
                champ.dispatchEvent(new Event('input', { bubbles: true }));  // prévient le récapitulatif
            });
            return bouton;
        }

        function majBoutons() {
            const valeur = Number(champ.value || 0);
            moins.disabled = valeur <= Number(champ.min || 0);
            plus.disabled = champ.max !== '' && valeur >= Number(champ.max);
        }
    });
}

/* ------------------------------------------------------------------ */
/* Compteur de caractères sous un champ : <textarea maxlength data-compter> */
/* ------------------------------------------------------------------ */
function compteurCaracteres() {
    document.querySelectorAll('[data-compter]').forEach(champ => {
        const aide = document.createElement('span');
        aide.className = 'aide';
        aide.setAttribute('aria-live', 'polite');
        champ.after(aide);
        const maj = () => aide.textContent = champ.value.length + ' / ' + champ.maxLength + ' caractères';
        champ.addEventListener('input', maj);
        maj();
    });
}

/* ------------------------------------------------------------------ */
/* Bouton Afficher / Masquer à côté d'un mot de passe                  */
/* ------------------------------------------------------------------ */
function motDePasseVisible() {
    document.querySelectorAll('input[data-afficher]').forEach(champ => {
        const bouton = document.createElement('button');
        bouton.type = 'button';
        bouton.className = 'afficher';
        bouton.textContent = 'Afficher';
        bouton.setAttribute('aria-pressed', 'false');
        bouton.addEventListener('click', () => {
            const visible = champ.type === 'password';
            champ.type = visible ? 'text' : 'password';
            bouton.textContent = visible ? 'Masquer' : 'Afficher';
            bouton.setAttribute('aria-pressed', String(visible));
            champ.focus();
        });
        champ.parentElement.classList.add('avec-bouton');
        champ.after(bouton);
    });
}

/* ------------------------------------------------------------------ */
/* Recherche : changer l'heure de début déplace l'heure de fin         */
/* en gardant la même durée (2 h restent 2 h).                         */
/* ------------------------------------------------------------------ */
function rechercheGarderDuree() {
    const debut = document.querySelector('[data-garder-duree] [name="debut"]');
    const fin = document.querySelector('[data-garder-duree] [name="fin"]');
    if (!debut || !fin) return;

    let duree = enMinutes(fin.value || '10:00') - enMinutes(debut.value || '08:00');
    debut.addEventListener('change', () => {
        if (!debut.value) return;
        const nouvelleFin = Math.min(enMinutes(debut.value) + Math.max(duree, 30), 20 * 60);
        fin.value = enHeure(nouvelleFin);
    });
    fin.addEventListener('change', () => {
        if (debut.value && fin.value) duree = enMinutes(fin.value) - enMinutes(debut.value);
    });
}

/* ------------------------------------------------------------------ */
/* Formulaire de réservation : récapitulatif mis à jour en direct      */
/* (durée, remplissage de la salle, matériel choisi).                  */
/* ------------------------------------------------------------------ */
function recapitulatifReservation() {
    const formulaire = document.querySelector('form[data-capacite]');
    if (!formulaire) return;
    const capacite = Number(formulaire.dataset.capacite);
    const participants = formulaire.querySelector('[name="participants"]');
    const recap = {
        duree: document.getElementById('recap-duree'),
        participants: document.getElementById('recap-participants'),
        jauge: document.getElementById('recap-jauge'),
        alerte: document.getElementById('recap-alerte'),
        materiel: document.getElementById('recap-materiel'),
    };

    const debut = formulaire.querySelector('[name="debut"]').value;
    const fin = formulaire.querySelector('[name="fin"]').value;
    recap.duree.textContent = enDuree(enMinutes(fin) - enMinutes(debut));

    formulaire.addEventListener('input', maj);
    maj();

    function maj() {
        const nombre = Number(participants.value || 0);
        const taux = Math.min(100, Math.round(nombre * 100 / capacite));
        recap.participants.textContent = nombre + ' sur ' + capacite + ' places';
        recap.jauge.style.setProperty('--taux', taux + '%');
        recap.jauge.parentElement.classList.toggle('trop', nombre > capacite);
        recap.alerte.textContent = nombre > capacite ? 'Trop de participants pour cette salle.' : '';

        const choix = Array.from(formulaire.querySelectorAll('input[data-equipement]'))
            .filter(champ => Number(champ.value) > 0)
            .map(champ => champ.value + ' × ' + champ.dataset.equipement);
        recap.materiel.textContent = choix.length ? choix.join(', ') : 'Aucun';
    }
}

/* ------------------------------------------------------------------ */
/* Mes réservations : masquer les réservations passées (case à cocher) */
/* ------------------------------------------------------------------ */
function masquerReservationsPassees() {
    const caseACocher = document.getElementById('masquer-passees');
    if (!caseACocher) return;
    const passees = document.querySelectorAll('tr[data-passee="true"]');
    const maj = () => passees.forEach(ligne => ligne.classList.toggle('cache', caseACocher.checked));
    caseACocher.addEventListener('change', maj);
    maj();
}

/* ------------------------------------------------------------------ */
/* Planning : ligne « maintenant », choix de l'heure dans un créneau   */
/* libre, et raccourcis clavier ← → T.                                 */
/* ------------------------------------------------------------------ */
function planning() {
    const grille = document.querySelector('.planning');
    if (!grille) return;
    const OUVERTURE = 8 * 60;          // 8 h, en minutes
    const FERMETURE = 20 * 60;         // 20 h
    const JOURNEE = FERMETURE - OUVERTURE;

    // 1. Ligne rouge de l'heure actuelle (seulement sur le planning d'aujourd'hui)
    if (grille.dataset.aujourdhui === 'true') {
        const lignes = [];
        grille.querySelectorAll('.piste').forEach((piste, i) => {
            const ligne = document.createElement('div');
            ligne.className = 'maintenant';
            if (i === 0) ligne.append(document.createElement('span'));  // étiquette de l'heure, sur la règle
            piste.append(ligne);
            lignes.push(ligne);
        });
        const placer = () => {
            const date = new Date();
            const minutes = date.getHours() * 60 + date.getMinutes();
            const dedans = minutes >= OUVERTURE && minutes <= FERMETURE;
            lignes.forEach(ligne => {
                ligne.hidden = !dedans;
                ligne.style.left = ((minutes - OUVERTURE) * 100 / JOURNEE) + '%';
            });
            lignes[0].firstChild.textContent = enHeure(minutes);
        };
        placer();
        setInterval(placer, 60 * 1000);   // toutes les minutes
    }

    // 2. Créneau libre : un aperçu suit la souris, par pas de 30 min (au plus 2 h).
    // dernierQuitte : l'aperçu que la souris vient de quitter, sa place à l'écran et quand,
    // pour qu'en passant d'une salle à l'autre l'aperçu glisse d'une ligne à l'autre.
    let dernierQuitte = null;
    grille.querySelectorAll('a.bloc.libre').forEach(lien => {
        const debutLibre = enMinutes(lien.dataset.debut);
        const finLibre = enMinutes(lien.dataset.fin);
        const apercu = document.createElement('span');
        apercu.className = 'fantome';
        apercu.setAttribute('aria-hidden', 'true');
        lien.append(apercu);
        let debutAffiche;
        afficher(debutLibre);

        // Entrée de la souris :
        //  - depuis un autre créneau libre quitté à l'instant (la souris passe d'une salle à
        //    l'autre) : l'aperçu part de la place de l'ancien et glisse jusqu'ici ;
        //  - par un côté (en glissant le long de la ligne) : il apparaît sous la souris ;
        //  - sinon : il part du début du créneau et glisse jusqu'à la souris.
        // Ensuite il suit la souris de pas en pas.
        lien.addEventListener('mouseenter', evenement => {
            apercu.classList.remove('efface');
            const debut = debutSous(evenement);
            const precedent = dernierQuitte;
            if (precedent && precedent.apercu !== apercu && performance.now() - precedent.quand < 500) {
                volerDepuis(precedent, debut);
            } else if (entreParUnCote(evenement)) {
                poserSansGlisser(debut);
            } else {
                poserSansGlisser(debutLibre);
                deplacer(debut);
            }
        });
        lien.addEventListener('mousemove', evenement => deplacer(debutSous(evenement)));
        lien.addEventListener('mouseleave', () => {
            dernierQuitte = { apercu, zone: apercu.getBoundingClientRect(), quand: performance.now() };
        });
        // Au clavier, l'aperçu montre le début du créneau, comme le lien.
        lien.addEventListener('focus', () => {
            if (!lien.matches(':hover')) poserSansGlisser(debutLibre);
        });

        // Vrai si le bord du créneau le plus proche de la souris est le gauche ou le droit
        function entreParUnCote(evenement) {
            const zone = lien.getBoundingClientRect();
            const cote = Math.min(evenement.clientX - zone.left, zone.right - evenement.clientX);
            const hautBas = Math.min(evenement.clientY - zone.top, zone.bottom - evenement.clientY);
            return cote < hautBas;
        }

        function poserSansGlisser(debut) {
            apercu.classList.add('immobile');
            afficher(debut);
            apercu.offsetWidth;   // force le navigateur à appliquer la position avant de remettre le glissement
            apercu.classList.remove('immobile');
        }

        // L'ancien aperçu disparaît d'un coup ; le nouveau est posé à sa place à l'écran
        // (décalage « translate », sans transition), puis le décalage revient à zéro en glissant.
        function volerDepuis(precedent, debut) {
            precedent.apercu.classList.add('efface');
            apercu.classList.add('immobile');
            afficher(debut);
            const arrivee = apercu.getBoundingClientRect();
            const dx = precedent.zone.left - arrivee.left;
            const dy = precedent.zone.top - arrivee.top;
            apercu.style.translate = dx + 'px ' + dy + 'px';
            apercu.offsetWidth;   // applique le décalage avant de remettre le glissement
            apercu.classList.remove('immobile');
            apercu.style.translate = '';
            if (Math.abs(dx) > 1) pencher(dx < 0 ? '-7deg' : '7deg');
        }

        // Relance l'animation « trainee », qui penche l'aperçu dans le sens du mouvement
        function pencher(angle) {
            apercu.style.setProperty('--penche', angle);
            apercu.classList.remove('trainee');
            apercu.offsetWidth;   // relance l'animation même si elle n'était pas finie
            apercu.classList.add('trainee');
        }

        // Glisse vers un autre pas. La transition de « left » dépasse un peu la cible puis revient
        // (style.css) ; l'animation « trainee » penche l'aperçu dans le sens du mouvement.
        function deplacer(debut) {
            if (debut === debutAffiche) return;
            pencher(debut > debutAffiche ? '-7deg' : '7deg');
            afficher(debut);
        }

        // Début (en minutes, par pas de 30 min) sous la souris
        function debutSous(evenement) {
            const zone = lien.getBoundingClientRect();
            const proportion = (evenement.clientX - zone.left) / zone.width;
            const minute = debutLibre + proportion * (finLibre - debutLibre);
            return Math.max(debutLibre, Math.min(Math.floor(minute / 30) * 30, finLibre - 30));
        }

        function afficher(debut) {
            debutAffiche = debut;
            const fin = Math.min(debut + 120, finLibre);
            apercu.style.left = ((debut - debutLibre) * 100 / (finLibre - debutLibre)) + '%';
            apercu.style.width = ((fin - debut) * 100 / (finLibre - debutLibre)) + '%';
            apercu.textContent = enHeure(debut) + ' – ' + enHeure(fin);
            const url = new URL(lien.href);
            url.searchParams.set('debut', enHeure(debut));
            url.searchParams.set('fin', enHeure(fin));
            lien.href = url;
        }
    });

    // 3. Raccourcis clavier (sauf pendant la saisie dans un champ)
    document.addEventListener('keydown', evenement => {
        if (evenement.target.closest('input, textarea, select') || evenement.ctrlKey || evenement.altKey) return;
        const cible = { ArrowLeft: 'precedent', ArrowRight: 'suivant', t: 'aujourdhui', T: 'aujourdhui' }[evenement.key];
        const lien = cible && document.querySelector('[data-raccourci="' + cible + '"]');
        if (lien) lien.click();
    });
}
