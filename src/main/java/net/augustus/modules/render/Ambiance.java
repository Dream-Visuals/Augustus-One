package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.events.EventPacket;
import net.augustus.events.EventWorldColor;
import net.augustus.events.EventWorldTime;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.WorldColorListener;
import net.augustus.events.listeners.WorldTimeListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.minecraft.network.packet.s2c.play.WorldTimeS2CPacket;

public class Ambiance extends Module implements PacketListener, WorldColorListener, WorldTimeListener {
   public final DoubleValue time = new DoubleValue(this, "Time", 1900.0, 0.0, 24000.0, 0);
   public final DoubleValue timeSpeed = new DoubleValue(this, "TimeSpeed", 0.0, 0.0, 100.0, 1);
   public final DoubleValue rain = new DoubleValue(this, "Rain", 0.0, 0.0, 1.0, 2);
   public final BooleanValue snow = new BooleanValue(this, "Snow", false);
   public final DoubleValue thunder = new DoubleValue(this, "Thunder", 0.0, 0.0, 1.0, 2);
   public final BooleanValue customWorldColor = (BooleanValue)new BooleanValue(this, "CustomWorldColor", false)
      .withChangeListener(() -> this.warnIfFullBrightGammaActive());
   public final ColorSetting worldColor;
   public final BooleanValue customFogColor;
   public final ColorSetting fogColor;
   public final BooleanValue customFogDistance;
   public final DoubleValue fogDistance;
   public long elapsedTimeOffset;
   private float savedRainStrength;
   private float savedThunderStrength;

   public Ambiance() {
      super("Ambiance", "Ambiente", new Color(224, 93, 40), Categorys.RENDER);
      ColorSetting colorSetting = new ColorSetting(this, "WorldColor", Augustus.getInstance().getClientColor());
      BooleanValue customWorldColor2 = this.customWorldColor;
      BooleanValue booleanValue2 = customWorldColor2;
      this.worldColor = (ColorSetting)colorSetting.withVisibility(() -> booleanValue2.getValue());
      this.customFogColor = new BooleanValue(this, "CustomFogColor", false);
      ColorSetting colorSetting2 = new ColorSetting(this, "FogColor", Augustus.getInstance().getClientColor());
      customWorldColor2 = this.customFogColor;
      BooleanValue booleanValue3 = customWorldColor2;
      this.fogColor = (ColorSetting)colorSetting2.withVisibility(() -> booleanValue3.getValue());
      this.customFogDistance = new BooleanValue(this, "CustomFogDistance", false);
      DoubleValue fogDistanceSetting = new DoubleValue(this, "FogDistance", 192.0, 0.0, 1000.0, 0);
      customWorldColor2 = this.customFogDistance;
      BooleanValue booleanValue4 = customWorldColor2;
      this.fogDistance = fogDistanceSetting.visibleWhen(() -> booleanValue4.getValue());
      this.savedRainStrength = 0.0F;
      this.savedThunderStrength = 0.0F;
   }

   @Override
   public void onEnable() {
      this.elapsedTimeOffset = 0L;
      if (mc.world != null) {
         this.savedRainStrength = mc.world.getRain(1.0F);
         this.savedThunderStrength = mc.world.getThunder(1.0F);
      }
   }

   @Override
   public void onDisable() {
      this.elapsedTimeOffset = 0L;
      if (mc.world != null) {
         mc.world.setRain(this.savedRainStrength);
         mc.world.setThunder(this.savedThunderStrength);
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(44);
      this.toggleEventSubscription(45);
   }

   @Override
   public void onWorldColor(EventWorldColor event) {
      if (this.customWorldColor.getValue()) {
         this.worldColor.getColorInt(0);
         event.setRed(this.worldColor.getRed());
         event.setGreen(this.worldColor.getGreen());
         event.setBlue(this.worldColor.getBlue());
      }
   }

   @Override
   public void onFogColor(EventWorldColor event) {
      if (this.customFogColor.getValue()) {
         this.fogColor.getColorInt(0);
         event.setRed(this.fogColor.getRed());
         event.setGreen(this.fogColor.getGreen());
         event.setBlue(this.fogColor.getBlue());
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (event.getPacket() instanceof WorldTimeS2CPacket) {
         event.cancel();
      }
   }

   @Override
   public void onWorldTime(EventWorldTime event) {
      this.elapsedTimeOffset = this.timeSpeed.getValue() > 0.0 ? (long)(this.elapsedTimeOffset + this.timeSpeed.getValue()) : 0L;
      event.setWorldTime((long)(this.time.getValue() + this.elapsedTimeOffset));
      if (this.elapsedTimeOffset > 24000L) {
         this.elapsedTimeOffset = 0L;
      }
   }

   private void warnIfFullBrightGammaActive() {
      if (Augustus.getInstance().getModuleManager().fullBright.isToggled()
         && Augustus.getInstance().getModuleManager().fullBright.mode.getSelectedValue().equals("Gamma")
         && this.customWorldColor.getValue()) {
         this.sendChatMessage("Disable gamma mode in FullBright module");
      }
   }
}
