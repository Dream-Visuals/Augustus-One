package net.augustus.modules.misc;

import fr.augustusfabric.added.SimpleSoundInstanceStatics;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.audio.ClientSounds;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_75630531;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;

public class MurdererFinder extends Module implements TickListener, LoadWorldListener {
   private final BooleanValue acousticWarning = (BooleanValue)new BooleanValue(this, "AcousticWarning", true).markVisualOnly();
   private final DoubleValue volume;
   public final HashSet detectedMurderers;
   private boolean shouldPlayWarningSound;
   public static final ArrayList MURDERER_WEAPONS = new ArrayList<>(
      Arrays.asList(
         C_97448347.f_14704983,
         C_98888256.m_06629599(130),
         C_97448347.f_91762879,
         C_97448347.f_64529337,
         C_97448347.f_57116402,
         C_97448347.f_12565231,
         C_97448347.f_02380143,
         C_97448347.f_83523079,
         C_98888256.m_06629599(19),
         C_98888256.m_06629599(32),
         C_97448347.f_31311622,
         C_98888256.m_06629599(382),
         C_97448347.f_67164687,
         C_97448347.f_71919103,
         C_97448347.f_12347672,
         C_97448347.f_39154986,
         C_97448347.f_15806474,
         C_97448347.f_43727331,
         C_97448347.f_77207181,
         C_97448347.f_49457900,
         C_97448347.f_43488407,
         C_98888256.m_57542431("double_plant"),
         C_97448347.f_83032079,
         C_97448347.f_58910666,
         C_97448347.f_36134203,
         C_98888256.m_06629599(351),
         C_97448347.f_59923352,
         C_97448347.f_28944639,
         C_97448347.f_27794265,
         C_97448347.f_96054216,
         C_97448347.f_95632144,
         C_97448347.f_47519497,
         C_97448347.f_62555155,
         C_97448347.f_33353694,
         C_97448347.f_63956045,
         C_97448347.f_15965166,
         C_97448347.f_43951133,
         C_97448347.f_71420813
      )
   );

   public MurdererFinder() {
      super("MurdererFinder", "MörderFinder", new Color(252, 186, 3), Categorys.MISC);
      DoubleValue volumeSetting = new DoubleValue(this, "Volume", 93.0, 0.0, 100.0, 0);
      BooleanValue acousticWarning2 = this.acousticWarning;
      this.volume = (DoubleValue)volumeSetting.visibleWhen(() -> acousticWarning2.getValue()).markVisualOnly();
      this.detectedMurderers = new HashSet();
      this.shouldPlayWarningSound = true;
   }

   @Override
   public void onEnable() {
      this.detectedMurderers.clear();
      this.shouldPlayWarningSound = true;
   }

   @Override
   public void onDisable() {
      this.detectedMurderers.clear();
      this.shouldPlayWarningSound = true;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onTick() {
      for (C_42232651 entity : mc.f_26407825.f_97717459) {
         if (entity instanceof C_40996800) {
            C_40996800 player = (C_40996800)entity;
            if (player.m_68650840() != null
               && !this.detectedMurderers.contains(player.m_98997855())
               && player.m_68650840() != null
               && !this.detectedMurderers.contains(player.m_98997855())) {
               C_98888256 item = player.m_68650840().m_23235460();
               if (MURDERER_WEAPONS.contains(item) || item instanceof C_75630531) {
                  this.detectedMurderers.add(player.m_98997855());
               }
            }
         }
      }

      if (!this.detectedMurderers.isEmpty() && this.shouldPlayWarningSound && this.acousticWarning.getValue()) {
         mc.m_08508000().m_76360080(SimpleSoundInstanceStatics.createWithVolume(ClientSounds.AUGUSTUS_TEXTURE7, (float)(this.volume.getValue() / 100.0)));
      }

      this.shouldPlayWarningSound = this.detectedMurderers.isEmpty();
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.detectedMurderers.clear();
   }

   public boolean isMurderer(String str) {
      return this.isToggled() && this.detectedMurderers.contains(str);
   }
}
