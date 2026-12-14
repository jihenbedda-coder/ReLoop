package View;

import DAO.*;
import Models.*;
import Services.*;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.prefs.Preferences;
import static View.Ui.*;

public class Main extends Application {
    private final AuthService auth = new AuthService();
    private final AnnonceService annonces = new AnnonceService();
    private final DemandeService demandes = new DemandeService();
    private final PartenaireService partenaires = new PartenaireService();
    private final Preferences prefs = Preferences.userNodeForPackage(Main.class);
    private Stage stage;

    @Override
    public void start(Stage s) {
        stage = s;
        s.initStyle(StageStyle.TRANSPARENT);
        s.setTitle("ReLoop");
        essayer(auth::creerAdminParDefaut);
        connexion();
        s.show();
    }

    private VBox entete(String icone, String t, String sous) {
        Label i = new Label(icone);
        i.setStyle("-fx-font-size:36px;-fx-text-fill:#2c4f3b;-fx-background-color:#dde3d3;-fx-background-radius:50;-fx-min-width:80;-fx-min-height:80;-fx-alignment:center;");
        VBox v = new VBox(4, i, titre(t), new Label(sous + "  🍃"));
        v.setAlignment(Pos.CENTER);
        return v;
    }
    private static HBox centre(Node... n) { HBox h = new HBox(14, n); h.setAlignment(Pos.CENTER); return h; }

    // ---------- Connexion ----------
    private void connexion() {
        TextField email = texte("Adresse email");
        email.setText(prefs.get("email", ""));
        PasswordField mdp = new PasswordField();
        CheckBox souvenir = new CheckBox("Se souvenir de moi");
        souvenir.setSelected(!email.getText().isEmpty());
        Button entrer = principal("Se connecter", () -> {
            Utilisateur u = auth.connecter(email.getText(), mdp.getText());
            if (souvenir.isSelected()) prefs.put("email", email.getText()); else prefs.remove("email");
            accueil(u);
        });
        entrer.setDefaultButton(true);
        Action bientot = () -> info("Connexion externe bientôt disponible.");
        VBox v = new VBox(16, entete("👤", "Connexion", "Bon retour parmi nous !"),
                champ("✉", email), motDePasse(mdp, "Mot de passe"),
                centre(souvenir, lien("Mot de passe oublié ?", () -> info("Contactez l'administrateur : admin@reloop.tn"))),
                entrer, centre(new Label("───  Ou continuer avec  ───")),
                centre(bouton("G", "round", bientot), bouton("🍎", "round", bientot), bouton("✉", "round", bientot)),
                centre(new Label("Pas encore de compte ?"), lien("S'inscrire", this::inscription)));
        stage.setScene(fenetre(stage, 790, v));
    }

