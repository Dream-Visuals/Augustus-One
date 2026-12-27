package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.StringValue;
import net.minecraft.unmapped.C_06007608.C_36868821;

public class FakeGamemode extends Module implements TickListener {
   private C_36868821 previousGameType = C_36868821.f_41548459;
   private StringValue gamemode = (StringValue)new StringValue(this, "Gamemode", "Creative", new String[]{"Survival", "Creative", "Adventure", "Spectator"})
      .markVisualOnly();

   public FakeGamemode() {
      super("FakeGamemode", "UnechterSpielmodus", new Color(243, 245, 152), Categorys.MISC);
   }

   @Override
   public void onEnable() {
      if (mc.f_17639899 != null) {
         this.previousGameType = mc.f_17639899.m_01999747();
      }
   }

   @Override
   public void onDisable() {
      mc.f_17639899.m_37421800(this.previousGameType);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      String selectedValue = this.gamemode.getSelectedValue();
      C_36868821 gameType;
      switch (selectedValue) {
         case "Survival":
            gameType = C_36868821.f_41548459;
            break;
         case "Creative":
            gameType = C_36868821.f_11202516;
            break;
         case "Adventure":
            gameType = C_36868821.f_11460060;
            break;
         case "Spectator":
            gameType = C_36868821.f_72834269;
            break;
         default:
            gameType = mc.f_17639899.m_01999747();
      }

      mc.f_17639899.m_37421800(gameType);
   }
}
