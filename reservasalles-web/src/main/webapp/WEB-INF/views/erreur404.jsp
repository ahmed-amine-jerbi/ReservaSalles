<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Page introuvable" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<section class="page-erreur">
    <span class="code chiffre">404</span>
    <div>
        <h1>Page introuvable</h1>
        <p>Cette adresse ne correspond à aucune page. Elle a peut-être été mal saisie.</p>
        <a class="bouton" href="<c:url value='/'/>">Retour à l'accueil</a>
    </div>
</section>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>