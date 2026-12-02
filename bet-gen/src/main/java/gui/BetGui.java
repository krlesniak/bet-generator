package gui;

import api.OddsApiClient;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.BetOption;
import model.Match;
import model.RiskLevel;
import service.BetLogicService;
import service.DataParser;
import service.StatsService;

import java.util.ArrayList;
import java.util.List;

public class BetGui extends Application {
    private OddsApiClient client;
    private DataParser parser;
    private BetLogicService logicService;

    private final ListView<String> mainListView = new ListView<>();
    private final List<Match> allMatches = new ArrayList<>();

    // Summary Ribbon components (International English / USD)
    private final Label selectionsCountLabel = new Label("0 Selections");
    private final Label totalOddLabel = new Label("Total Odds: 1.00");
    private final TextField stakeInput = new TextField("100");
    private final Label payoutLabel = new Label("Est. Return: $0.00");
    private double currentTotalOdd = 1.0;

    private final StackPane contentStack = new StackPane();
    private VBox listViewContainer;
    private SidebarComponent sidebar;

    private List<BetOption> lastGeneratedCoupon = new ArrayList<>();

    public static void animateTransition(StackPane stack, Node newView) {
        newView.setOpacity(0);
        newView.setTranslateY(10);
        stack.getChildren().setAll(newView);

        FadeTransition ft = new FadeTransition(Duration.millis(180), newView);
        ft.setToValue(1.0);

        TranslateTransition tt = new TranslateTransition(Duration.millis(180), newView);
        tt.setToY(0);

        new ParallelTransition(ft, tt).play();
    }

    @Override
    public void init() {
        try {
            client = new OddsApiClient();
            parser = new DataParser();
            logicService = new BetLogicService(new StatsService());
        } catch (Exception e) {
            System.err.println(">>> [CRITICAL ERROR] Initializing services: " + e.getMessage());
        }
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            javafx.scene.text.Font.loadFont(getClass().getResourceAsStream("/fonts/Inter_18pt-Medium.ttf"), 13);
        } catch (Exception e) {
            System.err.println("Could not load font: " + e.getMessage());
        }

        HeaderComponent titleContent = new HeaderComponent();
        sidebar = new SidebarComponent();

        // --- LIST VIEW SETUP ---
        mainListView.getStyleClass().add("results-list");
        mainListView.setCellFactory(new MatchCell());

        // --- BUTTON ACTIONS ---
        sidebar.fetchBtn.setOnAction(e -> handleFetch(null));
        sidebar.analysisBtn.setOnAction(e -> handleAnalysis());
        sidebar.couponBtn.setOnAction(e -> handleCouponGeneration());
        sidebar.aiBotBtn.setOnAction(e -> animateTransition(
                contentStack,
                new ChatView(contentStack, listViewContainer, lastGeneratedCoupon)
        ));

        // --- SUMMARY RIBBON ---
        HBox summaryRibbon = buildSummaryRibbon();

        listViewContainer = new VBox(12);
        listViewContainer.getChildren().addAll(mainListView, summaryRibbon);
        VBox.setVgrow(mainListView, Priority.ALWAYS);

        contentStack.getChildren().add(listViewContainer);

