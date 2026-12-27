package net.augustus.cosmetics;

import java.util.UUID;
import net.augustus.cosmetics.model.CosmeticModelLoader;
import net.augustus.cosmetics.render.AbstractCosmeticRenderer;

public interface MinecraftBridge extends CosmeticTickListener {
   void bindTexture(int var1);

   String getUsername();

   boolean joinServer(String var1);

   int getScrollDelta();

   boolean isKeyDown(int var1);

   UUID getPlayerUuid(boolean var1);

   AbstractCosmeticRenderer createCosmeticRenderer();

   CosmeticModelLoader createModelLoader();
}
