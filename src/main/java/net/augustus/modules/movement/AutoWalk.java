package net.augustus.modules.movement;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.concurrent.ThreadLocalRandom;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventSprint;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.SprintListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.RotationModule;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.StringValue;
import net.augustus.settings.options.AutoWalkTargetOption;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.pathfinding.AStarPathFinder;
import net.augustus.utils.pathfinding.PathBlockPos;
import net.augustus.utils.pathfinding.PathNode;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.unmapped.C_12192847;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_22534799;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_28253310;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_30578826;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56670058;
import net.minecraft.unmapped.C_56964626;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82146372;
import net.minecraft.unmapped.C_93816630;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;
import org.lwjgl.opengl.GL11;

public class AutoWalk extends RotationModule implements TickListener, SprintListener, MoveInputListener, RenderListener, LoadWorldListener {
   public final BooleanValue pathFinding = new BooleanValue(this, "PathFinding", false);
   public final BooleanValue debugLine;
   public final DoubleValue distance;
   public final DoubleValue maxSearchTime;
   public final DoubleValue updateTicks;
   public final BooleanValue smooth;
   public final BooleanValue keepRotation;
   public final StringValue movementmode;
   public final DoubleValue rotationUpdateTicks;
   private final MultiOptionSetting targets;
   public final BooleanValue onlyWithKillAuraTarget;
   public final DoubleValue noWalkDistanceToTarget;
   public final BooleanValue jump;
   public final BooleanValue stopWhileEating;
   public final BooleanValue stopWhileSlowness;
   public final BooleanValue stopWhileJumpBoost;
   public final BooleanValue adStafeOnHit;
   public final RandomizedRangeSettings adStafeTime;
   public final DoubleValue delayAfterRespawn;
   private final TimeHelper adStrafeTimer;
   private final HashSet pathNodeKeys;
   private final RotationUtil rotationUtil;
   private ArrayList<PathNode> pathNodes;
   private final TimeHelper respawnDelayTimer;
   private int pathStepIndex;
   private boolean strafeRight;
   private String lastPlayerPosKey;
   private int[] silentMoveKeys;
   public float silentMoveYaw;
   public long lastSilentMoveTime;
   public long lastSilentRotationUpdateTime;
   public boolean shouldJumpForWaypoint;
   public boolean facingWaypoint;
   public Rotation silentRotation;
   public long lastPathComputeTime;
   public Rotation keptRotation;
   public long lastRotationApplyTime;

