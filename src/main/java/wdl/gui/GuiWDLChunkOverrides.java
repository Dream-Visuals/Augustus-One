package wdl.gui;

import com.google.common.collect.Multimap;
import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.ChunkRange;
import wdl.WDL;
import wdl.WDLPluginChannels;

public class GuiWDLChunkOverrides extends C_85740840 {
   private static final int TOP_MARGIN = 61;
   private static final int BOTTOM_MARGIN = 32;
   private static final C_22168528 PERMISSION_WIDGETS_TEXTURE = new C_22168528("wdl:textures/permission_widgets.png");
   private final C_85740840 parent;
   private C_85125467 startDownloadButton;
   private float scrollX;
   private float scrollZ;
   private static final int SCALE = 8;
   private ChunkOverrideMode mode = ChunkOverrideMode.PANNING;
   private boolean partiallyRequested;
   private int requestStartX;
   private int requestStartZ;
   private int requestEndX;
   private int requestEndZ;
   private boolean dragging;
   private int lastTickX;
   private int lastTickY;
   private static final int DEFAULT_RANGE_COLOR = 769532;

   public void m_47537840(int mouseX, int mouseY, int state) {
      super.m_47537840(mouseX, mouseY, state);
      if (state == 0) {
         this.dragging = false;
      }
   }

   private int displayYToChunkZ(int n) {
      return C_45510667.m_44742066(((float)n - this.f_07021018 / 2) / 8.0F + this.scrollZ);
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      super.m_23755539(mouseX, mouseY, mouseButton);
      if (mouseY > 61 && mouseY < this.f_07021018 - 32 && mouseButton == 0) {
         switch (ChunkOverrideModeSwitch.SWITCH_MAP[this.mode.ordinal()]) {
            case 1:
               this.dragging = true;
               this.lastTickX = mouseX;
               this.lastTickY = mouseY;
               break;
            case 2:
               if (this.partiallyRequested) {
                  this.requestEndX = this.displayXToChunkX(mouseX);
                  this.requestEndZ = this.displayYToChunkZ(mouseY);
                  WDLPluginChannels.addChunkOverrideRequest(new ChunkRange("", this.requestStartX, this.requestStartZ, this.requestEndX, this.requestEndZ));
                  this.partiallyRequested = false;
               } else {
                  this.requestStartX = this.displayXToChunkX(mouseX);
                  this.requestStartZ = this.displayYToChunkZ(mouseY);
                  this.partiallyRequested = true;
               }

               this.f_78495264.m_08508000().m_76360080(C_70106630.m_45291123(new C_22168528("gui.button.press"), 1.0F));
         }
      }
   }

   public void m_41805697() {
      this.f_78519977.add(new ChunkOverrideModeButton(this, 0, this.f_05230747 / 2 - 155, 18, ChunkOverrideMode.PANNING));
      this.f_78519977.add(new ChunkOverrideModeButton(this, 1, this.f_05230747 / 2 - 130, 18, ChunkOverrideMode.REQUESTING));
      this.f_78519977.add(new ChunkOverrideEraseButton(this, 2, this.f_05230747 / 2 - 105, 18, ChunkOverrideMode.ERASING));
      this.f_78519977.add(new ChunkOverrideMoveButton(this, 3, this.f_05230747 / 2 - 80, 18, ChunkOverrideMode.MOVING));
      this.f_78519977.add(new C_85125467(4, this.f_05230747 / 2 - 80, 18, 80, 20, "Send request"));
      this.startDownloadButton = new C_85125467(6, this.f_05230747 / 2 + 5, 18, 150, 20, "Start download in these ranges");
      this.startDownloadButton.f_89460239 = WDLPluginChannels.canDownloadAtAll();
      this.f_78519977.add(this.startDownloadButton);
      this.f_78519977.add(new C_85125467(100, this.f_05230747 / 2 - 100, this.f_07021018 - 29, C_38554624.m_54126296("gui.done")));
      this.f_78519977.add(new C_85125467(200, this.f_05230747 / 2 - 155, 39, 100, 20, C_38554624.m_54126296("wdl.gui.permissions.current")));
      this.f_78519977.add(new C_85125467(201, this.f_05230747 / 2 - 50, 39, 100, 20, C_38554624.m_54126296("wdl.gui.permissions.request")));
      this.f_78519977.add(new C_85125467(202, this.f_05230747 / 2 + 55, 39, 100, 20, C_38554624.m_54126296("wdl.gui.permissions.overrides")));
   }

   public static C_22168528 getPermissionWidgetsTexture() {
      return PERMISSION_WIDGETS_TEXTURE;
   }

   private int darken(int n) {
      int n2 = n >> 16 & 0xFF;
      int n3 = n >> 8 & 0xFF;
      int n4 = n & 0xFF;
      n2 /= 2;
      n3 /= 2;
      n4 /= 2;
      return (n2 << 16) + (n3 << 8) + n4;
   }

   private int displayXToChunkX(int n) {
      return C_45510667.m_44742066(((float)n - this.f_05230747 / 2) / 8.0F + this.scrollX);
   }

