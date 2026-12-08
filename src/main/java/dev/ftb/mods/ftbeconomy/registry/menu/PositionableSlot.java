package dev.ftb.mods.ftbeconomy.registry.menu;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

public interface PositionableSlot {
    Slot repositionSlot(int guiWidth, int guiHeight);

    enum Anchor {
        TOP_LEFT,
        TOP_MIDDLE,
        TOP_RIGHT,
        LEFT,
        MIDDLE,
        RIGHT,
        BOTTOM_LEFT,
        BOTTOM_MIDDLE,
        BOTTOM_RIGHT
    }

    class Basic extends Slot implements PositionableSlot {
        private final int xOff;
        private final int yOff;
        private final Anchor anchor;

        public Basic(Container container, int slot, int x, int y, int xOff, int yOff, Anchor anchor) {
            super(container, slot, x, y);
            this.xOff = xOff;
            this.yOff = yOff;
            this.anchor = anchor;
        }

        public Basic(Container container, int slot, int xOff, int yOff, Anchor anchor) {
            this(container, slot, 0, 0, xOff, yOff, anchor);
        }

        @Override
        public Slot repositionSlot(int guiWidth, int guiHeight) {
            return switch (anchor) {
                case TOP_LEFT -> moveSlot(this, xOff, yOff);
                case TOP_MIDDLE -> moveSlot(this, guiWidth / 2 + xOff, yOff);
                case TOP_RIGHT -> moveSlot(this, guiWidth - xOff, yOff);
                case LEFT -> moveSlot(this, xOff, guiHeight / 2 + yOff);
                case MIDDLE -> moveSlot(this, guiWidth / 2 + xOff, guiHeight / 2 + yOff);
                case RIGHT -> moveSlot(this, guiWidth - xOff, guiHeight / 2 + yOff);
                case BOTTOM_LEFT -> moveSlot(this, xOff, guiHeight - yOff);
                case BOTTOM_MIDDLE -> moveSlot(this, guiWidth / 2 +  xOff, guiHeight - yOff);
                case BOTTOM_RIGHT -> moveSlot(this, guiWidth - xOff, guiHeight - yOff);
            };
        }

        private Slot moveSlot(Slot slot, int x, int y) {
            Slot newSlot = new PositionableSlot.Basic(slot.container, slot.getContainerSlot(), x, y, xOff, yOff, anchor);
            newSlot.index = slot.index;
            return newSlot;
        }
    }
}
