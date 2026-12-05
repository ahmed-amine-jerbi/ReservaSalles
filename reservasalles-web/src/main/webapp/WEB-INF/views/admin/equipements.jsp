<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Équipements" scope="request"/>
<c:set var="rubrique" value="equipements" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<div class="entete-page">
    <div>
        <p class="surtitre">Administration</p>
        <h1>Équipements</h1>
        <p class="sous-titre">Le stock total est partagé entre toutes les réservations d'un même créneau.</p>
    </div>
</div>

<c:set var="e" value="${equipementAModifier}"/>
<form method="post" action="<c:url value='/admin/equipements'/>" class="carte grille-formulaire" id="formulaire-equipement">
    <h2 class="pleine-largeur">
        <c:choose>
            <c:when test="${empty e}">Ajouter un équipement</c:when>
            <c:otherwise>Modifier « <c:out value="${e.nom}"/> »</c:otherwise>
        </c:choose>
    </h2>
    <c:if test="${not empty e}">
        <input type="hidden" name="id" value="${e.id}">
    </c:if>

    <div>
        <label for="nom">Nom</label>
        <input id="nom" name="nom" maxlength="100" value="<c:out value='${e.nom}'/>" required
               placeholder="Rallonge électrique" ${not empty e ? 'autofocus' : ''}>
    </div>
    <div>
        <label for="quantiteTotale">Stock total</label>
        <span class="compteur">
            <input type="number" id="quantiteTotale" name="quantiteTotale" min="0"
                   value="${empty e ? '1' : e.quantiteTotale}" required data-compteur>
        </span>
    </div>
    <div class="pleine-largeur">
        <label for="description">Description</label>
        <input id="description" name="description" maxlength="500" value="<c:out value='${e.description}'/>">
    </div>
    <div class="actions pleine-largeur">
        <c:if test="${not empty e}">
            <a href="<c:url value='/admin/equipements'/>">Annuler la modification</a>
        </c:if>
        <button type="submit" name="action" value="${empty e ? 'creer' : 'modifier'}">
            ${empty e ? 'Ajouter l\'équipement' : 'Enregistrer'}
        </button>
    </div>
</form>

<div class="barre-outils">
    <div class="filtre">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg>
        <input type="search" data-filtre="table-equipements" placeholder="Filtrer les équipements..." aria-label="Filtrer les équipements">
    </div>
    <span class="compte-resultats" data-compte="table-equipements" aria-live="polite"></span>
</div>
<div class="tableau">
    <table id="table-equipements" data-triable>
        <thead>
        <tr><th>Nom</th><th>Description</th><th class="nombre">Stock total</th><th></th></tr>
        </thead>
        <tbody>
        <c:forEach var="equip" items="${equipements}">
            <tr>
                <td><strong><c:out value="${equip.nom}"/></strong></td>
                <td><c:out value="${equip.description}"/></td>
                <td class="nombre">${equip.quantiteTotale}</td>
                <td class="boutons">
                    <a href="<c:url value='/admin/equipements?modifier=${equip.id}'/>#formulaire-equipement">Modifier</a>
                    <form method="post" action="<c:url value='/admin/equipements'/>">
                        <input type="hidden" name="id" value="${equip.id}">
                        <button type="submit" name="action" value="supprimer" class="danger petit"
                                data-confirmer="Supprimer l'équipement « <c:out value='${equip.nom}'/> » ?">Supprimer</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
