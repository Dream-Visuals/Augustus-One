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
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;

public class KillEffects extends Module implements LoadWorldListener, AttackEntityListener, TickListener {
   private final StringValue executionMode = new StringValue(this, "ExecutionMode", "RemovedEntity", new String[]{"RemovedEntity", "ZeroHealth"});
   private final BooleanValue flash = new BooleanValue(this, "Flash", true);
   private final BooleanValue dragonDeathSound = new BooleanValue(this, "Dragon Death Sound", true);
   private final BooleanValue fireSound = new BooleanValue(this, "Fire Sound", true);
   private LivingEntity lastAttackedEntity = null;
   private LivingEntity lastKilledEntity = null;
   private final TimeHelper timeHelper = new TimeHelper();
   private final Map particleSettingsMap = new HashMap();

   public KillEffects() {
      super("KillEffects", "TötungsEffekte", new Color(168, 255, 176), Categorys.RENDER);

      for (ParticleType enumParticleTypes : ParticleType.values()) {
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
      if (event.getTarget() instanceof LivingEntity) {
         this.lastAttackedEntity = (LivingEntity)event.getTarget();
         this.timeHelper.reset();
      }
   }

   @Override
   public void onTick() {
      if (mc.player.getCurrentHealth() <= 0.0F) {
         this.lastAttackedEntity = null;
      }

      if (!this.timeHelper.reached(2000L)
         && this.lastAttackedEntity != null
         && this.lastAttackedEntity != this.lastKilledEntity
         && (
            !mc.world.entities.contains(this.lastAttackedEntity) && this.executionMode.getSelectedValue().equals("RemovedEntity")
               || !this.lastAttackedEntity.isAlive() && this.executionMode.getSelectedValue().equals("ZeroHealth")
         )) {
         if (this.flash.getValue()) {
            LightningBoltEntity entityLightningBolt = new LightningBoltEntity(
               mc.world, this.lastAttackedEntity.x, this.lastAttackedEntity.y, this.lastAttackedEntity.z
            );
            mc.world.addGlobalEntity(entityLightningBolt);
            mc.getSoundManager()
               .play(
                  new SimpleSoundInstance(
                     new Identifier("ambient.weather.thunder"),
                     10000.0F,
                     0.8F + new Random().nextFloat() * 0.2F,
                     (float)this.lastAttackedEntity.x,
                     (float)this.lastAttackedEntity.y,
                     (float)this.lastAttackedEntity.z
                  )
               );
            mc.getSoundManager()
               .play(
                  new SimpleSoundInstance(
                     new Identifier("random.explode"),
                     10000.0F,
                     0.5F + new Random().nextFloat() * 0.2F,
                     (float)this.lastAttackedEntity.x,
                     (float)this.lastAttackedEntity.y,
                     (float)this.lastAttackedEntity.z
                  )
               );
         }

         if (this.dragonDeathSound.getValue()) {
            mc.world.doGlobalEvent(1018, new BlockPos(this.lastAttackedEntity.x, this.lastAttackedEntity.y, this.lastAttackedEntity.z), 0);
         }

         if (this.fireSound.getValue()) {
            mc.getSoundManager()
               .play(
                  new SimpleSoundInstance(
                     new Identifier("item.fireCharge.use"),
                     10000.0F,
                     0.5F + new Random().nextFloat() * 0.2F,
                     (float)this.lastAttackedEntity.x,
                     (float)this.lastAttackedEntity.y,
                     (float)this.lastAttackedEntity.z
                  )
               );
         }

         for (Entry entry : (Iterable<Entry>)(Iterable)this.particleSettingsMap.entrySet()) {
            if (((BooleanValue)((TuplePair)entry.getValue()).getFirst()).getValue()) {
               try {
                  for (int i = 0; i < ((DoubleValue)((TuplePair)entry.getValue()).getSecond()).getValue(); i++) {
                     mc.particleManager.addEmitter(this.lastAttackedEntity, (ParticleType)entry.getKey());
                  }
               } catch (Exception var4) {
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
