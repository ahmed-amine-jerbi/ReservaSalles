<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Connexion" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<div class="accueil">
    <%-- À gauche : ce que fait l'application, puis le formulaire de connexion --%>
    <div class="accueil-gauche">
        <p class="surtitre">ESEN · Réservation de salles</p>
        <h1>Trouvez une salle libre, <span class="accent">réservez-la</span> en quelques clics.</h1>
        <p class="accroche">Consultez le planning des salles, choisissez un créneau et le matériel dont
            vous avez besoin : un administrateur valide ensuite votre demande.</p>

        <section class="carte connexion" aria-labelledby="titre-connexion">
            <h2 id="titre-connexion">Connexion</h2>
            <form method="post" action="<c:url value='/login'/>">
                <label for="email">Email</label>
                <input type="email" id="email" name="email" value="<c:out value='${email}'/>"
                       autocomplete="username" required autofocus>

                <label for="motDePasse">Mot de passe</label>
                <div>
                    <input type="password" id="motDePasse" name="motDePasse"
                           autocomplete="current-password" required data-afficher>
                </div>

                <button type="submit">Se connecter</button>
            </form>
        </section>
    </div>

    <%-- À droite : le tableau du hall, l'état de chaque salle en ce moment (calculé par PlanningService) --%>
    <section class="tableau-hall" aria-labelledby="titre-hall">
        <header>
            <h2 id="titre-hall">Les salles en ce moment</h2>
            <span class="horloge chiffre"><c:out value="${heure}"/></span>
        </header>
        <c:set var="rang" value="0"/>
        <c:forEach var="batiment" items="${tableau}">
            <h3><c:out value="${batiment.key}"/></h3>
            <ul>
                <c:forEach var="etat" items="${batiment.value}">
                    <c:set var="rang" value="${rang + 1}"/>
                    <li style="--i: ${rang}">
                        <span class="salle"><c:out value="${etat.salle.nom}"/><small>${etat.salle.capacite} places</small></span>
                        <c:choose>
                            <c:when test="${not etat.ouverte}"><span class="etat fermee">Fermée</span></c:when>
                            <c:when test="${etat.libre}"><span class="etat libre">Libre jusqu'à ${etat.jusqua}</span></c:when>
                            <c:otherwise><span class="etat occupee">Occupée jusqu'à ${etat.jusqua}</span></c:otherwise>
                        </c:choose>
                    </li>
                </c:forEach>
            </ul>
        </c:forEach>
    </section>
</div>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
