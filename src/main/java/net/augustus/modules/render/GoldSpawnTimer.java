package net.augustus.modules.render;

import fr.augustusfabric.compat.Ctors;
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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_97448347;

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
      if (mc.f_28396371.f_41909716 > 20) {
         C_95231345 header = mc.ingameGUI.m_27426891().getHeader();
         if (mc.ingameGUI != null && mc.ingameGUI.m_27426891() != null && mc.ingameGUI.m_27426891().getHeader() != null && !header.m_42269114().contains("BW")) {
            this.trackingActive = false;
         }
      }

      if (mc.m_10057689()) {
         this.trackingActive = false;
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if (this.trackingActive) {
         C_37925375.m_55305366();
         double value = this.scale.getValue();
         C_37925375.m_77345436(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0F);
         C_37925375.m_55521633(value, value, 1.0);
         C_43718703 sr2 = Ctors.new_Window(mc.f_31800787 * (1.0 / value), mc.f_74192110 * (1.0 / value), (int)value);
         int n = (int)((System.currentTimeMillis() - this.roundStartTimeMs) / 1000L);
         String str = 1 + (n >= 60 ? 29 - n % 30 : 59 - n % 60) + " sec";
         int n3 = 20 + mc.f_21497584.m_09235706(str) + 3;
         byte b = 15;
         int n4 = (int)((sr2.m_39119333() - n3) * (this.xCoord.getValue() / 100.0));
         int n5 = (int)((sr2.m_16103615() - b) * (this.yCoord.getValue() / 100.0));
         if (this.backGround.getValue()) {
            int colorInt = this.backgroundColor.getColorInt(0);
            BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderBackgroundPass(n4, n5, n3, b, colorInt, shaderRenderPass));
         }

         RenderUtil.renderItemIntoGuiElevated(new C_88708284(C_97448347.f_38743102), n4 + 2, n5, false);
         mc.f_21497584.m_72964882(str, n4 + 22, n5 + 4, -1);
         C_37925375.m_23590488();
      }

      RenderUtil.resetGlColorState();
   }

   private void sendGermanLanguageCommand() {
      if (mc.f_28396371 != null && mc.f_70816363 == null && mc.f_26407825 != null && !this.languageCommandSent && mc.f_28396371.f_41909716 > 20) {
         this.languageCommandSent = true;
         mc.f_28396371.m_83442988("/language german");
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_47185453) {
         C_47185453 packet2 = (C_47185453)packet;
         if (packet2.m_02570234() != null && packet2.m_02570234().m_42269114().contains("§r§aDie Runde beginnt!§r")) {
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