   public AutoWalk() {
      super("AutoWalk", "AutoLaufen", Color.red, Categorys.MOVEMENT);
      BooleanValue booleanValue = new BooleanValue(this, "DebugLine", true);
      BooleanValue pathFinding2 = this.pathFinding;
      BooleanValue booleanValue2 = pathFinding2;
      this.debugLine = (BooleanValue)booleanValue.withVisibility(() -> booleanValue2.getValue());
      DoubleValue distanceSetting = new DoubleValue(this, "Distance", 50.0, 3.0, 50.0, 1);
      pathFinding2 = this.pathFinding;
      BooleanValue booleanValue3 = pathFinding2;
      this.distance = distanceSetting.visibleWhen(() -> booleanValue3.getValue());
      DoubleValue maxSearchTimeSetting = new DoubleValue(this, "MaxSearchTime", 50.0, 10.0, 1000.0, 0);
      pathFinding2 = this.pathFinding;
      BooleanValue booleanValue4 = pathFinding2;
      this.maxSearchTime = maxSearchTimeSetting.visibleWhen(() -> booleanValue4.getValue());
      DoubleValue updateTicksSetting = new DoubleValue(this, "UpdateTicks", 1.0, 1.0, 10.0, 0);
      pathFinding2 = this.pathFinding;
      BooleanValue booleanValue5 = pathFinding2;
      this.updateTicks = updateTicksSetting.visibleWhen(() -> booleanValue5.getValue());
      BooleanValue booleanValue6 = new BooleanValue(this, "Smooth", true);
      pathFinding2 = this.pathFinding;
      BooleanValue booleanValue7 = pathFinding2;
      this.smooth = (BooleanValue)booleanValue6.withVisibility(() -> booleanValue7.getValue());
      BooleanValue booleanValue8 = new BooleanValue(this, "KeepRotation", true);
      pathFinding2 = this.pathFinding;
      BooleanValue booleanValue9 = pathFinding2;
      this.keepRotation = (BooleanValue)booleanValue8.withVisibility(() -> booleanValue9.getValue());
      StringValue setting = new StringValue(this, "Movementmode", "Rotation", new String[]{"Rotation", "Silent"});
      pathFinding2 = this.pathFinding;
      BooleanValue booleanValue10 = pathFinding2;
      this.movementmode = (StringValue)setting.withVisibility(() -> booleanValue10.getValue());
      this.rotationUpdateTicks = new DoubleValue(this, "RotationUpdateTicks", 0.0, 0.0, 10.0, 0).visibleWhen(() -> this.isRotationUpdateTicksVisible());
      MultiOptionSetting multiOptionSetting = new MultiOptionSetting(this, "Targets", AutoWalkTargetOption.values());
      final BooleanValue pathFinding3 = this.pathFinding;
      this.targets = multiOptionSetting.visibleWhen(() -> pathFinding3.getValue());
      this.onlyWithKillAuraTarget = new BooleanValue(this, "OnlyWithKillAuraTarget", true);
      this.noWalkDistanceToTarget = new DoubleValue(this, "NoWalkDistanceToTarget", 1.0, 0.0, 6.0, 2);
      this.jump = new BooleanValue(this, "Jump", true);
      this.stopWhileEating = new BooleanValue(this, "StopWhileEating", true);
      this.stopWhileSlowness = new BooleanValue(this, "StopWhileSlowness", false);
      this.stopWhileJumpBoost = new BooleanValue(this, "StopWhileJumpBoost", false);
      this.adStafeOnHit = (BooleanValue)new BooleanValue(this, "AdStafeOnHit", true).withDisplayName("AdStrafeOnHit");
      RandomizedRangeSettings randomizedRangeSettings2 = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "AdStafeTime", 200.0, 200.0, 0.0, 1000.0, 0)
         .withDisplayNamePrefix("AdStrafeTime");
      final BooleanValue adStafeOnHit2 = this.adStafeOnHit;
      this.adStafeTime = (RandomizedRangeSettings)randomizedRangeSettings2.withVisibility(() -> adStafeOnHit2.getValue());
      this.delayAfterRespawn = new DoubleValue(this, "DelayAfterRespawn", 0.0, 2000.0, 10000.0, 0);
      this.adStrafeTimer = new TimeHelper();
      this.pathNodeKeys = new HashSet();
      this.rotationUtil = new RotationUtil();
      this.pathNodes = new ArrayList();
      this.respawnDelayTimer = new TimeHelper();
      this.strafeRight = false;
      this.lastPlayerPosKey = "";
      this.rotating = true;
      String str3 = "None";
      this.silentMoveFix.setSelectedValue(str3);
   }

   @Override
   public void onEnable() {
      super.onEnable();
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(40, 1);
      this.toggleEventSubscription(36);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onEarlyTick() {
      this.rotating = true;
      String str = "None";
      this.silentMoveFix.setSelectedValue(str);

      try {
         if (Augustus.getInstance().getModuleManager().freeCam.isToggled() || !this.hasRespawnDelayElapsed()) {
            return;
         }

         if (mc.isNotInGui() && this.pathFinding.getValue()) {
            if (this.keepRotation.getValue() && this.keptRotation != null && System.currentTimeMillis() - this.lastRotationApplyTime < 10000L) {
               ClientManagers.rotationController.requestRotation(this.keptRotation.toArray(), 99, this);
            }

            C_74425583 entity = (C_74425583)this.findClosestTarget();
            C_94584382 vec = this.rotationUtil
               .selectEntityAimPoint(
                  entity,
                  ClientManagers.moduleManager.killAura.rotationMode.getSelectedValue(),
                  (int)ClientManagers.moduleManager.killAura.hitBoxPercentageVertical.getValue(),
                  (int)ClientManagers.moduleManager.killAura.hitBoxPercentageHorizontal.getValue(),
                  (int)ClientManagers.moduleManager.killAura.hitBoxPercentageVertical1.getValue(),
                  (int)ClientManagers.moduleManager.killAura.hitBoxPercentageHorizontal1.getValue(),
                  ClientManagers.rotationController.getPreviousRotation()
               );
            if (entity != null
               && (
                  !ClientManagers.moduleManager.killAura.isToggled()
                     || ClientManagers.moduleManager.killAura.target == null
                     || mc.f_28396371.getDistanceToEntityBox(entity) > 3.5
                     || !mc.f_28396371.canEntityBeSeen(vec.f_96140729, vec.f_95060918, vec.f_88390642)
               )) {
               C_94584382 interpolatedPos = mc.f_28396371.getInterpolatedPos(1.0F);
               C_94584382 interpolatedPos2 = entity.getInterpolatedPos(1.0F);
               PathBlockPos pathBlockPos = new PathBlockPos(
                  (int)Math.floor(interpolatedPos.f_96140729), (int)Math.floor(interpolatedPos.f_95060918), (int)Math.floor(interpolatedPos.f_88390642)
               );
               PathBlockPos pathBlockPos2 = new PathBlockPos(
                  (int)Math.floor(interpolatedPos2.f_96140729), (int)Math.floor(interpolatedPos2.f_95060918), (int)Math.floor(interpolatedPos2.f_88390642)
               );
               String str3 = pathBlockPos.toKeyString();
               if ((!this.lastPlayerPosKey.equals(str3) || System.currentTimeMillis() - this.lastPathComputeTime < 1000L)
                  && pathBlockPos.distanceTo(pathBlockPos2) < 500.0) {
                  this.lastPlayerPosKey = str3;
                  if (mc.f_28396371.f_41909716 % (int)this.updateTicks.getValue() == 0) {
                     this.computePath(pathBlockPos, pathBlockPos2);
                     this.lastPathComputeTime = System.currentTimeMillis();
                  } else {
                     System.out.println(str3 + " " + this.pathNodeKeys.contains(str3) + " (nodes=" + this.pathNodeKeys.size() + ")");
                     if (this.pathNodeKeys.contains(str3)) {
                        this.pathStepIndex++;
                        if (this.pathNodes.size() <= this.pathStepIndex) {
                           this.pathStepIndex = this.pathNodes.size() - 1;
                        }
                     } else {
                        this.computePath(pathBlockPos, pathBlockPos2);
                        this.lastPathComputeTime = System.currentTimeMillis();
                     }
                  }
               }

               if (this.pathNodes != null && !this.pathNodes.isEmpty() && this.pathNodes.size() > 1) {
                  byte b2 = 1;
                  if (mc.f_28396371.f_35148123 > 0.0) {
                     b2 = 2;
                  }

                  PathNode pathNode = (PathNode)this.pathNodes.get(this.pathNodes.size() - this.pathStepIndex - b2 - 1);
                  if (this.isSlowOrThinBlock(mc.f_26407825.getBlockState2(pathNode.getPos().x, pathNode.getPos().y, pathNode.getPos().z).m_41958956())) {
                     b2 = 2;
                     pathNode = (PathNode)this.pathNodes.get(this.pathNodes.size() - this.pathStepIndex - b2 - 1);
                  }

                  if (pathNode.getPos().y > mc.f_28396371.f_31030949) {
                     b2 = 3;
                     pathNode = (PathNode)this.pathNodes.get(this.pathNodes.size() - this.pathStepIndex - b2 - 1);
                  }

                  C_94584382 vec2 = pathNode.getPos().toVec3();
                  if (pathNode.getPos().y > mc.f_28396371.f_31030949) {
                     int n5 = C_45510667.m_80489169(mc.f_28396371.f_78826675);
                     int n6 = C_45510667.m_80489169(mc.f_28396371.f_31030949);
                     int n7 = C_45510667.m_80489169(mc.f_28396371.f_97691941);
                     C_32594356 pos2 = new C_32594356(n5, n6, n7);
                     C_15815210 blockState = mc.f_26407825.m_77852500(pos2);
                     if (blockState.m_41958956() instanceof C_22534799) {
                        C_93816630 directionVec = ((C_28786548)blockState.m_55588988(C_22534799.f_29282944)).m_12506097().m_50026159();
                        vec2 = new C_94584382(pos2.m_77833549(directionVec));
                     } else if (this.smooth.getValue()) {
                        for (int i = this.pathNodes.size() - this.pathStepIndex - b2 - 1; i > 0; i--) {
                           C_94584382 vec3 = ((PathNode)this.pathNodes.get(i)).getPos().toVec3();
                           Rotation rotation2 = this.calculateRotationToPos(
                              vec3.f_96140729 + 0.5, vec3.f_95060918 + mc.f_28396371.m_75246573(), vec3.f_88390642 + 0.5
                           );
                           C_24654288 hit = mc.f_28396371
                              .rayTraceCustom(
                                 mc.f_28396371.m_65039111(vec3.f_96140729 + 0.5, interpolatedPos.f_95060918, vec3.f_88390642 + 0.5) + 0.2,
                                 1.0F,
                                 rotation2.yaw,
                                 rotation2.pitch
                              );
                           C_24654288 hit2 = mc.f_28396371
                              .rayTraceFromPosition(
                                 new C_94584382(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 0.1, mc.f_28396371.f_97691941),
                                 mc.f_28396371.m_65039111(vec3.f_96140729 + 0.5, interpolatedPos.f_95060918, vec3.f_88390642 + 0.5) + 0.2,
                                 1.0F,
                                 rotation2.yaw,
                                 rotation2.pitch
                              );
                           if (hit != null && hit.f_92820457 == C_25850426.f_13890456 || hit2 != null && hit2.f_92820457 == C_25850426.f_13890456) {
                              break;
                           }

                           vec2 = vec3;
                        }
                     }
                  } else if (this.smooth.getValue()) {
                     for (int j = this.pathNodes.size() - this.pathStepIndex - b2 - 1; j > 0; j--) {
                        C_94584382 vec4 = ((PathNode)this.pathNodes.get(j)).getPos().toVec3();
                        Rotation rotation3 = this.calculateRotationToPos(
                           vec4.f_96140729 + 0.5, vec4.f_95060918 + mc.f_28396371.m_75246573(), vec4.f_88390642 + 0.5
                        );
                        C_24654288 hit3 = mc.f_28396371
                           .rayTraceCustom(
                              mc.f_28396371.m_65039111(vec4.f_96140729 + 0.5, interpolatedPos.f_95060918, vec4.f_88390642 + 0.5) + 0.2,
                              1.0F,
                              rotation3.yaw,
                              rotation3.pitch
                           );
                        C_24654288 hit4 = mc.f_28396371
                           .rayTraceFromPosition(
                              new C_94584382(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 0.1, mc.f_28396371.f_97691941),
                              mc.f_28396371.m_65039111(vec4.f_96140729 + 0.5, interpolatedPos.f_95060918, vec4.f_88390642 + 0.5) + 0.2,
                              1.0F,
                              rotation3.yaw,
                              rotation3.pitch
                           );
                        if (hit3 != null && hit3.f_92820457 == C_25850426.f_13890456 || hit4 != null && hit4.f_92820457 == C_25850426.f_13890456) {
                           break;
                        }

                        vec2 = vec4;
                     }
                  }

                  if (this.movementmode.getSelectedValue().equalsIgnoreCase("rotation")) {
                     double d11 = vec2.f_96140729 + 0.5 - mc.f_28396371.f_78826675;
                     Rotation rotation4 = this.applyRotation(
                        (float)(C_45510667.m_25598974(vec2.f_88390642 + 0.5 - mc.f_28396371.f_97691941, d11) * 180.0 / Math.PI - 90.0),
                        (float)ThreadLocalRandom.current().nextDouble(-1.0, 1.0)
                     );
                     ClientManagers.rotationController.requestRotation(rotation4.toArray(), -10000, this);
                     this.lastRotationApplyTime = System.currentTimeMillis();
                     this.keptRotation = rotation4;
                  } else {
                     if (this.rotationUpdateTicks.getValue() > 0.0 && mc.f_28396371.f_41909716 % this.rotationUpdateTicks.getValue() == 0.0) {
                        double d13 = vec2.f_96140729 + 0.5 - mc.f_28396371.f_78826675;
                        this.silentRotation = this.applyRotation(
                           (float)(C_45510667.m_25598974(vec2.f_88390642 + 0.5 - mc.f_28396371.f_97691941, d13) * 180.0 / Math.PI - 90.0),
                           (float)ThreadLocalRandom.current().nextDouble(-1.0, 1.0)
                        );
                        this.lastSilentRotationUpdateTime = System.currentTimeMillis();
                     }

                     if (this.silentRotation != null
                        && System.currentTimeMillis() - this.lastSilentMoveTime < 100L
                        && System.currentTimeMillis() - this.lastSilentRotationUpdateTime < this.rotationUpdateTicks.getValue() * 50.0) {
                        ClientManagers.rotationController.requestRotation(this.silentRotation.toArray(), -10000, this);
                        this.lastRotationApplyTime = System.currentTimeMillis();
                        this.keptRotation = this.silentRotation;
                     }

                     double d15 = vec2.f_96140729 + 0.5 - mc.f_28396371.f_78826675;
                     float f5 = (float)(C_45510667.m_25598974(vec2.f_88390642 + 0.5 - mc.f_28396371.f_97691941, d15) * 180.0 / Math.PI - 90.0);
                     this.silentMoveKeys = computeMoveKeysForYaw(ClientManagers.rotationController.getCurrentRotation().yaw, f5);
                     this.lastSilentMoveTime = System.currentTimeMillis();
                     this.shouldJumpForWaypoint = vec2.f_95060918 > mc.f_28396371.f_31030949;
                     this.facingWaypoint = shortestAngleDiff(
                           C_45510667.m_83449261(ClientManagers.rotationController.getCurrentRotation().yaw) + 180.0F, C_45510667.m_83449261(f5) + 180.0F
                        )
                        <= 45.0F;
                  }
               }
            }
         }
      } catch (Exception e) {
      }
   }

   private boolean isSlowOrThinBlock(C_81592558 block) {
      return block == C_53524147.f_45012908 || block instanceof C_82146372 || block == C_53524147.f_47633165;
   }

   public static float shortestAngleDiff(float f, float f2) {
      float f3 = Math.abs(f - f2);
      return Math.min(f3, 360.0F - f3);
   }

   public static int[] computeMoveKeysForYaw(float f, float f2) {
      double[] doubles = calculateMotionVector(f2, 0.0F, 1.0F);
      int[] ints = new int[]{0, 0};
      double d = -1.0;

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            double[] doubles2 = calculateMotionVector(f, i, j);
            double d2 = (doubles2[0] - doubles[0]) * (doubles2[0] - doubles[0]) + (doubles2[1] - doubles[1]) * (doubles2[1] - doubles[1]);
            if (d > d2 || d == -1.0) {
               ints = new int[]{i, j};
               d = d2;
            }
         }
      }

      return ints;
   }

   public static double[] calculateMotionVector(float f, float f2, float f3) {
      float f4 = f2 * f2 + f3 * f3;
      if (f4 >= 1.0E-4F) {
         f4 = C_45510667.m_51290972(f4);
         if (f4 < 1.0F) {
            f4 = 1.0F;
         }

         f4 = 1.0F / f4;
         f2 *= f4;
         f3 *= f4;
         float f5 = C_45510667.m_61414107(f * (float) Math.PI / 180.0F);
         float f6 = C_45510667.m_64246150(f * (float) Math.PI / 180.0F);
         return new double[]{f2 * f6 - f3 * f5, f3 * f6 + f2 * f5};
      } else {
         return new double[]{0.0, 0.0};
      }
   }

   public void computePath(PathBlockPos pathBlockPos, PathBlockPos pathBlockPos2) {
      boolean isToggled = Augustus.getInstance().getModuleManager().jesus.isToggled();
      boolean flag = isToggled && Augustus.getInstance().getModuleManager().jesus.mode.getSelectedValue().equalsIgnoreCase("dolphin");
      AStarPathFinder aStarPathFinder = new AStarPathFinder(pathBlockPos, pathBlockPos2, isToggled && !flag, flag, false);
      aStarPathFinder.smoothPath = true;
      this.pathNodes = aStarPathFinder.computePath(true, (long)this.maxSearchTime.getValue());
      this.pathNodeKeys.clear();
      if (this.pathNodes != null) {
         for (PathNode pathNode : this.pathNodes) {
            this.pathNodeKeys.add(pathNode.getPos().toKeyString());
         }

         this.pathStepIndex = 0;
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      GL11.glPushMatrix();
      C_37925375.m_94088189();
      C_37925375.m_12614319(770, 771);
      GL11.glEnable(2848);
      C_37925375.m_21251773();
      C_37925375.m_52015173();
      C_37925375.m_96682108();
      C_37925375.m_94091499(false);
      GL11.glTranslated(-mc.m_64046137().getRenderPosX(), -mc.m_64046137().getRenderPosY(), -mc.m_64046137().getRenderPosZ());
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      if (this.debugLine.getValue() && this.pathNodes != null && !this.pathNodes.isEmpty() && this.pathFinding.getValue()) {
         GL11.glBegin(3);
         if (this.pathNodes != null) {
            for (PathNode pathNode : this.pathNodes) {
               GL11.glVertex3d(pathNode.getPos().x + 0.5, pathNode.getPos().y + 0.01, pathNode.getPos().z + 0.5);
            }
         }

         GL11.glEnd();
      }

      GL11.glPopMatrix();
      C_37925375.m_94091499(true);
      C_37925375.m_15324905();
      C_37925375.m_33736929();
      C_37925375.m_62426402();
      C_37925375.m_72824863();
      GL11.glDisable(2848);
   }

   @Override
   public void onSprint(EventSprint event) {
      if (!this.facingWaypoint && this.pathFinding.getValue() && this.movementmode.getSelectedValue().equalsIgnoreCase("silent")) {
         Object[] array = mc.f_26407825
            .f_97717459
            .stream()
            .filter(obj -> this.isValidTarget((C_42232651)obj))
            .sorted(Comparator.comparingDouble(obj2 -> mc.f_28396371.m_22973163((C_42232651)obj2)))
            .toArray();
         if (array.length > 0 && this.pathNodes != null && !this.pathNodes.isEmpty() && (C_74425583)array[0] != null) {
            event.setForceSprint(false);
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (!Augustus.getInstance().getModuleManager().freeCam.isToggled() && this.hasRespawnDelayElapsed() && mc.isNotInGui() && this.canWalkWhileEating()) {
         C_74425583 entity = null;
         if (this.pathFinding.getValue() && this.pathNodes != null && !this.pathNodes.isEmpty()) {
            entity = (C_74425583)this.findClosestTarget();
         }

         if (this.isBlockedByPotionEffect()) {
            return;
         }

         if ((!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null) && entity == null) {
            if (!this.onlyWithKillAuraTarget.getValue()) {
               event.setMoveForward(1.0F);
            }
         } else {
            C_74425583 entity2 = ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
               ? ClientManagers.moduleManager.killAura.target
               : entity;
            if (entity2 != null) {
               if (this.movementmode.getSelectedValue().equalsIgnoreCase("rotation") || !this.pathFinding.getValue()) {
                  if (mc.f_28396371.getDistanceToEntityBox(entity2) > this.noWalkDistanceToTarget.getValue()) {
                     event.setMoveForward(1.0F);
                  }
               } else if (this.silentMoveKeys != null) {
                  event.setMoveStrafe(this.silentMoveKeys[0]);
                  event.setMoveForward(this.silentMoveKeys[1]);
                  if (this.shouldJumpForWaypoint) {
                     event.setJump(true);
                  }
               }

               if (this.jump.getValue()
                  && mc.f_28396371.getDistanceToEntityBox(entity2) > 6.0F
                  && (!this.movementmode.getSelectedValue().equalsIgnoreCase("silent") || this.facingWaypoint || !this.pathFinding.getValue())) {
                  event.setJump(true);
               }

               if (this.adStafeOnHit.getValue() && mc.f_28396371.getDistanceToEntityBox(entity2) < 4.5) {
                  if (entity2.f_51635995 == 9) {
                     this.adStrafeTimer.reset();
                     this.strafeRight = !this.strafeRight;
                  }

                  if (!this.adStrafeTimer.reached(this.adStafeTime.getLastValue())) {
                     event.setMoveStrafe(this.strafeRight ? 1.0F : -1.0F);
                     this.adStafeTime.nextValue();
                  }
               }
            }
         }
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.respawnDelayTimer.reset();
   }

   private boolean canWalkWhileEating() {
      return !mc.f_28396371.m_96360515() || !this.stopWhileEating.getValue();
   }

   private boolean isBlockedByPotionEffect() {
      return mc.f_28396371.m_71815087(C_26934808.f_48331901) != null && this.stopWhileSlowness.getValue()
         || mc.f_28396371.m_71815087(C_26934808.f_92758341) != null && this.stopWhileJumpBoost.getValue();
   }

   private boolean hasRespawnDelayElapsed() {
      return this.respawnDelayTimer.reached(this.delayAfterRespawn.getValue());
   }

   private boolean isValidTarget(C_42232651 entity) {
      if (!(entity instanceof C_57778754)
         && this.hasRespawnDelayElapsed()
         && (
            entity instanceof C_40996800 && AutoWalkTargetOption.PLAYER.isSelected()
               || (entity instanceof C_12192847 || entity instanceof C_30578826 || entity instanceof C_56670058) && AutoWalkTargetOption.MOB.isSelected()
               || entity instanceof C_56964626 && AutoWalkTargetOption.VILLAGER.isSelected()
               || entity instanceof C_28253310 && AutoWalkTargetOption.ANIMAL.isSelected()
               || entity instanceof C_32974152 && AutoWalkTargetOption.ARMOR_STAND.isSelected()
         )
         && (!entity.m_69151229() || AutoWalkTargetOption.INVISIBLE.isSelected())
         && entity.f_41909716 > 0
         && !entity.f_42219270
         && !entity.m_98997855().equals("§aShop")
         && !entity.m_98997855().equals("SHOP")
         && !entity.m_98997855().equals("UPGRADES")
         && (!(entity instanceof C_40996800) || !ClientManagers.moduleManager.teams.isTeammate(entity))) {
         if (ClientManagers.moduleManager.targetArea.isToggled() && !ClientManagers.moduleManager.targetArea.isEntityInArea(entity)) {
            return false;
         }

         if (entity instanceof C_40996800 && ClientManagers.moduleManager.antiBot.isBot(entity)) {
            return false;
         }

         if ((
               !(entity instanceof C_40996800)
                  || !ClientManagers.moduleManager.midClick.isFriend(entity)
                  || ClientManagers.moduleManager.midClick.autoUnfriendTriggered
            )
            && entity.getDistanceToEntityBox(mc.f_28396371) <= this.distance.getValue()) {
            return true;
         }
      }

      return false;
   }

   public C_42232651 findClosestTarget() {
      C_42232651 entity = null;
      double d = 0.0;

      for (C_42232651 entity2 : mc.f_26407825.f_97717459) {
         if (this.isValidTarget(entity2)) {
            double distanceSqToEntityFloat = mc.f_28396371.getDistanceSqToEntityFloat(entity2);
            if (distanceSqToEntityFloat < d || entity == null) {
               entity = entity2;
               d = distanceSqToEntityFloat;
            }
         }
      }

      return entity;
   }

   private boolean isRotationUpdateTicksVisible() {
      return this.movementmode.isVisible() && this.movementmode.getSelectedValue().equalsIgnoreCase("silent");
   }
}
