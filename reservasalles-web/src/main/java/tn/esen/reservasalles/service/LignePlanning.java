package tn.esen.reservasalles.service;

import tn.esen.reservasalles.model.Salle;

import java.util.List;

/** Une ligne du planning : une salle et sa journée découpée en blocs (occupés et libres). */
public class LignePlanning {

    private final Salle salle;
    private final List<BlocPlanning> blocs;

    public LignePlanning(Salle salle, List<BlocPlanning> blocs) {
        this.salle = salle;
        this.blocs = blocs;
    }

    public Salle getSalle() {
        return salle;
    }

    public List<BlocPlanning> getBlocs() {
        return blocs;
    }
}
