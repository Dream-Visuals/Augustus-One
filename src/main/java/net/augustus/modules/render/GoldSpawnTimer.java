package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.text.Text;

public class GoldSpawnTimer extends Module implements RenderListener, TickListener, PacketListener {
   private final DoubleValue xCoord = new DoubleValue(this, "X-Coord", 0.0, 0.0, 100.0, 2);
   private final DoubleValue yCoord = new DoubleValue(this, "Y-Coord", 0.0, 0.0, 100.0, 2);
   private final DoubleValue scale = new DoubleValue(this, "Scale", 2.0, 0.5, 4.0, 2);
   private final BooleanValue backGround = new BooleanValue(this, "BackGround", true);
   private final ColorSetting backgroundColor;
   public final BlurShadowSettings blurShadowSettings;
   private boolean languageCommandSent;
   private long roundStartTimeMs;
   private boolean trackingActive;

   public GoldSpawnTimer() {
      super("GoldSpawnTimer", "GoldEntstehungsUhr", new Color(140, 255, 190), Categorys.RENDER);
      ColorSetting colorSetting = new ColorSetting(this, "BackgroundColor", new Color(0, 0, 0, 150));
      BooleanValue backGround2 = this.backGround;
      this.backgroundColor = (ColorSetting)colorSetting.withVisibility(() -> backGround2.getValue());
      this.blurShadowSettings = new BlurShadowSettings(this).withCustomShadowColor(Color.black);
      this.languageCommandSent = false;
      this.roundStartTimeMs = 0L;
      this.trackingActive = false;
   }

   @Override
   public void onEnable() {
      this.languageCommandSent = false;
      this.trackingActive = false;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onTick() {
      this.sendGermanLanguageCommand();
      if (mc.player.ticks > 20) {
         Text header = mc.ingameGUI.getPlayerTabOverlay().getHeader();
         if (mc.ingameGUI != null
            && mc.ingameGUI.getPlayerTabOverlay() != null
            && mc.ingameGUI.getPlayerTabOverlay().getHeader() != null
            && !header.getFormattedString().contains("BW")) {
            this.trackingActive = false;
         }
      }

      if (mc.isSingleplayer()) {
         this.trackingActive = false;
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      if (this.trackingActive) {
         GlStateManager.pushMatrix();
         double value = this.scale.getValue();
         GlStateManager.scalef(1.0F / sr.getScale(), 1.0F / sr.getScale(), 1.0F);
         GlStateManager.scaled(value, value, 1.0);
         Window sr2 = new Window(mc.width * (1.0 / value), mc.height * (1.0 / value), (int)value);
         int n = (int)((System.currentTimeMillis() - this.roundStartTimeMs) / 1000L);
         String str = 1 + (n >= 60 ? 29 - n % 30 : 59 - n % 60) + " sec";
         int n3 = 20 + mc.textRenderer.getWidth(str) + 3;
         byte b = 15;
         int n4 = (int)((sr2.getWidth() - n3) * (this.xCoord.getValue() / 100.0));
         int n5 = (int)((sr2.getHeight() - b) * (this.yCoord.getValue() / 100.0));
         if (this.backGround.getValue()) {
            int colorInt = this.backgroundColor.getColorInt(0);
            BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderBackgroundPass(n4, n5, n3, b, colorInt, shaderRenderPass));
         }

         RenderUtil.renderItemIntoGuiElevated(new ItemStack(Items.GOLD_INGOT), n4 + 2, n5, false);
         mc.textRenderer.draw(str, n4 + 22, n5 + 4, -1);
         GlStateManager.popMatrix();
      }

      RenderUtil.resetGlColorState();
   }

   private void sendGermanLanguageCommand() {
      if (mc.player != null && mc.screen == null && mc.world != null && !this.languageCommandSent && mc.player.ticks > 20) {
         this.languageCommandSent = true;
         mc.player.sendChat("/language german");
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof ChatMessageS2CPacket) {
         ChatMessageS2CPacket packet2 = (ChatMessageS2CPacket)packet;
         if (packet2.getMessage() != null && packet2.getMessage().getFormattedString().contains("§r§aDie Runde beginnt!§r")) {
            this.sendChatMessage("Started gold spawn time tracking.");
            this.roundStartTimeMs = System.currentTimeMillis() + 500L;
            this.trackingActive = true;
         }
      }
   }

   private void renderBackgroundPass(int n, int n2, int n3, int n4, int n5, ShaderRenderPass shaderRenderPass) {
      if (shaderRenderPass == ShaderRenderPass.SHADOW) {
         RenderUtil.drawRect(n, n2, n + n3, n2 + n4, this.blurShadowSettings.resolveShadowColor(ColorUtil.withAlpha(n5, 255)));
      } else {
         RenderUtil.drawRect(n, n2, n + n3, n2 + n4, n5);
      }
   }
}
