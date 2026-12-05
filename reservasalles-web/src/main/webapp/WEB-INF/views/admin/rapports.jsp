<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titre" value="Rapports" scope="request"/>
<c:set var="rubrique" value="rapports" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>
<fmt:setLocale value="fr_FR"/>

<div class="entete-page">
    <div>
        <p class="surtitre">Administration · Statistiques</p>
        <h1>Rapports d'occupation</h1>
        <p class="sous-titre">Calculés par le service de statistiques (Spring Boot), sur les réservations
            confirmées, pour des salles ouvertes de 8 h à 20 h.</p>
    </div>
    <form method="get" action="<c:url value='/admin/rapports'/>" class="ligne-formulaire">
        <div>
            <label for="du">Du</label>
            <input type="date" id="du" name="du" value="<c:out value='${du}'/>" required>
        </div>
        <div>
            <label for="au">Au</label>
            <input type="date" id="au" name="au" value="<c:out value='${au}'/>" required>
        </div>
        <button type="submit">Afficher</button>
    </form>
</div>

<c:if test="${not empty occupations}">
    <%-- Totaux calculés dans la JSP par une simple boucle (aucun code Java) --%>
    <c:set var="totalReservees" value="0"/>
    <c:set var="totalOuvertes" value="0"/>
    <c:forEach var="o" items="${occupations}">
        <c:set var="totalReservees" value="${totalReservees + o.heuresReservees}"/>
        <c:set var="totalOuvertes" value="${totalOuvertes + o.heuresOuvertes}"/>
    </c:forEach>
    <c:set var="tauxMoyen" value="${totalOuvertes gt 0 ? totalReservees * 100 / totalOuvertes : 0}"/>

    <%-- data-valeur : animations.js fait défiler le chiffre de 0 à cette valeur --%>
    <div class="chiffres">
        <div>
            <span class="chiffre" data-valeur="${totalReservees}"><fmt:formatNumber value="${totalReservees}" maxFractionDigits="0"/></span>
            <span>heures réservées</span>
        </div>
        <div>
            <span class="chiffre" data-valeur="${tauxMoyen}" data-suffixe=" %"><fmt:formatNumber value="${tauxMoyen}" maxFractionDigits="1"/> %</span>
            <span>taux d'occupation moyen</span>
        </div>
        <div>
            <span class="chiffre"><c:out value="${occupations[0].salle}"/></span>
            <span>salle la plus occupée</span>
        </div>
    </div>

    <h2>Taux d'occupation par salle</h2>
    <div class="tableau">
        <table data-triable>
            <thead>
            <tr><th>Salle</th><th class="nombre">Heures réservées</th><th class="nombre">Heures d'ouverture</th>
                <th>Taux d'occupation</th></tr>
            </thead>
            <tbody>
            <c:forEach var="o" items="${occupations}" varStatus="etat">
                <tr class="${etat.first and o.tauxOccupation gt 0 ? 'premier' : ''}">
                    <td><c:out value="${o.salle}"/></td>
                    <td class="nombre"><fmt:formatNumber value="${o.heuresReservees}" maxFractionDigits="1"/></td>
                    <td class="nombre"><fmt:formatNumber value="${o.heuresOuvertes}" maxFractionDigits="0"/></td>
                    <td data-tri="${o.tauxOccupation}">
                        <div class="taux">
                            <span class="jauge"><span style="--taux: ${o.tauxOccupation}%; --i: ${etat.index}"></span></span>
                            <span class="chiffre"><fmt:formatNumber value="${o.tauxOccupation}" maxFractionDigits="1"/> %</span>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</c:if>

<c:if test="${not empty equipementsPopulaires}">
    <h2>Équipements les plus demandés</h2>
    <%-- Le premier sert de référence (100 %) pour la longueur des barres --%>
    <c:set var="maximum" value="${equipementsPopulaires[0].quantiteDemandee}"/>
    <div class="tableau">
        <table>
            <thead>
            <tr><th>Équipement</th><th>Quantité totale demandée</th><th class="nombre">Nombre de réservations</th></tr>
            </thead>
            <tbody>
            <c:forEach var="e" items="${equipementsPopulaires}" varStatus="etat">
                <tr>
                    <td><c:out value="${e.equipement}"/></td>
                    <td>
                        <div class="taux">
                            <span class="jauge"><span style="--taux: ${e.quantiteDemandee * 100 / maximum}%; --i: ${etat.index}"></span></span>
                            <span class="chiffre">${e.quantiteDemandee}</span>
                        </div>
                    </td>
                    <td class="nombre">${e.nombreReservations}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</c:if>

<c:if test="${empty occupations and empty equipementsPopulaires and empty erreur}">
    <div class="vide">
        <strong>Aucune donnée sur cette période</strong>
        <p>Choisissez une autre période : seules les réservations confirmées sont comptées.</p>
    </div>
</c:if>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
