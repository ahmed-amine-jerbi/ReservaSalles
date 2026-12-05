<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- origine=planning : on vient d'un créneau du planning, Retour y ramène (sinon à la recherche) --%>
<c:set var="depuisPlanning" value="${param.origine == 'planning'}"/>
<c:set var="titre" value="Nouvelle réservation" scope="request"/>
<c:set var="rubrique" value="${depuisPlanning ? 'planning' : 'recherche'}" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<c:choose>
    <c:when test="${depuisPlanning}">
        <c:url var="lienRetour" value="/planning"><c:param name="date" value="${param.date}"/></c:url>
    </c:when>
    <c:otherwise><c:url var="lienRetour" value="/salles"/></c:otherwise>
</c:choose>

<div class="entete-page">
    <div>
        <p class="surtitre">${depuisPlanning ? 'Depuis le planning' : 'Étape 2 sur 2'} · La demande</p>
        <h1>Nouvelle réservation</h1>
        <p class="sous-titre">La demande sera envoyée à un administrateur, qui la validera ou la refusera.</p>
    </div>
</div>

<%-- data-capacite : app.js compare le nombre de participants à la capacité dans le récapitulatif --%>
<form method="post" action="<c:url value='/reservations/nouvelle'/>" class="reservation" data-capacite="${salle.capacite}">
    <div class="carte">
        <%-- Le créneau choisi à l'étape précédente est renvoyé tel quel --%>
        <input type="hidden" name="salleId" value="${salle.id}">
        <input type="hidden" name="date" value="<c:out value='${param.date}'/>">
        <input type="hidden" name="debut" value="<c:out value='${param.debut}'/>">
        <input type="hidden" name="fin" value="<c:out value='${param.fin}'/>">
        <input type="hidden" name="origine" value="<c:out value='${param.origine}'/>">

        <h2>La réunion</h2>
        <label for="participants">Nombre de participants
            <span class="aide">Au plus ${salle.capacite} dans cette salle.</span></label>
        <input type="number" id="participants" name="participants" min="1" max="${salle.capacite}"
               value="<c:out value='${param.participants}' default='1'/>" required>

        <label for="motif">Motif</label>
        <textarea id="motif" name="motif" maxlength="255" rows="2" required data-compter
                  placeholder="Cours, examen, réunion de club..."><c:out value="${param.motif}"/></textarea>

        <h2>Matériel <span class="aide">Facultatif. Le stock indiqué est celui qui reste libre sur ce créneau.</span></h2>
        <ul class="materiel">
            <c:forEach var="ed" items="${equipements}">
                <c:set var="champ" value="qte_${ed.equipement.id}"/>
                <li>
                    <span>
                        <c:out value="${ed.equipement.nom}"/>
                        <small><c:out value="${ed.equipement.description}"/></small>
                    </span>
                    <span class="dispo"><span class="chiffre">${ed.disponible}</span> / ${ed.equipement.quantiteTotale} libres</span>
                    <c:choose>
                        <c:when test="${ed.disponible gt 0}">
                            <%-- data-compteur : app.js ajoute les boutons − et + autour du champ --%>
                            <span class="compteur">
                                <input type="number" name="${champ}" min="0" max="${ed.disponible}"
                                       value="<c:out value='${param[champ]}' default='0'/>"
                                       aria-label="Quantité : <c:out value='${ed.equipement.nom}'/>"
                                       data-compteur data-equipement="<c:out value='${ed.equipement.nom}'/>">
                            </span>
                        </c:when>
                        <c:otherwise><span class="badge epuise">Épuisé</span></c:otherwise>
                    </c:choose>
                </li>
            </c:forEach>
        </ul>
    </div>

    <%-- Récapitulatif : la plaque de la salle, puis des valeurs mises à jour par app.js --%>
    <aside class="recapitulatif" aria-label="Récapitulatif">
        <div class="plaque">
            <span>
                <span class="nom"><c:out value="${salle.nom}"/></span>
                <span class="lieu"><c:out value="${salle.batiment}"/></span>
            </span>
            <span class="places">${salle.capacite} pl.</span>
        </div>
        <dl>
            <dt>Date</dt>
            <dd><c:out value="${jourTexte}"/></dd>
            <dt>Horaire</dt>
            <dd><c:out value="${param.debut}"/> – <c:out value="${param.fin}"/> <span id="recap-duree" class="aide"></span></dd>
            <dt>Participants</dt>
            <dd class="texte"><span id="recap-participants"></span>
                <span class="jauge"><span id="recap-jauge"></span></span>
                <span id="recap-alerte" class="alerte" aria-live="polite"></span></dd>
            <dt>Matériel</dt>
            <dd class="texte" id="recap-materiel">Aucun</dd>
        </dl>
        <div class="actions">
            <a href="${lienRetour}">Retour</a>
            <button type="submit">Envoyer la demande</button>
        </div>
    </aside>
</form>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
