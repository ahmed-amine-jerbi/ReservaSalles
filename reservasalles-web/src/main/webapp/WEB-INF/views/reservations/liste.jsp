<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titre" value="Mes réservations" scope="request"/>
<c:set var="rubrique" value="mes-reservations" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<div class="entete-page">
    <div>
        <p class="surtitre">Mon espace</p>
        <h1>Mes réservations</h1>
    </div>
    <a class="bouton" href="<c:url value='/salles'/>">Réserver une salle</a>
</div>

<c:choose>
    <c:when test="${empty reservations}">
        <div class="vide">
            <strong>Aucune réservation pour l'instant</strong>
            <p>Cherchez une salle libre sur un créneau, ou choisissez-en une dans le planning.</p>
            <a class="bouton" href="<c:url value='/salles'/>">Chercher une salle libre</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="barre-outils">
            <div class="filtre">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg>
                <input type="search" data-filtre="table-reservations" placeholder="Filtrer par salle, motif, statut..." aria-label="Filtrer les réservations">
            </div>
            <span class="compte-resultats" data-compte="table-reservations" aria-live="polite"></span>
            <%-- app.js masque les lignes data-passee="true" tant que la case est cochée --%>
            <label class="case"><input type="checkbox" id="masquer-passees" checked> Masquer les réservations passées</label>
        </div>

        <div class="tableau">
            <table id="table-reservations" data-triable>
                <thead>
                <tr><th>Date</th><th>Horaire</th><th>Salle</th><th>Motif</th><th>Matériel</th><th>Statut</th><th></th></tr>
                </thead>
                <tbody>
                <c:forEach var="r" items="${reservations}">
                    <tr data-passee="${r.passee}">
                        <%-- data-tri : la date au format 2027-01-12T09:00, qui se trie correctement --%>
                        <td data-tri="${r.debut}"><fmt:formatDate value="${r.debutDate}" pattern="EEE dd/MM/yyyy"/></td>
                        <td><fmt:formatDate value="${r.debutDate}" pattern="HH:mm"/> – <fmt:formatDate value="${r.finDate}" pattern="HH:mm"/></td>
                        <td><c:out value="${r.salle.nom}"/></td>
                        <td><c:out value="${r.motif}"/></td>
                        <td>
                            <c:forEach var="l" items="${r.lignes}" varStatus="etat">
                                ${l.quantite} × <c:out value="${l.equipement.nom}"/><c:if test="${not etat.last}">, </c:if>
                            </c:forEach>
                        </td>
                        <td><span class="badge ${r.statut}">${r.statut.libelle}</span></td>
                        <td class="boutons">
                            <c:choose>
                                <%-- Bouton seulement pour une réservation active et à venir
                                     (Reservation.isAnnulable) ; le service revérifie de toute façon. --%>
                                <c:when test="${r.annulable}">
                                    <form method="post" action="<c:url value='/reservations'/>">
                                        <input type="hidden" name="id" value="${r.id}">
                                        <button type="submit" class="danger petit"
                                                data-confirmer="Annuler la réservation de « <c:out value='${r.salle.nom}'/> » ? La salle redeviendra libre.">Annuler</button>
                                    </form>
                                </c:when>
                                <%-- Réservation passée : refaire la même demande un autre jour --%>
                                <c:when test="${r.passee}">
                                    <c:url var="lienRefaire" value="/salles">
                                        <c:param name="debut"><fmt:formatDate value="${r.debutDate}" pattern="HH:mm"/></c:param>
                                        <c:param name="fin"><fmt:formatDate value="${r.finDate}" pattern="HH:mm"/></c:param>
                                        <c:param name="participants" value="${r.nbParticipants}"/>
                                    </c:url>
                                    <a href="${lienRefaire}">Réserver de nouveau</a>
                                </c:when>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
