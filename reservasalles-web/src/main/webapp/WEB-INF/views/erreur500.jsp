<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Une erreur est survenue" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>
<%-- Le détail technique de l'erreur reste dans les logs de Tomcat : on ne l'affiche pas à l'utilisateur. --%>
<section class="page-erreur">
    <span class="code chiffre">500</span>
    <div>
        <h1>Une erreur est survenue</h1>
        <p>L'opération n'a pas pu être effectuée. Réessayez dans un instant.</p>
        <a class="bouton" href="<c:url value='/'/>">Retour à l'accueil</a>
    </div>
</section>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>