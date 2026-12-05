package tn.esen.reservasalles.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Active JAX-RS (implémentation Jersey) : toutes les ressources REST sont sous /api.
 * Jersey trouve tout seul les classes annotées @Path de ce package.
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
}
