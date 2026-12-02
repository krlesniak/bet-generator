package gui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Clean monochrome vector icon factory (Lucide-inspired geometric SVG paths).
 * Replaces colorful bitmap icons for sharp, theme-consistent dark UI rendering.
 */
public final class Icons {
    private Icons() {}

    private static Node strokeIcon(double size, String colorHex, double strokeWidth, String... paths) {
        Group group = new Group();
        Color color = Color.web(colorHex);
        for (String d : paths) {
            SVGPath p = new SVGPath();
            p.setContent(d);
            p.setFill(Color.TRANSPARENT);
            p.setStroke(color);
            p.setStrokeWidth(strokeWidth);
            p.setStrokeLineCap(StrokeLineCap.ROUND);
            p.setStrokeLineJoin(StrokeLineJoin.ROUND);
            group.getChildren().add(p);
        }
        double scale = size / 24.0;
        group.setScaleX(scale);
        group.setScaleY(scale);

        StackPane wrapper = new StackPane(group);
        wrapper.setMinSize(size, size);
        wrapper.setPrefSize(size, size);
        wrapper.setMaxSize(size, size);
        wrapper.setMouseTransparent(true);
        return wrapper;
    }

    /** Custom geometric brand emblem: ValueLine ascending market curve */
    public static Node brandMark() {
        StackPane badge = new StackPane();
        badge.getStyleClass().add("brand-logo-box");
        Node glyph = strokeIcon(
                20, "#E59150", 2.2,
                "M3 17 L9 11 L13 15 L21 7",
                "M15 7 H21 V13"
        );
        badge.getChildren().add(glyph);
        return badge;
    }

    /** Sliders icon for Parameters / Settings */
    public static Node sliders(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 2.0,
                "M4 21 V14", "M4 10 V3",
                "M12 21 V12", "M12 8 V3",
                "M20 21 V16", "M20 12 V3",
                "M1 14 H7", "M9 8 H15", "M17 16 H23"
        );
    }

    /** Target / Crosshair icon for Target Multiplier */
    public static Node target(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 2.0,
                "M12 2 A10 10 0 1 0 12 22 A10 10 0 1 0 12 2 Z",
                "M12 6 A6 6 0 1 0 12 18 A6 6 0 1 0 12 6 Z",
                "M12 10 A2 2 0 1 0 12 14 A2 2 0 1 0 12 10 Z"
        );
    }

    /** Shield icon for Risk Strategy */
    public static Node shield(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 2.0,
                "M12 22 C12 22 20 18 20 12 V5 L12 2 L4 5 V12 C4 18 12 22 12 22 Z"
        );
    }

    /** Clock / Calendar window icon for Match Horizon */
    public static Node clock(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 2.0,
                "M12 2 A10 10 0 1 0 12 22 A10 10 0 1 0 12 2 Z",
                "M12 6 V12 L16 14"
        );
    }

    /** Zap / Lightning icon for Primary Slip Generation */
    public static Node zap(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 2.1,
                "M13 2 L3 14 H12 L11 22 L21 10 H12 L13 2 Z"
        );
    }

    /** Bar chart icon for BTTS Market Scanner */
    public static Node barChart(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 2.0,
                "M18 20 V10",
                "M12 20 V4",
                "M6 20 V14"
        );
    }

    /** Refresh icon for Sync Live Odds */
    public static Node refresh(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 2.0,
                "M21 12 A9 9 0 0 0 6 5.3 L3 8",
                "M3 3 V8 H8",
                "M3 12 A9 9 0 0 0 18 18.7 L21 16",
                "M21 21 V16 H16"
        );
    }

    /** Sparkles / AI icon for ValueLine AI Analyst */
    public static Node sparkles(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 1.9,
                "M12 3 L14.2 9.8 L21 12 L14.2 14.2 L12 21 L9.8 14.2 L3 12 L9.8 9.8 Z",
                "M19 3 V7", "M17 5 H21"
        );
    }

    /** Copy icon for Copy Slip */
    public static Node copy(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 2.0,
                "M9 9 H20 V20 H9 Z",
                "M5 15 H4 A2 2 0 0 1 2 13 V4 A2 2 0 0 1 4 2 H13 A2 2 0 0 1 15 4 V5"
        );
    }

    /** Arrow Left icon for Back Navigation */
    public static Node arrowLeft(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 2.1,
                "M19 12 H5",
                "M12 19 L5 12 L12 5"
        );
    }

    /** Arrow Right icon for CTAs */
    public static Node arrowRight(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 2.1,
                "M5 12 H19",
                "M12 5 L19 12 L12 19"
        );
    }

    /** Send icon for Chat input */
    public static Node send(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 2.0,
                "M22 2 L11 13",
                "M22 2 L15 22 L11 13 L2 9 L22 2 Z"
        );
    }

    /** Calendar icon for Match Date */
    public static Node calendar(double size, String colorHex) {
        return strokeIcon(
                size, colorHex, 1.9,
                "M4 5 H20 V20 H4 Z",
                "M16 3 V7", "M8 3 V7", "M4 10 H20"
        );
    }
}