        // Smooth transition to match detail analytics
        mainListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && (newVal.startsWith("BET_CARD:") || newVal.startsWith("ANALYSIS_CARD:"))) {
                animateTransition(contentStack, new MatchDetailView(contentStack, listViewContainer, newVal));
                Platform.runLater(() -> mainListView.getSelectionModel().clearSelection());
            }
        });

        showWelcomeState();
        autoPreloadMatches();

        BorderPane mainLayout = new BorderPane();

        HBox topBar = new HBox(titleContent);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);

        mainLayout.setTop(topBar);
        mainLayout.setLeft(sidebar);
        mainLayout.setCenter(contentStack);

        BorderPane.setMargin(contentStack, new Insets(16, 22, 16, 14));

        Scene scene = new Scene(mainLayout, 1140, 780);
        scene.getStylesheets().addAll(
                getClass().getResource("/base.css").toExternalForm(),
                getClass().getResource("/sidebar.css").toExternalForm(),
                getClass().getResource("/components.css").toExternalForm(),
                getClass().getResource("/details.css").toExternalForm()
        );

        primaryStage.setScene(scene);
        primaryStage.setTitle("ValueLine — Football Analytics & Market Value Engine");
        primaryStage.setMinWidth(960);
        primaryStage.setMinHeight(680);
        primaryStage.show();
    }

    private HBox buildSummaryRibbon() {
        HBox ribbon = new HBox(16);
        ribbon.getStyleClass().add("summary-bar");
        ribbon.setAlignment(Pos.CENTER_LEFT);

        selectionsCountLabel.setStyle("-fx-text-fill: #9BA1AE; -fx-font-weight: 700; -fx-font-size: 12px;");
        totalOddLabel.setStyle("-fx-text-fill: #E59150; -fx-font-weight: 900; -fx-font-size: 15.5px;");

        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);

        Label stakeLabel = new Label("STAKE");
        stakeLabel.setStyle("-fx-text-fill: #7B8190; -fx-font-weight: 800; -fx-font-size: 10.5px; -fx-letter-spacing: 0.8px;");

        stakeInput.getStyleClass().add("stake-field");
        stakeInput.textProperty().addListener((obs, oldVal, newVal) -> updatePayout());

        Label currLabel = new Label("USD");
        currLabel.setStyle("-fx-text-fill: #6F7583; -fx-font-weight: 800; -fx-font-size: 10.5px;");

        HBox stakeBox = new HBox(6, stakeLabel, stakeInput, currLabel);
        stakeBox.setAlignment(Pos.CENTER);

        payoutLabel.setStyle("-fx-text-fill: #6EE7B7; -fx-font-weight: 800; -fx-font-size: 14.5px;");

        Button copySlipBtn = new Button("Copy Slip");
        copySlipBtn.setGraphic(Icons.copy(13, "#9BA1AE"));
        copySlipBtn.setGraphicTextGap(6);
        copySlipBtn.getStyleClass().add("preset-chip");
        copySlipBtn.setOnAction(e -> copySlipToClipboard());

        ribbon.getChildren().addAll(
                selectionsCountLabel,
                new Separator(javafx.geometry.Orientation.VERTICAL),
                totalOddLabel,
                spacer1,
                stakeBox,
                new Separator(javafx.geometry.Orientation.VERTICAL),
                payoutLabel,
                copySlipBtn
        );

        return ribbon;
    }

    private void updatePayout() {
        try {
            double stake = Double.parseDouble(stakeInput.getText().replace(",", ".").trim());
            double payout = stake * currentTotalOdd;
            payoutLabel.setText(String.format("Est. Return: $%.2f", payout));
        } catch (Exception e) {
            payoutLabel.setText("Est. Return: $0.00");
        }
    }

    private void showWelcomeState() {
        mainListView.getItems().setAll(
                "HEADER:  VALUELINE — FOOTBALL ANALYTICS & MARKET VALUE ENGINE  ",
                "INFO:Coverage active across 8 European competitions (EPL, La Liga, Serie A, Bundesliga, Ligue 1, UCL, UEL, UECL).",
                "INFO:Quick Start: Set your target multiplier, risk profile, and fixture window on the left, then click 'Build Smart Slip'.",
                "INFO:Market Scanner: Click 'BTTS Market Scanner' to rank upcoming fixtures by Poisson goal probability and xG."
        );
    }

    private void autoPreloadMatches() {
        new Thread(() -> {
            try {
                List<String> leagueKeys = List.of(
                        "soccer_epl",
                        "soccer_spain_la_liga",
                        "soccer_italy_serie_a",
                        "soccer_germany_bundesliga",
                        "soccer_france_ligue_one",
                        "soccer_uefa_champs_league",
                        "soccer_uefa_europa_league",
                        "soccer_uefa_europa_conference_league"
                );
                List<Match> loaded = new ArrayList<>();
                for (String key : leagueKeys) {
                    try {
                        String data = client.getRawData(key);
                        if (data != null && !data.isEmpty()) {
                            loaded.addAll(parser.parseMatches(data));
                        }
                    } catch (Exception ignored) {}
                }

                if (!loaded.isEmpty()) {
                    synchronized (allMatches) {
                        allMatches.clear();
                        allMatches.addAll(loaded);
                    }
                    Platform.runLater(() ->
                            mainListView.getItems().add("INFO:Market cache ready — " + allMatches.size() + " upcoming fixtures loaded.")
                    );
                }
            } catch (Exception e) {
                System.err.println("Preload info: " + e.getMessage());
            }
        }).start();
    }

    private void handleFetch(Runnable onComplete) {
        mainListView.getItems().setAll("INFO:Synchronizing odds feeds & checking local cache...");
        new Thread(() -> {
            try {
                List<String> leagueKeys = List.of(
                        "soccer_epl",
                        "soccer_spain_la_liga",
                        "soccer_italy_serie_a",
                        "soccer_germany_bundesliga",
                        "soccer_france_ligue_one",
                        "soccer_uefa_champs_league",
                        "soccer_uefa_europa_league",
                        "soccer_uefa_europa_conference_league"
                );
                List<Match> loaded = new ArrayList<>();

                for (String key : leagueKeys) {
                    String data = client.getRawData(key);
                    loaded.addAll(parser.parseMatches(data));
                }

                synchronized (allMatches) {
                    allMatches.clear();
                    allMatches.addAll(loaded);
                }

                Platform.runLater(() -> {
                    mainListView.getItems().clear();
                    mainListView.getItems().add("INFO:Market feed updated with " + allMatches.size() + " fixtures across 8 competitions.");
                    if (onComplete != null) onComplete.run();
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    mainListView.getItems().clear();
                    mainListView.getItems().add("WARN:Data synchronization failed: " + ex.getMessage());
                });
            }
        }).start();
    }

    private void handleAnalysis() {
        if (allMatches.isEmpty()) {
            handleFetch(this::handleAnalysis);
            return;
        }
        int days = sidebar.getSelectedDaysHorizon();
        mainListView.getItems().clear();
        mainListView.getItems().add("HEADER:  BTTS PROBABILITY & EXPECTED GOALS SCANNER (" + days + "D WINDOW)  ");
        String analysisRaw = logicService.getAllMatchesAnalysis(allMatches, days);
        int count = 0;
        for (String line : analysisRaw.split("\n")) {
            if (line.contains("|")) {
                mainListView.getItems().add("ANALYSIS_CARD:" + line);
                count++;
            }
        }
        if (count == 0) {
            mainListView.getItems().add("WARN:No upcoming fixtures found within the selected " + days + "-day window.");
        }
    }

    private void handleCouponGeneration() {
        if (allMatches.isEmpty()) {
            handleFetch(this::handleCouponGeneration);
            return;
        }
        try {
            double target = Double.parseDouble(sidebar.oddInput.getText().replace(",", ".").trim());
            RiskLevel risk = sidebar.riskCombo.getValue();
            int days = sidebar.getSelectedDaysHorizon();
            List<BetOption> coupon = logicService.generateSmartCoupon(allMatches, target, risk, days);
            this.lastGeneratedCoupon = coupon;

            mainListView.getItems().clear();
            mainListView.getItems().add("HEADER:  SMART ACCUMULATOR SLIP — " + coupon.size() + " SELECTIONS (" + days + "D)  ");

            double totalOdd = 1.0;
            for (BetOption b : coupon) {
                mainListView.getItems().add("BET_CARD:" + b.getName() + "|" + b.getPrice());
                totalOdd *= b.getPrice();
            }

            this.currentTotalOdd = coupon.isEmpty() ? 1.0 : totalOdd;
            selectionsCountLabel.setText(coupon.size() + (coupon.size() == 1 ? " Selection" : " Selections"));
            totalOddLabel.setText(String.format("Total Odds: %.2f", currentTotalOdd));
            updatePayout();

            if (coupon.isEmpty()) {
                mainListView.getItems().add("WARN:No qualifying selections found. Try widening the fixture window or adjusting your risk profile.");
            }
        } catch (Exception ex) {
            mainListView.getItems().setAll("WARN:Invalid input: " + ex.getMessage());
        }
    }

    private void copySlipToClipboard() {
        if (lastGeneratedCoupon.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        sb.append("=== VALUELINE SMART SLIP ===\n");
        sb.append(String.format("Total Odds: %.2f | Selections: %d\n\n", currentTotalOdd, lastGeneratedCoupon.size()));
        for (BetOption b : lastGeneratedCoupon) {
            sb.append("- ").append(b.getName()).append(" @ ").append(b.getPrice()).append("\n");
        }
        try {
            double stake = Double.parseDouble(stakeInput.getText().replace(",", "."));
            sb.append(String.format("\nStake: $%.2f USD | Est. Return: $%.2f USD\n", stake, stake * currentTotalOdd));
        } catch (Exception ignored) {}

        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(sb.toString());
        clipboard.setContent(content);

        mainListView.getItems().add(0, "INFO:Slip summary copied to clipboard.");
    }

    public static void main(String[] args) {
        java.util.Locale.setDefault(java.util.Locale.US);
        launch(args);
    }
}
