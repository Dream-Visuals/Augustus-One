package net.augustus.cosmetics.render;

import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.entity.living.LivingEntity;

public class CosmeticLayerRenderer implements EntityRenderLayer {
   private PlayerCosmeticRenderer cosmeticRenderer;
   private boolean slimArms;
   private PlayerRenderer playerRenderer;

   public CosmeticLayerRenderer(PlayerRenderer renderPlayer, PlayerCosmeticRenderer playerCosmeticRenderer, boolean flag) {
      this.playerRenderer = renderPlayer;
      this.cosmeticRenderer = playerCosmeticRenderer;
      this.slimArms = flag;
   }

   @Override
   public void render(LivingEntity entity, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      this.renderPlayerCosmetics((ClientPlayerEntity)entity, f, f2, f3, f4, f5, f6, f7);
   }

   @Override
   public boolean colorsWhenDamaged() {
      return false;
   }

   public void renderPlayerCosmetics(ClientPlayerEntity clientPlayer, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      this.cosmeticRenderer.renderCosmetics(clientPlayer, f, f2, f4, this.playerRenderer.getPlayerModel(), this.slimArms, f3);
   }
}
