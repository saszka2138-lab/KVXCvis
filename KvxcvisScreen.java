package dev.kvxcvis;

import com.mojang.blaze3d.textures.GpuTextureView;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.state.BlitRenderState;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2f;
import org.lwjgl.glfw.GLFW;

public class KvxcvisScreen extends Screen {
    // kept between openings so the page keeps its state
    private static MCEFBrowser browser;
    /** browser pixels per GUI pixel */
    private double scale = 1;

    KvxcvisScreen() {
        super(Component.literal("KVXCvis"));
    }

    @Override
    protected void init() {
        if (browser == null) {
            browser = MCEFApi.getInstance().createBrowser(KvxcvisClient.url, true);
        }
        int pixelHeight = Math.min(minecraft.getWindow().getHeight(), 900);
        scale = (double) pixelHeight / height;
        browser.resize((int) (width * scale), pixelHeight);
        browser.setFocus(true);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        GpuTextureView view = browser.getTextureView();
        if (view != null) {
            graphics.guiRenderState.submitGuiElement(new BlitRenderState(
                    RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
                    Compat.texture(view),
                    new Matrix3x2f(graphics.pose()),
                    0, 0, width, height,
                    0.0F, 1.0F, 0.0F, 1.0F,
                    0xFFFFFFFF,
                    graphics.scissorStack.peek()));
        }
        graphics.requestCursor(browser.getCursorType());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        browser.setFocus(false);
    }

    private MouseButtonEvent scaled(MouseButtonEvent e) {
        return new MouseButtonEvent(e.x() * scale, e.y() * scale, e.buttonInfo());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        browser.onMouseClicked(scaled(event), doubled);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        browser.onMouseReleased(scaled(event));
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        browser.onMouseScrolled((int) (x * scale), (int) (y * scale), vertical);
        return true;
    }

    @Override
    public void mouseMoved(double x, double y) {
        browser.onMouseMoved((int) (x * scale), (int) (y * scale));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (KvxcvisClient.openKey.matches(event) || event.key() == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        browser.onKeyPressed(event);
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        browser.onKeyReleased(event);
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        browser.onCharTyped(event);
        return true;
    }
}
