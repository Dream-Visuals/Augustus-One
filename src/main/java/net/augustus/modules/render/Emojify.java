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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_11134548;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;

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
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_11134548) {
         C_11134548 packet2 = (C_11134548)packet;
         if (packet2.m_59227312() != 2) {
            return;
         }

         if (mc.f_26407825 == null) {
            return;
         }

         C_42232651 entity = packet2.m_16748207(mc.f_26407825);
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
      C_74425583 entity = event.getEntity();
      if (entity instanceof C_40996800) {
         EmojifyRenderer renderer2 = this.renderer;
         C_40996800 player = (C_40996800)entity;
         double x = event.getX();
         double z = event.getZ();
         renderer2.renderEmoji(player, x, event.getY(), z);
      }
   }
}
