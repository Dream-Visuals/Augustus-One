package wdl.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_85125467;

public class ChunkOverrideModeButton extends C_85125467 {
   public final ChunkOverrideMode mode;
   public final GuiWDLChunkOverrides parentGui;

   public void m_43811351(Minecraft mc, int n, int n2) {
      if (GuiWDLChunkOverrides.getMode(this.parentGui) == this.mode) {
         m_57734177(this.f_99054304 - 2, this.f_24716782 - 2, this.f_99054304 + this.f_64784750 + 2, this.f_24716782 + this.f_00173992 + 2, -16744704);
      }

      super.m_43811351(mc, n, n2);
      C_37925375.m_38257475(1.0F, 1.0F, 1.0F);
      mc.m_65924382().m_69671809(GuiWDLChunkOverrides.getPermissionWidgetsTexture());
      this.m_66359748(this.f_99054304 + 2, this.f_24716782 + 2, this.mode.overlayU, this.mode.overlayV, 16, 16);
   }

   public ChunkOverrideModeButton(GuiWDLChunkOverrides guiWDLChunkOverrides, int n, int n2, int n3, ChunkOverrideMode chunkOverrideMode) {
      super(n, n2, n3, 20, 20, "");
      this.parentGui = guiWDLChunkOverrides;
      this.mode = chunkOverrideMode;
   }
}
