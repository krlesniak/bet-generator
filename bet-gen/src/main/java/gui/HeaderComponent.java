package gui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class HeaderComponent extends HBox {
    public HeaderComponent() {
        this.setAlignment(Pos.CENTER_LEFT);
        this.setSpacing(14);
        this.setMaxWidth(Double.MAX_VALUE);

        Node brandLogo = Icons.brandMark();

        Label titleText = new Label("VALUELINE");
        titleText.getStyleClass().add("main-title");

        Label badgeEngine = new Label("QUANT ENGINE");
        badgeEngine.getStyleClass().add("brand-badge");

        HBox titleRow = new HBox(10, titleText, badgeEngine);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label subtitle = new Label("FOOTBALL ANALYTICS & MARKET VALUE SCANNER");
        subtitle.getStyleClass().add("main-subtitle");

        VBox brandBox = new VBox(2, titleRow, subtitle);
        brandBox.setAlignment(Pos.CENTER_LEFT);

        HBox leftBrand = new HBox(12, brandLogo, brandBox);
        leftBrand.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label leagueBadge = new Label("8 EUROPEAN LEAGUES");
        leagueBadge.getStyleClass().add("header-pill");

        Label dot = new Label("●");
        dot.getStyleClass().add("live-dot");

        Label liveText = new Label("MARKET READY");
        liveText.setStyle("-fx-text-fill: #DCDEE4; -fx-font-size: 10.5px; -fx-font-weight: 800; -fx-letter-spacing: 0.6px;");

        HBox liveStatusBox = new HBox(6, dot, liveText);
        liveStatusBox.setAlignment(Pos.CENTER);
        liveStatusBox.getStyleClass().add("header-pill");

        HBox rightBar = new HBox(10, leagueBadge, liveStatusBox);
        rightBar.setAlignment(Pos.CENTER_RIGHT);

        this.getChildren().addAll(leftBrand, spacer, rightBar);
    }
}
