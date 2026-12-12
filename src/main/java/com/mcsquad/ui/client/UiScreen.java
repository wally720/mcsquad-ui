package com.mcsquad.ui.client;

import com.mcsquad.ui.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.Component;

import java.util.*;

public class UiScreen extends Screen {
    private final Node root;
    private final Theme theme;
    private final Map<Node, EditBox> editors = new IdentityHashMap<>();
    private Scene scene;

    public UiScreen(Component title, Node root, Theme theme) {
        super(title);
        this.root = root;
        this.theme = theme;
    }

    @Override
    protected void init() {
        if (scene == null) scene = new Scene(root);
        scene.layout(new Box(0, 0, width, height));
    }

    @Override
    public void removed() {
        if (scene != null) scene.close();
        scene = null;
        editors.clear();
        super.removed();
    }

    private EditBox editor(Node n) {
        return editors.computeIfAbsent(
                n,
                field -> {
                    var hint = Component.literal(field.caption());
                    EditBox box = new EditBox(font, hint);
                    box.setBordered(false);
                    box.setTextShadow(false);
                    box.setHint(hint.copy().withColor(0xacbed9));
                    box.setMaxLength(256);
                    box.setResponder(field::value);
                    return box;
                });
    }

    private EditBox active() {
        Node n = scene.focused();
        if (n == null || n.kind != Node.Kind.TEXT_FIELD) return null;
        EditBox box = editor(n);
        if (!box.isFocused()) box.setFocused(true);
        return box;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        scene.layout(new Box(0, 0, width, height));
        scene.draw(new MinecraftCanvas(g, font, this::editor), theme, g.mouseX(), g.mouseY());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        if (!e.isLeftMouse() || !scene.down(e.x(), e.y())) return false;
        EditBox box = active();
        if (box != null && box.isMouseOver(e.x(), e.y())) box.mouseClicked(e, twice);
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        EditBox box = active();
        return box != null && box.mouseDragged(e, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (!e.isLeftMouse()) return false;
        EditBox box = active();
        if (box != null) box.mouseReleased(e);
        return scene.up(e.x(), e.y());
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        return scene.wheel(x, y, (int) Math.round(-dy * 18));
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (e.isCycleFocus()) {
            scene.tab(e.hasShiftDown());
            return true;
        }
        EditBox box = active();
        if (box != null && box.keyPressed(e)) return true;
        if (!e.repeat() && e.isSelection() && scene.activate()) return true;
        return super.keyPressed(e);
    }

    @Override
    public boolean charTyped(CharacterEvent e) {
        EditBox box = active();
        return box != null && box.charTyped(e);
    }
}
