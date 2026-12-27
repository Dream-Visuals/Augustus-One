package net.augustus.modules.world;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.RotationModule;
import net.augustus.modules.combat.killaura.HitVecCandidate;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.RayCastUtil;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.world.BlockUtil;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_17309128;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_50456764;
import net.minecraft.unmapped.C_53672520;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_75759956;
import net.minecraft.unmapped.C_75957563;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_85721786;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_98608386;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_98608386.C_61305662;

public class Fucker extends RotationModule implements ClickListener, PacketDelayListener, TickListener, PacketListener, SilentSlotListener {
   public final StringValue block = new StringValue(this, "Block", "Bed", new String[]{"Bed", "Cake", "Custom"});
   public final StringValue action = new StringValue(this, "Action", "Break", new String[]{"Break", "Click", "Use"});
   public final DoubleValue delay = new DoubleValue(this, "Delay", 500.0, 0.0, 1000.0, 0);
   public final DoubleValue aimRange = new DoubleValue(this, "AimRange", 5.5, 0.0, 6.0, 1);
   public final DoubleValue range = new DoubleValue(this, "Range", 4.5, 0.0, 6.0, 1);
   public final BooleanValue breakOnlyFreeBeds = new BooleanValue(this, "Break only free beds", false);
   public final BooleanValue throughWall;
   public final BooleanValue surrounding;
   public final BooleanValue instant;
   public final BooleanValue friendMyBlock;
   public final DoubleValue customID;
   private final BooleanValue silentSlotSwitching;
   public final BooleanValue bedBlink;
   public final DoubleValue bedBlinkTime;
   private final TimeHelper actionDelayTimer;
   private final TimeHelper bedBlinkTimer;
   private final TimeHelper postBreakTimer;
   public C_32594356 targetBlockPos;
   private C_28786548 targetFacing;
   public C_24654288 throughWallRayTrace;
   private boolean surroundingCleared;

   public Fucker() {
      super("Fucker", "Ficker", new Color(161, 17, 51), Categorys.WORLD);
      BooleanValue booleanValue = new BooleanValue(this, "ThroughWall", true);
      SettingVisibilityCondition condition = () -> !this.breakOnlyFreeBeds.getValue();
      this.throughWall = (BooleanValue)booleanValue.withVisibility(condition);
      this.surrounding = (BooleanValue)new BooleanValue(this, "Surrounding", false).withVisibility(() -> this.isSurroundingSettingVisible());
      this.instant = (BooleanValue)new BooleanValue(this, "Instant", true).withVisibility(() -> this.isInstantSettingVisible());
      this.friendMyBlock = new BooleanValue(this, "FriendMyBlock", true);
      this.customID = new DoubleValue(this, "CustomID", 26.0, 0.0, 400.0, 0).visibleWhen(() -> false);
      this.silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
      this.bedBlink = new BooleanValue(this, "BedBlink", false);
      DoubleValue bedBlinkTimeSetting = new DoubleValue(this, "BedBlinkTime", 10000.0, 0.0, 20000.0, 0);
      BooleanValue bedBlink2 = this.bedBlink;
      this.bedBlinkTime = bedBlinkTimeSetting.visibleWhen(() -> bedBlink2.getValue());
      this.actionDelayTimer = new TimeHelper();
      this.bedBlinkTimer = new TimeHelper();
      this.postBreakTimer = new TimeHelper();
      this.surroundingCleared = false;
   }

