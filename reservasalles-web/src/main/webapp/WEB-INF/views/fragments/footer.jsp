<%-- Pied de page commun : ferme les balises ouvertes par header.jsp. --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
</main>
<footer class="pied">
    RéservaSalles, projet Développement JEE, ESEN 2026-2027
</footer>

<%-- Fenêtre de confirmation, ouverte par app.js pour les boutons qui ont data-confirmer.
     method="dialog" : le bouton cliqué ferme la fenêtre et donne sa valeur (oui / non). --%>
<dialog id="confirmation" class="confirmation" aria-labelledby="confirmation-titre">
    <form method="dialog">
        <h2 id="confirmation-titre">Confirmer</h2>
        <p id="confirmation-texte"></p>
        <div class="actions">
            <button value="non" class="secondaire" autofocus>Retour</button>
            <button value="oui" id="confirmation-ok">Confirmer</button>
        </div>
    </form>
</dialog>
</body>
</html>