    // ---------- Inscription (citoyen, association, centre) ----------
    private void inscription() {
        ComboBox<String> role = combo("Citoyen", "Association", "Centre de recyclage");
        TextField prenom = texte("Prénom"), nom = texte("Nom"), tel = texte("Téléphone (8 chiffres)"),
                email = texte("Adresse email");
        PasswordField mdp = new PasswordField(), conf = new PasswordField();
        ComboBox<String> ville = combo("Tunis", "Ariana", "Ben Arous", "Manouba", "Nabeul", "Zaghouan", "Bizerte", "Béja",
                "Jendouba", "Le Kef", "Siliana", "Sousse", "Monastir", "Mahdia", "Sfax", "Kairouan", "Kasserine",
                "Sidi Bouzid", "Gabès", "Médenine", "Tataouine", "Gafsa", "Tozeur", "Kébili");
        ville.getSelectionModel().clearSelection();
        ville.setPromptText("Choisir votre ville");
        TextField org = texte("Nom de l'organisation"), domaine = texte("Domaine d'activité"),
                x = texte(""), y = texte("");
        VBox pro = new VBox(8, champ("🏢", org), champ("♻", domaine), champ("•", x), champ("•", y));
        pro.managedProperty().bind(pro.visibleProperty());
        Runnable adapter = () -> {
            boolean a = role.getValue().equals("Association");
            pro.setVisible(!role.getValue().equals("Citoyen"));
            x.setPromptText(a ? "Domaine social" : "Capacité de traitement (kg)");
            y.setPromptText(a ? "Nombre de bénéficiaires" : "Horaires");
        };
        role.setOnAction(e -> adapter.run());
        adapter.run();
        CheckBox cgu = new CheckBox("J'accepte les conditions d'utilisation\net la politique de confidentialité");

        Button ok = principal("S'inscrire", () -> {
            if (mdp.getText().length() < 6) throw new IllegalArgumentException("Mot de passe : 6 caractères minimum.");
            if (!mdp.getText().equals(conf.getText())) throw new IllegalArgumentException("Les mots de passe diffèrent.");
            if (ville.getValue() == null) throw new IllegalArgumentException("Choisissez votre ville.");
            if (!cgu.isSelected()) throw new IllegalArgumentException("Acceptez les conditions d'utilisation.");
            String pr = prenom.getText().trim(), n = nom.getText().trim();
            if (pr.isEmpty() || n.isEmpty()) throw new IllegalArgumentException("Saisissez le prénom et le nom.");
            String t = tel.getText().replace(" ", "");
            if (!t.matches("(\\+216)?\\d{8}")) throw new IllegalArgumentException("Téléphone invalide : 8 chiffres.");
            if (role.getValue().equals("Association") && domaine.getText().isBlank())
                throw new IllegalArgumentException("Saisissez le domaine d'activité.");
            String m = email.getText().trim(), pw = mdp.getText();
            String ad = ville.getValue();
            Utilisateur u = switch (role.getValue()) {
                case "Association" -> new Association(0, n, pr, m, pw, t, ad, org.getText(), ad,
                        domaine.getText(), x.getText(), Integer.parseInt(y.getText().trim()));
                case "Centre de recyclage" -> new CentreRecyclage(0, n, pr, m, pw, t, ad, org.getText(), ad,
                        domaine.getText(), Double.parseDouble(x.getText().trim().replace(',', '.')), y.getText());
                default -> new Citoyen(0, n, pr, m, pw, t, ad);
            };
            auth.inscrire(u);
            info("Compte créé. Connectez-vous !");
            connexion();
        });
        VBox v = new VBox(9, entete("👤+", "Inscription", "Crée ton compte et fais la différence"),
                champ("♻", role), champ("👤", prenom), champ("👤", nom), champ("📞", tel), champ("✉", email), motDePasse(mdp, "Mot de passe"),
                motDePasse(conf, "Confirmer le mot de passe"), champ("📍", ville), pro, cgu, ok,
                centre(new Label("Déjà un compte ?"), lien("Se connecter", this::connexion)));
        ScrollPane sp = new ScrollPane(v);
        sp.setFitToWidth(true);
        stage.setScene(fenetre(stage, 790, sp));
    }

