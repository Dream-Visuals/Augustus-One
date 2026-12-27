package net.augustus.modules.render;

import fr.augustusfabric.compat.Ctors;
import java.awt.Color;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.font.CustomFontUtil;
import net.augustus.font.FontManager;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.ui.GuiIngameHook;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ShaderRenderPass;
import net.augustus.viaversion.packet.C0APacketSwingHand;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_09553359;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_48895263;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_20099658.C_12465969;
import net.minecraft.unmapped.C_20099658.C_80598010;
import org.lwjgl.opengl.GL11;

public class Hotbar extends Module implements RenderListener, PacketListener, TickListener {
   public final DoubleValue hotbarScale = new DoubleValue(this, "HotbarScale", 2.0, 1.0, 4.0, 2);
   public final BooleanValue armor = new BooleanValue(this, "Armor", true);
   public final BooleanValue armorDurability = (BooleanValue)new BooleanValue(this, "ArmorDurability", true)
      .withVisibility(() -> this.isArmorDurabilityVisible());
   public final BooleanValue armorShadow = new BooleanValue(this, "ArmorShadow", true);
   public final StringValue mode = new StringValue(this, "Mode", "FullBar", new String[]{"Vanilla", "MinimalBar", "FullBar"});
   public final BlurShadowSettings blurShadowSettings = (BlurShadowSettings)new BlurShadowSettings(this)
      .withCustomShadowColor(Color.black)
      .withVisibility(() -> this.isCustomHotbarActive());
   public final BooleanValue silentSlot = (BooleanValue)new BooleanValue(this, "SilentSlot", false).withVisibility(() -> this.isCustomHotbarActive());
   public final BooleanValue inventoryItems = (BooleanValue)new BooleanValue(this, "InventoryItems", false).withVisibility(() -> this.isCustomHotbarActive());
   public final BooleanValue itemRectangle = (BooleanValue)new BooleanValue(this, "ItemRectangle", true).withVisibility(() -> this.isFullBarMode());
   public final BooleanValue debugInformation = (BooleanValue)new BooleanValue(this, "DebugInformation", true).withVisibility(() -> this.isFullBarMode());
   public final BooleanValue otherPingCalculation = (BooleanValue)new BooleanValue(this, "OtherPingCalculation", true)
      .withVisibility(() -> this.isOtherPingCalculationVisible());
   private final java.util.ArrayList<Integer> clicksPerTickHistory = new java.util.ArrayList();
   private final java.util.ArrayList<Float> speedHistory = new java.util.ArrayList();
   private int clicksThisTick = 0;
   public int cps = 0;
   private double lastPosX;
   private double lastPosZ;
   public float blocksPerSecond;

