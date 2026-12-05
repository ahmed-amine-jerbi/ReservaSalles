package tn.esen.reservasalles.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.esen.reservasalles.model.Salle;
import tn.esen.reservasalles.service.IntrouvableException;
import tn.esen.reservasalles.service.RegleMetierException;
import tn.esen.reservasalles.service.SalleService;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * Ressource REST complète sur les salles (réservée aux administrateurs par AuthFilter).
 *
 *   GET    /api/salles        200 + liste
 *   GET    /api/salles/{id}   200, ou 404 si elle n'existe pas
 *   POST   /api/salles        201 + en-tête Location, ou 400 si les données sont invalides
 *   PUT    /api/salles/{id}   200, 400 ou 404
 *   DELETE /api/salles/{id}   204, 404, ou 409 si la salle a des réservations
 *
 * Elle réutilise la même couche métier que les pages web : les règles sont écrites une seule fois.
 */
@Path("/salles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SalleResource {

    private final SalleService salleService = new SalleService();

    @GET
    public List<SalleJson> lister() {
        return salleService.lister().stream().map(SalleJson::depuis).toList();
    }

    @GET
    @Path("/{id}")
    public Response trouver(@PathParam("id") Long id) {
        try {
            return Response.ok(SalleJson.depuis(salleService.trouver(id))).build();
        } catch (IntrouvableException e) {
            return erreur(Response.Status.NOT_FOUND, e.getMessage());
        }
    }

    @POST
    public Response creer(SalleJson donnees, @Context UriInfo uriInfo) {
        if (donnees == null) {
            return erreur(Response.Status.BAD_REQUEST, "Corps de la requête manquant.");
        }
        try {
            Salle salle = salleService.creer(donnees.versSalle());
            URI adresse = uriInfo.getAbsolutePathBuilder().path(String.valueOf(salle.getId())).build();
            return Response.created(adresse).entity(SalleJson.depuis(salle)).build();
        } catch (RegleMetierException e) {
            return erreur(Response.Status.BAD_REQUEST, e.getMessage());
        }
    }

    @PUT
    @Path("/{id}")
    public Response modifier(@PathParam("id") Long id, SalleJson donnees) {
        if (donnees == null) {
            return erreur(Response.Status.BAD_REQUEST, "Corps de la requête manquant.");
        }
        try {
            return Response.ok(SalleJson.depuis(salleService.modifier(id, donnees.versSalle()))).build();
        } catch (IntrouvableException e) {
            return erreur(Response.Status.NOT_FOUND, e.getMessage());
        } catch (RegleMetierException e) {
            return erreur(Response.Status.BAD_REQUEST, e.getMessage());
        }
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        try {
            salleService.supprimer(id);
            return Response.noContent().build();
        } catch (IntrouvableException e) {
            return erreur(Response.Status.NOT_FOUND, e.getMessage());
        } catch (RegleMetierException e) {
            return erreur(Response.Status.CONFLICT, e.getMessage());
        }
    }

    private static Response erreur(Response.Status statut, String message) {
        return Response.status(statut).entity(Map.of("erreur", message)).build();
    }
}
