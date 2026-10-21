package dev.ftb.mods.ftbeconomy.client.util;

import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.PartIcon;
import dev.ftb.mods.ftblibrary.ui.GuiHelper;
import dev.ftb.mods.ftblibrary.ui.Widget;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;

public class GuiUtil {
    public static final PartIcon BACKGROUND_TILE = new PartIcon(Textures.BACKGROUND.toString(),
            0, 0, 32, 32, 4, 256, 256);

    public static void drawBoxedText(GuiGraphics graphics, Font font, String text) {
        int w = font.width(text);
        int h = font.lineHeight;

        GuiHelper.drawHollowRect(graphics, -2, -2, w + 4, h + 4, Color4I.GREEN, true);
        Color4I.GREEN.addBrightness(-0.5f).withAlpha(160).draw(graphics, -1, -1, w + 2, h + 2);
        graphics.drawString(font, text, 0, 1, Color4I.WHITE.rgb(), true);
    }

    public static void drawPanel(GuiGraphics graphics, Rect2i area, int bgColor, int borderColor, BorderStyle borderStyle, int borderWidth) {
        int xMax = area.getX() + area.getWidth();
        int yMax = area.getY() + area.getHeight();

        graphics.fill(area.getX(), area.getY(), xMax, yMax, bgColor);

        graphics.pose().pushPose();
        // yeah I really want integer division here.  float division would look all mixely
        //noinspection IntegerDivisionInFloatingPointContext
        graphics.pose().translate(-borderWidth / 2, -borderWidth / 2, 0);

        int brCol = borderStyle.bottomRight(bgColor, borderColor);
        graphics.fill(area.getX() + 1, yMax, xMax, yMax + borderWidth, brCol); // bottom
        graphics.fill(xMax, area.getY() + 1, xMax + borderWidth, yMax, brCol); // right

        int tlCol = borderStyle.topLeft(bgColor, borderColor);
        graphics.fill(area.getX(), area.getY(), xMax, area.getY() + borderWidth, tlCol); // top
        graphics.fill(area.getX(), area.getY(), area.getX() + borderWidth, yMax, tlCol); // left

        graphics.pose().popPose();
    }

    public static void drawBackground(GuiGraphics graphics, Rect2i area) {
        drawBackground(graphics, area.getX(), area.getY(), area.getWidth(), area.getHeight());
    }

    public static void drawBackground(GuiGraphics graphics, int x, int y, int width, int height) {
        BACKGROUND_TILE.draw(graphics, x, y, width, height);
    }

    public static int brighten(int color, float factor) {
        int a = color >> 24 & 0xff;
        int r = color >> 16 & 0xff;
        int g = color >> 8 & 0xff;
        int b = color & 0xff;

        /* From 2D group:
         * 1. black.brighter() should return grey
         * 2. applying brighter to blue will always return blue, brighter
         * 3. non pure color (non zero rgb) will eventually return white
         */
        int i = (int) (1.0 / (1.0 - factor));
        if (r == 0 && g == 0 && b == 0) {
            return makeRGB(a, i, i, i);
        }
        if (r > 0 && r < i) r = i;
        if (g > 0 && g < i) g = i;
        if (b > 0 && b < i) b = i;

        return makeRGB(a,
                Math.min((int) (r / factor), 255),
                Math.min((int) (g / factor), 255),
                Math.min((int) (b / factor), 255)
        );
    }

    public static int darken(int color, float factor) {
        int a = color >> 24 & 0xff;
        int r = color >> 16 & 0xff;
        int g = color >> 8 & 0xff;
        int b = color & 0xff;

        return makeRGB(a,
                Math.max((int) (r * factor), 0),
                Math.max((int) (g * factor), 0),
                Math.max((int) (b * factor), 0)
        );
    }

    private static int makeRGB(int a, int r, int g, int b) {
        return a << 24 | r << 16 | g << 8 | b;
    }

//    public static ImageButton make16x16ImageButton(ResourceLocation texture, Button.OnPress onPress) {
//        return new ImageButton(0, 0, 16, 16, 0, 0, 0, texture, 16, 16, onPress);
//    }

    public static int below(Widget widget, int spacing) {
        return widget.getPosY() + widget.getHeight() + spacing;
    }

    public static int rightOf(Widget widget, int spacing) {
        return widget.getPosX() + widget.getWidth() + spacing;
    }

    public enum BorderStyle {
        NONE,
        PLAIN,
        OUTSET,
        INSET;

        public int topLeft(int bgColor, int borderColor) {
            return switch (this) {
                case NONE -> bgColor;
                case PLAIN -> borderColor;
                case OUTSET -> brighten(borderColor, 0.7f);
                case INSET -> darken(borderColor, 0.7f);
            };
        }

        public int bottomRight(int bgColor, int borderColor) {
            return switch (this) {
                case NONE -> bgColor;
                case PLAIN -> borderColor;
                case OUTSET -> darken(borderColor, 0.7f);
                case INSET -> brighten(borderColor, 0.7f);
            };
        }
    }
}
