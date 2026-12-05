<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titre" value="Demandes de réservation" scope="request"/>
<c:set var="rubrique" value="demandes" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<div class="entete-page">
    <div>
        <p class="surtitre">Administration</p>
        <h1>Demandes de réservation</h1>
        <p class="sous-titre">Validez ou refusez les demandes en attente. Une demande validée bloque la salle
            et le matériel sur son créneau.</p>
    </div>
    <%-- Filtre par statut : simples liens GET --%>
    <nav class="onglets" aria-label="Filtrer par statut">
        <c:forEach var="s" items="${statuts}">
            <a href="<c:url value='/admin/reservations?statut=${s}'/>" class="${filtre == s.name() ? 'actif' : ''}">${s.libelle}</a>
        </c:forEach>
        <a href="<c:url value='/admin/reservations?statut=TOUS'/>" class="${filtre == 'TOUS' ? 'actif' : ''}">Toutes</a>
    </nav>
</div>

<c:choose>
    <c:when test="${empty reservations}">
        <div class="vide">
            <strong>Rien dans cette catégorie</strong>
            <p>Les nouvelles demandes des utilisateurs apparaîtront dans l'onglet « En attente ».</p>
            <a class="bouton secondaire" href="<c:url value='/planning'/>">Voir le planning</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="barre-outils">
            <div class="filtre">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg>
                <input type="search" data-filtre="table-demandes" placeholder="Filtrer par salle, demandeur, motif..." aria-label="Filtrer les demandes">
            </div>
            <span class="compte-resultats" data-compte="table-demandes" aria-live="polite">${reservations.size()} réservation${reservations.size() gt 1 ? 's' : ''}</span>
        </div>
        <div class="tableau">
            <table id="table-demandes" data-triable>
                <thead>
                <tr><th>Date</th><th>Horaire</th><th>Salle</th><th>Demandeur</th><th class="nombre">Pers.</th>
                    <th>Motif</th><th>Matériel</th><th>Statut</th><th></th></tr>
                </thead>
                <tbody>
                <c:forEach var="r" items="${reservations}">
                    <tr>
                        <td data-tri="${r.debut}"><fmt:formatDate value="${r.debutDate}" pattern="EEE dd/MM/yyyy"/></td>
                        <td><fmt:formatDate value="${r.debutDate}" pattern="HH:mm"/> – <fmt:formatDate value="${r.finDate}" pattern="HH:mm"/></td>
                        <td><c:out value="${r.salle.nom}"/></td>
                        <td><c:out value="${r.utilisateur.nomComplet}"/></td>
                        <td class="nombre">${r.nbParticipants}</td>
                        <td><c:out value="${r.motif}"/></td>
                        <td>
                            <c:forEach var="l" items="${r.lignes}" varStatus="etat">
                                ${l.quantite} × <c:out value="${l.equipement.nom}"/><c:if test="${not etat.last}">, </c:if>
                            </c:forEach>
                        </td>
                        <td><span class="badge ${r.statut}">${r.statut.libelle}</span></td>
                        <td class="boutons">
                            <c:if test="${r.statut == 'EN_ATTENTE'}">
                                <form method="post" action="<c:url value='/admin/reservations'/>">
                                    <input type="hidden" name="id" value="${r.id}">
                                    <button type="submit" name="action" value="valider" class="petit">Valider</button>
                                    <button type="submit" name="action" value="refuser" class="danger petit"
                                            data-confirmer="Refuser la demande de <c:out value='${r.utilisateur.nomComplet}'/> pour « <c:out value='${r.salle.nom}'/> » ?">Refuser</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
