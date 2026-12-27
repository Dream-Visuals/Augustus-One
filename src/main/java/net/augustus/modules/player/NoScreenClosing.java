package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.clickgui.ClickGuiScreen;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.NoScreenClosingScreenOption;
import net.minecraft.client.gui.screen.game.ChatScreen;
import net.minecraft.client.gui.screen.game.inventory.ChestScreen;
import net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen;
import net.minecraft.network.packet.s2c.play.CloseInventoryMenuS2CPacket;

public class NoScreenClosing extends Module implements PacketListener {
   private final MultiOptionSetting screensToNoClose = new MultiOptionSetting(this, "ScreensToNoClose", NoScreenClosingScreenOption.values());

   public NoScreenClosing() {
      super("NoScreenClosing", "KeinBildschirmSchließen", new Color(255, 153, 64), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (event.getPacket() instanceof CloseInventoryMenuS2CPacket
         && (
            mc.screen instanceof SurvivalInventoryScreen && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.INVENTORY)
               || mc.screen instanceof ClickGuiScreen && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.CLICK_GUI)
               || mc.screen instanceof ChestScreen && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.CHEST)
               || mc.screen instanceof ChatScreen && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.CHAT)
               || !(mc.screen instanceof SurvivalInventoryScreen)
                  && !(mc.screen instanceof ClickGuiScreen)
                  && !(mc.screen instanceof ChestScreen)
                  && !(mc.screen instanceof ChatScreen)
                  && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.OTHERS)
         )) {
         event.cancel();
      }
   }
}
