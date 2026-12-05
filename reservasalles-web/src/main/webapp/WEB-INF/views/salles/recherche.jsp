<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Réserver une salle" scope="request"/>
<c:set var="rubrique" value="recherche" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<div class="entete-page">
    <div>
        <p class="surtitre">Étape 1 sur 2 · Le créneau</p>
        <h1>Réserver une salle</h1>
        <p class="sous-titre">Indiquez le créneau et le nombre de participants : seules les salles libres
            et assez grandes sont proposées. Vous pouvez aussi choisir un créneau directement dans le
            <a href="<c:url value='/planning'/>">planning</a>.</p>
    </div>
</div>

<%-- data-garder-duree : app.js décale l'heure de fin quand on change l'heure de début --%>
<form method="get" action="<c:url value='/salles'/>" class="carte ligne-formulaire" data-garder-duree>
    <div>
        <label for="date">Date</label>
        <input type="date" id="date" name="date" value="<c:out value='${date}'/>" required>
    </div>
    <div>
        <label for="debut">De</label>
        <input type="time" id="debut" name="debut" value="<c:out value='${debut}'/>" min="08:00" max="20:00" step="900" required>
    </div>
    <div>
        <label for="fin">À</label>
        <input type="time" id="fin" name="fin" value="<c:out value='${fin}'/>" min="08:00" max="20:00" step="900" required>
    </div>
    <div>
        <label for="participants">Participants</label>
        <input type="number" id="participants" name="participants" value="<c:out value='${participants}'/>" min="1" required>
    </div>
    <button type="submit">Chercher les salles libres</button>
</form>

<c:if test="${salles != null}">
    <c:choose>
        <c:when test="${empty salles}">
            <div class="vide">
                <strong>Aucune salle libre sur ce créneau</strong>
                <p>Essayez un autre horaire, moins de participants, ou regardez le planning du jour.</p>
                <a class="bouton secondaire" href="<c:url value='/planning?date=${date}'/>">Voir le planning de ce jour</a>
            </div>
        </c:when>
        <c:otherwise>
            <h2>${salles.size()} salle${salles.size() gt 1 ? 's' : ''} libre${salles.size() gt 1 ? 's' : ''}</h2>
            <ul class="resultats">
                <c:forEach var="s" items="${salles}" varStatus="etat">
                    <c:url var="lienReserver" value="/reservations/nouvelle">
                        <c:param name="salleId" value="${s.id}"/>
                        <c:param name="date" value="${date}"/>
                        <c:param name="debut" value="${debut}"/>
                        <c:param name="fin" value="${fin}"/>
                        <c:param name="participants" value="${participants}"/>
                    </c:url>
                    <%-- Remplissage : part des places occupées par les participants (en %) --%>
                    <c:set var="taux" value="${participants * 100 / s.capacite}"/>
                    <li style="--i: ${etat.index}">
                        <div class="plaque">
                            <span>
                                <span class="nom"><c:out value="${s.nom}"/></span>
                                <span class="lieu"><c:out value="${s.batiment}"/></span>
                            </span>
                            <span class="places">${s.capacite} pl.</span>
                        </div>
                        <div>
                            <p><c:out value="${s.description}"/></p>
                            <div class="remplissage">
                                <span class="jauge"><span style="--taux: ${taux}%; --i: ${etat.index}"></span></span>
                                <c:out value="${participants}"/> participants sur ${s.capacite} places
                            </div>
                        </div>
                        <a class="bouton" href="${lienReserver}">Réserver</a>
                    </li>
                </c:forEach>
            </ul>
        </c:otherwise>
    </c:choose>
</c:if>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
