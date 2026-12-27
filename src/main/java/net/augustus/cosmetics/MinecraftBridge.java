package net.augustus.cosmetics;

import java.util.UUID;
import net.augustus.cosmetics.model.CosmeticModelLoader;
import net.augustus.cosmetics.render.AbstractCosmeticRenderer;

public interface MinecraftBridge extends CosmeticTickListener {
   void bindTexture(int n);

   String getUsername();

   boolean joinServer(String str);

   int getScrollDelta();

   boolean isKeyDown(int n);

   UUID getPlayerUuid(boolean flag);

   AbstractCosmeticRenderer createCosmeticRenderer();

   CosmeticModelLoader createModelLoader();
}
