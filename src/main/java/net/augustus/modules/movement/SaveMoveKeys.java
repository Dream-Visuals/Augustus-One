package net.augustus.modules.movement;

import java.awt.Color;
import java.util.HashMap;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.TuplePair;
import net.augustus.utils.input.KeyboardInputUtil;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_23708450;

public class SaveMoveKeys extends Module implements PacketListener {
   public final HashMap savedKeyStates = new HashMap();
   private int ticksSinceGuiClose = 0;
   private final RandomizedRangeSettings loadKeyDelay = new RandomizedRangeSettings(this, "LoadKeyDelay", 1.0, 3.0, 0.0, 5.0, 0).withoutNotInARow();

   public SaveMoveKeys() {
      super("SaveMoveKeys", "SchlüsselSpeicherung", new Color(235, 64, 52), Categorys.MOVEMENT);
   }

   @Override
   public void onEnable() {
      this.ticksSinceGuiClose = 0;
   }

   @Override
   public void onDisable() {
      this.savedKeyStates.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
   }

   public void saveKeyState(C_23708450 keyBinding) {
      if (this.isToggled()
         && (
            keyBinding.m_82538581().equals("key.forward")
               || keyBinding.m_82538581().equals("key.left")
               || keyBinding.m_82538581().equals("key.back")
               || keyBinding.m_82538581().equals("key.right")
               || keyBinding.m_82538581().equals("key.jump")
         )) {
         this.savedKeyStates.put(keyBinding, new TuplePair(keyBinding.getPressTime(), keyBinding.m_70603120()));
      }
   }

   public void restoreKeyStates() {
      if (this.isToggled() && this.ticksSinceGuiClose == this.loadKeyDelay.getLastIntValue() && mc.f_70816363 == null) {
         this.ticksSinceGuiClose = 10000;
         this.loadKeyDelay.nextValue();

         for (C_23708450 keyBinding : C_23708450.f_86625213) {
            TuplePair tuplePair = (TuplePair)this.savedKeyStates.get(keyBinding);
            if (tuplePair != null && KeyboardInputUtil.isKeyDown(keyBinding.m_31350030())) {
               keyBinding.setPressed((Boolean)tuplePair.getSecond());
               keyBinding.setPressTime((Integer)tuplePair.getFirst());
            }
         }
      }
   }

   public void incrementInGameTicks() {
      if (mc.f_70816363 == null) {
         this.ticksSinceGuiClose++;
      }
   }

   public void resetInGameTicks() {
      this.ticksSinceGuiClose = 0;
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (event.getPacket() instanceof C_04694721) {
         this.savedKeyStates.clear();
      }
   }
}
