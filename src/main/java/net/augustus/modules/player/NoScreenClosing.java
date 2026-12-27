package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.clickgui.ClickGuiScreen;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.NoScreenClosingScreenOption;
import net.minecraft.unmapped.C_43177000;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_85589673;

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
      if (event.getPacket() instanceof C_43177000
         && (
            mc.f_70816363 instanceof C_85589673 && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.INVENTORY)
               || mc.f_70816363 instanceof ClickGuiScreen && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.CLICK_GUI)
               || mc.f_70816363 instanceof C_80147496 && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.CHEST)
               || mc.f_70816363 instanceof C_63704535 && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.CHAT)
               || !(mc.f_70816363 instanceof C_85589673)
                  && !(mc.f_70816363 instanceof ClickGuiScreen)
                  && !(mc.f_70816363 instanceof C_80147496)
                  && !(mc.f_70816363 instanceof C_63704535)
                  && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.OTHERS)
         )) {
         event.cancel();
      }
   }
}
