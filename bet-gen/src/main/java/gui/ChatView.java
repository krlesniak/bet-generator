package gui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import javafx.util.Duration;
import model.BetOption;
import service.GeminiChatService;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ChatView extends VBox {
    private final GeminiChatService chatService = new GeminiChatService();
    private final WebView webView = new WebView();

    public ChatView(StackPane stack, VBox originalView, List<BetOption> lastGeneratedCoupon) {
        super(14);
        this.getStyleClass().add("detail-container");
        this.setPadding(new Insets(18));

        // Top Navigation Bar
        Button backBtn = new Button("Back to Dashboard");
        backBtn.setGraphic(Icons.arrowLeft(14, "#9BA1AE"));
        backBtn.setGraphicTextGap(8);
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> BetGui.animateTransition(stack, originalView));

        HBox titleGroup = new HBox(8, Icons.sparkles(15, "#E59150"), new Label("VALUELINE AI ANALYST"));
        titleGroup.setAlignment(Pos.CENTER_LEFT);
        ((Label) titleGroup.getChildren().get(1)).setStyle("-fx-text-fill: #F3F4F6; -fx-font-weight: 800; -fx-font-size: 13px; -fx-letter-spacing: 1.1px;");

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Label contextPill = new Label(lastGeneratedCoupon.isEmpty() ? "No Active Slip" : "Active Slip (" + lastGeneratedCoupon.size() + " Picks)");
        contextPill.setStyle(lastGeneratedCoupon.isEmpty()
                ? "-fx-background-color: #171920; -fx-border-color: #2A2D38; -fx-text-fill: #8A909E; -fx-padding: 4 10; -fx-background-radius: 6; -fx-border-radius: 6; -fx-font-size: 10px; -fx-font-weight: 700;"
                : "-fx-background-color: rgba(52, 211, 153, 0.12); -fx-border-color: rgba(52, 211, 153, 0.34); -fx-text-fill: #6EE7B7; -fx-padding: 4 10; -fx-background-radius: 6; -fx-border-radius: 6; -fx-font-size: 10px; -fx-font-weight: 800;");

        HBox navRow = new HBox(12, backBtn, topSpacer, titleGroup, contextPill);
        navRow.setAlignment(Pos.CENTER_LEFT);

        // Refined Charcoal + Muted Amber + Steel Blue WebView Theme
        String styleCss = "<style>" +
                "body { " +
                "  background: #0F1014; " +
                "  color: #DCDEE4; " +
                "  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; " +
                "  padding: 18px 22px; " +
                "  line-height: 1.65; " +
                "  margin: 0; " +
                "}" +
                "::-webkit-scrollbar { width: 6px; } " +
                "::-webkit-scrollbar-thumb { background: #2A2E3A; border-radius: 8px; } " +
                ".message-container { " +
                "  display: flex; " +
                "  flex-direction: column; " +
                "  gap: 16px; " +
                "  max-width: 860px; " +
                "  margin: 0 auto; " +
                "}" +
                ".user-box { " +
                "  align-self: flex-end; " +
                "  background: #1C1F28; " +
                "  padding: 11px 16px; " +
                "  border-radius: 12px; " +
                "  border-bottom-right-radius: 3px; " +
                "  border: 1px solid #2D3140; " +
                "  color: #F3F4F6; " +
                "  font-size: 13.5px; " +
                "  max-width: 75%; " +
                "}" +
                ".ai-box { " +
                "  align-self: flex-start; " +
                "  background: #15171E; " +
                "  border: 1px solid #252834; " +
                "  border-left: 3px solid #D97736; " +
                "  border-radius: 12px; " +
                "  padding: 15px 19px; " +
                "  max-width: 90%; " +
                "  font-size: 13.5px; " +
                "}" +
                ".ai-label { " +
                "  color: #E59150; " +
                "  font-weight: 800; " +
                "  font-size: 10.5px; " +
                "  text-transform: uppercase; " +
                "  letter-spacing: 1.2px; " +
                "  margin-bottom: 8px; " +
                "  display: block; " +
                "}" +
                "h3 { color: #F3F4F6; margin: 12px 0 8px 0; font-size: 14.5px; border-bottom: 1px solid #252834; padding-bottom: 4px; }" +
                "b { color: #93C5FD; font-weight: 700; }" +
                "li { margin-bottom: 6px; list-style-type: none; border-left: 2px solid #3B4254; padding-left: 10px; }" +
                "</style>";

        String baseHtml = "<html><head>" + styleCss + "</head><body>" +
                "<div id='chat-content' class='message-container'>" +
                "<div class='ai-box'><span class='ai-label'>ValueLine Quantitative Analyst</span>" +
                "Welcome. I can audit your generated slip for correlated risk, evaluate BTTS and expected-goals probabilities, check implied market edge, or flag vulnerable legs. Select a quick prompt below or ask a custom question.</div>" +
                "</div><div id='scroll-anchor'></div></body></html>";

        webView.getEngine().loadContent(baseHtml);
        webView.setPrefHeight(450);
        VBox.setVgrow(webView, Priority.ALWAYS);

        // Quick Suggestion Chips (100% English)
        HBox suggestionRow = new HBox(8);
        suggestionRow.setAlignment(Pos.CENTER_LEFT);

        Label promptHint = new Label("Quick prompts:");
        promptHint.setStyle("-fx-text-fill: #7B8190; -fx-font-size: 11px; -fx-font-weight: 700;");

        TextField userInput = new TextField();
        userInput.setPromptText("Ask ValueLine AI about risk exposure, BTTS probabilities, or individual fixtures...");
        userInput.getStyleClass().add("text-field");
        HBox.setHgrow(userInput, Priority.ALWAYS);

        Runnable sendAction = () -> {
            String question = userInput.getText().trim();
            if (question.isEmpty()) return;
            userInput.clear();

            addMessageToHtml("user", question);

            StringBuilder context = new StringBuilder();
            if (lastGeneratedCoupon.isEmpty()) {
                context.append("No slip is currently loaded.");
            } else {
                context.append("Current generated slip:\n");
                for (BetOption b : lastGeneratedCoupon) {
                    context.append("- ").append(b.getName()).append(" (Decimal Odds: ").append(b.getPrice()).append(")\n");
                }
            }

            new Thread(() -> {
                String aiAnswer = chatService.getAiResponse(question, context.toString());
                String formatted = formatMarkdownToHtml(aiAnswer);
                Platform.runLater(() -> streamAiResponse(formatted));
            }).start();
        };

        String[] quickPrompts = {
                "Audit this slip's risk profile",
                "Which fixture has the highest BTTS edge?",
                "Flag the weakest leg on the slip"
        };

        suggestionRow.getChildren().add(promptHint);
        for (String q : quickPrompts) {
            Button chip = new Button(q);
            chip.getStyleClass().add("preset-chip");
            chip.setOnAction(e -> {
                userInput.setText(q);
                sendAction.run();
            });
            suggestionRow.getChildren().add(chip);
        }

        userInput.setOnAction(e -> sendAction.run());

        Button sendBtn = new Button("Send");
        sendBtn.setGraphic(Icons.send(14, "#FFFFFF"));
        sendBtn.setGraphicTextGap(7);
        sendBtn.getStyleClass().add("btn-primary");
        sendBtn.setOnAction(e -> sendAction.run());

        HBox inputRow = new HBox(10, userInput, sendBtn);
        inputRow.setAlignment(Pos.CENTER_LEFT);

        this.getChildren().addAll(navRow, webView, suggestionRow, inputRow);
    }

    private void addMessageToHtml(String role, String text) {
        String divClass = role.equals("user") ? "user-box" : "ai-box";
        String label = role.equals("user") ? "" : "<span class='ai-label'>ValueLine Quantitative Analyst</span>";

        String safeText = text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "<br>");

        String script = String.format(
                "var container = document.getElementById('chat-content');" +
                        "var div = document.createElement('div');" +
                        "div.className = '%s';" +
                        "div.innerHTML = \"%s%s\";" +
                        "container.appendChild(div);" +
                        "window.scrollTo(0, document.body.scrollHeight);",
                divClass, label, safeText
        );
        webView.getEngine().executeScript(script);
    }

    private void streamAiResponse(String fullHtml) {
        String uniqueId = "ai_" + System.currentTimeMillis();
        webView.getEngine().executeScript(
                "var container = document.getElementById('chat-content');" +
                        "var div = document.createElement('div');" +
                        "div.className = 'ai-box';" +
                        "div.innerHTML = \"<span class='ai-label'>ValueLine Quantitative Analyst</span><span id='" + uniqueId + "'></span>\";" +
                        "container.appendChild(div);"
        );

        String[] parts = fullHtml.split("(?=<)|(?<=>)");
        AtomicInteger index = new AtomicInteger(0);

        Timeline timeline = new Timeline();
        KeyFrame keyFrame = new KeyFrame(Duration.millis(25), e -> {
            if (index.get() < parts.length) {
                String part = parts[index.getAndIncrement()];
                String escapedPart = part.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "");
                webView.getEngine().executeScript(
                        "document.getElementById('" + uniqueId + "').innerHTML += \"" + escapedPart + "\";" +
                                "window.scrollTo(0, document.body.scrollHeight);"
                );
            }
        });

        timeline.getKeyFrames().add(keyFrame);
        timeline.setCycleCount(parts.length);
        timeline.play();
    }

    private String formatMarkdownToHtml(String markdown) {
        return markdown
                .replaceAll("(?m)^### (.*)$", "<h3>$1</h3>")
                .replaceAll("(?m)^- (.*)$", "<li>$1</li>")
                .replaceAll("\\*\\*(.*?)\\*\\*", "<b>$1</b>")
                .replace("\n", "<br>");
    }
}
