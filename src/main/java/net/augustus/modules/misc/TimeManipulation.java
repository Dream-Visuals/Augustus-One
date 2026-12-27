package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventTimer;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TimerListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.input.MouseInputUtil;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.entity.living.player.RemoteClientPlayerEntity;
import net.minecraft.client.render.Window;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class TimeManipulation extends Module implements RenderListener, LoadWorldListener, TimerListener {
   private final TimeHelper idleChargeTimer = new TimeHelper();
   public final TimeHelper timerRangeCooldown = new TimeHelper();
   public final DoubleValue minTicksAvailable = new DoubleValue(this, "MinTicksAvailable", 0.0, -10.0, 10.0, 0);
   public final DoubleValue maxChargingTicks = new DoubleValue(this, "MaxChargingTicks", 8.0, 1.0, 100.0, 0);
   public final BooleanValue correct = new BooleanValue(this, "Correct", true);
   public final BooleanValue autoCharge = new BooleanValue(this, "AutoCharge", false);
   public final BooleanValue sneakCharge = new BooleanValue(this, "SneakCharge", true);
   public final BooleanValue updateEntityPositions = new BooleanValue(this, "UpdateEntityPositions", false);
   public final BooleanValue resetAtWorldChange = new BooleanValue(this, "ResetAtWorldChange", true);
   public final BooleanValue timerRangeBool = (BooleanValue)new BooleanValue(this, "TimerRangeBool", false).withDisplayName("TimerRange");
   public final SettingGroup timerRange;
   public final DoubleValue delay;
   public final DoubleValue timerTicksForward;
   public final DoubleValue tolerance;
   public final BooleanValue onlyOnGround;
   public final BooleanValue dynamic;
   public final BooleanValue onlyKillAura;
   public final BooleanValue clickCheck;
   public final BooleanValue forbiddenSneak;

   public TimeManipulation() {
      super("TimeManipulation", "ZeitManipulation", new Color(50, 168, 82), Categorys.MISC);
      SettingGroup timerRangeGroup = new SettingGroup(this, "TimerRange");
      BooleanValue timerRangeBool2 = this.timerRangeBool;
      this.timerRange = timerRangeGroup.visibleWhen(() -> timerRangeBool2.getValue());
      this.delay = new DoubleValue(this, "Delay", 0.0, 0.0, 20000.0, 0, this.timerRange);
      this.timerTicksForward = new DoubleValue(this, "TimerTicksForward", 3.0, 1.0, 10.0, 0, this.timerRange);
      this.tolerance = new DoubleValue(this, "Tolerance", 0.0, -1.0, 1.0, 2, this.timerRange);
      this.onlyOnGround = new BooleanValue(this, "OnlyOnGround", false, this.timerRange);
      this.dynamic = new BooleanValue(this, "Dynamic", true, this.timerRange);
      this.onlyKillAura = new BooleanValue(this, "OnlyKillAura", true, this.timerRange);
      this.clickCheck = new BooleanValue(this, "ClickCheck", false, this.timerRange);
      this.forbiddenSneak = new BooleanValue(this, "ForbiddenSneak", true, this.timerRange);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      mc.gameElapsedTicks = 0L;
      mc.realElapsedTicks = 0L;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(17);
      this.toggleEventSubscription(41);
   }

   @Override
   public void onTimerTick(EventTimer event) {
      if (this.timerRangeBool.getValue()
         && !BlockUtil.isScaffoldActiveAndValid()
         && mc.isNotInGui()
         && mc.world != null
         && mc.player != null
         && !ClientManagers.moduleManager.airStuck.isToggled()
         && (!ClientManagers.moduleManager.bugUp.buggingUp || !ClientManagers.moduleManager.bugUp.isToggled())
         && (!this.forbiddenSneak.getValue() || !mc.player.isSneaking())
         && (!this.clickCheck.getValue() || mc.options.attackKey.isPressed())
         && (!this.onlyOnGround.getValue() || mc.player.onGround)
         && this.timerRangeCooldown.reached((long)this.delay.getValue())
         && (
            ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
               || ClientManagers.moduleManager.aimBot.isToggled() && ClientManagers.moduleManager.aimBot.target != null
               || !this.onlyKillAura.getValue()
         )) {
         for (int i = (int)this.timerTicksForward.getValue(); i >= 1; i--) {
            for (Object obj : mc.world.entities) {
               if (obj instanceof LivingEntity) {
                  if (this.onlyKillAura.getValue()) {
                     obj = CombatTargetUtil.getActiveTargetOrDefault((LivingEntity)obj);
                  }

                  if (obj instanceof RemoteClientPlayerEntity) {
                     RemoteClientPlayerEntity entityOtherPlayerMP = (RemoteClientPlayerEntity)obj;
                     float f = entityOtherPlayerMP.width / 2.0F;
                     float height = entityOtherPlayerMP.height;
                     int n = entityOtherPlayerMP.lerpSteps;
                     double d = entityOtherPlayerMP.x + (entityOtherPlayerMP.lerpX - entityOtherPlayerMP.x) / Math.max(1, n);
                     double d2 = entityOtherPlayerMP.y + (entityOtherPlayerMP.lerpY - entityOtherPlayerMP.y) / Math.max(1, n);
                     double d3 = entityOtherPlayerMP.z + (entityOtherPlayerMP.lerpZ - entityOtherPlayerMP.z) / Math.max(1, n);
                     n--;

                     for (int j = 0; j < i; j++) {
                        d = entityOtherPlayerMP.x + (entityOtherPlayerMP.lerpX - entityOtherPlayerMP.x) / Math.max(1, n);
                        d2 = entityOtherPlayerMP.y + (entityOtherPlayerMP.lerpY - entityOtherPlayerMP.y) / Math.max(1, n);
                        d3 = entityOtherPlayerMP.z + (entityOtherPlayerMP.lerpZ - entityOtherPlayerMP.z) / Math.max(1, n);
                        n--;
                     }

                     float collisionBorderSize = ((Entity)obj).getPickRadius();
                     Box box = new Box(d - f, d2, d3 - f, d + f, d2 + height, d3 + f);
                     box = box.grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
                     double[] doubles = PlayerUtil.predictPlayerPosition(i, mc.player);
                     double d4 = mc.player.getServerPos().x + (doubles[0] - mc.player.getServerPos().x) / 3.0;
                     double d5 = mc.player.getServerPos().y + (doubles[1] - mc.player.getServerPos().y) / 3.0;
                     double d6 = mc.player.getServerPos().z + (doubles[2] - mc.player.getServerPos().z) / 3.0;
                     Vec3d vec = new Vec3d(doubles[3], doubles[4] + mc.player.getEyeHeight(), doubles[5]);
                     Vec3d vec2 = new Vec3d(
                        MathHelper.clamp(vec.x, box.minX, box.maxX), MathHelper.clamp(vec.y, box.minY, box.maxY), MathHelper.clamp(vec.z, box.minZ, box.maxZ)
                     );
                     Box box2 = entityOtherPlayerMP.getShape().grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
                     Vec3d positionEyes = mc.player.getEyePosition(1.0F);
                     Vec3d vec3 = new Vec3d(
                        MathHelper.clamp(positionEyes.x, box2.minX, box2.maxX),
                        MathHelper.clamp(positionEyes.y, box2.minY, box2.maxY),
                        MathHelper.clamp(positionEyes.z, box2.minZ, box2.maxZ)
                     );
                     Vec3d vec4 = new Vec3d(
                        entityOtherPlayerMP.lerpX, entityOtherPlayerMP.lerpY + entityOtherPlayerMP.getEyeHeight(), entityOtherPlayerMP.lerpZ
                     );
                     double d7 = ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
                        ? ClientManagers.moduleManager.killAura.currentRange
                        : (ClientManagers.moduleManager.range.isCombatRangeActive() ? ClientManagers.moduleManager.range.getCurrentRange() : 3.0);
                     Box box3 = new Box(d4 - f, d5, d6 - f, d4 + f, d5 + height, d6 + f).grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
                     Vec3d vec5 = new Vec3d(
                        MathHelper.clamp(vec4.x, box3.minX, box3.maxX),
                        MathHelper.clamp(vec4.y, box3.minY, box3.maxY),
                        MathHelper.clamp(vec4.z, box3.minZ, box3.maxZ)
                     );
                     if (vec.distanceTo(vec2) < d7 && vec4.distanceTo(vec5) > 3.0 - this.tolerance.getValue() && positionEyes.distanceTo(vec3) > 3.0) {
                        event.setExtraTicks(i);
                        if (ClientManagers.moduleManager.debug.isToggled() && ClientManagers.moduleManager.debug.timerRangeDebug.getValue()) {
                           ClientManagers.moduleManager.debug.outputDebugMessage("Timered:  " + vec4.distanceTo(vec5) + "  " + vec.distanceTo(vec2));
                        }

                        this.timerRangeCooldown.reset();
                        break;
                     }

                     if (!this.dynamic.getValue()
                        || this.onlyKillAura.getValue()
                           && (obj == ClientManagers.moduleManager.killAura.target || obj == ClientManagers.moduleManager.aimBot.target)) {
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   public boolean shouldChargeTick(int n) {
      boolean flag;
      if (mc.player != null && this.isChargeConditionMet()) {
         if (n < this.maxChargingTicks.getValue(true)) {
            flag = true;
         } else {
            flag = false;
         }
      } else {
         flag = false;
      }

      boolean flag3 = flag;
      if (mc.player != null && ClientManagers.moduleManager.debug.isToggled() && ClientManagers.moduleManager.debug.timeManipulation.getValue()) {
         String str = "TickBuffer: " + n;
         ClientManagers.moduleManager.debug.outputDebugMessage(str);
      }

      return flag3;
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      if (this.resetAtWorldChange.getValue()) {
         mc.gameElapsedTicks = 0L;
         mc.realElapsedTicks = 0L;
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      int n = (int)(mc.realElapsedTicks - mc.gameElapsedTicks);
      mc.textRenderer.draw("" + n, sr.getWidth() - mc.textRenderer.getWidth("" + n), sr.getHeight() - 30, -1);
      RenderUtil.resetGlColorState();
   }

   private boolean isChargeConditionMet() {
      boolean flag = this.sneakCharge.getValue() && KeyboardInputUtil.isKeyDown(mc.options.sneakKey.getKeyCode()) && mc.isNotInGui();
      if (this.autoCharge.getValue()) {
         if (mc.screen == null
            && mc.player != null
            && mc.world != null
            && !MoveUtil.hasHorizontalMotion()
            && mc.player.ticks > 20
            && !MouseInputUtil.isButtonDown(0)
            && !MouseInputUtil.isButtonDown(1)) {
            for (int i = 0; i < 223; i++) {
               if (KeyboardInputUtil.isKeyDown(i)) {
                  this.idleChargeTimer.reset();
                  break;
               }
            }

            if (this.idleChargeTimer.reached(100L)) {
               flag = true;
            }
         } else {
            this.idleChargeTimer.reset();
         }
      }

      return this.timerRangeBool.getValue() ? true : flag;
   }

   public void updateOtherEntities() {
      if (mc.world != null) {
         for (int i = 0; i < mc.world.entities.size(); i++) {
            Entity entity = (Entity)mc.world.entities.get(i);
            if (!(entity instanceof LocalClientPlayerEntity)) {
               mc.world.tickEntity(entity);
            }
         }
      }
   }

   @Override
   public void onTimerSpeed(EventTimer event) {
   }
}