    // ---------- Espaces connectés ----------
    private void accueil(Utilisateur u) {
        Map<String, java.util.function.Supplier<Node>> pages = new LinkedHashMap<>();
        if (u instanceof Administrateur) {
            pages.put("🛡 Modération", () -> moderation(u));
            pages.put("👥 Utilisateurs", () -> utilisateurs(u));
        } else if (u instanceof Citoyen c) {
            pages.put("📢 Annonces", () -> catalogue(c));
            pages.put("➕ Publier", () -> publier(c));
            pages.put("📥 Demandes reçues", () -> recues(c));
            pages.put("📤 Mes demandes", () -> miennes(c));
        } else if (u instanceof Association a) {
            pages.put("🎁 Dons disponibles", () -> dons(a));
        } else if (u instanceof CentreRecyclage c) {
            pages.put("♻ Traitements", () -> traitements(c));
        }
        pages.put("👤 Mon profil", () -> profil(u));

        BorderPane zone = new BorderPane();
        ToggleGroup g = new ToggleGroup();
        List<Node> menu = new ArrayList<>();
        pages.forEach((nom, page) -> {
            ToggleButton b = css(new ToggleButton(nom), "nav");
            b.setToggleGroup(g);
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> { b.setSelected(true); essayer(() -> zone.setCenter(page.get())); });
            menu.add(b);
        });
        menu.add(bouton("⏻ Déconnexion", "nav", this::connexion));
        stage.setScene(fenetre(stage, 1150, zone, menu.toArray(Node[]::new)));
        ((ToggleButton) menu.get(0)).fire();
        stage.centerOnScreen();
    }

    private static String resume(Annonce a) {
        return a.getTitre() + "   •   " + a.getTypeOffre() + "\n" + a.getObjet().getNom() + " — "
                + a.getObjet().getEtat() + ", " + a.getObjet().getPoids() + " kg\n" + a.getDescription();
    }

    // ---------- Photos des objets (dossier "photos") ----------
    private static File photo(int idObjet) { return new File("photos", idObjet + ".img"); }

    private static ListView<Annonce> listeAnnonces() {
        ListView<Annonce> l = liste(Main::resume);
        l.setCellFactory(v -> new ListCell<Annonce>() {
            @Override protected void updateItem(Annonce a, boolean vide) {
                super.updateItem(a, vide);
                if (vide || a == null) { setGraphic(null); return; }
                Label c = css(new Label(resume(a)), "item");
                c.setWrapText(true);
                c.prefWidthProperty().bind(l.widthProperty().subtract(30));
                File f = photo(a.getObjet().getIdObjet());
                if (f.exists()) c.setGraphic(new ImageView(new Image(f.toURI().toString(), 90, 90, true, true)));
                c.setGraphicTextGap(14);
                setGraphic(c);
            }
        });
        return l;
    }

    private Node catalogue(Citoyen c) {
        ListView<Annonce> l = listeAnnonces();
        TextField msg = texte("Votre message");
        ComboBox<TypeDemande> type = combo(TypeDemande.values());
        return page("Annonces actives", l, () -> l.getItems().setAll(annonces.actives()),
                formulaire(msg), formulaire(type), bouton("Envoyer une demande", "primary", () -> {
                    demandes.envoyer(c, choix(l), msg.getText(), type.getValue());
                    info("Demande envoyée.");
                }));
    }

    private Node publier(Citoyen c) {
        TextField titre = texte("Titre de l'annonce"), nom = texte("Nom de l'objet"),
                poids = texte("Poids (kg)"), lieu = texte("Localisation");
        TextArea desc = new TextArea();
        desc.setPromptText("Description");
        desc.setPrefRowCount(3);
        ComboBox<TypeOffre> type = combo(TypeOffre.values());
        ComboBox<EtatObjet> etat = combo(EtatObjet.values());
        File[] choisie = new File[1];
        ImageView apercu = new ImageView();
        apercu.setFitWidth(220);
        apercu.setFitHeight(130);
        apercu.setPreserveRatio(true);
        Button choisir = bouton("📷 Choisir une photo", "second", () -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
            File f = fc.showOpenDialog(stage);
            if (f == null) return;
            choisie[0] = f;
            apercu.setImage(new Image(f.toURI().toString()));
        });
        VBox form = formulaire(titre("Publier une annonce"), titre, nom, desc, poids, lieu,
                new Label("Type d'offre"), type, new Label("État de l'objet"), etat,
                new Label("Photo de l'objet"), choisir, apercu,
                principal("Publier", () -> {
                    double kg = Double.parseDouble(poids.getText().trim().replace(',', '.'));
                    annonces.publier(c, titre.getText(), desc.getText(), type.getValue(),
                            new Objet(nom.getText(), desc.getText(), etat.getValue(), kg, lieu.getText()));
                    if (choisie[0] != null) {
                        // l'objet qui vient d'être inséré a le plus grand identifiant
                        int id = new ObjetDAO().listerTous().stream().mapToInt(Objet::getIdObjet).max().orElseThrow();
                        Files.createDirectories(Path.of("photos"));
                        Files.copy(choisie[0].toPath(), photo(id).toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                    info("Annonce envoyée à la modération.");
                    titre.clear(); nom.clear(); desc.clear(); poids.clear(); lieu.clear();
                    apercu.setImage(null); choisie[0] = null;
                }));
        ScrollPane sp = new ScrollPane(form);
        sp.setFitToWidth(true);
        return sp;
    }

    private Node recues(Citoyen c) {
        ListView<Demande> l = liste(d -> d.getAnnonce().getTitre() + "   •   " + d.getTypeDemande() + "\n"
                + d.getCitoyen().getPrenom() + " : " + d.getMessage());
        Action maj = () -> l.getItems().setAll(demandes.recues(c));
        return page("Demandes reçues", l, maj,
                bouton("Accepter", "primary", () -> { demandes.accepter(choix(l)); maj.run(); }),
                bouton("Refuser", "second", () -> { demandes.refuser(choix(l)); maj.run(); }));
    }

    private Node miennes(Citoyen c) {
        ListView<Demande> l = liste(d -> d.getAnnonce().getTitre() + "   •   " + d.consulterStatut() + "\n"
                + d.getDateDemande() + " — " + d.getMessage());
        return page("Mes demandes", l, () -> l.getItems().setAll(new DemandeDAO().listerParCitoyen(c.getIdUtilisateur())));
    }

    private Node moderation(Utilisateur admin) {
        ListView<Annonce> l = listeAnnonces();
        Action maj = () -> l.getItems().setAll(annonces.enAttente());
        return page("Modération des annonces", l, maj,
                bouton("Accepter", "primary", () -> { annonces.moderer(admin, choix(l), true); maj.run(); }),
                bouton("Refuser", "second", () -> { annonces.moderer(admin, choix(l), false); maj.run(); }));
    }

    private Node utilisateurs(Utilisateur admin) {
        ListView<Utilisateur> l = liste(x -> x.getPrenom() + " " + x.getNom() + "   •   " + x.getClass().getSimpleName()
                + "\n" + x.getEmail() + "   •   " + x.getTelephone() + (x.isCompteBloque() ? "   ⛔ Bloqué" : "   ✅ Actif"));
        Action maj = () -> l.getItems().setAll(auth.lister());
        return page("Utilisateurs", l, maj,
                bouton("Bloquer", "primary", () -> { auth.bloquer(admin, choix(l).getIdUtilisateur(), true); maj.run(); }),
                bouton("Débloquer", "second", () -> { auth.bloquer(admin, choix(l).getIdUtilisateur(), false); maj.run(); }));
    }

    private Node dons(Association a) {
        ListView<Annonce> l = listeAnnonces();
        Action maj = () -> l.getItems().setAll(annonces.actives().stream()
                .filter(n -> n.getTypeOffre() == TypeOffre.DON && n.getObjet().isDisponible()).toList());
        return page("Dons disponibles", l, maj, bouton("Recevoir ce don", "primary", () -> {
            Annonce n = choix(l);
            partenaires.recevoirDon(a, n.getObjet(), n.getCitoyen().getIdUtilisateur());
            info("Don reçu, merci !");
            maj.run();
        }));
    }

    private Node traitements(CentreRecyclage c) {
        ListView<Objet> l = liste(o -> o.getNom() + "   •   " + o.getPoids() + " kg\n"
                + (o.isDisponible() ? "À accepter" : "Déjà pris en charge"));
        Action maj = () -> l.getItems().setAll(new ObjetDAO().listerTous().stream()
                .filter(o -> o.getEtat() == EtatObjet.MAUVAIS).toList());
        return page("Objets à recycler", l, maj,
                bouton("Accepter", "primary", () -> { partenaires.accepterObjet(c, choix(l)); maj.run(); }),
                bouton("Marquer recyclé", "second", () -> { partenaires.recycler(c, choix(l)); info("Objet recyclé."); maj.run(); }));
    }

    private Node profil(Utilisateur u) {
        VBox v = formulaire(titre("Mon profil"), new Label("👤  " + u.getPrenom() + " " + u.getNom()),
                new Label("✉  " + u.getEmail()),
                new Label("📞  " + u.getTelephone()));
        if (u.getAdresse() != null) v.getChildren().add(new Label("📍  " + u.getAdresse()));
        if (u instanceof Citoyen) essayer(() -> {
            Citoyen c = (Citoyen) new UtilisateurDAO().trouverParId(u.getIdUtilisateur());
            v.getChildren().add(titre("🍃 " + c.getEcoPoints() + " EcoPoints"));
        });
        return v;
    }

    public static void main(String[] args) { launch(args); }
}
