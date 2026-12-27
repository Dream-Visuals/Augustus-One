package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import org.lwjgl.opengl.Display;

public class InvisMode extends Module {
   private BooleanValue disableCustomEscapeMenu = new BooleanValue(this, "Disable custom escape menu", true);
   private BooleanValue disableCustomMainMenu = new BooleanValue(this, "Disable custom main menu", false);

   public InvisMode() {
      super("InvisMode", "UnsichtbarModus", new Color(3, 252, 227), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      Display.setTitle("Minecraft 1.8.9");
      mc.setWindowIcon(true);
   }

   @Override
   public void onDisable() {
      Display.setTitle(Augustus.getInstance().getName() + " " + Augustus.getInstance().getVersion());
      mc.setWindowIcon(false);
   }

   @Override
   public void updateEventSubscriptions() {
   }

   public boolean shouldDisableCustomEscapeMenu() {
      return this.disableCustomEscapeMenu.getValue();
   }

   public boolean shouldDisableCustomMainMenu() {
      return this.disableCustomMainMenu.getValue();
   }
}
