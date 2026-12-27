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
import net.minecraft.client.options.KeyBinding;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;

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

   public void saveKeyState(KeyBinding keyBinding) {
      if (this.isToggled()
         && (
            keyBinding.getName().equals("key.forward")
               || keyBinding.getName().equals("key.left")
               || keyBinding.getName().equals("key.back")
               || keyBinding.getName().equals("key.right")
               || keyBinding.getName().equals("key.jump")
         )) {
         this.savedKeyStates.put(keyBinding, new TuplePair(keyBinding.getPressTime(), keyBinding.isPressed()));
      }
   }

   public void restoreKeyStates() {
      if (this.isToggled() && this.ticksSinceGuiClose == this.loadKeyDelay.getLastIntValue() && mc.screen == null) {
         this.ticksSinceGuiClose = 10000;
         this.loadKeyDelay.nextValue();

         for (KeyBinding keyBinding : (Iterable<KeyBinding>)(Iterable)KeyBinding.ALL) {
            TuplePair tuplePair = (TuplePair)this.savedKeyStates.get(keyBinding);
            if (tuplePair != null && KeyboardInputUtil.isKeyDown(keyBinding.getKeyCode())) {
               keyBinding.setPressed((Boolean)tuplePair.getSecond());
               keyBinding.setPressTime((Integer)tuplePair.getFirst());
            }
         }
      }
   }

   public void incrementInGameTicks() {
      if (mc.screen == null) {
         this.ticksSinceGuiClose++;
      }
   }

   public void resetInGameTicks() {
      this.ticksSinceGuiClose = 0;
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (event.getPacket() instanceof PlayerRespawnS2CPacket) {
         this.savedKeyStates.clear();
      }
   }
}
