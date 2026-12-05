<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Planning" scope="request"/>
<c:set var="rubrique" value="planning" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<c:set var="moi" value="${sessionScope.utilisateur}"/>

<div class="entete-page">
    <div>
        <p class="surtitre">Planning des salles · 8 h – 20 h</p>
        <h1><c:out value="${jourTexte}"/></h1>
        <p class="sous-titre">Survolez un créneau libre pour choisir l'heure, puis cliquez pour réserver.
            Raccourcis : ← et → pour changer de jour, T pour aujourd'hui.</p>
    </div>
    <%-- data-raccourci : app.js déclenche ces liens avec les touches ← → et T --%>
    <nav class="navigation-jours" aria-label="Changer de jour">
        <a class="bouton secondaire petit" data-raccourci="precedent" href="<c:url value='/planning?date=${jourPrecedent}'/>">Veille</a>
        <a class="bouton secondaire petit" data-raccourci="aujourdhui" href="<c:url value='/planning?date=${aujourdHui}'/>">Aujourd'hui</a>
        <a class="bouton secondaire petit" data-raccourci="suivant" href="<c:url value='/planning?date=${jourSuivant}'/>">Lendemain</a>
        <form method="get" action="<c:url value='/planning'/>">
            <input type="date" name="date" value="${jour}" onchange="this.form.submit()" aria-label="Choisir un jour">
        </form>
    </nav>
</div>

<div class="legende">
    <span><i class="pastille CONFIRMEE"></i>Confirmée</span>
    <span><i class="pastille EN_ATTENTE"></i>En attente de validation</span>
    <span><i class="pastille libre"></i>Libre</span>
    <c:if test="${estAujourdHui}"><span><i class="pastille maintenant"></i>Maintenant</span></c:if>
</div>

<%-- data-aujourdhui : app.js n'ajoute la ligne « maintenant » que sur le planning du jour --%>
<div class="planning" data-aujourdhui="${estAujourdHui}">
    <div class="planning-contenu">
        <%-- Règle des heures : 8 h à 20 h, une graduation par heure --%>
        <div class="ligne-planning regle">
            <div class="nom-salle"></div>
            <div class="piste">
                <c:forEach var="h" begin="8" end="19">
                    <span class="heure" style="left: ${(h - 8) * 100 / 12}%">${h} h</span>
                </c:forEach>
            </div>
        </div>

        <c:forEach var="ligne" items="${lignes}" varStatus="rangee">
            <div class="ligne-planning">
                <div class="nom-salle">
                    <div class="plaque">
                        <span>
                            <span class="nom"><c:out value="${ligne.salle.nom}"/></span>
                            <span class="lieu"><c:out value="${ligne.salle.batiment}"/></span>
                        </span>
                        <span class="places">${ligne.salle.capacite}</span>
                    </div>
                </div>
                <div class="piste">
                    <c:forEach var="b" items="${ligne.blocs}">
                        <c:set var="position" value="left: ${b.gauche}%; width: ${b.largeur}%"/>
                        <c:choose>
                            <%-- Créneau libre et à venir : lien vers le formulaire pré-rempli.
                                 data-debut / data-fin : les bornes du créneau libre, pour app.js. --%>
                            <c:when test="${b.libre and b.reservable}">
                                <c:url var="lien" value="/reservations/nouvelle">
                                    <c:param name="salleId" value="${ligne.salle.id}"/>
                                    <c:param name="date" value="${jour}"/>
                                    <c:param name="debut" value="${b.debut}"/>
                                    <c:param name="fin" value="${b.finProposee}"/>
                                    <%-- origine : le bouton Retour du formulaire revient sur ce planning --%>
                                    <c:param name="origine" value="planning"/>
                                </c:url>
                                <a class="bloc libre" style="${position}" href="${lien}"
                                   data-debut="${b.debut}" data-fin="${b.fin}"
                                   aria-label="Réserver <c:out value='${ligne.salle.nom}'/>, libre de ${b.debut} à ${b.fin}"></a>
                            </c:when>
                            <c:when test="${b.libre}">
                                <div class="bloc passe" style="${position}" title="Créneau passé"></div>
                            </c:when>
                            <c:otherwise>
                                <%-- Le motif n'est montré qu'à l'administrateur et à l'auteur de la réservation --%>
                                <c:set var="mien" value="${b.reservation.utilisateur.id == moi.id}"/>
                                <div class="bloc ${b.reservation.statut} ${mien ? 'mien' : ''}"
                                     style="${position}; --i: ${rangee.index}"
                                     title="${b.debut} – ${b.fin} : ${b.reservation.statut.libelle}">
                                    <span class="horaire">${b.debut} – ${b.fin}</span>
                                    <span class="motif">
                                        <c:choose>
                                            <c:when test="${moi.admin or mien}"><c:out value="${b.reservation.motif}"/></c:when>
                                            <c:otherwise>Occupé</c:otherwise>
                                        </c:choose>
                                    </span>
                                    <c:if test="${moi.admin}">
                                        <span class="auteur"><c:out value="${b.reservation.utilisateur.nomComplet}"/></span>
                                    </c:if>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>
                </div>
            </div>
        </c:forEach>
    </div>
</div>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
