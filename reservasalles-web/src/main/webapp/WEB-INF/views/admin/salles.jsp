<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Salles" scope="request"/>
<c:set var="rubrique" value="salles" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<div class="entete-page">
    <div>
        <p class="surtitre">Administration</p>
        <h1>Salles</h1>
        <p class="sous-titre">Une salle désactivée n'est plus proposée à la réservation. Une salle qui a déjà
            des réservations ne peut pas être supprimée : désactivez-la.</p>
    </div>
</div>

<%-- Le même formulaire sert à l'ajout et à la modification (si salleAModifier est fourni) --%>
<c:set var="s" value="${salleAModifier}"/>
<form method="post" action="<c:url value='/admin/salles'/>" class="carte grille-formulaire" id="formulaire-salle">
    <h2 class="pleine-largeur">
        <c:choose>
            <c:when test="${empty s}">Ajouter une salle</c:when>
            <c:otherwise>Modifier « <c:out value="${s.nom}"/> »</c:otherwise>
        </c:choose>
    </h2>
    <c:if test="${not empty s}">
        <input type="hidden" name="id" value="${s.id}">
    </c:if>

    <div>
        <label for="nom">Nom</label>
        <input id="nom" name="nom" maxlength="100" value="<c:out value='${s.nom}'/>" required
               placeholder="Salle B16" ${not empty s ? 'autofocus' : ''}>
    </div>
    <div>
        <label for="batiment">Bâtiment</label>
        <input id="batiment" name="batiment" maxlength="100" value="<c:out value='${s.batiment}'/>" required
               placeholder="Bâtiment B" list="batiments">
        <%-- Suggestions : les bâtiments déjà connus --%>
        <datalist id="batiments">
            <c:forEach var="b" items="${batiments}"><option value="<c:out value='${b}'/>"></c:forEach>
        </datalist>
    </div>
    <div>
        <label for="capacite">Capacité (places)</label>
        <input type="number" id="capacite" name="capacite" min="1" value="${empty s ? '' : s.capacite}" required>
    </div>
    <div class="pleine-largeur">
        <label for="description">Description</label>
        <input id="description" name="description" maxlength="500" value="<c:out value='${s.description}'/>"
               placeholder="Équipement fixe, particularités...">
    </div>
    <label class="case pleine-largeur">
        <input type="checkbox" name="active" ${empty s or s.active ? 'checked' : ''}> Salle disponible à la réservation
    </label>
    <div class="actions pleine-largeur">
        <c:if test="${not empty s}">
            <a href="<c:url value='/admin/salles'/>">Annuler la modification</a>
        </c:if>
        <button type="submit" name="action" value="${empty s ? 'creer' : 'modifier'}">
            ${empty s ? 'Ajouter la salle' : 'Enregistrer'}
        </button>
    </div>
</form>

<div class="barre-outils">
    <div class="filtre">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg>
        <input type="search" data-filtre="table-salles" placeholder="Filtrer par nom, bâtiment..." aria-label="Filtrer les salles">
    </div>
    <span class="compte-resultats" data-compte="table-salles" aria-live="polite"></span>
</div>
<div class="tableau">
    <table id="table-salles" data-triable>
        <thead>
        <tr><th>Nom</th><th>Bâtiment</th><th class="nombre">Places</th><th>Description</th><th>État</th><th></th></tr>
        </thead>
        <tbody>
        <c:forEach var="salle" items="${salles}">
            <tr class="${salle.active ? '' : 'inactif'}">
                <td><strong><c:out value="${salle.nom}"/></strong></td>
                <td><c:out value="${salle.batiment}"/></td>
                <td class="nombre">${salle.capacite}</td>
                <td><c:out value="${salle.description}"/></td>
                <td><span class="badge ${salle.active ? 'CONFIRMEE' : 'ANNULEE'}">${salle.active ? 'Disponible' : 'Désactivée'}</span></td>
                <td class="boutons">
                    <a href="<c:url value='/admin/salles?modifier=${salle.id}'/>#formulaire-salle">Modifier</a>
                    <form method="post" action="<c:url value='/admin/salles'/>">
                        <input type="hidden" name="id" value="${salle.id}">
                        <button type="submit" name="action" value="activer" class="secondaire petit">
                            ${salle.active ? 'Désactiver' : 'Activer'}
                        </button>
                        <button type="submit" name="action" value="supprimer" class="danger petit"
                                data-confirmer="Supprimer définitivement la salle « <c:out value='${salle.nom}'/> » ?">Supprimer</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
