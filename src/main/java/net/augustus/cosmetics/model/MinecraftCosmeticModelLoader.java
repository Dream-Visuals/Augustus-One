package net.augustus.cosmetics.model;

import java.awt.image.BufferedImage;
import net.augustus.cosmetics.render.CosmeticBufferedTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;

public class MinecraftCosmeticModelLoader extends CosmeticModelLoader {
   @Override
   public void registerModelTexture(String str, BufferedImage image) {
      C_22168528 location = new C_22168528("morecosmetics/" + str);
      Minecraft.m_20213497().m_65924382().m_33729172(location, new CosmeticBufferedTexture(location, image));
   }
}
