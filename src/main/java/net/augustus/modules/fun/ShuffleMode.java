package net.augustus.modules.fun;

import fr.augustusfabric.added.PacketUtilsStatics;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map.Entry;
import net.augustus.ClientManagers;
import net.augustus.events.EventManager;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.misc.ClientSettings;
import net.augustus.settings.property.BooleanProperty;
import net.augustus.utils.animation.AnimationUtil;
import net.augustus.utils.audio.JavaFxAudioPlayer;

public class ShuffleMode extends Module implements TickListener {
   private final JavaFxAudioPlayer audioPlayer = new JavaFxAudioPlayer();
   public boolean activatedOnce = false;
   private final IdentityHashMap<Module, String> originalNames = new IdentityHashMap<>();

   public ShuffleMode() {
      super("ShuffleMode", "MischMode", new Color(102, 242, 207), Categorys.FUN);
      this.setLoadFromConfig(false);
   }

   @Override
   public void onEnable() {
      if (this.originalNames.isEmpty()) {
         for (Module module : ClientManagers.moduleManager.getModules()) {
            this.originalNames.put(module, module.getModuleName());
         }
      }

      EventManager.getEventBus().subscribe(40, this);
      this.activatedOnce = true;
   }

   @Override
   public void onDisable() {
      EventManager.getEventBus().unsubscribe(40, this);
      this.audioPlayer.stop();

      for (Entry<Module, String> e : this.originalNames.entrySet()) {
         e.getKey().setName(e.getValue());
      }

      this.originalNames.clear();
      ClientManagers.moduleManager.sortModules();
   }

   @Override
   public void updateEventSubscriptions() {
   }

   @Override
   public void toggle(boolean flag) {
      if (!this.activatedOnce) {
         super.toggle(flag);
      } else {
         String selectedValue = ClientManagers.moduleManager.arrayList.toggleAnimationMode.getSelectedValue();
         if ((Boolean)this.toggledProperty.getValue()) {
            BooleanProperty mt = this.toggledProperty;
            Boolean bool = false;
            mt.setValue(bool);
            if (mc.f_26407825 != null && ClientManagers.moduleManager.clientSettings.moduleToggleSound.getValue() && this.isToggleSoundEnabled()) {
               PacketUtilsStatics.runOnMainThread(() -> ClientSettings.playModuleDisableSound());
            }

            this.onDisable();
            if (!selectedValue.equals("None")) {
               this.toggleAnimation
                  .start((int)ClientManagers.moduleManager.arrayList.animationTime.getValue(), AnimationUtil.parseEasingType(selectedValue), 0, false);
            }
         } else {
            BooleanProperty mt2 = this.toggledProperty;
            Boolean bool3 = true;
            mt2.setValue(bool3);
            if (mc.f_26407825 != null && ClientManagers.moduleManager.clientSettings.moduleToggleSound.getValue() && this.isToggleSoundEnabled()) {
               PacketUtilsStatics.runOnMainThread(() -> ClientSettings.playModuleEnableSound());
            }

            this.onEnable();
            if (!selectedValue.equals("None")) {
               this.toggleAnimation
                  .start((int)ClientManagers.moduleManager.arrayList.animationTime.getValue(), AnimationUtil.parseEasingType(selectedValue), 1, false);
            }
         }
      }
   }

   @Override
   public void onTick() {
      if (!this.audioPlayer.isPlaying()) {
         try {
            String str = "sounds/shuffle.mp3";
            this.audioPlayer.playResource(str, true);
            this.audioPlayer.setCycleCount(10000);
         } catch (Exception e) {
         }
      }

      ArrayList list = new ArrayList();

      for (Module module : ClientManagers.moduleManager.getModules()) {
         list.add(module.getModuleName());
      }

      Collections.shuffle(list);
      int n = 0;

      for (Module module2 : ClientManagers.moduleManager.getModules()) {
         module2.setName((String)list.get(n));
         n++;
      }

      ClientManagers.moduleManager.sortModules();
   }
}
