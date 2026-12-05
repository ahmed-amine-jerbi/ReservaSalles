<%-- En-tête commun : inclus en haut de chaque page avec <jsp:include>.
     La page appelante choisit son titre et sa rubrique (pour surligner le menu) :
     <c:set var="titre" value="..." scope="request"/> <c:set var="rubrique" value="planning" scope="request"/> --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <%-- Thème sombre : le navigateur peint en sombre dès le premier instant (pas d'éclair blanc) --%>
    <meta name="color-scheme" content="dark">
    <title><c:out value="${titre}"/> - RéservaSalles</title>
    <link rel="stylesheet" href="<c:url value='/static/css/style.css'/>">
    <%-- defer : les scripts s'exécutent dans cet ordre, une fois la page construite.
         gsap : bibliothèque d'animation ; app.js : confort d'utilisation ; animations.js : entrées de page ;
         effets.js : effets qui suivent la souris. --%>
    <script src="<c:url value='/static/vendor/gsap.min.js'/>" defer></script>
    <script src="<c:url value='/static/js/app.js'/>" defer></script>
    <script src="<c:url value='/static/js/animations.js'/>" defer></script>
    <script src="<c:url value='/static/js/effets.js'/>" defer></script>
</head>
<body>
<%-- Décor du fond, purement visuel (aria-hidden : ignoré par les lecteurs d'écran) : le plan
     quadrillé du campus, parcouru en continu par des itinéraires lumineux, et un halo qui suit
     la souris (placé par effets.js). Dessiné par style.css, partie 10.
     --ligne : numéro de la ligne du quadrillage suivie (carreaux de 48 px). Les traits horizontaux
     passent sous la zone du titre des pages, pour ne pas barrer leur texte ; ailleurs ils passent
     surtout derrière les cartes. --%>
<div class="decor" aria-hidden="true">
    <span class="itineraire horizontal" style="--ligne: 5; --duree: 14s; --depart: -2s"></span>
    <span class="itineraire horizontal signal" style="--ligne: 9; --duree: 19s; --depart: -11s"></span>
    <span class="itineraire horizontal" style="--ligne: 12; --duree: 16s; --depart: -7s"></span>
    <span class="itineraire horizontal" style="--ligne: 16; --duree: 22s; --depart: -15s"></span>
    <span class="itineraire vertical" style="--ligne: 1; --duree: 12s; --depart: -4s"></span>
    <span class="itineraire vertical signal" style="--ligne: 13; --duree: 15s; --depart: -9s"></span>
    <span class="itineraire vertical" style="--ligne: 25; --duree: 13s; --depart: -1s"></span>
    <span class="halo"></span>
</div>
<header class="barre">
    <a class="logo" href="<c:url value='/'/>"><span class="logo-repere" aria-hidden="true">R</span>RéservaSalles</a>

    <c:if test="${not empty sessionScope.utilisateur}">
        <nav aria-label="Menu principal">
            <c:choose>
                <c:when test="${sessionScope.utilisateur.admin}">
                    <a href="<c:url value='/admin/reservations'/>" class="${rubrique == 'demandes' ? 'actif' : ''}">
                        Demandes
                        <c:if test="${nbEnAttente gt 0}">
                            <span class="compteur-menu" title="${nbEnAttente} en attente">${nbEnAttente}</span>
                        </c:if>
                    </a>
                    <a href="<c:url value='/planning'/>" class="${rubrique == 'planning' ? 'actif' : ''}">Planning</a>
                    <a href="<c:url value='/admin/salles'/>" class="${rubrique == 'salles' ? 'actif' : ''}">Salles</a>
                    <a href="<c:url value='/admin/equipements'/>" class="${rubrique == 'equipements' ? 'actif' : ''}">Équipements</a>
                    <a href="<c:url value='/admin/utilisateurs'/>" class="${rubrique == 'comptes' ? 'actif' : ''}">Comptes</a>
                    <a href="<c:url value='/admin/rapports'/>" class="${rubrique == 'rapports' ? 'actif' : ''}">Rapports</a>
                </c:when>
                <c:otherwise>
                    <a href="<c:url value='/planning'/>" class="${rubrique == 'planning' ? 'actif' : ''}">Planning</a>
                    <a href="<c:url value='/salles'/>" class="${rubrique == 'recherche' ? 'actif' : ''}">Réserver une salle</a>
                    <a href="<c:url value='/reservations'/>" class="${rubrique == 'mes-reservations' ? 'actif' : ''}">Mes réservations</a>
                </c:otherwise>
            </c:choose>
        </nav>
        <div class="compte">
            <span class="compte-nom">
                <c:out value="${sessionScope.utilisateur.nomComplet}"/>
                <small>${sessionScope.utilisateur.admin ? 'Administrateur' : 'Utilisateur'}</small>
            </span>
            <form method="post" action="<c:url value='/logout'/>">
                <button type="submit" class="secondaire petit">Déconnexion</button>
            </form>
        </div>
    </c:if>
</header>

<%-- Messages : "flash" après un redirect, ou erreur posée par la Servlet avant un forward.
     role="status" / "alert" : les lecteurs d'écran annoncent le message. --%>
<div class="notifications">
    <c:if test="${not empty succes}">
        <div class="message succes" role="status"><p><c:out value="${succes}"/></p></div>
    </c:if>
    <c:if test="${not empty erreur}">
        <div class="message erreur" role="alert"><p><c:out value="${erreur}"/></p></div>
    </c:if>
</div>

<main>
