package dev.kvxcvis;

import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.gui.render.TextureSetup;

final class Compat {
    static TextureSetup texture(GpuTextureView view) {
        return TextureSetup.singleTexture(view);
    }
}
