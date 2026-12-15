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
    private final CollecteService collectes = new CollecteService();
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
        VBox v = new VBox(4, i, titre(t), new Label(sous + "  " + Icones.FEUILLE));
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
        VBox v = new VBox(16, entete(Icones.UTILISATEUR, "Connexion", "Bon retour parmi nous !"),
                champ(Icones.EMAIL, email), motDePasse(mdp, "Mot de passe"),
                centre(souvenir, lien("Mot de passe oublié ?", () -> info("Contactez l'administrateur : admin@reloop.tn"))),
                entrer, centre(new Label("───  Ou continuer avec  ───")),
                centre(bouton(Icones.GOOGLE, "round", bientot), bouton(Icones.APPLE, "round", bientot), bouton(Icones.EMAIL, "round", bientot)),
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
        VBox pro = new VBox(8, champ(Icones.ORGANISATION, org), champ(Icones.RECYCLAGE, domaine), champ(Icones.PUCE, x), champ(Icones.PUCE, y));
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
        VBox v = new VBox(9, entete(Icones.UTILISATEUR + "+", "Inscription", "Crée ton compte et fais la différence"),
                champ(Icones.RECYCLAGE, role), champ(Icones.UTILISATEUR, prenom), champ(Icones.UTILISATEUR, nom), champ(Icones.TELEPHONE, tel), champ(Icones.EMAIL, email), motDePasse(mdp, "Mot de passe"),
                motDePasse(conf, "Confirmer le mot de passe"), champ(Icones.ADRESSE, ville), pro, cgu, ok,
                centre(new Label("Déjà un compte ?"), lien("Se connecter", this::connexion)));
        ScrollPane sp = new ScrollPane(v);
        sp.setFitToWidth(true);
        stage.setScene(fenetre(stage, 790, sp));
    }

    // ---------- Espaces connectés ----------
    private void accueil(Utilisateur u) {
        Map<String, java.util.function.Supplier<Node>> pages = new LinkedHashMap<>();
        if (u instanceof Administrateur) {
            pages.put(Icones.MODERATION + " Modération", () -> moderation(u));
            pages.put(Icones.UTILISATEURS + " Utilisateurs", () -> utilisateurs(u));
        } else if (u instanceof Citoyen c) {
            pages.put(Icones.ANNONCE + " Annonces", () -> catalogue(c));
            pages.put(Icones.CALENDRIER + " Collectes", () -> collectesCitoyen(c));
            pages.put(Icones.AJOUTER + " Publier", () -> publier(c));
            pages.put(Icones.ANNONCE + " Mes annonces", () -> mesAnnonces(c));
            pages.put(Icones.RECUES + " Demandes reçues", () -> recues(c));
            pages.put(Icones.ENVOYEES + " Mes demandes", () -> miennes(c));
        } else if (u instanceof Association a) {
            pages.put(Icones.DON + " Dons disponibles", () -> dons(a));
            pages.put(Icones.CALENDRIER + " Organiser une collecte", () -> collectesAssociation(a));
            pages.put(Icones.RECUES + " Historique", () -> historiqueDons(a));
        } else if (u instanceof CentreRecyclage c) {
            pages.put(Icones.RECYCLAGE + " Recyclage", () -> traitements(c));
            pages.put(Icones.RECUES + " Historique", () -> historiqueRecyclage(c));
        }
        pages.put(Icones.UTILISATEUR + " Mon profil", () -> profil(u));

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
        menu.add(bouton(Icones.DECONNEXION + " Déconnexion", "nav", this::connexion));
        stage.setScene(fenetre(stage, 1150, zone, menu.toArray(Node[]::new)));
        ((ToggleButton) menu.get(0)).fire();
        stage.centerOnScreen();
    }

    /** Catégorie de l'objet et ses caractéristiques. */
    private static String categorie(Objet o) {
        if (o instanceof Vetement v)
            return "Vêtement : " + v.getTypeVetement() + ", taille " + v.getTaille() + ", " + v.getCouleur() + ", " + v.getMatiere();
        if (o instanceof Meuble m)
            return "Meuble : " + m.getMateriau() + (m.getDimensions() == null ? "" : ", " + m.getDimensions())
                    + (m.isDemontable() ? ", démontable" : ", non démontable");
        if (o instanceof EquipementElectronique e)
            return "Équipement électronique : " + e.getTypeEquipement() + " " + e.getMarque() + " " + e.getModele()
                    + (e.isFonctionnel() ? ", fonctionnel" : ", en panne") + (e.isPresenceBatterie() ? ", avec batterie" : "");
        return "Objet";
    }

    private static String resume(Annonce a) {
        return a.getTitre() + "   " + Icones.PUCE + "   " + a.getTypeOffre() + "\n" + a.getObjet().getNom() + " — "
                + a.getObjet().getEtat() + ", " + a.getObjet().getPoids() + " kg\n" + categorie(a.getObjet()) + "\n" + a.getDescription();
    }

    private static String resumeMienne(Annonce a) {
        String statut = switch (a.consulterStatut()) {
            case EN_ATTENTE -> "⏳ En attente de modération (administrateur)";
            case ACTIVE -> !a.getObjet().isDisponible() ? "🔄 Prise en charge, en cours de traitement"
                    : switch (a.getTypeOffre()) {
                        case DON -> "✅ Publiée : visible par les associations";
                        case RECYCLAGE -> "✅ Publiée : visible par le centre de recyclage";
                        default -> "✅ Publiée : visible par les citoyens";
                    };
            case REFUSEE -> switch (a.getTypeOffre()) {
                case RECYCLAGE -> "❌ Refusée par le centre de recyclage";
                case DON -> "❌ Refusée par l'association";
                default -> "❌ Refusée par l'administrateur";
            };
            case CLOTUREE -> switch (a.getTypeOffre()) {
                case RECYCLAGE -> "♻ Acceptée par le centre : recyclée";
                case DON -> "🎁 Don accepté par une association";
                default -> "📦 Récupérée / terminée";
            };
            case ANNULEE -> "🗑 Supprimée par vous";
        };
        return resume(a) + "\nStatut : " + statut;
    }

    /** Texte d'une annonce vue par une association ou un centre, avec son statut. */
    private static String resumePartenaire(Annonce a) {
        String statut = switch (a.consulterStatut()) {
            case CLOTUREE -> a.getTypeOffre() == TypeOffre.RECYCLAGE ? "♻ Acceptée et recyclée" : "🎁 Don accepté";
            case REFUSEE -> "❌ Refusée par vous";
            case ACTIVE -> "⏳ En attente de votre décision";
            case ANNULEE -> "🗑 Supprimée par le citoyen";
            case EN_ATTENTE -> "⏳ En attente de modération";
        };
        String citoyen = a.getCitoyen() == null ? "" : "\nCitoyen : " + a.getCitoyen().getPrenom() + " " + a.getCitoyen().getNom();
        return resume(a) + citoyen + "\nStatut : " + statut;
    }

    private static String resumeCollecte(Collecte c) {
        return c.getTitre() + "   " + Icones.PUCE + "   " + Icones.CALENDRIER + " " + c.getDateCollecte() + "   " + Icones.PUCE + "   " + Icones.ADRESSE + " " + c.getLieu()
                + (c.isOuverte() ? "" : "   " + Icones.VERROU + " Clôturée")
                + "\nObjets recherchés : " + c.getObjetsRecherches()
                + (c.getDescription() == null || c.getDescription().isBlank() ? "" : "\n" + c.getDescription());
    }

    // ---------- Photos des objets (dossier "photos") ----------
    private static File photo(int idObjet) { return new File("photos", idObjet + ".img"); }

    /** Copie la photo choisie dans le dossier "photos" sous l'identifiant de l'objet. */
    private static void enregistrerPhoto(File source, int idObjet) throws java.io.IOException {
        Files.createDirectories(Path.of("photos"));
        Files.copy(source.toPath(), photo(idObjet).toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    private static ListView<Annonce> listeAnnonces() { return listeAnnonces(Main::resume); }

    private static ListView<Annonce> listeAnnonces(java.util.function.Function<Annonce, String> texte) {
        ListView<Annonce> l = liste(texte);
        l.setCellFactory(v -> new ListCell<Annonce>() {
            @Override protected void updateItem(Annonce a, boolean vide) {
                super.updateItem(a, vide);
                if (vide || a == null) { setGraphic(null); return; }
                Label c = css(new Label(texte.apply(a)), "item");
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

    /** Annonces visibles par les citoyens : réparation et récupération uniquement. */
    private Node catalogue(Citoyen c) {
        ListView<Annonce> l = listeAnnonces();
        TextField msg = texte("Votre message");
        ComboBox<TypeDemande> type = combo(TypeDemande.values());
        return page("Annonces actives", l, () -> l.getItems().setAll(annonces.pourCitoyens(c)),
                formulaire(msg), formulaire(type), bouton("Envoyer une demande", "primary", () -> {
                    demandes.envoyer(c, choix(l), msg.getText(), type.getValue());
                    info("Demande envoyée.");
                }));
    }

    // ---------- Collectes : côté citoyen ----------
    private Node collectesCitoyen(Citoyen c) {
        ListView<Collecte> l = liste(Main::resumeCollecte);
        Action maj = () -> l.getItems().setAll(collectes.ouvertes());
        return page("Collectes ouvertes", l, maj,
                bouton(Icones.DON + " Faire un don", "primary", () -> donPourCollecte(c, choix(l))));
    }

    /** Formulaire de don pour une collecte. */
    private void donPourCollecte(Citoyen c, Collecte col) throws Exception {
        TextField nom = texte("Nom de l'objet"), poids = texte("Poids (kg)"), lieu = texte("Localisation");
        TextArea desc = new TextArea();
        desc.setPromptText("Description");
        desc.setPrefRowCount(3);
        ComboBox<EtatObjet> etat = combo(EtatObjet.values());
        ChampsObjet champs = new ChampsObjet();
        File[] choisie = new File[1];
        ImageView apercu = new ImageView();
        apercu.setFitWidth(220);
        apercu.setFitHeight(130);
        apercu.setPreserveRatio(true);
        Button photoBtn = new Button(Icones.PHOTO + " Ajouter une photo");
        photoBtn.getStyleClass().add("second");
        photoBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
            File f = fc.showOpenDialog(photoBtn.getScene().getWindow());
            if (f == null) return;
            choisie[0] = f;
            apercu.setImage(new Image(f.toURI().toString(), 220, 130, true, true));
        });
        photoBtn.setCursor(javafx.scene.Cursor.HAND);
        Label infos = new Label(col.getTitre() + "  " + Icones.PUCE + "  " + col.getLieu() + "  " + Icones.PUCE + "  " + col.getDateCollecte()
                + "\nObjets recherchés : " + col.getObjetsRecherches());
        infos.setWrapText(true);
        VBox box = formulaire(titre("Faire un don"), infos,
                nom, desc, poids, lieu, new Label("État de l'objet"), etat,
                new Label("Catégorie de l'objet"), champs.noeud(),
                new Label("Photo de l'objet"), photoBtn, apercu);
        box.setPrefWidth(440);
        apercu.managedProperty().bind(apercu.imageProperty().isNotNull());
        ScrollPane sp = new ScrollPane(box);
        sp.setFitToWidth(true);
        sp.setPrefViewportHeight(520);

        Dialog<ButtonType> d = dialogue(sp, ButtonType.CANCEL, ButtonType.OK);
        Button envoyer = (Button) d.getDialogPane().lookupButton(ButtonType.OK);
        envoyer.setText("Envoyer le don");
        // en cas d'erreur, la fenêtre reste ouverte et la saisie est conservée
        envoyer.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            try {
                double kg;
                try { kg = Double.parseDouble(poids.getText().trim().replace(',', '.')); }
                catch (NumberFormatException x) { throw new IllegalArgumentException("Saisissez le poids en kg (ex : 2,5)."); }
                int idObjet = annonces.donnerPourCollecte(c, col, desc.getText(),
                        champs.creer(nom.getText(), desc.getText(), etat.getValue(), kg, lieu.getText()));
                if (choisie[0] != null) enregistrerPhoto(choisie[0], idObjet);
            } catch (Exception ex) {
                erreur(ex.getMessage());
                ev.consume();
            }
        });
        if (d.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK)
            info("Don envoyé à l'association. Merci !");
    }

    // ---------- Collectes : côté association (formulaire + liste) ----------
    private Node collectesAssociation(Association a) {
        TextField nom = texte("Titre de la collecte"), lieu = texte("Lieu de la collecte");
        TextArea desc = new TextArea();
        desc.setPromptText("Description");
        desc.setPrefRowCount(2);
        TextArea cherches = new TextArea();
        cherches.setPromptText("Objets recherchés (ex : vêtements d'hiver, meubles, ordinateurs...)");
        cherches.setPrefRowCount(2);
        DatePicker date = new DatePicker();
        date.setPromptText("Date de la collecte");
        date.setMaxWidth(Double.MAX_VALUE);

        ListView<Collecte> l = liste(Main::resumeCollecte);
        l.setPrefHeight(240);
        Action maj = () -> l.getItems().setAll(collectes.mesCollectes(a));

        VBox form = formulaire(titre("Organiser une collecte"), nom, desc, date, lieu, cherches,
                principal("Organiser la collecte", () -> {
                    collectes.organiser(a, nom.getText(), desc.getText(), date.getValue(),
                            lieu.getText(), cherches.getText());
                    info("Collecte publiée : les citoyens peuvent maintenant vous envoyer des dons.");
                    nom.clear(); desc.clear(); lieu.clear(); cherches.clear(); date.setValue(null);
                    maj.run();
                }));
        VBox mesCollectes = page("Mes collectes", l, maj,
                bouton("Clôturer la collecte", "second", () -> { collectes.cloturer(a, choix(l)); maj.run(); }));

        ScrollPane sp = new ScrollPane(new VBox(24, form, mesCollectes));
        sp.setFitToWidth(true);
        return sp;
    }

    private Node publier(Citoyen c) {
        TextField titre = texte("Titre de l'annonce"), nom = texte("Nom de l'objet"),
                poids = texte("Poids (kg)"), lieu = texte("Localisation");
        TextArea desc = new TextArea();
        desc.setPromptText("Description");
        desc.setPrefRowCount(3);
        ComboBox<TypeOffre> type = combo(TypeOffre.values());
        ComboBox<EtatObjet> etat = combo(EtatObjet.values());
        ChampsObjet champs = new ChampsObjet();
        File[] choisie = new File[1];
        ImageView apercu = new ImageView();
        apercu.setFitWidth(220);
        apercu.setFitHeight(130);
        apercu.setPreserveRatio(true);
        Button choisir = bouton(Icones.PHOTO + " Choisir une photo", "second", () -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
            File f = fc.showOpenDialog(stage);
            if (f == null) return;
            choisie[0] = f;
            apercu.setImage(new Image(f.toURI().toString()));
        });
        VBox form = formulaire(titre("Publier une annonce"), titre, nom, desc, poids, lieu,
                new Label("Type d'offre"), type, new Label("État de l'objet"), etat,
                new Label("Catégorie de l'objet"), champs.noeud(),
                new Label("Photo de l'objet"), choisir, apercu,
                principal("Publier", () -> {
                    double kg = Double.parseDouble(poids.getText().trim().replace(',', '.'));
                    TypeOffre t = type.getValue();
                    int idObjet = annonces.publier(c, titre.getText(), desc.getText(), t,
                            champs.creer(nom.getText(), desc.getText(), etat.getValue(), kg, lieu.getText()));
                    if (choisie[0] != null) enregistrerPhoto(choisie[0], idObjet);
                    info(switch (t) {
                        case DON -> "Don publié : il est visible par les associations.";
                        case RECYCLAGE -> "Annonce envoyée au centre de recyclage.";
                        default -> "Annonce envoyée à la modération.";
                    });
                    titre.clear(); nom.clear(); desc.clear(); poids.clear(); lieu.clear();
                    apercu.setImage(null); choisie[0] = null; champs.vider();
                }));
        ScrollPane sp = new ScrollPane(form);
        sp.setFitToWidth(true);
        return sp;
    }

    private Node mesAnnonces(Citoyen c) {
        ListView<Annonce> l = listeAnnonces(Main::resumeMienne);
        Action maj = () -> l.getItems().setAll(annonces.mesAnnonces(c));
        return page("Mes annonces", l, maj,
                bouton("Supprimer l'annonce", "second", () -> {
                    annonces.annuler(c, choix(l));
                    info("Annonce supprimée.");
                    maj.run();
                }));
    }

    private Node recues(Citoyen c) {
        ListView<Demande> l = liste(d -> d.getAnnonce().getTitre() + "   " + Icones.PUCE + "   " + d.getTypeDemande() + "\n"
                + d.getCitoyen().getPrenom() + " : " + d.getMessage());
        Action maj = () -> l.getItems().setAll(demandes.recues(c));
        return page("Demandes reçues", l, maj,
                bouton("Accepter", "primary", () -> { demandes.accepter(choix(l)); maj.run(); }),
                bouton("Refuser", "second", () -> { demandes.refuser(choix(l)); maj.run(); }));
    }

    private Node miennes(Citoyen c) {
        ListView<Demande> l = liste(d -> d.getAnnonce().getTitre() + "   " + Icones.PUCE + "   " + d.consulterStatut() + "\n"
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
        ListView<Utilisateur> l = liste(x -> x.getPrenom() + " " + x.getNom() + "   " + Icones.PUCE + "   " + x.getClass().getSimpleName()
                + "\n" + x.getEmail() + "   " + Icones.PUCE + "   " + x.getTelephone() + (x.isCompteBloque() ? "   " + Icones.BLOQUE + " Bloqué" : "   " + Icones.ACTIF + " Actif"));
        Action maj = () -> l.getItems().setAll(auth.lister());
        return page("Utilisateurs", l, maj,
                bouton("Bloquer", "primary", () -> { auth.bloquer(admin, choix(l).getIdUtilisateur(), true); maj.run(); }),
                bouton("Débloquer", "second", () -> { auth.bloquer(admin, choix(l).getIdUtilisateur(), false); maj.run(); }));
    }

    /** Dons des citoyens : visibles uniquement par les associations. */
    private Node dons(Association a) {
        ListView<Annonce> l = listeAnnonces();
        Action maj = () -> l.getItems().setAll(annonces.dons(a));
        return page("Dons disponibles", l, maj,
                bouton("Accepter le don", "primary", () -> {
                    partenaires.recevoirDon(a, choix(l));
                    info("Don reçu, merci !");
                    maj.run();
                }),
                bouton("Refuser", "second", () -> {
                    partenaires.refuserDon(a, choix(l));
                    maj.run();
                }));
    }

    /** Annonces de recyclage : visibles uniquement par le centre de recyclage. */
    private Node traitements(CentreRecyclage c) {
        ListView<Annonce> l = listeAnnonces();
        Action maj = () -> l.getItems().setAll(annonces.recyclage());
        return page("Annonces de recyclage", l, maj,
                bouton("Accepter et recycler", "primary", () -> {
                    partenaires.accepterRecyclage(c, choix(l));
                    info("Objet accepté et recyclé.");
                    maj.run();
                }),
                bouton("Refuser", "second", () -> {
                    partenaires.refuserRecyclage(c, choix(l));
                    maj.run();
                }));
    }

    private Node historiqueDons(Association a) {
        ListView<Annonce> l = listeAnnonces(Main::resumePartenaire);
        return page("Historique des dons", l, () -> l.getItems().setAll(annonces.historiqueDons(a)));
    }

    private Node historiqueRecyclage(CentreRecyclage c) {
        ListView<Annonce> l = listeAnnonces(Main::resumePartenaire);
        return page("Historique du recyclage", l, () -> l.getItems().setAll(annonces.historiqueRecyclage(c)));
    }

    private Node profil(Utilisateur u) {
        VBox v = formulaire(titre("Mon profil"), new Label(Icones.UTILISATEUR + "  " + u.getPrenom() + " " + u.getNom()),
                new Label(Icones.EMAIL + "  " + u.getEmail()),
                new Label(Icones.TELEPHONE + "  " + u.getTelephone()));
        if (u.getAdresse() != null) v.getChildren().add(new Label(Icones.ADRESSE + "  " + u.getAdresse()));
        if (u instanceof Citoyen) essayer(() -> {
            Citoyen c = (Citoyen) new UtilisateurDAO().trouverParId(u.getIdUtilisateur());
            v.getChildren().add(titre(Icones.FEUILLE + " " + c.getEcoPoints() + " EcoPoints"));
        });
        essayer(() -> v.getChildren().add(blocImpact(u)));
        return v;
    }

    /** Impact environnemental : personnel, ou global pour l'administrateur. */
    private Node blocImpact(Utilisateur u) throws Exception {
        boolean global = u instanceof Administrateur;
        ImpactDAO dao = new ImpactDAO();
        Impact i = global ? dao.global() : dao.parUtilisateur(u.getIdUtilisateur());
        Label formules = new Label("Déchets évités = somme des poids (kg)\nCO2 évité = déchets évités × "
                + Impact.CO2_PAR_KG + " (estimation)");
        formules.setStyle("-fx-font-size:11px;-fx-opacity:0.7;");
        return new VBox(8,
                titre(Icones.IMPACT + (global ? " Impact global ReLoop" : " Mon impact")),
                new Label(Icones.DON + "  Objets réutilisés : " + i.getNombreObjetsReutilises()),
                new Label(Icones.RECYCLAGE + "  Objets recyclés : " + i.getNombreObjetsRecycles()),
                new Label(String.format("%s  Déchets évités : %.1f kg", Icones.HERBE, i.calculerDechetsEvites())),
                new Label(String.format("%s  CO2 évité : %.1f kg", Icones.FEUILLE, i.calculerCO2Evite())),
                formules);
    }

    public static void main(String[] args) { launch(args); }
}