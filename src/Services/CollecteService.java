package Services;
import DAO.CollecteDAO;
import Models.*;
import java.time.LocalDate;
import java.util.List;

public class CollecteService {
    private final CollecteDAO collectes = new CollecteDAO();

    /** L'association organise et publie une collecte (visible tout de suite par les citoyens). */
    public void organiser(Association a, String titre, String desc, LocalDate date,
                          String lieu, String objetsRecherches) throws Exception {
        if (titre == null || titre.isBlank()) throw new IllegalArgumentException("Saisissez le titre de la collecte.");
        if (date == null) throw new IllegalArgumentException("Choisissez la date de la collecte.");
        if (date.isBefore(LocalDate.now())) throw new IllegalArgumentException("La date ne peut pas être dans le passé.");
        if (lieu == null || lieu.isBlank()) throw new IllegalArgumentException("Saisissez le lieu de la collecte.");
        if (objetsRecherches == null || objetsRecherches.isBlank())
            throw new IllegalArgumentException("Indiquez les objets recherchés.");
        collectes.inserer(new Collecte(titre.trim(), desc, date, lieu.trim(), objetsRecherches.trim()),
                a.getIdUtilisateur());
    }

    /** Collectes ouvertes, visibles par les citoyens. */
    public List<Collecte> ouvertes() throws Exception { return collectes.listerOuvertes(); }

    public List<Collecte> mesCollectes(Association a) throws Exception {
        return collectes.listerParAssociation(a.getIdUtilisateur());
    }

    public void cloturer(Association a, Collecte c) throws Exception {
        if (c.getAssociation() == null || c.getAssociation().getIdUtilisateur() != a.getIdUtilisateur())
            throw new SecurityException("Cette collecte n'est pas la vôtre.");
        collectes.cloturer(c.getIdCollecte());
    }
}
