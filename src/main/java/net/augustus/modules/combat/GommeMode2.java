package net.augustus.modules.combat;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_07273679;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_37565076;
import net.minecraft.unmapped.C_43232316;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_43232316.C_83211847;

public class GommeMode2 extends Module implements TickListener, MoveInputListener, MotionListener, RenderListener, PacketListener {
   private final TimeHelper activationDelayTimer = new TimeHelper();
   private final TimeHelper windowListenTimer = new TimeHelper();
   public StringValue mode = new StringValue(this, "Mode", "New", new String[]{"NewNew", "New", "Old"});
   public DoubleValue startDelay = new DoubleValue(this, "StartDelay", 2000.0, 0.0, 10000.0, 0);
   public BooleanValue sameStack = new BooleanValue(this, "SameStack", true);
   public BooleanValue noStopMove = new BooleanValue(this, "NoStopMove", true);
   public BooleanValue debugMessage = new BooleanValue(this, "DebugMessage", true);
   private boolean activated;
   private int lastHotbarSlot;
   private C_88708284 lastHeldItem;
   private C_34399650 lastWorld;
   private int pendingWindowId;

   public GommeMode2() {
      super("GommeMode", "GommeModus", Color.RED, Categorys.COMBAT);
   }

   @Override
   public void onEnable() {
      this.activated = false;
      this.lastWorld = null;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(18);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPreMotion(EventMotion event) {
      C_88708284 currentEquippedItem = mc.f_28396371.m_01577449();
      if (this.activated
         && (
            mc.f_28396371.f_29439708.f_13682807 != this.lastHotbarSlot
               || mc.f_28396371.m_12809585()
               || mc.f_26407825 != this.lastWorld
               || this.lastHeldItem != mc.f_28396371.m_01577449() && this.sameStack.getValue()
         )
         && currentEquippedItem != null
         && currentEquippedItem.m_23235460() instanceof C_64104387) {
         this.activated = false;
         this.activationDelayTimer.reset();
      }

      if (!this.mode.getSelectedValue().equals("NewNew")
         && currentEquippedItem != null
         && currentEquippedItem.m_23235460() instanceof C_64104387
         && !this.activated) {
         TimeHelper activationDelayTimer2 = this.activationDelayTimer;
         long l;
         if (this.startDelay.getValue() == 0.0) {
            l = 0L;
         } else {
            l = (long)(this.startDelay.getValue() + DefaultRandomGenerator.instance.nextLong(0L, 200L));
         }

         if (activationDelayTimer2.reached(l) && mc.isNotInGui()) {
            mc.f_17639899.m_85917970(mc.f_28396371, mc.f_26407825, currentEquippedItem);
            mc.f_28396371.m_66233697(null, 0);
            mc.f_28396371.m_83442988("/language");
            this.activated = true;
            this.windowListenTimer.reset();
            if (this.debugMessage.getValue()) {
               this.sendChatMessage("Gomme mode activated");
            }
         }
      }

      if (this.mode.getSelectedValue().equals("NewNew")
         && currentEquippedItem != null
         && currentEquippedItem.m_23235460() instanceof C_64104387
         && !this.activated) {
         TimeHelper activationDelayTimer3 = this.activationDelayTimer;
         long lx;
         if (this.startDelay.getValue() == 0.0) {
            lx = 0L;
         } else {
            lx = (long)(this.startDelay.getValue() + DefaultRandomGenerator.instance.nextLong(0L, 200L));
         }

         if (activationDelayTimer3.reached(lx) && mc.isNotInGui()) {
            mc.f_17639899.m_85917970(mc.f_28396371, mc.f_26407825, currentEquippedItem);
            mc.f_28396371.f_92520382.addToSendQueueUnchecked(new C_43232316(C_83211847.f_80764515));
            mc.m_52715402(new C_85589673(mc.f_28396371));
            mc.f_28396371.m_13107648();
            this.activated = true;
            this.windowListenTimer.reset();
            if (this.debugMessage.getValue()) {
               this.sendChatMessage("Gomme mode activated");
            }
         }
      }

      this.lastHeldItem = mc.f_28396371.m_01577449();
      this.lastHotbarSlot = mc.f_28396371.f_29439708.f_13682807;
      this.lastWorld = mc.f_26407825;
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (mc.isNotInGui() && this.noStopMove.getValue() && this.mode.getSelectedValue().equals("New")) {
         C_23708450.m_57566831(mc.f_58088711.f_15607202.m_31350030(), KeyboardInputUtil.isKeyDown(mc.f_58088711.f_15607202.m_31350030()));
         C_23708450.m_57566831(mc.f_58088711.f_46759128.m_31350030(), KeyboardInputUtil.isKeyDown(mc.f_58088711.f_46759128.m_31350030()));
         C_23708450.m_57566831(mc.f_58088711.f_25268871.m_31350030(), KeyboardInputUtil.isKeyDown(mc.f_58088711.f_25268871.m_31350030()));
         C_23708450.m_57566831(mc.f_58088711.f_20678369.m_31350030(), KeyboardInputUtil.isKeyDown(mc.f_58088711.f_20678369.m_31350030()));
         C_23708450.m_57566831(mc.f_58088711.f_89071996.m_31350030(), KeyboardInputUtil.isKeyDown(mc.f_58088711.f_89071996.m_31350030()));
         C_23708450.m_57566831(mc.f_58088711.f_94470987.m_31350030(), KeyboardInputUtil.isKeyDown(mc.f_58088711.f_94470987.m_31350030()));
         C_23708450.m_57566831(mc.f_58088711.f_50204069.m_31350030(), KeyboardInputUtil.isKeyDown(mc.f_58088711.f_50204069.m_31350030()));
         if (ClientManagers.moduleManager.sprint.isToggled()) {
            C_23708450.m_57566831(mc.f_58088711.f_50204069.m_31350030(), true);
         }
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.mode.getSelectedValue().equals("New") && mc.f_28396371.f_25936683.f_66294390 == this.pendingWindowId) {
         mc.m_52715402((C_85740840)null);
         mc.f_28396371.f_92520382.m_43500316(new C_07273679(mc.f_28396371.f_25936683.f_66294390));
         this.pendingWindowId = -1337;
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (mc.f_28396371.f_25936683.f_66294390 == this.pendingWindowId && this.mode.getSelectedValue().equals("New")) {
         mc.m_52715402((C_85740840)null);
         mc.f_28396371.f_92520382.m_43500316(new C_07273679(mc.f_28396371.f_25936683.f_66294390));
         this.pendingWindowId = -1337;
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_37565076 && !this.windowListenTimer.reached(5000L)) {
         C_37565076 packet2 = (C_37565076)packet;
         if (packet2.m_94737356() == 45) {
            this.pendingWindowId = packet2.m_82298704();
            if (this.mode.getSelectedValue().equals("Old")) {
               event.cancel();
               mc.f_28396371.f_92520382.m_43500316(new C_07273679(packet2.m_82298704()));
            }
         }
      }
   }
}
