package dev.kvxcvis;

import com.mojang.blaze3d.platform.InputConstants;
import net.dimaskama.mcef.api.MCEFApi;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class KvxcvisClient implements ClientModInitializer {
    static KeyMapping openKey;
    static String url;

    @Override
    public void onInitializeClient() {
        url = extractPage().toUri() + "#game";
        MCEFApi.initialize();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.kvxcvis.open", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.screen != null) continue;
                if (MCEFApi.initialize().isDone()) {
                    client.setScreen(new KvxcvisScreen());
                } else if (client.player != null) {
                    // the first start downloads Chromium
                    client.player.displayClientMessage(Component.literal("KVXCvis: przeglądarka jeszcze się ładuje"), true);
                }
            }
        });
    }

    private static Path extractPage() {
        Path target = FabricLoader.getInstance().getConfigDir().resolve("kvxcvis/index.html");
        try (InputStream in = KvxcvisClient.class.getResourceAsStream("/assets/kvxcvis/web/index.html")) {
            if (in == null) throw new IllegalStateException("index.html missing from the jar");
            Files.createDirectories(target.getParent());
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return target;
    }
}
