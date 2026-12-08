package tn.esprit.autoloc.exception;

public class MultipleResultsException extends RuntimeException {

    public MultipleResultsException(String ressource, String attribut, Object valeur) {
        super("Plusieurs " + ressource + " trouvées avec " + attribut + " " + valeur);
    }
}