   @Override
   public void onEnable() {
      super.onEnable();
      if (mc.f_28396371 != null) {
         this.targetBlockPos = null;
         this.targetFacing = null;
         this.bedBlinkTimer.reset();
         this.surroundingCleared = false;
         this.throughWallRayTrace = null;
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onPacketSend(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_98608386) {
         C_98608386 packet2 = (C_98608386)packet;
         if (packet2.m_94032130() == C_61305662.f_86491769 || mc.f_17639899.m_87073809() && packet2.m_94032130() == C_61305662.f_00180718) {
            C_32594356 position = packet2.m_92482729();
            if (this.surrounding.getValue() && !this.surroundingCleared) {
               this.surroundingCleared = true;
            }

            if (position != null && this.isTargetBlockPos(position, this.getTargetBlockId())) {
               this.postBreakTimer.reset();
            }
         }
      }
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      C_57778754 thePlayer = mc.f_28396371;
      C_24654288 objectMouseOver = mc.f_81460813;
      C_32594356 targetBlockPos2 = this.targetBlockPos;
      if (targetBlockPos2 != null
         && thePlayer != null
         && !thePlayer.f_42219270
         && this.bedBlink.getValue()
         && (
            thePlayer.getLastGroundPos() == null
               || thePlayer.getLastGroundPos()
                     .m_74339345(
                        new C_94584382(
                           objectMouseOver.m_76126067().m_32364273(), objectMouseOver.m_76126067().m_62825721(), objectMouseOver.m_76126067().m_23514936()
                        )
                     )
                  > 20.0
               || !this.friendMyBlock.getValue()
         )
         && thePlayer.m_53162711(1.0F)
               .m_74339345(new C_94584382(targetBlockPos2.m_32364273() + 0.5, targetBlockPos2.m_62825721() + 0.5, targetBlockPos2.m_23514936() + 0.5))
            < 4.5
         && !this.bedBlinkTimer.reached((long)this.bedBlinkTime.getValue())
         && this.postBreakTimer.reached(500L)) {
         event.setDelayed(true);
      } else {
         this.bedBlinkTimer.reset();
         event.setDelayed(false);
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.breakOnlyFreeBeds.getValue()) {
         this.throughWall.setValue(false);
      }

      this.setSuffix(this.block.getSelectedValue());
      Object obj = null;
      if ((!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null) && !BlockUtil.isScaffoldActiveAndValid()
         )
       {
         obj = this.findNearestTargetBlock();
         this.targetBlockPos = obj == null ? null : new C_32594356((C_94584382)obj);
      } else {
         this.targetBlockPos = null;
      }

      if (this.targetBlockPos != null) {
         C_82690114 blockBoundingBox = this.getBlockBoundingBox(this.targetBlockPos);
         C_94584382 positionEyes = mc.f_28396371.m_53162711(1.0F);
         double d = C_45510667.m_07556073(positionEyes.f_96140729, blockBoundingBox.f_87518512 + 0.1, blockBoundingBox.f_89130367 - 0.1);
         double d2 = C_45510667.m_07556073(positionEyes.f_95060918, blockBoundingBox.f_80314167 + 0.1, blockBoundingBox.f_98553650 - 0.1);
         double d3 = C_45510667.m_07556073(positionEyes.f_88390642, blockBoundingBox.f_85940458 + 0.1, blockBoundingBox.f_24562106 - 0.1);
         Rotation rotation = this.calculateRotationToPos(d, d2, d3);
         C_24654288 hit = RayCastUtil.rayCast(1.0F, rotation);
         Rotation rotation2 = rotation.absDelta(ClientManagers.rotationController.getPreviousRotation());
         boolean value = this.breakOnlyFreeBeds.getValue();
         if (this.breakOnlyFreeBeds.getValue()) {
            Rotation previousRotation2 = ClientManagers.rotationController.getPreviousRotation();
            float f = 180.0F;
            Rotation rotationsToPos = RotationUtil.getRotationsToPos(d, d2, d3, previousRotation2, 180.0F, f, false);
            C_24654288 hit2 = RayCastUtil.rayCast(1.0F, rotationsToPos);
            if (hit2 != null && hit2.f_92820457 == C_25850426.f_13890456 && this.isTargetBlockPos(hit2.m_76126067(), this.getTargetBlockId())) {
               value = false;
            }
         }

         if (!this.isThroughWallActive()
            && hit != null
            && hit.f_92820457 == C_25850426.f_13890456
            && !this.isTargetBlockPos(hit.m_76126067(), this.getTargetBlockId())) {
            HitVecCandidate hitVecCandidate = new HitVecCandidate(
               this.targetBlockPos.m_32364273() + 0.5 - mc.f_28396371.f_78826675,
               mc.f_28396371.f_31030949 + mc.f_28396371.m_75246573(),
               this.targetBlockPos.m_23514936() + 0.5 - mc.f_28396371.f_97691941
            );
            List list = MathStatisticsUtil.sampleBoxSurfacePoints(blockBoundingBox, hitVecCandidate);
            C_94584382 vec = this.selectBestVisibleHitVec(list);
            if (this.breakOnlyFreeBeds.getValue()) {
               value = this.selectDirectVisibleHitVec(list) == null;
            }

            if (vec != null) {
               rotation = this.calculateRotationToVec(vec);
            }
         }

         if (value) {
            this.targetBlockPos = null;
         } else {
            ClientManagers.rotationController.requestRotation(rotation, 3, this);
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      this.rotating = this.targetBlockPos != null && ClientManagers.rotationController.isOwnedBy(this);
      if ((!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null)
         && !BlockUtil.isScaffoldActiveAndValid()
         && this.targetBlockPos != null) {
         event.setIgnoreVanillaClicks(true);
         event.setRightMouseDown(false);
         event.setLeftMouseDown(false);
         if (this.isThroughWallActive()) {
            C_24654288 hit = RayTraceUtil.rayTraceBlock(
               this.targetBlockPos,
               ClientManagers.rotationController.getPreviousRotation().yaw,
               ClientManagers.rotationController.getPreviousRotation().pitch,
               this.range.getValue()
            );
            if (hit == null) {
               return;
            }

            this.throughWallRayTrace = hit;
            if (hit.f_92820457 == C_25850426.f_13890456) {
               String str = this.action.getSelectedValue();
               switch (str) {
                  case "Break":
                     if (this.instant.getValue()) {
                        C_28786548 sideHit = mc.f_81460813.f_72698539;
                        this.sendInstantBreakPackets(this.targetBlockPos, sideHit);
                     } else {
                        if (!mc.f_17639899.f_02920086) {
                           event.addLeftClicks(1);
                           Runnable runnable = () -> {
                              if (ViaAugustus.targetProtocolVersion.olderThanOrEqualTo(ProtocolVersion.v1_8)) {
                                 mc.f_28396371.m_68509015();
                              }

                              mc.f_17639899.m_60676490(this.targetBlockPos, hit.f_72698539);
                              if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
                                 mc.f_28396371.m_68509015();
                              }
                           };
                           event.setLeftClickAction(runnable);
                        }

                        Runnable runnable2 = () -> {
                           boolean flag4 = mc.f_70816363 == null && mc.f_92501186;
                           int currentItem = mc.f_28396371.f_29439708.f_13682807;
                           C_32594356 targetBlockPos4 = this.targetBlockPos;
                           mc.sendClickBlockToControllerWithSlot(flag4, hit, targetBlockPos4, currentItem);
                        };
                        event.setBlockBreakAction(runnable2);
                        this.targetFacing = hit.f_72698539;
                     }
                     break;
                  case "Use":
                     if (this.actionDelayTimer.reached((long)this.delay.getValue())
                        && mc.f_26407825.m_77852500(this.targetBlockPos).m_41958956().m_80029306() != C_89604096.f_74758574) {
                        event.addRightClicks(1);
                        Runnable runnable3 = () -> {
                           C_88708284 heldItem = mc.f_28396371.m_68650840();
                           int n = heldItem != null ? heldItem.f_60602012 : 0;
                           if (mc.f_17639899.m_10759796(mc.f_28396371, mc.f_26407825, heldItem, this.targetBlockPos, hit.f_72698539, hit.f_94083482)) {
                              mc.f_28396371.m_68509015();
                              this.actionDelayTimer.reset();
                           }

                           if (heldItem != null) {
                              if (heldItem.f_60602012 == 0) {
                                 mc.f_28396371.f_29439708.f_35249023[mc.f_28396371.f_29439708.f_13682807] = null;
                              } else if (heldItem.f_60602012 != n || mc.f_17639899.m_87073809()) {
                                 mc.f_19113424.f_75697535.m_73414843();
                              }
                           }
                        };
                        event.setRightClickAction(runnable3);
                     }
                     break;
                  default:
                     if (this.actionDelayTimer.reached((long)this.delay.getValue())) {
                        event.addLeftClicks(1);
                        Runnable runnable4 = () -> {
                           if (ViaAugustus.targetProtocolVersion.olderThanOrEqualTo(ProtocolVersion.v1_8)) {
                              mc.f_28396371.m_68509015();
                           }

                           mc.f_17639899.m_60676490(this.targetBlockPos, hit.f_72698539);
                           if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
                              mc.f_28396371.m_68509015();
                           }
                        };
                        event.setLeftClickAction(runnable4);
                        this.actionDelayTimer.reset();
                     }
               }
            }
         } else if (mc.f_81460813.f_92820457 == C_25850426.f_13890456 && !mc.f_81460813.m_76126067().equals(this.targetBlockPos)) {
            if (this.instant.getValue()) {
               C_28786548 sideHit2 = mc.f_81460813.f_72698539;
               this.sendInstantBreakPackets(mc.f_81460813.m_76126067(), sideHit2);
            } else {
               event.setLeftMouseDown(true);
            }
         } else if (mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_13890456) {
            String str2 = this.action.getSelectedValue();
            switch (str2) {
               case "Break":
                  if (this.instant.getValue()) {
                     C_28786548 sideHit3 = mc.f_81460813.f_72698539;
                     this.sendInstantBreakPackets(mc.f_81460813.m_76126067(), sideHit3);
                  } else {
                     this.targetFacing = mc.f_81460813.f_72698539;
                     event.setLeftMouseDown(true);
                  }
                  break;
               case "Use":
                  if (this.actionDelayTimer.reached((long)this.delay.getValue())) {
                     event.addRightClicks(1);
                     this.actionDelayTimer.reset();
                  }
                  break;
               default:
                  if (this.actionDelayTimer.reached((long)this.delay.getValue())) {
                     event.addLeftClicks(1);
                     this.actionDelayTimer.reset();
                  }
            }
         }
      }
   }

   private C_82690114 getBlockBoundingBox(C_32594356 pos) {
      C_81592558 block2 = mc.f_26407825.m_77852500(pos).m_41958956();
      C_82690114 box = new C_82690114(
         pos.m_32364273() + block2.m_48635736(),
         pos.m_62825721() + block2.m_87001552(),
         pos.m_23514936() + block2.m_31019677(),
         pos.m_32364273() + block2.m_00876361(),
         pos.m_62825721() + block2.m_34246495(),
         pos.m_23514936() + block2.m_61749209()
      );
      if (block2 instanceof C_75957563) {
         for (C_28786548 facing : new C_28786548[]{C_28786548.f_85894169, C_28786548.f_69435489, C_28786548.f_22873477, C_28786548.f_13837784}) {
            C_81592558 block3 = mc.f_26407825.m_77852500(pos.m_24883721(facing, 1)).m_41958956();
            if (block3 instanceof C_75957563) {
               C_32594356 pos2 = pos.m_24883721(facing, 1);
               C_82690114 box2 = new C_82690114(
                  pos2.m_32364273() + block3.m_48635736(),
                  pos2.m_62825721() + block3.m_87001552(),
                  pos2.m_23514936() + block3.m_31019677(),
                  pos2.m_32364273() + block3.m_00876361(),
                  pos2.m_62825721() + block3.m_34246495(),
                  pos2.m_23514936() + block3.m_61749209()
               );
               box = box.m_15856033(box2);
               break;
            }
         }
      }

      return box;
   }

   private C_94584382 findBestAimPoint(C_32594356 pos, C_82690114 box) {
      List list = MathStatisticsUtil.sampleBoxSurfacePoints(
         box,
         new HitVecCandidate(
            pos.m_32364273() + 0.5 - mc.f_28396371.f_78826675,
            mc.f_28396371.f_31030949 + mc.f_28396371.m_75246573(),
            pos.m_23514936() + 0.5 - mc.f_28396371.f_97691941
         )
      );
      return this.selectBestVisibleHitVec(list);
   }

   private C_94584382 selectBestVisibleHitVec(List<HitVecCandidate> list) {
      C_94584382 vec = null;
      double d = 15.0;

      for (HitVecCandidate hitVecCandidate : list) {
         double d2 = hitVecCandidate.z;
         double d3 = hitVecCandidate.y;
         Rotation rotation = this.calculateRotationToPos(hitVecCandidate.x, d3, d2);
         C_24654288 hit = mc.f_28396371.rayTraceCustom(mc.f_17639899.m_36718273(), 1.0F, rotation.yaw, rotation.pitch);
         if (hit != null && hit.f_92820457 == C_25850426.f_13890456 && this.isTargetBlockPos(hit.m_76126067(), this.getTargetBlockId())) {
            double d5 = Math.sqrt(
               Math.pow(hitVecCandidate.x - mc.f_28396371.f_78826675, 2.0)
                  + Math.pow(hitVecCandidate.y - (mc.f_28396371.f_31030949 + mc.f_28396371.m_75246573()), 2.0)
                  + Math.pow(hitVecCandidate.z - mc.f_28396371.f_97691941, 2.0)
            );
            if (d5 <= d) {
               d = d5;
               vec = new C_94584382(hitVecCandidate.x, hitVecCandidate.y, hitVecCandidate.z);
            }
         }
      }

      return vec;
   }

   private C_94584382 findDirectVisibleAimPoint(C_32594356 pos, C_82690114 box) {
      List list = MathStatisticsUtil.sampleBoxSurfacePoints(
         box,
         new HitVecCandidate(
            pos.m_32364273() + 0.5 - mc.f_28396371.f_78826675,
            mc.f_28396371.f_31030949 + mc.f_28396371.m_75246573(),
            pos.m_23514936() + 0.5 - mc.f_28396371.f_97691941
         )
      );
      return this.selectDirectVisibleHitVec(list);
   }

   private C_94584382 selectDirectVisibleHitVec(List<HitVecCandidate> list) {
      C_94584382 vec = null;
      double d = 15.0;

      for (HitVecCandidate hitVecCandidate : list) {
         double d2 = hitVecCandidate.x;
         double d3 = hitVecCandidate.y;
         double d4 = hitVecCandidate.z;
         Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
         float f = 180.0F;
         Rotation rotationsToPos = RotationUtil.getRotationsToPos(d2, d3, d4, previousRotation, 180.0F, f, false);
         C_24654288 hit = mc.f_28396371.rayTraceCustom(mc.f_17639899.m_36718273(), 1.0F, rotationsToPos.yaw, rotationsToPos.pitch);
         if (hit != null && hit.f_92820457 == C_25850426.f_13890456 && this.isTargetBlockPos(hit.m_76126067(), this.getTargetBlockId())) {
            double d5 = Math.sqrt(
               Math.pow(hitVecCandidate.x - mc.f_28396371.f_78826675, 2.0)
                  + Math.pow(hitVecCandidate.y - (mc.f_28396371.f_31030949 + mc.f_28396371.m_75246573()), 2.0)
                  + Math.pow(hitVecCandidate.z - mc.f_28396371.f_97691941, 2.0)
            );
            if (d5 <= d) {
               d = d5;
               vec = new C_94584382(hitVecCandidate.x, hitVecCandidate.y, hitVecCandidate.z);
            }
         }
      }

      return vec;
   }

   private int findBestToolSlot() {
      double d = 1.0;
      int n = -1;
      C_24654288 hit = this.isThroughWallActive() && this.surrounding.getValue() ? this.throughWallRayTrace : mc.f_81460813;
      if (hit != null && hit.f_92820457 == C_25850426.f_13890456) {
         for (int i = 36; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
            C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
            if (stack != null
               && (stack.m_23235460() instanceof C_53672520 || stack.m_23235460() instanceof C_17309128)
               && this.scoreToolForBlock(stack, hit) > d) {
               d = this.scoreToolForBlock(stack, hit);
               n = i - 36;
            }
         }
      }

      return n;
   }

   private double scoreToolForBlock(C_88708284 stack, C_24654288 hit) {
      double d = 0.0;
      if (stack != null && (stack.m_23235460() instanceof C_53672520 || stack.m_23235460() instanceof C_64104387 || stack.m_23235460() instanceof C_17309128)) {
         double strVsBlock = stack.m_23235460().m_08058187(stack, mc.f_26407825.m_77852500(hit.m_76126067()).m_41958956());
         C_98888256 item = stack.m_23235460();
         if (!(item instanceof C_85721786) && !(item instanceof C_50456764) && !(stack.m_23235460() instanceof C_75759956)) {
            d = strVsBlock;
         } else {
            d += strVsBlock + (strVsBlock > 1.0 ? C_47465897.m_17657909(C_24720596.f_44471445.f_24269289, stack) : 0);
         }

         d += C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 11.0;
         d += C_47465897.m_17657909(C_24720596.f_62021520.f_24269289, stack) / 11.0;
         d += C_47465897.m_17657909(C_24720596.f_73649798.f_24269289, stack) / 33.0;
         return d - stack.m_30227787() / 10000.0;
      } else {
         return 1.0;
      }
   }

   private C_94584382 findNearestTargetBlock() {
      C_32594356 pos = new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941);
      ArrayList list = new ArrayList();
      int targetBlockId = this.getTargetBlockId();
      int value = (int)this.aimRange.getValue();

      for (int i = pos.m_32364273() - value; i < pos.m_32364273() + value; i++) {
         for (int j = pos.m_62825721() - value; j < pos.m_62825721() + value; j++) {
            for (int k = pos.m_23514936() - value; k < pos.m_23514936() + value; k++) {
               if (this.isTargetBlockAt(i, j, k, targetBlockId)) {
                  C_94584382 vec = new C_94584382(i, j, k);
                  if (this.friendMyBlock.getValue() && mc.f_28396371.getLastGroundPos() != null) {
                     if (mc.f_28396371.getLastGroundPos().m_74339345(vec) > 30.0) {
                        list.add(vec);
                     }
                  } else {
                     list.add(vec);
                  }
               }
            }
         }
      }

      list.sort(
         Comparator.comparingDouble(obj -> mc.f_28396371.m_65039111(((C_94584382)obj).f_96140729, ((C_94584382)obj).f_95060918, ((C_94584382)obj).f_88390642))
      );
      if (list.isEmpty()) {
         this.surroundingCleared = false;
         return null;
      } else {
         C_94584382 vec2 = (C_94584382)list.get(0);
         if (this.surrounding.getValue() && !this.surroundingCleared && vec2 != null) {
            C_32594356 pos2 = new C_32594356(vec2.f_96140729, vec2.f_95060918, vec2.f_88390642);
            if (this.findBestAimPoint(pos2, this.getBlockBoundingBox(pos2)) == null) {
               ArrayList list2 = new ArrayList();

               for (C_28786548 facing : C_28786548.f_89301433) {
                  if (facing != C_28786548.f_49145803) {
                     C_32594356 pos3 = pos2.m_39481470(facing);
                     if (!this.isTargetBlockPos(pos3, targetBlockId) && mc.f_26407825.m_77852500(pos3).m_41958956().m_80029306() != C_89604096.f_74758574) {
                        list2.add(new C_94584382(pos3.m_32364273() + 0.5, pos3.m_62825721() + 0.5, pos3.m_23514936() + 0.5));
                     }
                  }
               }

               list2.sort(
                  Comparator.comparingDouble(
                     obj2 -> mc.f_28396371.m_65039111(((C_94584382)obj2).f_96140729, ((C_94584382)obj2).f_95060918, ((C_94584382)obj2).f_88390642)
                  )
               );
               if (!list2.isEmpty()) {
                  return (C_94584382)list2.get(0);
               }
            }
         }

         return vec2;
      }
   }

