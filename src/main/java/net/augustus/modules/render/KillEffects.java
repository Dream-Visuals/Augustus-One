package net.augustus.modules.render;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.TuplePair;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_74216765;
import net.minecraft.unmapped.C_74425583;

public class KillEffects extends Module implements LoadWorldListener, AttackEntityListener, TickListener {
   private final StringValue executionMode = new StringValue(this, "ExecutionMode", "RemovedEntity", new String[]{"RemovedEntity", "ZeroHealth"});
   private final BooleanValue flash = new BooleanValue(this, "Flash", true);
   private final BooleanValue dragonDeathSound = new BooleanValue(this, "Dragon Death Sound", true);
   private final BooleanValue fireSound = new BooleanValue(this, "Fire Sound", true);
   private C_74425583 lastAttackedEntity = null;
   private C_74425583 lastKilledEntity = null;
   private final TimeHelper timeHelper = new TimeHelper();
   private final Map<C_53395757, TuplePair> particleSettingsMap = new HashMap();

   public KillEffects() {
      super("KillEffects", "TötungsEffekte", new Color(168, 255, 176), Categorys.RENDER);

      for (C_53395757 enumParticleTypes : C_53395757.values()) {
         StringBuilder sb = new StringBuilder().append("Use ");
         String str = enumParticleTypes.name();
         BooleanValue booleanValue = new BooleanValue(this, sb.append(this.formatEnumName(str)).toString(), false);
         sb = new StringBuilder();
         String str2 = enumParticleTypes.name();
         DoubleValue doubleSetting = new DoubleValue(this, sb.append(this.formatEnumName(str2)).append(" Count ").toString(), 1.0, 1.0, 20.0, 0);
         DoubleValue doubleSetting2 = doubleSetting.visibleWhen(() -> booleanValue.getValue());
         this.particleSettingsMap.put(enumParticleTypes, new TuplePair(booleanValue, doubleSetting2));
      }
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.lastAttackedEntity = null;
      this.lastKilledEntity = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(1);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (event.getTarget() instanceof C_74425583) {
         this.lastAttackedEntity = (C_74425583)event.getTarget();
         this.timeHelper.reset();
      }
   }

   @Override
   public void onTick() {
      if (mc.f_28396371.getCurrentHealth() <= 0.0F) {
         this.lastAttackedEntity = null;
      }

      if (!this.timeHelper.reached(2000L)
         && this.lastAttackedEntity != null
         && this.lastAttackedEntity != this.lastKilledEntity
         && (
            !mc.f_26407825.f_97717459.contains(this.lastAttackedEntity) && this.executionMode.getSelectedValue().equals("RemovedEntity")
               || !this.lastAttackedEntity.m_48190713() && this.executionMode.getSelectedValue().equals("ZeroHealth")
         )) {
         if (this.flash.getValue()) {
            C_74216765 entityLightningBolt = new C_74216765(
               mc.f_26407825, this.lastAttackedEntity.f_78826675, this.lastAttackedEntity.f_31030949, this.lastAttackedEntity.f_97691941
            );
            mc.f_26407825.m_06673757(entityLightningBolt);
            mc.m_08508000()
               .m_76360080(
                  new C_70106630(
                     new C_22168528("ambient.weather.thunder"),
                     10000.0F,
                     0.8F + new Random().nextFloat() * 0.2F,
                     (float)this.lastAttackedEntity.f_78826675,
                     (float)this.lastAttackedEntity.f_31030949,
                     (float)this.lastAttackedEntity.f_97691941
                  )
               );
            mc.m_08508000()
               .m_76360080(
                  new C_70106630(
                     new C_22168528("random.explode"),
                     10000.0F,
                     0.5F + new Random().nextFloat() * 0.2F,
                     (float)this.lastAttackedEntity.f_78826675,
                     (float)this.lastAttackedEntity.f_31030949,
                     (float)this.lastAttackedEntity.f_97691941
                  )
               );
         }

         if (this.dragonDeathSound.getValue()) {
            mc.f_26407825
               .m_30503839(1018, new C_32594356(this.lastAttackedEntity.f_78826675, this.lastAttackedEntity.f_31030949, this.lastAttackedEntity.f_97691941), 0);
         }

         if (this.fireSound.getValue()) {
            mc.m_08508000()
               .m_76360080(
                  new C_70106630(
                     new C_22168528("item.fireCharge.use"),
                     10000.0F,
                     0.5F + new Random().nextFloat() * 0.2F,
                     (float)this.lastAttackedEntity.f_78826675,
                     (float)this.lastAttackedEntity.f_31030949,
                     (float)this.lastAttackedEntity.f_97691941
                  )
               );
         }

         for (Entry entry : this.particleSettingsMap.entrySet()) {
            if (((BooleanValue)((TuplePair)entry.getValue()).getFirst()).getValue()) {
               try {
                  for (int i = 0; i < ((DoubleValue)((TuplePair)entry.getValue()).getSecond()).getValue(); i++) {
                     mc.f_49464910.m_71848545(this.lastAttackedEntity, (C_53395757)entry.getKey());
                  }
               } catch (Exception e) {
               }
            }
         }

         this.lastKilledEntity = this.lastAttackedEntity;
         this.lastAttackedEntity = null;
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.lastKilledEntity = null;
      this.lastAttackedEntity = null;
   }

   private String formatEnumName(String str) {
      str = str.replace("_", " ");
      StringBuilder sb = new StringBuilder();
      char[] chars = str.toCharArray();

      for (int i = 0; i < chars.length; i++) {
         char ch = chars[i];
         if (i != 0 && chars[i - 1] != ' ') {
            sb.append(String.valueOf(ch).toLowerCase());
         } else {
            sb.append(ch);
         }
      }

      return sb.toString();
   }
}
