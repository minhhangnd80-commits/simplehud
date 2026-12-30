package hud;

import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Mouse;

// screen with simple clickable boxes
public abstract class ClickScreen extends Screen {
    private boolean wasDown = true;
    protected boolean pressed, held;
    protected int mx, my;

    protected void mouse(int mouseX, int mouseY) {
        mx = mouseX;
        my = mouseY;
        held = Mouse.isButtonDown(0);
        pressed = held && !wasDown;
        wasDown = held;
    }

    // draws a box and returns true when it was just clicked
    protected boolean button(String label, int x, int y, int w) {
        boolean over = mx >= x && mx < x + w && my >= y && my < y + 16;
        fill(x, y, x + w, y + 16, over ? 0xD0606060 : 0xC0202020);
        drawCenteredString(textRenderer, label, x + w / 2, y + 4, 0xFFFFFF);
        if (!over || !pressed) return false;
        pressed = false;
        return true;
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }
}
