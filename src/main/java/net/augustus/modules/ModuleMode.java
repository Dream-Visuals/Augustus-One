package net.augustus.modules;

import java.util.List;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.interfaces.MC;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.HitResult.Type;

public abstract class ModuleMode implements MC {
   public final AntiCheatPlayerData antiCheatPlayerData;
   private final String name;
   public boolean visibleInGui = false;

   public void onClearTarget() {
   }

   public boolean isPlayerMovingFasterThan(AntiCheatPlayerData antiCheatPlayerData2, double d) {
      return Math.abs(antiCheatPlayerData2.getTargetMoveDelta().x) > d || Math.abs(antiCheatPlayerData2.getTargetMoveDelta().z) > d;
   }

   public void onPacketEvent(EventPacket event) {
   }

   public String getName() {
      return this.name;
   }

   public abstract void onTick();

   public void onMoveInput(EventMoveInput event) {
   }

   public void onMoveUpdate() {
   }

   public boolean isAimingAtLivingEntity() {
      return mc.crosshairTarget != null && mc.crosshairTarget.type == Type.ENTITY && mc.crosshairTarget.entity instanceof LivingEntity;
   }

   public void sendAlert(String str) {
      ChatUtil.sendChat(this.name + ": " + str);
   }

   public boolean isMotionAboveThreshold(double d) {
      return Math.abs(mc.player.velocityX) > d || Math.abs(mc.player.velocityZ) > d;
   }

   public void onOutboundPacket(EventPacket event) {
   }

   public void resetState() {
   }

   public double averageDoubles(List list) {
      return list.stream().mapToDouble(obj -> ((Number)obj).doubleValue()).average().orElse(0.0);
   }

   public ModuleMode(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      this.name = str;
      this.antiCheatPlayerData = antiCheatPlayerData2;
   }

   public void onServerPacket(EventPacket event) {
   }

   public double averageNumbers(List list) {
      return list.stream().mapToDouble(obj -> ((Number)obj).doubleValue()).average().orElse(0.0);
   }

   public abstract void onClientPacket(Packet var1);

   public double averageValues(List list) {
      return list.stream().mapToDouble(obj -> ((Number)obj).doubleValue()).average().orElse(0.0);
   }

   public void onRender() {
   }
}
