package net.augustus.cosmetics.render;

import java.util.HashMap;
import net.augustus.cosmetics.MoreCosmeticsCore;
import net.augustus.cosmetics.model.CosmeticModelLoader;

public abstract class AbstractCosmeticRenderer {
   public CosmeticModelLoader modelLoader = MoreCosmeticsCore.getInstance().getModelLoader();
   public HashMap playerRenderLayers = new HashMap();

   public abstract void registerRenderLayers();
}
