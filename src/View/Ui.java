package View;

import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.shape.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import java.util.List;
import java.util.function.Function;

/** Charte graphique commune à tous les écrans. */
final class Ui {
    interface Action { void run() throws Exception; }

    static <T extends Node> T css(T n, String c) { n.getStyleClass().add(c); return n; }
    static Label titre(String t) { return css(new Label(t), "title"); }

    static void essayer(Action a) {
        try { a.run(); }
        catch (Exception e) { erreur(e.getMessage()); }
    }
    static void info(String m) { message(Icones.FEUILLE, "C'est fait", m); }
    static void erreur(String m) { message(Icones.ATTENTION, "Attention", m); }

    private static void message(String icone, String t, String m) {
        Label i = css(new Label(icone), "dialog-icon");
        Label texte = new Label(m);
        texte.setWrapText(true);
        texte.setMaxWidth(320);
        VBox v = new VBox(10, i, css(new Label(t), "dialog-title"), texte);
        v.setAlignment(Pos.CENTER);
        dialogue(v, ButtonType.OK).showAndWait();
    }

    /** Boîte de dialogue à la charte ReLoop (arrondie, sans barre Windows). */
    static Dialog<ButtonType> dialogue(Node contenu, ButtonType... boutons) {
        Dialog<ButtonType> d = new Dialog<>();
        Window.getWindows().stream().filter(Window::isFocused).findFirst().ifPresent(d::initOwner);
        d.initStyle(StageStyle.TRANSPARENT);
        DialogPane p = d.getDialogPane();
        p.getStylesheets().add(Ui.class.getResource("/ressources/style.css").toExternalForm());
        p.getStyleClass().add("reloop-dialog");
        p.setContent(contenu);
        p.getButtonTypes().setAll(boutons);
        for (ButtonType type : boutons) {
            Node b = p.lookupButton(type);
            b.getStyleClass().add(type == ButtonType.CANCEL ? "second" : "primary");
            b.setCursor(Cursor.HAND);
            if (type == ButtonType.CANCEL) ((Button) b).setText("Annuler");
        }
        p.getScene().setFill(javafx.scene.paint.Color.TRANSPARENT);
        return d;
    }

    static Button bouton(String t, String style, Action a) {
        Button b = css(new Button(t), style);
        b.setCursor(Cursor.HAND);
        b.setOnAction(e -> essayer(a));
        return b;
    }
    static Button principal(String t, Action a) {
        Button b = bouton(t + "   " + Icones.FLECHE, "primary", a);
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }
    static Hyperlink lien(String t, Action a) {
        Hyperlink h = new Hyperlink(t);
        h.setOnAction(e -> essayer(a));
        return h;
    }
    static TextField texte(String p) { TextField f = new TextField(); f.setPromptText(p); return f; }
    @SafeVarargs
    static <T> ComboBox<T> combo(T... v) {
        ComboBox<T> c = new ComboBox<>();
        c.getItems().setAll(v);
        c.setMaxWidth(Double.MAX_VALUE);
        c.getSelectionModel().selectFirst();
        return c;
    }
    static HBox champ(String icone, Node... n) {
        HBox h = css(new HBox(8, new Label(icone)), "field");
        h.getChildren().addAll(n);
        HBox.setHgrow(n[0], Priority.ALWAYS);
        h.setAlignment(Pos.CENTER_LEFT);
        h.setMinHeight(44);
        return h;
    }
    /** Mot de passe avec bouton afficher / masquer. */
    static HBox motDePasse(PasswordField p, String invite) {
        p.setPromptText(invite);
        TextField clair = texte(invite);
        clair.textProperty().bindBidirectional(p.textProperty());
        clair.setVisible(false);
        ToggleButton oeil = css(new ToggleButton(Icones.OEIL), "win");
        clair.visibleProperty().bind(oeil.selectedProperty());
        p.visibleProperty().bind(oeil.selectedProperty().not());
        return champ(Icones.VERROU, new StackPane(p, clair), oeil);
    }
    static VBox formulaire(Node... n) { return css(new VBox(12, n), "form"); }

    static <T> ListView<T> liste(Function<T, String> texte) {
        ListView<T> l = new ListView<>();
        l.setPlaceholder(new Label("Rien à afficher pour le moment " + Icones.HERBE));
        l.setCellFactory(v -> new ListCell<T>() {
            @Override protected void updateItem(T t, boolean vide) {
                super.updateItem(t, vide);
                if (vide || t == null) { setGraphic(null); return; }
                Label c = css(new Label(texte.apply(t)), "item");
                c.setWrapText(true);
                c.prefWidthProperty().bind(l.widthProperty().subtract(30));
                setGraphic(c);
            }
        });
        return l;
    }
    static <T> T choix(ListView<T> l) {
        T t = l.getSelectionModel().getSelectedItem();
        if (t == null) throw new IllegalStateException("Sélectionnez un élément.");
        return t;
    }
    static <T> VBox page(String t, ListView<T> l, Action maj, Node... actions) {
        essayer(maj);
        HBox barre = new HBox(10, actions);
        barre.getChildren().add(bouton(Icones.ACTUALISER + " Actualiser", "second", maj));
        VBox.setVgrow(l, Priority.ALWAYS);
        return new VBox(14, titre(t), l, barre);
    }

    /** Fenêtre arrondie : panneau illustré, vague, contenu et boutons − □ ×. */
    static Scene fenetre(Stage s, double largeur, Node contenu, Node... menu) {
        ImageView img = new ImageView(new Image(Ui.class.getResource("/ressources/panel.png").toExternalForm(), 364, 748, false, true));
        SVGPath vague = new SVGPath();
        vague.setContent("M325 0 C290 210 395 420 355 620 C340 700 370 730 385 748 L364 748 C325 690 318 660 335 580 C370 390 270 210 325 0 Z");
        vague.setStyle("-fx-fill:#cdd5bf;");
        Pane gauche = new Pane(img, vague);
        VBox nav = new VBox(8, menu);
        nav.setLayoutX(70);
        nav.setLayoutY(350);
        nav.setPrefWidth(220);
        gauche.getChildren().add(nav);
        gauche.setMinWidth(385);

        HBox controles = new HBox(6,
                bouton(Icones.REDUIRE, "win", () -> s.setIconified(true)),
                bouton(Icones.AGRANDIR, "win", () -> s.setMaximized(!s.isMaximized())),
                bouton(Icones.FERMER, "win", s::close));
        controles.setAlignment(Pos.CENTER_RIGHT);
        final double[] d = new double[2];
        controles.setOnMousePressed(e -> { d[0] = e.getScreenX() - s.getX(); d[1] = e.getScreenY() - s.getY(); });
        controles.setOnMouseDragged(e -> { s.setX(e.getScreenX() - d[0]); s.setY(e.getScreenY() - d[1]); });
        BorderPane droite = new BorderPane(contenu);
        droite.setTop(controles);
        droite.setPadding(new Insets(10, 32, 22, 20));

        HBox racine = css(new HBox(gauche, droite), "card");
        HBox.setHgrow(droite, Priority.ALWAYS);
        Rectangle masque = new Rectangle();
        masque.setArcWidth(56);
        masque.setArcHeight(56);
        masque.widthProperty().bind(racine.widthProperty());
        masque.heightProperty().bind(racine.heightProperty());
        racine.setClip(masque);
        Scene sc = new Scene(racine, largeur, 748, javafx.scene.paint.Color.TRANSPARENT);
        sc.getStylesheets().add(Ui.class.getResource("/ressources/style.css").toExternalForm());
        return sc;
    }
}