   public static ChunkOverrideMode getMode(GuiWDLChunkOverrides guiWDLChunkOverrides) {
      return guiWDLChunkOverrides.mode;
   }

   private int chunkZToDisplayY(int n) {
      return (int)((n - this.scrollZ) * 8.0F + this.f_07021018 / 2);
   }

   private int chunkXToDisplayX(int n) {
      return (int)((n - this.scrollX) * 8.0F + this.f_05230747 / 2);
   }

   public void m_52921597(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      if (this.dragging) {
         int n = this.lastTickX - mouseX;
         int n2 = this.lastTickY - mouseY;
         this.lastTickX = mouseX;
         this.lastTickY = mouseY;
         this.scrollX += n / 8.0F;
         this.scrollZ += n2 / 8.0F;
      }
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_92999450 == 0) {
         this.mode = ChunkOverrideMode.PANNING;
      }

      if (button.f_92999450 == 1) {
         this.mode = ChunkOverrideMode.REQUESTING;
         this.partiallyRequested = false;
      }

      if (button.f_92999450 == 4) {
         WDLPluginChannels.sendRequests();
      }

      if (button.f_92999450 == 6) {
         if (!WDLPluginChannels.canDownloadAtAll()) {
            button.f_89460239 = false;
            return;
         }

         WDL.startDownload();
      }

      if (button.f_92999450 == 100) {
         C_85740840 parent2 = this.parent;
         this.f_78495264.m_52715402(parent2);
      }

      if (button.f_92999450 == 200) {
         this.f_78495264.m_52715402(new GuiWDLPermissions(this.parent));
      }

      if (button.f_92999450 == 201) {
         this.f_78495264.m_52715402(new GuiWDLPermissionRequest(this.parent));
      }

      if (button.f_92999450 == 202) {
      }
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      Utils.drawDarkBackground(0, 0, this.f_07021018, this.f_05230747);
      if (this.mode == ChunkOverrideMode.REQUESTING) {
         int n = this.partiallyRequested ? this.requestStartX : this.displayXToChunkX(mouseX);
         int n2 = this.partiallyRequested ? this.requestStartZ : this.displayYToChunkZ(mouseY);
         int n3 = this.displayXToChunkX(mouseX);
         int n4 = this.displayYToChunkZ(mouseY);
         this.displayRange(new ChunkRange("", n, n2, n3, n4), 16777215, 127 + (int)(Math.sin(Minecraft.m_55160953() * Math.PI / 5000.0) * 64.0));
      }

      for (Multimap<Object, ChunkRange> multimap : WDLPluginChannels.getChunkOverrides().values()) {
         for (ChunkRange chunkRange2 : multimap.values()) {
            this.displayRange(chunkRange2, 769532, 255);
         }
      }

      for (ChunkRange chunkRange3 : WDLPluginChannels.getChunkOverrideRequests()) {
         this.displayRange(chunkRange3, 8421504, 127 + (int)(Math.sin(Minecraft.m_55160953() * Math.PI / 5000.0) * 64.0));
      }

      int n7 = (int)((WDL.thePlayer.f_78826675 / 16.0 - this.scrollX) * 8.0 + this.f_05230747 / 2);
      int n8 = (int)((WDL.thePlayer.f_97691941 / 16.0 - this.scrollZ) * 8.0 + this.f_07021018 / 2);
      this.m_76526958(n7 - 3, n7 + 3, n8, -1);
      this.m_80229257(n7, n8 - 4, n8 + 4, -1);
      Utils.drawBorder(61, 32, 0, 0, this.f_07021018, this.f_05230747);
      GuiElementStatics.drawCenteredString(this.f_11884601, "Chunk overrides", this.f_05230747 / 2, 8, 16777215);
      super.m_93956703(mouseX, mouseY, partialTicks);
      GuiElementStatics.drawCenteredString(this.f_11884601, "§c§lThis is a work in progress.", this.f_05230747 / 2, this.f_07021018 / 2, 16777215);
   }

   private void displayRange(ChunkRange chunkRange, int n, int n2) {
      int n3 = (chunkRange.tag.hashCode() ^ n) & 16777215;
      int n4 = this.chunkXToDisplayX(chunkRange.x1);
      int n5 = this.chunkZToDisplayY(chunkRange.z1);
      int n6 = this.chunkXToDisplayX(chunkRange.x2) + 8 - 1;
      int n7 = this.chunkZToDisplayY(chunkRange.z2) + 8 - 1;
      m_57734177(n4, n5, n6, n7, n3 + (n2 << 24));
      int n8 = this.darken(n3);
      this.m_80229257(n4, n5, n7, n8 + (n2 << 24));
      this.m_80229257(n6, n5, n7, n8 + (n2 << 24));
      this.m_76526958(n4, n6, n5, n8 + (n2 << 24));
      this.m_76526958(n4, n6, n7, n8 + (n2 << 24));
   }

   public GuiWDLChunkOverrides(C_85740840 screen) {
      this.parent = screen;
      if (WDL.thePlayer != null) {
         this.scrollX = WDL.thePlayer.f_04365121;
         this.scrollZ = WDL.thePlayer.f_49167582;
      }
   }
}
