package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.EventPacket;
import net.augustus.events.EventRenderEntity;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderEntityListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.EmojifyRenderer;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;

public class Emojify extends Module implements PacketListener, AttackEntityListener, RenderEntityListener {
   public final StringValue modes = new StringValue(
      this, "Modes", "default1", new String[]{"default1", "default2", "default3", "angry", "pogchamp", "prettygood", "trashmeme"}
   );
   public final DoubleValue comboHits = new DoubleValue(this, "ComboHits", 2.0, 0.0, 5.0, 0);
   public final DoubleValue comboTime = new DoubleValue(this, "ComboTime", 2.0, 0.0, 5.0, 0);
   private final EmojifyRenderer renderer = new EmojifyRenderer();

   public Emojify() {
      super("Emojify", "Emojify", new Color(66, 135, 245), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      this.renderer.emojiRegistry.registerDefaultSprites();
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(1);
      this.toggleEventSubscription(31, 100);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof EntityEventS2CPacket) {
         EntityEventS2CPacket packet2 = (EntityEventS2CPacket)packet;
         if (packet2.getEvent() != 2) {
            return;
         }

         if (mc.world == null) {
            return;
         }

         Entity entity = packet2.getEntity(mc.world);
         if (entity == null) {
            return;
         }

         this.renderer.onEntityHurt(entity);
      }
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      this.renderer.onAttackEntity(event.getTarget());
   }

   @Override
   public void onRenderEntity(EventRenderEntity event) {
      LivingEntity entity = event.getEntity();
      if (entity instanceof PlayerEntity) {
         EmojifyRenderer renderer2 = this.renderer;
         PlayerEntity player = (PlayerEntity)entity;
         double x = event.getX();
         double z = event.getZ();
         renderer2.renderEmoji(player, x, event.getY(), z);
      }
   }
}
