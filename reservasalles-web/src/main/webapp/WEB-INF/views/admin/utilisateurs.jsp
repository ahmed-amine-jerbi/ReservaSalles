<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Comptes" scope="request"/>
<c:set var="rubrique" value="comptes" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<div class="entete-page">
    <div>
        <p class="surtitre">Administration</p>
        <h1>Comptes</h1>
        <p class="sous-titre">Un compte désactivé ne peut plus se connecter ; ses réservations sont conservées.</p>
    </div>
</div>

<form method="post" action="<c:url value='/admin/utilisateurs'/>" class="carte grille-formulaire trois-colonnes">
    <h2 class="pleine-largeur">Créer un compte</h2>
    <div>
        <label for="prenom">Prénom</label>
        <input id="prenom" name="prenom" maxlength="100" autocomplete="off" required>
    </div>
    <div>
        <label for="nom">Nom</label>
        <input id="nom" name="nom" maxlength="100" autocomplete="off" required>
    </div>
    <div>
        <label for="email">Email</label>
        <input type="email" id="email" name="email" maxlength="150" autocomplete="off" required placeholder="user5@esen.tn">
    </div>
    <div>
        <label for="motDePasse">Mot de passe <span class="precision">6 caractères minimum</span></label>
        <div>
            <input type="password" id="motDePasse" name="motDePasse" minlength="6" autocomplete="new-password" required data-afficher>
        </div>
    </div>
    <div>
        <label for="role">Rôle</label>
        <select id="role" name="role">
            <c:forEach var="r" items="${roles}">
                <option value="${r}">${r == 'ADMINISTRATEUR' ? 'Administrateur' : 'Utilisateur'}</option>
            </c:forEach>
        </select>
    </div>
    <div class="actions en-ligne">
        <button type="submit" name="action" value="creer">Créer le compte</button>
    </div>
</form>

<div class="barre-outils">
    <div class="filtre">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg>
        <input type="search" data-filtre="table-comptes" placeholder="Filtrer par nom, email, rôle..." aria-label="Filtrer les comptes">
    </div>
    <span class="compte-resultats" data-compte="table-comptes" aria-live="polite"></span>
</div>
<div class="tableau">
    <table id="table-comptes" data-triable>
        <thead>
        <tr><th>Nom</th><th>Email</th><th>Rôle</th><th>État</th><th></th></tr>
        </thead>
        <tbody>
        <c:forEach var="u" items="${utilisateurs}">
            <tr class="${u.actif ? '' : 'inactif'}">
                <td><c:out value="${u.nomComplet}"/></td>
                <td><c:out value="${u.email}"/></td>
                <td>${u.admin ? 'Administrateur' : 'Utilisateur'}</td>
                <td><span class="badge ${u.actif ? 'CONFIRMEE' : 'ANNULEE'}">${u.actif ? 'Actif' : 'Désactivé'}</span></td>
                <td class="boutons">
                    <%-- Pas d'action sur son propre compte (le service le refuse aussi) --%>
                    <c:if test="${u.id != sessionScope.utilisateur.id}">
                        <form method="post" action="<c:url value='/admin/utilisateurs'/>">
                            <input type="hidden" name="id" value="${u.id}">
                            <button type="submit" name="action" value="role" class="secondaire petit"
                                    data-confirmer="Changer le rôle de <c:out value='${u.nomComplet}'/> en ${u.admin ? 'utilisateur' : 'administrateur'} ?">
                                ${u.admin ? 'Passer utilisateur' : 'Passer administrateur'}
                            </button>
                            <c:choose>
                                <c:when test="${u.actif}">
                                    <button type="submit" name="action" value="activer" class="danger petit"
                                            data-confirmer="Désactiver le compte de <c:out value='${u.nomComplet}'/> ? Cette personne ne pourra plus se connecter.">Désactiver</button>
                                </c:when>
                                <c:otherwise>
                                    <button type="submit" name="action" value="activer" class="secondaire petit">Réactiver</button>
                                </c:otherwise>
                            </c:choose>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
