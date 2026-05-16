import javafx.animation.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;

import java.util.List;

/**
 * View — Single-class JavaFX front-end for the RMI Banking Client.
 *
 * Integrates with: ClientRMI, IBanqueService, Compte, Transaction
 *
 * Color palette: Professional banking — navy blue + white + slate gray
 * Inspired by institutional banks (BNP, Société Générale, CIH, etc.)
 */
public class View extends Application {

    // ═══════════════════════════════════════════════════════════════════════
    //  PROFESSIONAL BANK PALETTE
    // ═══════════════════════════════════════════════════════════════════════
    private static final String NAVY          = "#003366";   // Primary brand — deep institutional navy
    private static final String NAVY_DARK     = "#001F3F";   // Darker navy for sidebar
    private static final String NAVY_MID      = "#004080";   // Mid navy for hover states
    private static final String ACCENT        = "#0066CC";   // Trustworthy corporate blue
    private static final String ACCENT_LIGHT  = "#3388DD";   // Lighter blue for highlights
    private static final String WHITE         = "#FFFFFF";
    private static final String SURFACE       = "#F4F6F9";   // Off-white page background
    private static final String CARD_BG       = "#FFFFFF";   // Card background
    private static final String BORDER_LIGHT  = "#D8E0EA";   // Subtle borders
    private static final String BORDER_MID    = "#B8C8DA";   // Stronger borders
    private static final String TEXT_DARK     = "#0D1B2A";   // Near-black text
    private static final String TEXT_MID      = "#445566";   // Secondary text
    private static final String TEXT_MUTED    = "#7A8FA6";   // Muted/placeholder text
    private static final String SUCCESS       = "#1A7A4A";   // Bank-green (muted, trustworthy)
    private static final String SUCCESS_BG    = "#EAF5EF";
    private static final String ERROR         = "#B22222";   // Deep red — not alarming, firm
    private static final String ERROR_BG      = "#FDF0F0";
    private static final String WARNING_BG    = "#FFF8E6";
    private static final String WARNING       = "#7A5200";

    // ═══════════════════════════════════════════════════════════════════════
    //  STATE
    // ═══════════════════════════════════════════════════════════════════════
    private ClientRMI client;
    private BorderPane root;
    private StackPane  contentArea;
    private Label      statusBar;
    private VBox       sidebarNav;
    private String     activeId = "";
    private Stage      primaryStage;

