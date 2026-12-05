package shop.gui;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JComponent;

public final class ImagePlaceholder extends JComponent {
    public enum Fit {
        CONTAIN, COVER
    }

    private Image image;
    private final String caption;
    private final Fit fit;

    public ImagePlaceholder(List<String> paths, String caption, int width, int height) {
        this(paths, caption, width, height, Fit.CONTAIN);
    }

    public ImagePlaceholder(List<String> paths, String caption, int width, int height, Fit fit) {
        this.caption = caption == null || caption.isBlank() ? "بدون تصویر" : caption;
        this.fit = fit == null ? Fit.CONTAIN : fit;
        setPreferredSize(new Dimension(width, height));
        setMinimumSize(new Dimension(Math.min(160, width), Math.min(160, height)));
        setOpaque(false);
        if (paths != null) {
            for (String path : paths) {
                Image loaded = loadImage(path);
                if (loaded != null) {
                    this.image = loaded;
                    break;
                }
            }
        }
    }

    private static Image loadImage(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        File file = resolveFile(path.trim());
        if (!file.isFile()) {
            return null;
        }
        try {
            return ImageIO.read(file);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static File resolveFile(String path) {
        File direct = new File(path);
        if (direct.isFile()) {
            return direct;
        }
        File fromWorkingDir = new File(System.getProperty("user.dir"), path);
        if (fromWorkingDir.isFile()) {
            return fromWorkingDir;
        }
        return direct;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int width = getWidth();
        int height = getHeight();
        g2.setColor(GuiTheme.surfaceRaised());
        g2.fillRoundRect(0, 0, width, height, GuiTheme.RADIUS, GuiTheme.RADIUS);
        if (image != null) {
            int imageWidth = image.getWidth(this);
            int imageHeight = image.getHeight(this);
            if (imageWidth > 0 && imageHeight > 0) {
                double scale = fit == Fit.COVER
                        ? Math.max((double) width / imageWidth, (double) height / imageHeight)
                        : Math.min((double) width / imageWidth, (double) height / imageHeight);
                int drawWidth = Math.max(1, (int) Math.round(imageWidth * scale));
                int drawHeight = Math.max(1, (int) Math.round(imageHeight * scale));
                int x = (width - drawWidth) / 2;
                int y = (height - drawHeight) / 2;
                g2.setClip(0, 0, width, height);
                java.awt.geom.RoundRectangle2D clip = new java.awt.geom.RoundRectangle2D.Float(
                        0, 0, width, height, GuiTheme.RADIUS, GuiTheme.RADIUS);
                g2.setClip(clip);
                g2.drawImage(image, x, y, drawWidth, drawHeight, null);
            }
        } else {
            g2.setColor(GuiTheme.border());
            g2.drawRoundRect(0, 0, width - 1, height - 1, GuiTheme.RADIUS, GuiTheme.RADIUS);
            g2.setColor(GuiTheme.muted());
            g2.setFont(GuiTheme.SMALL);
            FontMetrics metrics = g2.getFontMetrics();
            int textWidth = metrics.stringWidth(caption);
            g2.drawString(caption, Math.max(8, (width - textWidth) / 2), height / 2);
        }
        g2.dispose();
    }
}
