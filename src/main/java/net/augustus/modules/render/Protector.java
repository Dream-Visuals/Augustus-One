package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.minecraft.client.network.PlayerInfo;

public class Protector extends Module {
   public BooleanValue time = new BooleanValue(this, "Time", true);
   public final StringValue nameGeneration = new StringValue(this, "NameGeneration", "List", new String[]{"List", "Esound", "Generated"});
   private int randomXOffset;
   private int randomZOffset;
   private int fakeMinute;
   private int fakeHour;

   public Protector() {
      super("Protector", "Versicherung", Color.yellow, Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      this.randomXOffset = DefaultRandomGenerator.instance.nextInt(-1000, 1000);
      this.randomZOffset = DefaultRandomGenerator.instance.nextInt(-1000, 1000);
      this.fakeMinute = DefaultRandomGenerator.instance.nextInt(10, 60);
      this.fakeHour = DefaultRandomGenerator.instance.nextInt(0, 11);
      if (mc.player != null) {
         for (PlayerInfo networkPlayerInfo : (Iterable<PlayerInfo>)(Iterable)mc.getNetworkHandler().getOnlinePlayers()) {
            networkPlayerInfo.waitingForTextures = false;
            networkPlayerInfo.registerTextures();
         }
      }
   }

   @Override
   public void onDisable() {
      if (mc.player != null) {
         for (PlayerInfo networkPlayerInfo : (Iterable<PlayerInfo>)(Iterable)mc.getNetworkHandler().getOnlinePlayers()) {
            networkPlayerInfo.waitingForTextures = false;
            networkPlayerInfo.registerTextures();
         }
      }
   }

   @Override
   public void updateEventSubscriptions() {
   }

   public int getRandomXOffset() {
      return this.randomXOffset;
   }

   public int getRandomZOffset() {
      return this.randomZOffset;
   }

   public int getFakeMinute() {
      return this.fakeMinute;
   }

   public int getFakeHour() {
      return this.fakeHour;
   }
}
