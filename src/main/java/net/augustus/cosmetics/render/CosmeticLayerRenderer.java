package net.augustus.cosmetics.render;

import net.minecraft.unmapped.C_19880201;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_34859172;
import net.minecraft.unmapped.C_74425583;

public class CosmeticLayerRenderer implements C_19880201 {
   private PlayerCosmeticRenderer cosmeticRenderer;
   private boolean slimArms;
   private C_34859172 playerRenderer;

   public CosmeticLayerRenderer(C_34859172 renderPlayer, PlayerCosmeticRenderer playerCosmeticRenderer, boolean flag) {
      this.playerRenderer = renderPlayer;
      this.cosmeticRenderer = playerCosmeticRenderer;
      this.slimArms = flag;
   }

   public void m_90564419(C_74425583 entity, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      this.renderPlayerCosmetics((C_23527099)entity, f, f2, f3, f4, f5, f6, f7);
   }

   public boolean m_88635831() {
      return false;
   }

   public void renderPlayerCosmetics(C_23527099 clientPlayer, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      this.cosmeticRenderer.renderCosmetics(clientPlayer, f, f2, f4, this.playerRenderer.getPlayerModel(), this.slimArms, f3);
   }
}
