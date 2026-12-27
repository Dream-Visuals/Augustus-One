package net.augustus.cosmetics.render;

import net.augustus.cosmetics.CosmeticMathHelper;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.PlayerModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.resource.Identifier;

public class CloakRenderer {
   private ModelPart cloakModel;

   private void initCloakModel(PlayerModel modelPlayer) {
      this.cloakModel = new ModelPart(modelPlayer, 0, 0);
      this.cloakModel.setTextureCoords(22, 17);
      this.cloakModel.addBox(-5.0F, 0.0F, -1.0F, 10, 16, 1, false);
   }

   public void renderCloak(ClientPlayerEntity clientPlayer, TextureManager textureManager, PlayerModel modelPlayer, Identifier location, float f) {
      if (this.cloakModel == null) {
         this.initCloakModel(modelPlayer);
      }

      GlStateManager.pushMatrix();
      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      textureManager.bind(location);
      if (clientPlayer.isSneaking()) {
         GlStateManager.translatef(0.0F, 0.2F, 0.0F);
      }

      GlStateManager.translatef(0.0F, 0.0F, 0.125F);
      double d = clientPlayer.lastCapeX + (clientPlayer.capeX - clientPlayer.lastCapeX) * f - (clientPlayer.lastX + (clientPlayer.x - clientPlayer.lastX) * f);
      double d2 = clientPlayer.lastCapeY + (clientPlayer.capeY - clientPlayer.lastCapeY) * f - (clientPlayer.lastY + (clientPlayer.y - clientPlayer.lastY) * f);
      double d3 = clientPlayer.lastCapeZ + (clientPlayer.capeZ - clientPlayer.lastCapeZ) * f - (clientPlayer.lastZ + (clientPlayer.z - clientPlayer.lastZ) * f);
      float f2 = clientPlayer.lastBodyYaw + (clientPlayer.bodyYaw - clientPlayer.lastBodyYaw) * f;
      double d4 = CosmeticMathHelper.sin(f2 * (float) Math.PI / 180.0F);
      double d5 = -CosmeticMathHelper.cos(f2 * (float) Math.PI / 180.0F);
      float f3 = (float)d2 * 10.0F;
      f3 = CosmeticMathHelper.clampFloat(f3, -6.0F, 32.0F);
      float f4 = (float)(d * d4 + d3 * d5) * 100.0F;
      float f5 = (float)(d * d5 - d3 * d4) * 100.0F;
      if (f4 < 0.0F) {
         f4 = 0.0F;
      }

      if (f4 >= 130.0F) {
         f4 = 130.0F + (f4 - 180.0F) * 0.2F;
      }

      float f6 = clientPlayer.lastBob + (clientPlayer.bob - clientPlayer.lastBob) * f;
      f3 += CosmeticMathHelper.sin((clientPlayer.lastWalkDistance + (clientPlayer.walkDistance - clientPlayer.lastWalkDistance) * f) * 6.0F) * 32.0F * f6;
      if (clientPlayer.isSneaking()) {
         f3 += 25.0F;
      }

      GlStateManager.rotatef(6.0F + f4 / 2.0F + f3, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotatef(f5 / 2.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotatef(-f5 / 2.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
      if (clientPlayer.isSneaking()) {
         GlStateManager.scalef(1.0F, 1.0F, 1.11F);
         GlStateManager.translatef(0.0F, -0.06F, 0.0F);
      }

      GlStateManager.scalef(1.01F, 1.01F, 1.01F);
      this.cloakModel.render(0.0625F);
      GlStateManager.popMatrix();
   }
}
