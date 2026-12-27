package net.augustus.modules;

import java.util.List;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_24654288.C_25850426;

public abstract class ModuleMode implements MC {
   public final AntiCheatPlayerData antiCheatPlayerData;
   private final String name;
   public boolean visibleInGui = false;

   public void onClearTarget() {
   }

   public boolean isPlayerMovingFasterThan(AntiCheatPlayerData antiCheatPlayerData2, double d) {
      return Math.abs(antiCheatPlayerData2.getTargetMoveDelta().f_96140729) > d || Math.abs(antiCheatPlayerData2.getTargetMoveDelta().f_88390642) > d;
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
      return mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796 && mc.f_81460813.f_38514196 instanceof C_74425583;
   }

   public void sendAlert(String str) {
      ChatUtil.sendChat(this.name + ": " + str);
   }

   public boolean isMotionAboveThreshold(double d) {
      return Math.abs(mc.f_28396371.f_24826402) > d || Math.abs(mc.f_28396371.f_21201587) > d;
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

   public abstract void onClientPacket(C_03562565 value);

   public double averageValues(List list) {
      return list.stream().mapToDouble(obj -> ((Number)obj).doubleValue()).average().orElse(0.0);
   }

   public void onRender() {
   }
}