   private int getTargetBlockId() {
      String selectedValue = this.block.getSelectedValue();
      int n;
      switch (selectedValue) {
         case "Bed":
            n = 26;
            break;
         case "Cake":
            n = 92;
            break;
         default:
            n = (int)this.customID.getValue();
      }

      return n;
   }

   private boolean isTargetBlockAt(int n, int n2, int n3, int n4) {
      return mc.f_26407825.getBlockState2(n, n2, n3).m_41958956().equals(C_81592558.m_64320102(n4));
   }

   private boolean isTargetBlockPos(C_32594356 pos, int n) {
      if (pos != null) {
         int x = pos.m_32364273();
         int z = pos.m_23514936();
         return this.isTargetBlockAt(x, pos.m_62825721(), z, n);
      } else {
         return false;
      }
   }

   private void sendInstantBreakPackets(C_32594356 pos, C_28786548 facing) {
      if (this.actionDelayTimer.reached((long)this.delay.getValue())) {
         mc.f_28396371.m_68509015();
         mc.f_28396371.f_92520382.m_43500316(new C_98608386(C_61305662.f_00180718, pos, facing));
         mc.f_28396371.f_92520382.m_43500316(new C_98608386(C_61305662.f_86491769, pos, facing));
         this.actionDelayTimer.reset();
      }
   }

   @Override
   public void onPostSilentSlot() {
      if (this.targetBlockPos != null
         && (!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null)
         && !BlockUtil.isScaffoldActiveAndValid()) {
         int n = this.findBestToolSlot();
         if (n != -1) {
            SilentSlotManager.requestSlot(this, 0, n, this.silentSlotSwitching.getValue());
         }
      }
   }

   public C_28786548 getTargetFacing() {
      return this.targetFacing;
   }

   private boolean isThroughWallActive() {
      return this.throughWall.getValue() && !this.breakOnlyFreeBeds.getValue();
   }

   public C_24654288 overrideRayTraceResult(C_24654288 hit) {
      return this.isToggled() && this.isThroughWallActive() && this.surrounding.getValue() && this.throughWallRayTrace != null ? this.throughWallRayTrace : hit;
   }

   private boolean isInstantSettingVisible() {
      return this.action.getSelectedValue().equals("Break");
   }

   private boolean isSurroundingSettingVisible() {
      return !this.breakOnlyFreeBeds.getValue() && this.throughWall.getValue();
   }
}
