<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Accès refusé" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<section class="page-erreur">
    <span class="code chiffre">403</span>
    <div>
        <h1>Accès refusé</h1>
        <p>Cette page est réservée aux administrateurs. Si vous pensez devoir y accéder, contactez l'administration.</p>
        <a class="bouton" href="<c:url value='/'/>">Retour à l'accueil</a>
    </div>
</section>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>