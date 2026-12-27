package net.augustus.cosmetics.model;

import java.awt.image.BufferedImage;
import net.augustus.cosmetics.render.CosmeticBufferedTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.resource.Identifier;

public class MinecraftCosmeticModelLoader extends CosmeticModelLoader {
   @Override
   public void registerModelTexture(String str, BufferedImage image) {
      Identifier location = new Identifier("morecosmetics/" + str);
      Minecraft.getInstance().getTextureManager().register(location, new CosmeticBufferedTexture(location, image));
   }
}