    // ═══════════════════════════════════════════════════════════════════════
    //  APPLICATION ENTRY
    // ═══════════════════════════════════════════════════════════════════════
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.client = ClientRMI.getInstance();
        stage.setTitle("Banque RMI — Espace Client");
        stage.setMinWidth(1080);
        stage.setMinHeight(680);
        showLoginScreen(stage);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  LOGIN SCREEN
    // ═══════════════════════════════════════════════════════════════════════
    private void showLoginScreen(Stage stage) {
        // Split layout: left brand panel + right form panel
        HBox loginRoot = new HBox();
        loginRoot.setStyle("-fx-background-color: " + SURFACE + ";");

        // ── Left: Brand panel ──────────────────────────────────────────────
        VBox brandPanel = new VBox();
        brandPanel.setPrefWidth(420);
        brandPanel.setMinWidth(380);
        brandPanel.setStyle("-fx-background-color: " + NAVY_DARK + ";");
        brandPanel.setAlignment(Pos.CENTER);
        brandPanel.setSpacing(0);

        // Subtle grid overlay on brand panel
        StackPane brandStack = new StackPane();
        brandStack.setStyle("-fx-background-color: " + NAVY_DARK + ";");
        HBox.setHgrow(brandStack, Priority.NEVER);
        brandStack.setPrefWidth(420);

        // Decorative diagonal stripe
        Rectangle stripe1 = new Rectangle(420, 700);
        stripe1.setFill(Color.web(NAVY + "88"));
        stripe1.setRotate(15);
        stripe1.setTranslateX(-80);
        stripe1.setTranslateY(-200);

        Rectangle stripe2 = new Rectangle(180, 700);
        stripe2.setFill(Color.web(ACCENT + "22"));
        stripe2.setRotate(15);
        stripe2.setTranslateX(100);
        stripe2.setTranslateY(100);

        VBox brandContent = new VBox(20);
        brandContent.setAlignment(Pos.CENTER_LEFT);
        brandContent.setPadding(new Insets(0, 48, 0, 52));

        // Logo mark
        HBox logoRow = new HBox(14);
        logoRow.setAlignment(Pos.CENTER_LEFT);
        StackPane logoMark = new StackPane();
        logoMark.setPrefSize(52, 52);
        logoMark.setStyle(
                "-fx-background-color: " + ACCENT + ";" +
                        "-fx-background-radius: 12;"
        );
        Label logoLetter = new Label("B");
        logoLetter.setStyle("-fx-font-size: 26; -fx-font-weight: bold; -fx-text-fill: white;");
        logoMark.getChildren().add(logoLetter);

        VBox logoText = new VBox(2);
        Label bankName = new Label("BANQUE RMI");
        bankName.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white; -fx-letter-spacing: 3;");
        Label bankTagline = new Label("Votre banque en ligne");
        bankTagline.setStyle("-fx-font-size: 12; -fx-text-fill: " + ACCENT_LIGHT + ";");
        logoText.getChildren().addAll(bankName, bankTagline);
        logoRow.getChildren().addAll(logoMark, logoText);

        // Separator
        Rectangle sep = new Rectangle(56, 3);
        sep.setFill(Color.web(ACCENT));
        sep.setArcWidth(3); sep.setArcHeight(3);

        // Taglines
        Label headline = new Label("Gérez vos\nfinances en\ntoute confiance.");
        headline.setStyle(
                "-fx-font-size: 30; -fx-font-weight: bold; -fx-text-fill: white;" +
                        "-fx-line-spacing: 4;"
        );
        headline.setWrapText(true);

        Label subline = new Label("Accédez à tous vos comptes,\neffectuez des opérations sécurisées\net suivez vos transactions.");
        subline.setStyle("-fx-font-size: 13; -fx-text-fill: " + TEXT_MUTED + "; -fx-line-spacing: 3;");
        subline.setWrapText(true);

        // Feature pills
        VBox pills = new VBox(10);
        pills.setPadding(new Insets(8, 0, 0, 0));
        String[] features = {"✔   Transactions sécurisées en temps réel", "✔   Gestion complète des comptes", "✔   Historique détaillé des opérations"};
        for (String f : features) {
            Label pill = new Label(f);
            pill.setStyle("-fx-font-size: 12; -fx-text-fill: " + ACCENT_LIGHT + ";");
            pills.getChildren().add(pill);
        }

        brandContent.getChildren().addAll(logoRow, sep, headline, subline, pills);
        brandStack.getChildren().addAll(stripe1, stripe2, brandContent);

        // ── Right: Login form ──────────────────────────────────────────────
        StackPane formOuter = new StackPane();
        formOuter.setStyle("-fx-background-color: " + SURFACE + ";");
        HBox.setHgrow(formOuter, Priority.ALWAYS);

        VBox formCard = new VBox(20);
        formCard.setMaxWidth(400);
        formCard.setPadding(new Insets(40));
        formCard.setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                        "-fx-border-color: " + BORDER_LIGHT + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        DropShadow ds = new DropShadow(20, 0, 4, Color.web("#00000018"));
        formCard.setEffect(ds);
        formCard.setOpacity(0);

        // Form title
        VBox formHeader = new VBox(4);
        Label formTitle = new Label("Connexion");
        formTitle.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label formSub = new Label("Entrez vos identifiants pour accéder à votre espace");
        formSub.setStyle("-fx-font-size: 12; -fx-text-fill: " + TEXT_MUTED + ";");
        formSub.setWrapText(true);
        formHeader.getChildren().addAll(formTitle, formSub);

        // Fields
        VBox serverGrp = loginFieldGroup("Adresse du Serveur", "localhost", false);
        TextField serverField = (TextField) serverGrp.getChildren().get(1);

        VBox loginGrp = loginFieldGroup("Identifiant", "Votre identifiant bancaire", false);
        TextField loginField = (TextField) loginGrp.getChildren().get(1);

        VBox passGrp = loginFieldGroup("Mot de Passe", "••••••••", true);
        PasswordField passField = (PasswordField) passGrp.getChildren().get(1);

        // Error banner (hidden by default)
        HBox errBanner = new HBox(8);
        errBanner.setPadding(new Insets(10, 14, 10, 14));
        errBanner.setStyle(
                "-fx-background-color: " + ERROR_BG + ";" +
                        "-fx-border-color: " + ERROR + "44;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;"
        );
        errBanner.setVisible(false);
        errBanner.setManaged(false);
        Label errIcon = new Label("!");
        errIcon.setStyle("-fx-font-weight: bold; -fx-text-fill: " + ERROR + "; -fx-font-size: 13;");
        Label errMsg = new Label("");
        errMsg.setStyle("-fx-text-fill: " + ERROR + "; -fx-font-size: 12;");
        errMsg.setWrapText(true);
        errBanner.getChildren().addAll(errIcon, errMsg);

        // Login button
        Button loginBtn = primaryButton("Connexion");

        Runnable doLogin = () -> {
            String host  = serverField.getText().trim().isEmpty() ? "localhost" : serverField.getText().trim();
            String login = loginField.getText().trim();
            String mdp   = passField.getText();

            if (login.isEmpty() || mdp.isEmpty()) {
                showBannerError(errBanner, errMsg, "Veuillez remplir tous les champs.");
                return;
            }
            hideErrorBanner(errBanner);
            loginBtn.setDisable(true);
            loginBtn.setText("Connexion en cours...");

            runAsync(() -> {
                try {
                    if (!client.isConnected()) client.connect(host);
                    boolean ok = client.getService().authentifier(login, mdp);
                    Platform.runLater(() -> {
                        if (ok) {
                            showMainApp(stage);
                        } else {
                            showBannerError(errBanner, errMsg, "Identifiant ou mot de passe incorrect. Veuillez réessayer.");
                            loginBtn.setDisable(false);
                            loginBtn.setText("Connexion");
                            shake(formCard);
                            passField.clear();
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        showBannerError(errBanner, errMsg, "Impossible de joindre le serveur : " + e.getMessage());
                        loginBtn.setDisable(false);
                        loginBtn.setText("Connexion");
                    });
                }
            });
        };

        loginBtn.setOnAction(e -> doLogin.run());
        passField.setOnAction(e -> doLogin.run());

        // Footer note
        Label secNote = new Label("🔒  Connexion sécurisée via RMI");
        secNote.setStyle("-fx-font-size: 11; -fx-text-fill: " + TEXT_MUTED + ";");

        formCard.getChildren().addAll(formHeader, serverGrp, loginGrp, passGrp, errBanner, loginBtn, secNote);
        formOuter.getChildren().add(formCard);

        loginRoot.getChildren().addAll(brandStack, formOuter);

        // Fade-in form card
        FadeTransition ft = new FadeTransition(Duration.millis(500), formCard);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
        TranslateTransition tt = new TranslateTransition(Duration.millis(500), formCard);
        tt.setFromY(20); tt.setToY(0); tt.play();

        Scene scene = new Scene(loginRoot, 1000, 620);
        stage.setScene(scene);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MAIN APP — Sidebar + Content
    // ═══════════════════════════════════════════════════════════════════════
    private void showMainApp(Stage stage) {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + SURFACE + ";");

        root.setTop(buildTopBar());
        root.setLeft(buildSidebar());
        root.setCenter(buildCenter());
        root.setBottom(buildStatusBar());

        Scene scene = new Scene(root, 1200, 750);
        stage.setScene(scene);
        stage.setTitle("Banque RMI — Tableau de Bord");

        navigateTo("solde", buildSoldePanel());
    }

    // ─── Top navigation bar ───────────────────────────────────────────────────
    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(0, 24, 0, 0));
        bar.setPrefHeight(56);
        bar.setStyle(
                "-fx-background-color: " + NAVY_DARK + ";" +
                        "-fx-border-color: " + NAVY_MID + ";" +
                        "-fx-border-width: 0 0 1 0;"
        );