   public Hotbar() {
      super("Hotbar", "Schnellzugriffsleiste", new Color(235, 64, 52), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      this.clicksPerTickHistory.add(this.clicksThisTick);

      while (this.clicksPerTickHistory.size() > 20) {
         this.clicksPerTickHistory.remove(0);
      }

      this.cps = 0;

      for (int n : this.clicksPerTickHistory) {
         this.cps += n;
      }

      this.clicksThisTick = 0;
   }

   @Override
   public void onPacketSend(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if ((packet instanceof C_48895263 || packet instanceof C0APacketSwingHand || packet instanceof C_18902094)
         && !mc.f_17639899.isHittingBlock()
         && (!(packet instanceof C_18902094) || ((C_18902094)packet).m_16292275() == 255)) {
         this.clicksThisTick++;
      }

      if (packet instanceof C_20099658) {
         if (!(packet instanceof C_80598010) && !(packet instanceof C_12465969)) {
            this.updateBlocksPerSecond(0.0F);
         } else {
            C_20099658 packet2 = (C_20099658)packet;
            double d = Math.abs(packet2.m_45198588() - this.lastPosX);
            this.updateBlocksPerSecond((float)(Math.hypot(Math.abs(packet2.m_66475275() - this.lastPosZ), d) * 20.0));
            this.lastPosX = packet2.m_45198588();
            this.lastPosZ = packet2.m_66475275();
         }
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if (this.isCustomHotbarActive()) {
         C_37925375.m_77345436(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0F);
         double value = this.hotbarScale.getValue(true);
         int n = (int)Math.round(mc.f_31800787 / value);
         int n2 = (int)Math.round(mc.f_74192110 / value);
         C_37925375.m_55521633(value, value, 1.0);
         C_40996800 renderViewEntity = (C_40996800)mc.m_67314413();
         int n3 = n / 2;
         boolean isBlurActive = this.blurShadowSettings.isBlurActive();
         BlurShadowManager.enableOneShotPass(isBlurActive, this.blurShadowSettings.isShadowActive());
         if (this.isFullBarMode()) {
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderFullBarBackgroundPass(n2, n, shaderRenderPass));
            if (this.itemRectangle.getValue()) {
               RenderUtil.drawRect(n / 2.0F - 91.0F, (float)(n2 - 22), n / 2.0F + 91.0F, (float)n2, 20, 20, 20, 185);
            }
         } else if (this.isMinimalBarMode()) {
            BlurShadowManager.submitRenderTask(false, shaderRenderPass2 -> this.renderMinimalBarBackgroundPass(n, n2, shaderRenderPass2));
         }

         if (mc.f_28396371.f_29439708.f_13682807 != SilentSlotManager.realHotbarSlot && this.silentSlot.getValue()) {
            RenderUtil.drawRect(
               (float)(n3 - 91 + mc.f_28396371.f_29439708.f_13682807 * 20),
               (float)(n2 - 22),
               (float)(n3 - 69 + mc.f_28396371.f_29439708.f_13682807 * 20),
               (float)n2,
               154,
               206,
               243,
               185
            );
         }

         RenderUtil.drawRect(
            (float)(n3 - 91 + SilentSlotManager.realHotbarSlot * 20),
            (float)(n2 - 22),
            (float)(n3 - 69 + SilentSlotManager.realHotbarSlot * 20),
            (float)n2,
            222,
            222,
            222,
            185
         );
         if (this.isFullBarMode()) {
            if (this.debugInformation.getValue()) {
               RenderUtil.drawRect((float)(n - 5), (float)(n2 - 22), (float)n, (float)n2, 255, 255, 255, 200);
            }

            GuiIngameHook.drawHudStats(n, n2);
         }

         C_37925375.m_64123799();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_14999373.m_28358909();

         for (int i = 0; i < 9; i++) {
            int n4 = n / 2 - 90 + i * 20 + 2;
            int n5 = n2 - 16 - 3;
            mc.ingameGUI.m_43516960(i, n4, n5, mc.getTimer().f_09102819, renderViewEntity);
         }

         if (this.inventoryItems.getValue() && mc.f_28396371 != null && mc.f_28396371.f_29439708 != null) {
            C_09553359 containerPlayer = Ctors.new_PlayerMenu(mc.f_28396371.f_29439708, false, mc.f_28396371, true);
            int n6 = (int)(n / 2.0F) - 96;
            int n7 = n2 - 165;
            float f2 = n6 + 5.0F;
            int n8 = n7 + 83;
            isBlurActive = this.blurShadowSettings.isBlurActive();
            BlurShadowManager.enableOneShotPass(isBlurActive, this.blurShadowSettings.isShadowActive());
            BlurShadowManager.submitRenderTask(false, shaderRenderPass3 -> this.renderInventoryBackgroundPass(f2, n8, shaderRenderPass3));

            for (int j = 0; j < containerPlayer.f_84566804.size(); j++) {
               this.renderInventorySlot((C_12356698)containerPlayer.f_84566804.get(j), n6, n7);
            }
         }

         C_14999373.m_94129982();
         C_37925375.m_73776498();
         C_37925375.m_72824863();
         C_37925375.m_12614319(770, 771);
         if (this.isFullBarMode()) {
            CustomFontUtil esp44 = FontManager.esp44;
            double d = n2 - 20;
            int rgb = Color.white.getRGB();
            double d3 = 1.5;
            esp44.drawStringWithShadow("A", d3, d, rgb);
         }

         GL11.glScaled(1.0 / value, 1.0 / value, 1.0);
         GL11.glScaled(sr.m_51467571(), sr.m_51467571(), 1.0);
         RenderUtil.resetGlColorState();
      }
   }

   public boolean isCustomHotbarActive() {
      return !this.mode.getSelectedValue().equals("Vanilla");
   }

   private boolean isFullBarMode() {
      return this.mode.getSelectedValue().equals("FullBar");
   }

   private boolean isMinimalBarMode() {
      return this.mode.getSelectedValue().equals("MinimalBar");
   }

   private void renderInventorySlot(C_12356698 slot, int n, int n2) {
      int n3 = slot.f_95205544 + n;
      int n4 = slot.f_40293340 + n2;
      C_88708284 stack = slot.m_96527510();
      C_37925375.m_62426402();
      mc.m_84598725().m_28591838(stack, n3, n4);
      mc.m_84598725().m_69117106(mc.f_21497584, stack, n3, n4, null);
   }

   public int getInventoryHudYOffset() {
      return this.isCustomHotbarActive() && this.inventoryItems.getValue() ? -62 : 0;
   }

   private void updateBlocksPerSecond(float f) {
      this.speedHistory.add(f);

      while (this.speedHistory.size() > 5) {
         this.speedHistory.remove(0);
      }

      float f2 = 0.0F;

      for (float f3 : this.speedHistory) {
         f2 += f3;
      }

      this.blocksPerSecond = (float)(Math.round(f2 / this.speedHistory.size() * 100.0F) / 100.0);
   }

   private void renderInventoryBackgroundPass(float f, int n, ShaderRenderPass shaderRenderPass) {
      if (shaderRenderPass == ShaderRenderPass.SHADOW) {
         RenderUtil.drawRect(f, (float)n, f + 182.0F, (float)(n + 60), this.blurShadowSettings.resolvePassColor(shaderRenderPass, Color.black.getRGB()));
      } else {
         RenderUtil.drawRect(f, (float)n, f + 182.0F, (float)(n + 60), 0, 0, 0, 185);
      }
   }

   private void renderMinimalBarBackgroundPass(int n, int n2, ShaderRenderPass shaderRenderPass) {
      if (shaderRenderPass == ShaderRenderPass.SHADOW) {
         RenderUtil.drawRect(n / 2.0F - 91.0F, (float)(n2 - 22), n / 2.0F + 91.0F, (float)n2, this.blurShadowSettings.resolveShadowColor(Color.black.getRGB()));
      } else {
         RenderUtil.drawRect(n / 2.0F - 91.0F, (float)(n2 - 22), n / 2.0F + 91.0F, (float)n2, 0, 0, 0, 185);
      }
   }

   private void renderFullBarBackgroundPass(int n, int n2, ShaderRenderPass shaderRenderPass) {
      if (shaderRenderPass == ShaderRenderPass.SHADOW) {
         float f = n + 1;
         float f2 = n2 + 1;
         float f3 = n - 22;
         BlurShadowSettings blurShadowSettings2 = this.blurShadowSettings;
         int rgb = Color.black.getRGB();
         RenderUtil.drawRect(0.0F, f, f2, f3, blurShadowSettings2.resolveShadowColor(rgb));
      } else {
         RenderUtil.drawRect(0.0F, (float)(n + 1), (float)(n2 + 1), (float)(n - 22), 0, 0, 0, 185);
      }
   }

   private boolean isOtherPingCalculationVisible() {
      return this.debugInformation.getValue() && this.debugInformation.isVisible();
   }

   private boolean isArmorDurabilityVisible() {
      return this.armor.isVisible() && this.armor.getValue();
   }
}
