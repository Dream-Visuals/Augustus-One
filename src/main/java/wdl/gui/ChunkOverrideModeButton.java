package wdl.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;

public class ChunkOverrideModeButton extends ButtonWidget {
   public final ChunkOverrideMode mode;
   public final GuiWDLChunkOverrides parentGui;

   @Override
   public void render(Minecraft mc, int n, int n2) {
      if (GuiWDLChunkOverrides.getMode(this.parentGui) == this.mode) {
         fill(this.x - 2, this.y - 2, this.x + this.width + 2, this.y + this.height + 2, -16744704);
      }

      super.render(mc, n, n2);
      GlStateManager.color3f(1.0F, 1.0F, 1.0F);
      mc.getTextureManager().bind(GuiWDLChunkOverrides.getPermissionWidgetsTexture());
      this.drawTexture(this.x + 2, this.y + 2, this.mode.overlayU, this.mode.overlayV, 16, 16);
   }

   public ChunkOverrideModeButton(GuiWDLChunkOverrides guiWDLChunkOverrides, int n, int n2, int n3, ChunkOverrideMode chunkOverrideMode) {
      super(n, n2, n3, 20, 20, "");
      this.parentGui = guiWDLChunkOverrides;
      this.mode = chunkOverrideMode;
   }
}