        // Logo zone (matches sidebar width)
        HBox logoZone = new HBox(12);
        logoZone.setPrefWidth(230);
        logoZone.setMinWidth(230);
        logoZone.setAlignment(Pos.CENTER_LEFT);
        logoZone.setPadding(new Insets(0, 0, 0, 20));
        logoZone.setStyle("-fx-border-color: " + NAVY_MID + "; -fx-border-width: 0 1 0 0;");

        StackPane lm = new StackPane();
        lm.setPrefSize(32, 32);
        lm.setStyle("-fx-background-color: " + ACCENT + "; -fx-background-radius: 8;");
        Label ll = new Label("B");
        ll.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: white;");
        lm.getChildren().add(ll);

        Label bankLbl = new Label("BANQUE RMI");
        bankLbl.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: white; -fx-letter-spacing: 2;");
        logoZone.getChildren().addAll(lm, bankLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Right side: user badge + logout
        Label userBadge = new Label("●  Connecté");
        userBadge.setStyle("-fx-font-size: 11; -fx-text-fill: " + ACCENT_LIGHT + "; -fx-padding: 4 12; -fx-background-color: " + ACCENT + "22; -fx-background-radius: 20;");

        Button logoutBtn = new Button("Déconnexion");
        logoutBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + ACCENT_LIGHT + ";" +
                        "-fx-font-size: 12;" +
                        "-fx-padding: 6 14;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-color: " + ACCENT_LIGHT + "66;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;"
        );
        logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle(
                "-fx-background-color: " + ACCENT + "33;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 12;" +
                        "-fx-padding: 6 14;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-color: " + ACCENT_LIGHT + ";" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;"
        ));
        logoutBtn.setOnMouseExited(e -> logoutBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + ACCENT_LIGHT + ";" +
                        "-fx-font-size: 12;" +
                        "-fx-padding: 6 14;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-color: " + ACCENT_LIGHT + "66;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;"
        ));
        logoutBtn.setOnAction(e -> { client.disconnect(); showLoginScreen(primaryStage); });

        HBox rightSection = new HBox(16);
        rightSection.setAlignment(Pos.CENTER);
        rightSection.getChildren().addAll(userBadge, logoutBtn);

        bar.getChildren().addAll(logoZone, spacer, rightSection);
        return bar;
    }

    // ─── Sidebar ─────────────────────────────────────────────────────────────
    private VBox buildSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(230);
        sidebar.setStyle(
                "-fx-background-color: " + NAVY_DARK + ";" +
                        "-fx-border-color: " + NAVY_MID + ";" +
                        "-fx-border-width: 0 1 0 0;"
        );

        sidebarNav = new VBox(2);
        sidebarNav.setPadding(new Insets(20, 12, 12, 12));

        Label opSection = sectionLabel("OPÉRATIONS");
        Button btnSolde    = navBtn("solde",     "Consulter le Solde",   "◈");
        Button btnDeposer  = navBtn("deposer",   "Déposer",              "↓");
        Button btnRetirer  = navBtn("retirer",   "Retirer",              "↑");
        Button btnVirement = navBtn("virement",  "Virement",             "⇄");
        Button btnHisto    = navBtn("historique","Historique",           "≡");

        Label mgmtSection = sectionLabel("GESTION DES COMPTES");
        Button btnComptes  = navBtn("comptes",   "Liste des Comptes",    "◻");
        Button btnCreer    = navBtn("creer",     "Nouveau Compte",       "+");
        Button btnSuppr    = navBtn("supprimer", "Supprimer un Compte",  "×");

        sidebarNav.getChildren().addAll(
                opSection,
                btnSolde, btnDeposer, btnRetirer, btnVirement, btnHisto,
                sidebarDivider(),
                mgmtSection,
                btnComptes, btnCreer, btnSuppr
        );

        // Wire actions
        btnSolde.setOnAction(e    -> navigateTo("solde",      buildSoldePanel()));
        btnDeposer.setOnAction(e  -> navigateTo("deposer",    buildDeposerPanel()));
        btnRetirer.setOnAction(e  -> navigateTo("retirer",    buildRetirerPanel()));
        btnVirement.setOnAction(e -> navigateTo("virement",   buildVirementPanel()));
        btnHisto.setOnAction(e    -> navigateTo("historique", buildHistoriquePanel()));
        btnComptes.setOnAction(e  -> navigateTo("comptes",    buildComptesPanel()));
        btnCreer.setOnAction(e    -> navigateTo("creer",      buildCreerPanel()));
        btnSuppr.setOnAction(e    -> navigateTo("supprimer",  buildSupprimerPanel()));

        sidebar.getChildren().add(sidebarNav);
        return sidebar;
    }

    private StackPane buildCenter() {
        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: " + SURFACE + ";");
        contentArea.setPadding(new Insets(28, 32, 28, 32));
        return contentArea;
    }

    private Label buildStatusBar() {
        statusBar = new Label("  Prêt");
        statusBar.setMaxWidth(Double.MAX_VALUE);
        statusBar.setPadding(new Insets(5, 16, 5, 16));
        statusBar.setStyle(
                "-fx-background-color: " + NAVY_DARK + ";" +
                        "-fx-text-fill: " + TEXT_MUTED + ";" +
                        "-fx-font-size: 11;" +
                        "-fx-border-color: " + NAVY_MID + ";" +
                        "-fx-border-width: 1 0 0 0;"
        );
        return statusBar;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  PANELS
    // ═══════════════════════════════════════════════════════════════════════

    // ── 1. Solde ──────────────────────────────────────────────────────────────
    private Node buildSoldePanel() {
        VBox panel = panelShell("Consulter le Solde", "Entrez un numéro de compte pour afficher son solde actuel.");

        VBox formCard = formCard();
        TextField ncField = inputField("Numéro de compte (ex: CPT-001)");
        Button btn = primaryButton("Consulter le solde");

        // Result display card
        VBox resultCard = new VBox(8);
        resultCard.setPadding(new Insets(20, 24, 20, 24));
        resultCard.setStyle(
                "-fx-background-color: " + SURFACE + ";" +
                        "-fx-border-color: " + BORDER_LIGHT + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );
        resultCard.setVisible(false);
        resultCard.setManaged(false);

        Label resultTitle = new Label("SOLDE DISPONIBLE");
        resultTitle.setStyle("-fx-font-size: 10; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + "; -fx-letter-spacing: 1;");
        Label resultAmount = new Label();
        resultAmount.setStyle("-fx-font-size: 32; -fx-font-weight: bold; -fx-text-fill: " + NAVY + ";");
        Label resultAcc = new Label();
        resultAcc.setStyle("-fx-font-size: 12; -fx-text-fill: " + TEXT_MID + ";");
        resultCard.getChildren().addAll(resultTitle, resultAmount, resultAcc);

        btn.setOnAction(e -> {
            String nc = ncField.getText().trim();
            if (nc.isEmpty()) { setStatus("Numéro de compte requis.", false); return; }
            btn.setDisable(true);
            runAsync(() -> {
                try {
                    double solde = client.getService().consulterSolde(nc);
                    Platform.runLater(() -> {
                        resultAmount.setText(String.format("%,.2f DH", solde));
                        resultAcc.setText("Compte n° " + nc);
                        resultCard.setVisible(true);
                        resultCard.setManaged(true);
                        btn.setDisable(false);
                        setStatus("Solde consulté avec succès.", true);
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> { setStatus("Erreur : " + ex.getMessage(), false); btn.setDisable(false); });
                }
            });
        });

        formCard.getChildren().addAll(
                fieldGroup("Numéro de compte", ncField),
                btn,
                resultCard
        );
        panel.getChildren().add(formCard);
        return panel;
    }

    // ── 2. Déposer ────────────────────────────────────────────────────────────
    private Node buildDeposerPanel() {
        VBox panel = panelShell("Dépôt de Fonds", "Créditer un montant sur un compte bancaire.");
        VBox formCard = formCard();

        TextField ncField = inputField("Numéro de compte");
        TextField mtField = inputField("Montant à déposer (DH)");
        Button btn = primaryButton("Valider le dépôt");
        HBox feedback = feedbackBox();

        btn.setOnAction(e -> {
            try {
                String nc = ncField.getText().trim();
                double mt = Double.parseDouble(mtField.getText().replace(",", ".").trim());
                if (nc.isEmpty() || mt <= 0) { setStatus("Données invalides.", false); return; }
                btn.setDisable(true);
                runAsync(() -> {
                    try {
                        boolean ok = client.getService().deposer(nc, mt);
                        Platform.runLater(() -> {
                            showFeedback(feedback,
                                    ok ? "Le dépôt de " + String.format("%,.2f DH", mt) + " a été effectué avec succès sur le compte " + nc + "."
                                            : "L'opération de dépôt a échoué. Vérifiez les informations saisies.",
                                    ok);
                            if (ok) { ncField.clear(); mtField.clear(); }
                            btn.setDisable(false);
                            setStatus(ok ? "Dépôt effectué." : "Dépôt échoué.", ok);
                        });
                    } catch (Exception ex) {
                        Platform.runLater(() -> { setStatus("Erreur : " + ex.getMessage(), false); btn.setDisable(false); });
                    }
                });
            } catch (NumberFormatException ex) { setStatus("Montant invalide.", false); }
        });

        formCard.getChildren().addAll(
                fieldGroup("Numéro de compte", ncField),
                fieldGroup("Montant (DH)", mtField),
                btn, feedback
        );
        panel.getChildren().add(formCard);
        return panel;
    }

    // ── 3. Retirer ────────────────────────────────────────────────────────────
    private Node buildRetirerPanel() {
        VBox panel = panelShell("Retrait de Fonds", "Débiter un montant depuis un compte bancaire.");
        VBox formCard = formCard();

        TextField ncField = inputField("Numéro de compte");
        TextField mtField = inputField("Montant à retirer (DH)");
        Button btn = primaryButton("Valider le retrait");
        HBox feedback = feedbackBox();

        btn.setOnAction(e -> {
            try {
                String nc = ncField.getText().trim();
                double mt = Double.parseDouble(mtField.getText().replace(",", ".").trim());
                if (nc.isEmpty() || mt <= 0) { setStatus("Données invalides.", false); return; }
                btn.setDisable(true);
                runAsync(() -> {
                    try {
                        boolean ok = client.getService().retirer(nc, mt);
                        Platform.runLater(() -> {
                            showFeedback(feedback,
                                    ok ? "Le retrait de " + String.format("%,.2f DH", mt) + " a été effectué avec succès."
                                            : "Retrait refusé. Vérifiez le solde disponible ou les informations saisies.",
                                    ok);
                            if (ok) { ncField.clear(); mtField.clear(); }
                            btn.setDisable(false);
                            setStatus(ok ? "Retrait effectué." : "Retrait refusé.", ok);
                        });
                    } catch (Exception ex) {
                        Platform.runLater(() -> { setStatus("Erreur : " + ex.getMessage(), false); btn.setDisable(false); });
                    }
                });
            } catch (NumberFormatException ex) { setStatus("Montant invalide.", false); }
        });

        formCard.getChildren().addAll(
                fieldGroup("Numéro de compte", ncField),
                fieldGroup("Montant (DH)", mtField),
                btn, feedback
        );
        panel.getChildren().add(formCard);
        return panel;
    }

    // ── 4. Virement ───────────────────────────────────────────────────────────
    private Node buildVirementPanel() {
        VBox panel = panelShell("Virement Bancaire", "Transférer des fonds entre deux comptes.");
        VBox formCard = formCard();

        TextField srcField = inputField("Numéro du compte source");
        TextField dstField = inputField("Numéro du compte destinataire");
        TextField mtField  = inputField("Montant du virement (DH)");
        Button btn = primaryButton("Effectuer le virement");
        HBox feedback = feedbackBox();

        // Two-column account row
        HBox accountsRow = new HBox(16);
        VBox srcGroup = fieldGroup("Compte Source", srcField);
        VBox dstGroup = fieldGroup("Compte Destinataire", dstField);
        HBox.setHgrow(srcGroup, Priority.ALWAYS);
        HBox.setHgrow(dstGroup, Priority.ALWAYS);

        StackPane arrowBox = new StackPane();
        arrowBox.setPadding(new Insets(22, 0, 0, 0));
        arrowBox.setAlignment(Pos.TOP_CENTER);
        Rectangle arrowLine = new Rectangle(32, 2);
        arrowLine.setFill(Color.web(BORDER_MID));
        Label arrowHead = new Label("›");
        arrowHead.setStyle("-fx-font-size: 18; -fx-text-fill: " + ACCENT + "; -fx-font-weight: bold;");
        arrowBox.getChildren().addAll(arrowLine, arrowHead);

        accountsRow.getChildren().addAll(srcGroup, arrowBox, dstGroup);

        btn.setOnAction(e -> {
            try {
                String src = srcField.getText().trim();
                String dst = dstField.getText().trim();
                double mt  = Double.parseDouble(mtField.getText().replace(",", ".").trim());
                if (src.isEmpty() || dst.isEmpty() || mt <= 0) { setStatus("Veuillez remplir tous les champs.", false); return; }
                btn.setDisable(true);
                runAsync(() -> {
                    try {
                        boolean ok = client.getService().virement(src, dst, mt);
                        Platform.runLater(() -> {
                            showFeedback(feedback,
                                    ok ? "Virement de " + String.format("%,.2f DH", mt) + " de " + src + " vers " + dst + " effectué."
                                            : "Le virement a échoué. Vérifiez le solde et les numéros de comptes.",
                                    ok);
                            if (ok) { srcField.clear(); dstField.clear(); mtField.clear(); }
                            btn.setDisable(false);
                            setStatus(ok ? "Virement effectué." : "Virement échoué.", ok);
                        });
                    } catch (Exception ex) {
                        Platform.runLater(() -> { setStatus("Erreur : " + ex.getMessage(), false); btn.setDisable(false); });
                    }
                });
            } catch (NumberFormatException ex) { setStatus("Montant invalide.", false); }
        });

        formCard.getChildren().addAll(accountsRow, fieldGroup("Montant (DH)", mtField), btn, feedback);
        panel.getChildren().add(formCard);
        return panel;
    }

    // ── 5. Historique ─────────────────────────────────────────────────────────
    private Node buildHistoriquePanel() {
        VBox panel = panelShell("Historique des Transactions", "Consultez le relevé complet des opérations d'un compte.");

        VBox topCard = formCard();
        topCard.setSpacing(12);

        HBox searchRow = new HBox(12);
        searchRow.setAlignment(Pos.BOTTOM_LEFT);
        TextField ncField = inputField("Numéro de compte");
        HBox.setHgrow(ncField, Priority.ALWAYS);
        Button searchBtn = primaryButton("Rechercher");
        searchBtn.setMinWidth(140);
        searchBtn.setMaxWidth(140);
        searchRow.getChildren().addAll(fieldGroup("Numéro de compte", ncField), searchBtn);

        topCard.getChildren().add(searchRow);

        // Table card
        VBox tableCard = new VBox(12);
        tableCard.setPadding(new Insets(20));
        tableCard.setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                        "-fx-border-color: " + BORDER_LIGHT + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        tableCard.setEffect(new DropShadow(8, 0, 2, Color.web("#0000000A")));
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        Label tableTitle = new Label("Résultats");
        tableTitle.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        TableView<Transaction> table = buildTransactionTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        tableCard.getChildren().addAll(tableTitle, table);

        searchBtn.setOnAction(e -> {
            String nc = ncField.getText().trim();
            if (nc.isEmpty()) { setStatus("Numéro de compte requis.", false); return; }
            searchBtn.setDisable(true);
            runAsync(() -> {
                try {
                    List<Transaction> hist = client.getService().getHistorique(nc);
                    Platform.runLater(() -> {
                        table.setItems(FXCollections.observableArrayList(hist));
                        tableTitle.setText("Résultats — " + hist.size() + " transaction(s) pour le compte " + nc);
                        setStatus(hist.size() + " transaction(s) trouvée(s).", true);
                        searchBtn.setDisable(false);
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> { setStatus("Erreur : " + ex.getMessage(), false); searchBtn.setDisable(false); });
                }
            });
        });

        panel.getChildren().addAll(topCard, tableCard);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        VBox.setVgrow(panel, Priority.ALWAYS);
        return panel;
    }

    // ── 6. Comptes ────────────────────────────────────────────────────────────
    private Node buildComptesPanel() {
        VBox panel = panelShell("Liste des Comptes", "Tous les comptes bancaires actifs dans le système.");

        VBox tableCard = new VBox(14);
        tableCard.setPadding(new Insets(20));
        tableCard.setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                        "-fx-border-color: " + BORDER_LIGHT + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        tableCard.setEffect(new DropShadow(8, 0, 2, Color.web("#0000000A")));
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        HBox toolbar = new HBox();
        toolbar.setAlignment(Pos.CENTER_LEFT);
        Label tblTitle = new Label("Comptes actifs");
        tblTitle.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Button refreshBtn = outlineButton("↻  Actualiser");
        toolbar.getChildren().addAll(tblTitle, spacer, refreshBtn);

        TableView<Compte> table = new TableView<>();
        styleDataTable(table);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Compte, String> colNum   = tCol("N° Compte",     "numeroCompte",  190);
        TableColumn<Compte, String> colUser  = tCol("ID Utilisateur","idUtilisateur", 150);
        TableColumn<Compte, String> colSolde = tCol("Solde (DH)",    "solde",         140);
        TableColumn<Compte, String> colDate  = tCol("Date Création", "dateCreation",  190);
        table.getColumns().addAll(colNum, colUser, colSolde, colDate);

        Runnable load = () -> runAsync(() -> {
            try {
                List<Compte> comptes = client.getService().listerComptes();
                Platform.runLater(() -> {
                    table.setItems(FXCollections.observableArrayList(comptes));
                    tblTitle.setText("Comptes actifs — " + comptes.size() + " compte(s)");
                    setStatus(comptes.size() + " compte(s) chargé(s).", true);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> setStatus("Erreur : " + ex.getMessage(), false));
            }
        });

        refreshBtn.setOnAction(e -> load.run());
        load.run();

        tableCard.getChildren().addAll(toolbar, table);
        panel.getChildren().add(tableCard);
        VBox.setVgrow(panel, Priority.ALWAYS);
        return panel;
    }

    // ── 7. Créer Compte ───────────────────────────────────────────────────────
    private Node buildCreerPanel() {
        VBox panel = panelShell("Créer un Nouveau Compte", "Ouvrir un compte bancaire pour un titulaire.");
        VBox formCard = formCard();

        TextField userField  = inputField("Identifiant du titulaire");
        TextField soldeField = inputField("Solde initial (DH)");
        Button btn = primaryButton("Créer le compte");
        HBox feedback = feedbackBox();

        btn.setOnAction(e -> {
            try {
                String user  = userField.getText().trim();
                double solde = Double.parseDouble(soldeField.getText().replace(",", ".").trim());
                if (user.isEmpty()) { setStatus("L'identifiant du titulaire est requis.", false); return; }
                btn.setDisable(true);
                runAsync(() -> {
                    try {
                        boolean ok = client.getService().creerCompte(user, solde);
                        Platform.runLater(() -> {
                            showFeedback(feedback,
                                    ok ? "Le compte pour l'utilisateur « " + user + " » a été créé avec succès."
                                            : "La création du compte a échoué. Vérifiez les informations saisies.",
                                    ok);
                            if (ok) { userField.clear(); soldeField.clear(); }
                            btn.setDisable(false);
                            setStatus(ok ? "Compte créé." : "Création échouée.", ok);
                        });
                    } catch (Exception ex) {
                        Platform.runLater(() -> { setStatus("Erreur : " + ex.getMessage(), false); btn.setDisable(false); });
                    }
                });
            } catch (NumberFormatException ex) { setStatus("Solde initial invalide.", false); }
        });

        formCard.getChildren().addAll(
                fieldGroup("Identifiant du titulaire", userField),
                fieldGroup("Solde initial (DH)", soldeField),
                btn, feedback
        );
        panel.getChildren().add(formCard);
        return panel;
    }

    // ── 8. Supprimer Compte ───────────────────────────────────────────────────
    private Node buildSupprimerPanel() {
        VBox panel = panelShell("Supprimer un Compte", "Désactiver définitivement un compte bancaire.");
        VBox formCard = formCard();

        // Warning notice
        HBox notice = new HBox(12);
        notice.setAlignment(Pos.CENTER_LEFT);
        notice.setPadding(new Insets(12, 16, 12, 16));
        notice.setStyle(
                "-fx-background-color: " + WARNING_BG + ";" +
                        "-fx-border-color: " + WARNING + "44;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );
        Label noticeIcon = new Label("⚠");
        noticeIcon.setStyle("-fx-font-size: 16; -fx-text-fill: " + WARNING + ";");
        Label noticeText = new Label("Cette opération est irréversible. Le compte sera définitivement désactivé.");
        noticeText.setStyle("-fx-font-size: 12; -fx-text-fill: " + WARNING + ";");
        noticeText.setWrapText(true);
        notice.getChildren().addAll(noticeIcon, noticeText);

        TextField ncField = inputField("Numéro du compte à supprimer");

        Button btn = new Button("Supprimer le compte");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(
                "-fx-background-color: " + ERROR + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13;" +
                        "-fx-padding: 11 20;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;"
        );

        HBox feedback = feedbackBox();

        btn.setOnAction(e -> {
            String nc = ncField.getText().trim();
            if (nc.isEmpty()) { setStatus("Numéro de compte requis.", false); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmation de suppression");
            confirm.setHeaderText("Supprimer le compte " + nc + " ?");
            confirm.setContentText("Cette action est irréversible. Le compte sera désactivé immédiatement.");
            confirm.showAndWait().ifPresent(r -> {
                if (r == ButtonType.OK) {
                    btn.setDisable(true);
                    runAsync(() -> {
                        try {
                            boolean ok = client.getService().supprimerCompte(nc);
                            Platform.runLater(() -> {
                                showFeedback(feedback,
                                        ok ? "Le compte " + nc + " a été désactivé avec succès."
                                                : "La suppression a échoué. Vérifiez le numéro de compte.",
                                        ok);
                                if (ok) ncField.clear();
                                btn.setDisable(false);
                                setStatus(ok ? "Compte supprimé." : "Suppression échouée.", ok);
                            });
                        } catch (Exception ex) {
                            Platform.runLater(() -> { setStatus("Erreur : " + ex.getMessage(), false); btn.setDisable(false); });
                        }
                    });
                }
            });
        });

        formCard.getChildren().addAll(notice, fieldGroup("Numéro de compte", ncField), btn, feedback);
        panel.getChildren().add(formCard);
        return panel;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  NAVIGATION
    // ═══════════════════════════════════════════════════════════════════════
    private void navigateTo(String id, Node content) {
        activeId = id;
        sidebarNav.getChildren().forEach(n -> {
            if (n instanceof Button btn) {
                String btnId = (String) btn.getUserData();
                btn.setStyle(id.equals(btnId) ? activeNavStyle() : navStyle());
            }
        });
        content.setOpacity(0);
        contentArea.getChildren().setAll(content);
        FadeTransition ft = new FadeTransition(Duration.millis(220), content);
        ft.setToValue(1); ft.play();
        TranslateTransition tt = new TranslateTransition(Duration.millis(220), content);
        tt.setFromX(12); tt.setToX(0); tt.play();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  COMPONENT BUILDERS
    // ═══════════════════════════════════════════════════════════════════════

    private VBox panelShell(String title, String subtitle) {
        VBox shell = new VBox(20);
        shell.setMaxWidth(Double.MAX_VALUE);
        shell.setMaxHeight(Double.MAX_VALUE);

        VBox header = new VBox(6);
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label s = new Label(subtitle);
        s.setStyle("-fx-font-size: 12; -fx-text-fill: " + TEXT_MUTED + ";");

        // Navy accent line
        Rectangle line = new Rectangle(40, 3);
        line.setFill(Color.web(ACCENT));
        line.setArcWidth(3); line.setArcHeight(3);

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: " + BORDER_LIGHT + ";");

        header.getChildren().addAll(t, line, s, sep);
        shell.getChildren().add(header);
        return shell;
    }

    private VBox formCard() {
        VBox c = new VBox(16);
        c.setPadding(new Insets(24));
        c.setMaxWidth(620);
        c.setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                        "-fx-border-color: " + BORDER_LIGHT + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        c.setEffect(new DropShadow(8, 0, 2, Color.web("#0000000A")));
        return c;
    }

    private TextField inputField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setMaxWidth(Double.MAX_VALUE);
        String base =
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-border-color: " + BORDER_MID + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-text-fill: " + TEXT_DARK + ";" +
                        "-fx-prompt-text-fill: " + TEXT_MUTED + ";" +
                        "-fx-font-size: 13;" +
                        "-fx-padding: 9 12;";
        tf.setStyle(base);
        tf.focusedProperty().addListener((obs, old, now) -> tf.setStyle(
                base.replace(BORDER_MID, now ? ACCENT : BORDER_MID)
        ));
        return tf;
    }

    private VBox fieldGroup(String label, TextField field) {
        VBox box = new VBox(5);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MID + ";");
        box.getChildren().addAll(lbl, field);
        return box;
    }

    private Button primaryButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        String base =
                "-fx-background-color: " + NAVY + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13;" +
                        "-fx-padding: 10 20;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;";
        String hover =
                "-fx-background-color: " + NAVY_MID + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13;" +
                        "-fx-padding: 10 20;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e  -> btn.setStyle(base));
        return btn;
    }

    private Button outlineButton(String text) {
        Button btn = new Button(text);
        String base =
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + ACCENT + ";" +
                        "-fx-font-size: 12;" +
                        "-fx-padding: 7 16;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-color: " + ACCENT + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;";
        String hover =
                "-fx-background-color: " + ACCENT + "11;" +
                        "-fx-text-fill: " + NAVY + ";" +
                        "-fx-font-size: 12;" +
                        "-fx-padding: 7 16;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-color: " + NAVY + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e  -> btn.setStyle(base));
        return btn;
    }

    private HBox feedbackBox() {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(10, 14, 10, 14));
        box.setVisible(false);
        box.setManaged(false);
        return box;
    }

    private void showFeedback(HBox box, String msg, boolean ok) {
        box.getChildren().clear();
        box.setStyle(
                "-fx-background-color: " + (ok ? SUCCESS_BG : ERROR_BG) + ";" +
                        "-fx-border-color: " + (ok ? SUCCESS : ERROR) + "44;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;"
        );
        Label icon = new Label(ok ? "✔" : "✘");
        icon.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " + (ok ? SUCCESS : ERROR) + ";");
        Label text = new Label(msg);
        text.setStyle("-fx-font-size: 12; -fx-text-fill: " + (ok ? SUCCESS : ERROR) + ";");
        text.setWrapText(true);
        box.getChildren().addAll(icon, text);
        box.setVisible(true);
        box.setManaged(true);
        FadeTransition ft = new FadeTransition(Duration.millis(280), box);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
    }

    private TableView<Transaction> buildTransactionTable() {
        TableView<Transaction> table = new TableView<>();
        styleDataTable(table);

        TableColumn<Transaction, String> colDate = tCol("Date & Heure",  "dateOp",     200);
        TableColumn<Transaction, String> colType = tCol("Type",          "typeOp",     130);
        TableColumn<Transaction, String> colMt   = tCol("Montant (DH)", "montant",    140);
        TableColumn<Transaction, String> colDest = tCol("Destination",   "compteDest", 180);
        table.getColumns().addAll(colDate, colType, colMt, colDest);
        table.setPrefHeight(360);
        return table;
    }

    private <T> void styleDataTable(TableView<T> table) {
        table.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-border-color: " + BORDER_LIGHT + ";" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-font-size: 12;" +
                        "-fx-table-cell-border-color: " + BORDER_LIGHT + ";"
        );
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(38);
        table.setPlaceholder(new Label("Aucune donnée disponible") {{
            setStyle("-fx-text-fill: " + TEXT_MUTED + ";");
        }});
    }

    private <T> TableColumn<T, String> tCol(String title, String prop, int minW) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(prop));
        col.setMinWidth(minW);
        return col;
    }

    // ─── Sidebar helpers ─────────────────────────────────────────────────────
    private Button navBtn(String id, String label, String icon) {
        Button btn = new Button(icon + "   " + label);
        btn.setUserData(id);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle(navStyle());
        btn.setOnMouseEntered(e -> { if (!id.equals(activeId)) btn.setStyle(navHoverStyle()); });
        btn.setOnMouseExited(e  -> { if (!id.equals(activeId)) btn.setStyle(navStyle()); });
        return btn;
    }

    private Label sectionLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle(
                "-fx-font-size: 9;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT_MUTED + ";" +
                        "-fx-letter-spacing: 1;" +
                        "-fx-padding: 12 8 4 8;"
        );
        return lbl;
    }

    private Separator sidebarDivider() {
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: " + NAVY_MID + "; -fx-padding: 4 8;");
        VBox.setMargin(sep, new Insets(6, 8, 2, 8));
        return sep;
    }

    private String navStyle() {
        return
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #8899AA;" +
                        "-fx-font-size: 13;" +
                        "-fx-padding: 9 12;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-radius: 6;" +
                        "-fx-alignment: center-left;";
    }
    private String navHoverStyle() {
        return
                "-fx-background-color: " + NAVY_MID + "33;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13;" +
                        "-fx-padding: 9 12;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-radius: 6;" +
                        "-fx-alignment: center-left;";
    }
    private String activeNavStyle() {
        return
                "-fx-background-color: " + ACCENT + "33;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13;" +
                        "-fx-padding: 9 12;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-radius: 6;" +
                        "-fx-border-color: " + ACCENT_LIGHT + "55;" +
                        "-fx-border-width: 0 0 0 3;" +
                        "-fx-alignment: center-left;";
    }

    // ─── Login-specific field builder ────────────────────────────────────────
    private VBox loginFieldGroup(String label, String prompt, boolean isPassword) {
        VBox box = new VBox(5);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MID + ";");

        TextField field = isPassword ? new PasswordField() : new TextField();
        field.setPromptText(prompt);
        field.setMaxWidth(Double.MAX_VALUE);
        String base =
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-border-color: " + BORDER_MID + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-text-fill: " + TEXT_DARK + ";" +
                        "-fx-prompt-text-fill: " + TEXT_MUTED + ";" +
                        "-fx-font-size: 13;" +
                        "-fx-padding: 9 12;";
        field.setStyle(base);
        field.focusedProperty().addListener((obs, old, now) -> field.setStyle(
                base.replace(BORDER_MID, now ? ACCENT : BORDER_MID)
        ));

        box.getChildren().addAll(lbl, field);
        return box;
    }

    // ─── Login error banner ───────────────────────────────────────────────────
    private void showBannerError(HBox banner, Label msg, String text) {
        msg.setText(text);
        banner.setVisible(true);
        banner.setManaged(true);
        FadeTransition ft = new FadeTransition(Duration.millis(200), banner);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
    }

    private void hideErrorBanner(HBox banner) {
        banner.setVisible(false);
        banner.setManaged(false);
    }

    // ─── Status bar ───────────────────────────────────────────────────────────
    private void setStatus(String msg, boolean ok) {
        statusBar.setText("  " + (ok ? "✔" : "✘") + "  " + msg);
        statusBar.setStyle(
                "-fx-background-color: " + (ok ? "#EAF5EF" : "#FDF0F0") + ";" +
                        "-fx-text-fill: " + (ok ? SUCCESS : ERROR) + ";" +
                        "-fx-font-size: 11;" +
                        "-fx-border-color: " + (ok ? SUCCESS : ERROR) + "44;" +
                        "-fx-border-width: 1 0 0 0;"
        );
    }

    // ─── Utilities ────────────────────────────────────────────────────────────
    private void runAsync(Runnable task) {
        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    private void shake(Node node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(55), node);
        tt.setFromX(0); tt.setByX(8); tt.setCycleCount(6); tt.setAutoReverse(true); tt.play();
    }
}