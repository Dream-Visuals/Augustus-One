package net.augustus.modules.render;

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
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.PlayerMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndAngles;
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
   private final java.util.ArrayList clicksPerTickHistory = new java.util.ArrayList();
   private final java.util.ArrayList speedHistory = new java.util.ArrayList();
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

      for (int n : (Iterable<Integer>)(Iterable)this.clicksPerTickHistory) {
         this.cps += n;
      }

      this.clicksThisTick = 0;
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if ((packet instanceof ArmSwingC2SPacket || packet instanceof C0APacketSwingHand || packet instanceof PlayerUseC2SPacket)
         && !mc.interactionManager.isHittingBlock()
         && (!(packet instanceof PlayerUseC2SPacket) || ((PlayerUseC2SPacket)packet).getFace() == 255)) {
         this.clicksThisTick++;
      }

      if (packet instanceof PlayerMoveC2SPacket) {
         if (!(packet instanceof Position) && !(packet instanceof PositionAndAngles)) {
            this.updateBlocksPerSecond(0.0F);
         } else {
            PlayerMoveC2SPacket packet2 = (PlayerMoveC2SPacket)packet;
            double d = Math.abs(packet2.getX() - this.lastPosX);
            this.updateBlocksPerSecond((float)(Math.hypot(Math.abs(packet2.getZ() - this.lastPosZ), d) * 20.0));
            this.lastPosX = packet2.getX();
            this.lastPosZ = packet2.getZ();
         }
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      if (this.isCustomHotbarActive()) {
         GlStateManager.scalef(1.0F / sr.getScale(), 1.0F / sr.getScale(), 1.0F);
         double value = this.hotbarScale.getValue(true);
         int n = (int)Math.round(mc.width / value);
         int n2 = (int)Math.round(mc.height / value);
         GlStateManager.scaled(value, value, 1.0);
         PlayerEntity renderViewEntity = (PlayerEntity)mc.getCamera();
         int n3 = n / 2;
         boolean isBlurActive = this.blurShadowSettings.isBlurActive();
         BlurShadowManager.enableOneShotPass(isBlurActive, this.blurShadowSettings.isShadowActive());
         if (this.isFullBarMode()) {
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderFullBarBackgroundPass(n2, n, shaderRenderPass));
            if (this.itemRectangle.getValue()) {
               RenderUtil.drawRect(n / 2.0F - 91.0F, n2 - 22, n / 2.0F + 91.0F, n2, 20, 20, 20, 185);
            }
         } else if (this.isMinimalBarMode()) {
            BlurShadowManager.submitRenderTask(false, shaderRenderPass2 -> this.renderMinimalBarBackgroundPass(n, n2, shaderRenderPass2));
         }

         if (mc.player.inventory.selectedSlot != SilentSlotManager.realHotbarSlot && this.silentSlot.getValue()) {
            RenderUtil.drawRect(
               (float)(n3 - 91 + mc.player.inventory.selectedSlot * 20),
               (float)(n2 - 22),
               (float)(n3 - 69 + mc.player.inventory.selectedSlot * 20),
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

         GlStateManager.enableRescaleNormal();
         GlStateManager.enableBlend();
         GlStateManager.blendFuncSeparate(770, 771, 1, 0);
         Lighting.turnOnGui();

         for (int i = 0; i < 9; i++) {
            int n4 = n / 2 - 90 + i * 20 + 2;
            int n5 = n2 - 16 - 3;
            mc.ingameGUI.renderItemSlot(i, n4, n5, mc.getTimer().partialTick, renderViewEntity);
         }

         if (this.inventoryItems.getValue() && mc.player != null && mc.player.inventory != null) {
            PlayerMenu containerPlayer = new PlayerMenu(mc.player.inventory, false, mc.player, true);
            int n6 = (int)(n / 2.0F) - 96;
            int n7 = n2 - 165;
            float f2 = n6 + 5.0F;
            int n8 = n7 + 83;
            isBlurActive = this.blurShadowSettings.isBlurActive();
            BlurShadowManager.enableOneShotPass(isBlurActive, this.blurShadowSettings.isShadowActive());
            BlurShadowManager.submitRenderTask(false, shaderRenderPass3 -> this.renderInventoryBackgroundPass(f2, n8, shaderRenderPass3));

            for (int j = 0; j < containerPlayer.slots.size(); j++) {
               this.renderInventorySlot((InventorySlot)containerPlayer.slots.get(j), n6, n7);
            }
         }

         Lighting.turnOff();
         GlStateManager.disableRescaleNormal();
         GlStateManager.disableBlend();
         GlStateManager.blendFunc(770, 771);
         if (this.isFullBarMode()) {
            CustomFontUtil esp44 = FontManager.esp44;
            double d = n2 - 20;
            int rgb = Color.white.getRGB();
            double d3 = 1.5;
            esp44.drawStringWithShadow("A", d3, d, rgb);
         }

         GL11.glScaled(1.0 / value, 1.0 / value, 1.0);
         GL11.glScaled(sr.getScale(), sr.getScale(), 1.0);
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

   private void renderInventorySlot(InventorySlot slot, int n, int n2) {
      int n3 = slot.x + n;
      int n4 = slot.y + n2;
      ItemStack stack = slot.getItem();
      GlStateManager.enableDepthTest();
      mc.getItemRenderer().renderGuiItem(stack, n3, n4);
      mc.getItemRenderer().renderGuiItemDecorations(mc.textRenderer, stack, n3, n4, null);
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

      for (float f3 : (Iterable<Float>)(Iterable)this.speedHistory) {
         f2 += f3;
      }

      this.blocksPerSecond = (float)(Math.round(f2 / this.speedHistory.size() * 100.0F) / 100.0);
   }

   private void renderInventoryBackgroundPass(float f, int n, ShaderRenderPass shaderRenderPass) {
      if (shaderRenderPass == ShaderRenderPass.SHADOW) {
         RenderUtil.drawRect(f, n, f + 182.0F, n + 60, this.blurShadowSettings.resolvePassColor(shaderRenderPass, Color.black.getRGB()));
      } else {
         RenderUtil.drawRect(f, n, f + 182.0F, n + 60, 0, 0, 0, 185);
      }
   }

   private void renderMinimalBarBackgroundPass(int n, int n2, ShaderRenderPass shaderRenderPass) {
      if (shaderRenderPass == ShaderRenderPass.SHADOW) {
         RenderUtil.drawRect(n / 2.0F - 91.0F, n2 - 22, n / 2.0F + 91.0F, n2, this.blurShadowSettings.resolveShadowColor(Color.black.getRGB()));
      } else {
         RenderUtil.drawRect(n / 2.0F - 91.0F, n2 - 22, n / 2.0F + 91.0F, n2, 0, 0, 0, 185);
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
         RenderUtil.drawRect(0.0F, n + 1, n2 + 1, n - 22, 0, 0, 0, 185);
      }
   }

   private boolean isOtherPingCalculationVisible() {
      return this.debugInformation.getValue() && this.debugInformation.isVisible();
   }

   private boolean isArmorDurabilityVisible() {
      return this.armor.isVisible() && this.armor.getValue();
   }
}
