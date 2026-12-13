package View;

import Models.*;
import Services.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import java.util.List;
import java.util.function.Function;

public class Main extends Application {
    private final AuthService auth = new AuthService();
    private final AnnonceService annonces = new AnnonceService();
    private final DemandeService demandes = new DemandeService();
    private Stage stage;

    interface Action { void run() throws Exception; }
    interface Source<T> { List<T> get() throws Exception; }

    @Override
    public void start(Stage s) {
        stage = s;
        essayer(auth::creerAdminParDefaut);
        s.setTitle("ReLoop");
        login();
        s.show();
    }

    private void login() {
        TextField email = champ("Email"), nom = champ("Nom"), prenom = champ("Prénom");
        PasswordField mdp = new PasswordField();
        mdp.setPromptText("Mot de passe");
        Button entrer = bouton("Se connecter", () -> accueil(auth.connecter(email.getText(), mdp.getText())));
        Button creer = bouton("Créer un compte citoyen", () -> {
            if (mdp.getText().length() < 6) throw new IllegalArgumentException("Mot de passe : 6 caractères minimum.");
            auth.inscrire(new Citoyen(0, nom.getText(), prenom.getText(), email.getText().trim(), mdp.getText(), "", null));
            accueil(auth.connecter(email.getText(), mdp.getText()));
        });
        stage.setScene(new Scene(boite(new Label("ReLoop"), email, mdp, entrer,
                new Separator(), new Label("Nouveau ? Ajoutez :"), nom, prenom, creer), 760, 560));
    }

    private void accueil(Utilisateur u) {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        Function<Annonce, String> texte = a -> a.getTitre() + " | " + a.getTypeOffre() + " | " + a.getObjet().getNom();

        if (u instanceof Administrateur) {
            ListView<Annonce> l = liste(texte);
            Action maj = () -> l.getItems().setAll(annonces.enAttente());
            essayer(maj);
            tabs.getTabs().add(onglet("Modération", l,
                    bouton("Accepter", () -> { annonces.moderer(u, choix(l), true); maj.run(); }),
                    bouton("Refuser", () -> { annonces.moderer(u, choix(l), false); maj.run(); })));

            ListView<Utilisateur> lu = liste(x -> x.getPrenom() + " " + x.getNom() + " | " + x.getEmail()
                    + " | " + x.getClass().getSimpleName() + (x.isCompteBloque() ? " | BLOQUÉ" : " | actif"));
            Action majU = () -> lu.getItems().setAll(auth.lister());
            essayer(majU);
            tabs.getTabs().add(onglet("Utilisateurs", lu,
                    bouton("Bloquer", () -> { auth.bloquer(u, choix(lu).getIdUtilisateur(), true); majU.run(); }),
                    bouton("Débloquer", () -> { auth.bloquer(u, choix(lu).getIdUtilisateur(), false); majU.run(); }),
                    bouton("Actualiser", majU)));
        } else if (u instanceof Citoyen c) {
            ListView<Annonce> l = liste(texte);
            TextField msg = champ("Message");
            ComboBox<TypeDemande> td = combo(TypeDemande.values());
            tabs.getTabs().add(onglet("Annonces", l, msg, td,
                    bouton("Envoyer une demande", () -> { demandes.envoyer(c, choix(l), msg.getText(), td.getValue()); info("Demande envoyée."); }),
                    bouton("Actualiser", () -> l.getItems().setAll(annonces.actives()))));
            essayer(() -> l.getItems().setAll(annonces.actives()));

            TextField titre = champ("Titre"), nom = champ("Nom de l'objet"), desc = champ("Description"), poids = champ("Poids (kg)");
            ComboBox<TypeOffre> type = combo(TypeOffre.values());
            ComboBox<EtatObjet> etat = combo(EtatObjet.values());
            tabs.getTabs().add(onglet("Publier", titre, nom, desc, poids, new Label("Type d'offre / état"), type, etat,
                    bouton("Publier", () -> {
                        Objet o = new Objet(nom.getText(), desc.getText(), etat.getValue(),
                                Double.parseDouble(poids.getText().replace(',', '.')), null);
                        annonces.publier(c, titre.getText(), desc.getText(), type.getValue(), o);
                        info("Annonce envoyée à la modération.");
                    })));

            ListView<Demande> r = liste(d -> d.getAnnonce().getTitre() + " | " + d.getCitoyen().getPrenom() + " : " + d.getMessage());
            Action maj = () -> r.getItems().setAll(demandes.recues(c));
            essayer(maj);
            tabs.getTabs().add(onglet("Demandes reçues", r,
                    bouton("Accepter", () -> { demandes.accepter(choix(r)); maj.run(); }),
                    bouton("Refuser", () -> { demandes.refuser(choix(r)); maj.run(); }),
                    bouton("Actualiser", maj)));
        } else {
            tabs.getTabs().add(onglet("Partenaire", new Label("Écran partenaire à venir.")));
        }
        BorderPane root = new BorderPane(tabs);
        root.setTop(boite(new Label("Connecté : " + u.getPrenom() + " " + u.getNom()), bouton("Déconnexion", this::login)));
        stage.setScene(new Scene(root, 760, 560));
    }

    // ----- Utilitaires -----
    private static VBox boite(Node... n) { VBox b = new VBox(8, n); b.setPadding(new Insets(12)); return b; }
    private static Tab onglet(String t, Node... n) { return new Tab(t, boite(n)); }
    private static TextField champ(String p) { TextField f = new TextField(); f.setPromptText(p); return f; }
    private static <T> ComboBox<T> combo(T[] v) { ComboBox<T> c = new ComboBox<>(); c.getItems().setAll(v); c.getSelectionModel().selectFirst(); return c; }

    private static <T> ListView<T> liste(Function<T, String> texte) {
        ListView<T> l = new ListView<>();
        l.setCellFactory(javafx.scene.control.cell.TextFieldListCell.forListView(new StringConverter<T>() {
            public String toString(T t) { return texte.apply(t); }
            public T fromString(String s) { return null; }
        }));
        return l;
    }

    private static <T> T choix(ListView<T> l) {
        T t = l.getSelectionModel().getSelectedItem();
        if (t == null) throw new IllegalStateException("Sélectionnez un élément.");
        return t;
    }

    private Button bouton(String t, Action a) { Button b = new Button(t); b.setOnAction(e -> essayer(a)); return b; }
    private void essayer(Action a) {
        try { a.run(); }
        catch (Exception e) { new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait(); }
    }
    private static void info(String m) { new Alert(Alert.AlertType.INFORMATION, m).showAndWait(); }

    public static void main(String[] args) { launch(args); }
}
