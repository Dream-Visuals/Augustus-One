package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.StringValue;
import net.minecraft.world.WorldSettings.GameMode;

public class FakeGamemode extends Module implements TickListener {
   private GameMode previousGameType = GameMode.SURVIVAL;
   private StringValue gamemode = (StringValue)new StringValue(this, "Gamemode", "Creative", new String[]{"Survival", "Creative", "Adventure", "Spectator"})
      .markVisualOnly();

   public FakeGamemode() {
      super("FakeGamemode", "UnechterSpielmodus", new Color(243, 245, 152), Categorys.MISC);
   }

   @Override
   public void onEnable() {
      if (mc.interactionManager != null) {
         this.previousGameType = mc.interactionManager.getGameMode();
      }
   }

   @Override
   public void onDisable() {
      mc.interactionManager.setGameMode(this.previousGameType);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      String selectedValue = this.gamemode.getSelectedValue();
      GameMode gameType;
      switch (selectedValue) {
         case "Survival":
            gameType = GameMode.SURVIVAL;
            break;
         case "Creative":
            gameType = GameMode.CREATIVE;
            break;
         case "Adventure":
            gameType = GameMode.ADVENTURE;
            break;
         case "Spectator":
            gameType = GameMode.SPECTATOR;
            break;
         default:
            gameType = mc.interactionManager.getGameMode();
      }

      mc.interactionManager.setGameMode(gameType);
   }
}
