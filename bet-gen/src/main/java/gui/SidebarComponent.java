package gui;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.RiskLevel;

import java.util.ArrayList;
import java.util.List;

public class SidebarComponent extends VBox {
    public final TextField oddInput = new TextField("5.0");
    public final ComboBox<RiskLevel> riskCombo = new ComboBox<>();
    public final Button fetchBtn = new Button("Sync Live Odds");
    public final Button analysisBtn = new Button("BTTS Market Scanner");
    public final Button couponBtn = new Button("Build Smart Slip");
    public final Button aiBotBtn = new Button();

    private int selectedDaysHorizon = 7;

    public int getSelectedDaysHorizon() {
        return selectedDaysHorizon;
    }

    public SidebarComponent() {
        super(15);
        this.getStyleClass().add("sidebar");
        this.setPrefWidth(285);
        this.setMinWidth(280);
        this.setAlignment(Pos.TOP_LEFT);

        // --- PARAMETERS HEADER ---
        Label settingsLabel = new Label("SLIP PARAMETERS");
        settingsLabel.getStyleClass().add("sidebar-header");

        HBox settingsBox = new HBox(8, Icons.sliders(15, "#7B8190"), settingsLabel);
        settingsBox.setAlignment(Pos.CENTER_LEFT);

        // --- TARGET MULTIPLIER ---
        Label totalOddsTitle = new Label("Target Multiplier");
        totalOddsTitle.getStyleClass().add("sidebar-section-title");

        HBox totalOddsBox = new HBox(8, Icons.target(15, "#E59150"), totalOddsTitle);
        totalOddsBox.setAlignment(Pos.CENTER_LEFT);

        oddInput.setPromptText("e.g. 5.0");
        oddInput.setMaxWidth(Double.MAX_VALUE);

        HBox presetBox = new HBox(5);
        presetBox.setAlignment(Pos.CENTER_LEFT);
        String[] presets = {"2x", "3.5x", "5x", "10x", "25x"};
        for (String p : presets) {
            Button chip = new Button(p);
            chip.getStyleClass().add("preset-chip");
            chip.setMinWidth(Region.USE_PREF_SIZE);
            HBox.setHgrow(chip, Priority.ALWAYS);
            chip.setMaxWidth(Double.MAX_VALUE);
            chip.setOnAction(e -> oddInput.setText(p.replace("x", "")));
            presetBox.getChildren().add(chip);
        }

        VBox oddsGroup = new VBox(6, totalOddsBox, oddInput, presetBox);

        // --- RISK PROFILE ---
        Label riskLevelTitle = new Label("Risk Profile");
        riskLevelTitle.getStyleClass().add("sidebar-section-title");

        HBox riskLevelBox = new HBox(8, Icons.shield(15, "#93C5FD"), riskLevelTitle);
        riskLevelBox.setAlignment(Pos.CENTER_LEFT);

        riskCombo.getItems().addAll(RiskLevel.SAFE, RiskLevel.MEDIUM, RiskLevel.RISKY);
        riskCombo.setValue(RiskLevel.SAFE);
        riskCombo.setMaxWidth(Double.MAX_VALUE);

        riskCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(RiskLevel item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatRisk(item));
                }
            }
        });
        riskCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(RiskLevel item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatRisk(item));
                }
            }
        });

        VBox riskGroup = new VBox(6, riskLevelBox, riskCombo);

        // --- MATCH WINDOW HORIZON (1D / 3D / 7D) ---
        Label horizonTitle = new Label("Fixture Window");
        horizonTitle.getStyleClass().add("sidebar-section-title");

        HBox horizonHeader = new HBox(8, Icons.clock(15, "#9BA1AE"), horizonTitle);
        horizonHeader.setAlignment(Pos.CENTER_LEFT);

        HBox horizonRow = new HBox(7);
        horizonRow.setAlignment(Pos.CENTER_LEFT);

        int[] dayOptions = {1, 3, 7};
        String[] dayLabels = {"24H", "3 Days", "7 Days"};
        List<Button> horizonBtns = new ArrayList<>();

        for (int i = 0; i < dayOptions.length; i++) {
            final int days = dayOptions[i];
            Button btn = new Button(dayLabels[i]);
            btn.getStyleClass().add("horizon-chip");
            if (days == selectedDaysHorizon) {
                btn.getStyleClass().add("horizon-chip-active");
            }
            HBox.setHgrow(btn, Priority.ALWAYS);
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setOnAction(e -> {
                selectedDaysHorizon = days;
                for (Button b : horizonBtns) {
                    b.getStyleClass().remove("horizon-chip-active");
                }
                btn.getStyleClass().add("horizon-chip-active");
            });
            horizonBtns.add(btn);
            horizonRow.getChildren().add(btn);
        }

        VBox horizonGroup = new VBox(6, horizonHeader, horizonRow);

        // --- ACTION BUTTONS ---
        couponBtn.getStyleClass().add("btn-primary");
        couponBtn.setGraphic(Icons.zap(15, "#FFFFFF"));
        couponBtn.setGraphicTextGap(8);
        couponBtn.setMaxWidth(Double.MAX_VALUE);
        couponBtn.setMinHeight(42);

        analysisBtn.getStyleClass().add("btn-secondary");
        analysisBtn.setGraphic(Icons.barChart(15, "#93C5FD"));
        analysisBtn.setGraphicTextGap(8);
        analysisBtn.setMaxWidth(Double.MAX_VALUE);
        analysisBtn.setMinHeight(38);

        fetchBtn.getStyleClass().add("btn-secondary");
        fetchBtn.setGraphic(Icons.refresh(14, "#9BA1AE"));
        fetchBtn.setGraphicTextGap(8);
        fetchBtn.setMaxWidth(Double.MAX_VALUE);
        fetchBtn.setMinHeight(38);

        VBox buttonsBox = new VBox(9, couponBtn, analysisBtn, fetchBtn);

        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);

        // --- AI ANALYST CARD ---
        VBox aiCard = new VBox(10);
        aiCard.getStyleClass().add("ai-sidebar-card");

        StackPane aiIconWell = new StackPane(Icons.sparkles(18, "#E59150"));
        aiIconWell.getStyleClass().add("ai-icon-well");

        Label aiTitle = new Label("ValueLine AI Analyst");
        aiTitle.getStyleClass().add("ai-card-title");

        Label aiSub = new Label("Slip risk audit & match insights");
        aiSub.getStyleClass().add("ai-card-subtitle");

        VBox aiText = new VBox(2, aiTitle, aiSub);
        HBox aiHeader = new HBox(10, aiIconWell, aiText);
        aiHeader.setAlignment(Pos.CENTER_LEFT);

        Button openChatBtn = new Button("Open AI Analyst");
        openChatBtn.setGraphic(Icons.arrowRight(13, "#EDEDEF"));
        openChatBtn.setContentDisplay(ContentDisplay.RIGHT);
        openChatBtn.setGraphicTextGap(8);
        openChatBtn.getStyleClass().add("ai-card-btn");
        openChatBtn.setMaxWidth(Double.MAX_VALUE);
        openChatBtn.setOnAction(e -> aiBotBtn.fire());

        aiCard.getChildren().addAll(aiHeader, openChatBtn);

        this.getChildren().addAll(
                settingsBox,
                oddsGroup,
                riskGroup,
                horizonGroup,
                new Separator(),
                buttonsBox,
                space,
                aiCard
        );
    }

    private String formatRisk(RiskLevel item) {
        return switch (item) {
            case SAFE -> "Conservative (High Win-Rate)";
            case MEDIUM -> "Balanced (Optimal Value)";
            case RISKY -> "Aggressive (High Yield)";
        };
    }
}
