package net.augustus.modules.player;

import com.google.common.base.Predicates;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.MoveListener;
import net.augustus.events.listeners.RayCastListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.utils.EntityCollidablePredicate;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.rotation.MoveFixMode;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.RotationController;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_11036025;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_26894433;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_51369719;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_85546361;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class ChestAura extends Module implements MoveListener, ClickListener, TickListener, MoveInputListener, RayCastListener {
   private final DoubleValue preRange = new DoubleValue(this, "PreRange", 6.0, 0.0, 10.0, 1);
   private final DoubleValue range = new DoubleValue(this, "Range", 4.5, 4.5, 6.0, 2);
   private final RangeSetting yawSpeed = new RangeSetting(this, "YawSpeed", 30.0, 50.0, 0.0, 180.0, 0);
   private final RangeSetting pitchSpeed = new RangeSetting(this, "PitchSpeed", 30.0, 50.0, 0.0, 180.0, 0);
   private final RangeSetting delay = new RangeSetting(this, "Delay", 200.0, 500.0, 0.0, 1000.0, 0);
   private final BooleanValue throughWalls = new BooleanValue(this, "ThroughWalls", false);
   private final BooleanValue throughEntities = new BooleanValue(this, "ThroughEntities", false);
   private final BooleanValue targetNearbyCheck = new BooleanValue(this, "TargetNearbyCheck", true);
   private final BooleanValue notWhileInventoryIsFull = new BooleanValue(this, "NotWhileInventoryIsFull", false);
   private final BooleanValue onlyOnGround = new BooleanValue(this, "OnlyOnGround", false);
   private final BooleanValue moveFix = new BooleanValue(this, "MoveFix", false);
   private final ArrayList<C_94584382> openedChestPositions = new ArrayList();
   private final TimeHelper timeHelper = new TimeHelper();
   private C_40735137 targetChest = null;
   private C_94584382 clickedChestPos = null;
   private C_34399650 lastWorld = null;

   public ChestAura() {
      super("ChestAura", "TruhenAura", new Color(134, 227, 145), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
      this.clickedChestPos = null;
      this.targetChest = null;
   }

   @Override
   public void onDisable() {
      this.lastWorld = null;
      this.targetChest = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(28);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(29);
   }

   @Override
   public void onEarlyTick() {
      if (this.lastWorld != mc.f_26407825) {
         this.openedChestPositions.clear();
      }

      this.lastWorld = mc.f_26407825;
      if (mc.f_70816363 instanceof C_80147496) {
         this.openedChestPositions.add(this.clickedChestPos);
         this.clickedChestPos = null;
      }

      if (this.targetNearbyCheck.getValue()) {
         Object[] array = mc.f_26407825
            .f_97717459
            .stream()
            .filter(
               obj -> obj instanceof C_40996800
                  && obj != mc.f_28396371
                  && mc.f_28396371.m_22973163(obj) < this.preRange.getValue() + 3.0
                  && !obj.m_69151229()
                  && !ClientManagers.moduleManager.teams.isTeammate(obj)
                  && !ClientManagers.moduleManager.antiBot.isBot(obj)
                  && (ClientManagers.moduleManager.midClick.autoUnfriendTriggered || !ClientManagers.moduleManager.midClick.isFriend(obj))
            )
            .toArray();
         if (array.length > 0) {
            this.targetChest = null;
            return;
         }
      }

      if (!this.onlyOnGround.getValue() || mc.f_28396371.f_47825615) {
         if (this.notWhileInventoryIsFull.getValue()) {
            boolean flag = true;

            for (int i = 9; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
               if (((C_12356698)mc.f_28396371.f_67740326.f_84566804.get(i)).m_96527510() == null) {
                  flag = false;
                  break;
               }
            }

            if (flag) {
               return;
            }
         }

         if (mc.isNotInGui()) {
            Object[] array2 = mc.f_26407825
               .f_26916838
               .stream()
               .filter(obj2 -> this.isValidChest(obj2))
               .sorted(
                  Comparator.comparingDouble(
                     obj3 -> mc.f_28396371
                        .m_65039111(obj3.m_98430793().m_32364273() + 0.5, obj3.m_98430793().m_62825721() + 0.5, obj3.m_98430793().m_23514936() + 0.5)
                  )
               )
               .toArray();
            this.targetChest = null;
            if (array2.length > 0 && mc.f_70816363 == null) {
               this.targetChest = (C_40735137)array2[0];
               C_94584382 vec = new C_94584382(
                  this.targetChest.m_98430793().m_32364273() + 0.5,
                  this.targetChest.m_98430793().m_62825721() + 0.5,
                  this.targetChest.m_98430793().m_23514936() + 0.5
               );
               C_94584382 vec2 = null;
               boolean flag2 = false;
               if (this.throughWalls.getValue()) {
                  this.targetChest = (C_40735137)array2[0];
                  vec2 = vec;
               } else {
                  if (this.canSeeChestPoint(vec, this.targetChest)) {
                     this.targetChest = (C_40735137)array2[0];
                     vec2 = vec;
                     flag2 = true;
                  } else {
                     for (int j = 0; j < array2.length; j++) {
                        C_40735137 tileEntity = (C_40735137)array2[j];
                        C_82690114 selectedBoundingBox = tileEntity.m_17864208().m_25332652(mc.f_26407825, tileEntity.m_98430793());
                        double d = 15.0;

                        for (double k = selectedBoundingBox.f_87518512; k <= selectedBoundingBox.f_89130367; k += 0.07) {
                           for (double m = selectedBoundingBox.f_85940458; m <= selectedBoundingBox.f_24562106; m += 0.07) {
                              for (double idx = selectedBoundingBox.f_80314167; idx <= selectedBoundingBox.f_98553650; idx += 0.07) {
                                 C_94584382 vec3 = new C_94584382(k, idx, m);
                                 if (this.canSeeChestPoint(vec3, this.targetChest)) {
                                    C_94584382 positionEyes = mc.f_28396371.m_53162711(1.0F);
                                    double d2 = Math.sqrt(
                                       Math.pow(k - positionEyes.f_96140729, 2.0)
                                          + Math.pow(idx - positionEyes.f_95060918, 2.0)
                                          + Math.pow(m - positionEyes.f_88390642, 2.0)
                                    );
                                    if (d2 <= d) {
                                       d = d2;
                                       vec2 = vec3;
                                    }
                                 }
                              }
                           }
                        }

                        if (vec2 != null) {
                           this.targetChest = (C_40735137)array2[j];
                           flag2 = true;
                           break;
                        }
                     }
                  }

                  if (!flag2) {
                     this.targetChest = null;
                  }
               }

               if (vec2 != null) {
                  RotationController rotationController = ClientManagers.rotationController;
                  double xCoord = vec2.f_96140729;
                  double yCoord = vec2.f_95060918;
                  rotationController.requestRotation(
                     RotationUtil.applyGcdFix(
                        RotationUtil.getRotationsToPos(
                           xCoord,
                           yCoord,
                           vec2.f_88390642,
                           ClientManagers.rotationController.getPreviousRotation(),
                           DefaultRandomGenerator.instance.nextSecureFloat(this.yawSpeed.getMinValue(), this.yawSpeed.getMaxValue()),
                           DefaultRandomGenerator.instance.nextSecureFloat(this.pitchSpeed.getMinValue(), this.pitchSpeed.getMaxValue()),
                           true
                        ),
                        ClientManagers.rotationController.getPreviousRotation()
                     ),
                     4,
                     this
                  );
               }
            }
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (!ClientManagers.rotationController.isOwnedBy(this)
         || mc.f_70816363 != null
         || this.targetChest == null
         || mc.f_81460813 == null
         || mc.f_81460813.f_92820457 != C_25850426.f_13890456
         || mc.f_81460813.m_76126067() == null
         || !mc.f_26407825.m_77852500(mc.f_81460813.m_76126067()).m_41958956().equals(mc.f_26407825.m_77852500(this.targetChest.m_98430793()).m_41958956())) {
         this.timeHelper.reset();
      } else if (this.timeHelper.reached(DefaultRandomGenerator.instance.nextSecureIntAsDouble(this.delay.getMinValue(), this.delay.getMaxValue()))) {
         event.addRightClicks(1);
         this.clickedChestPos = new C_94584382(
            this.targetChest.m_98430793().m_32364273() + 0.5,
            this.targetChest.m_98430793().m_62825721() + 0.5,
            this.targetChest.m_98430793().m_23514936() + 0.5
         );
         this.timeHelper.reset();
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.moveFix.getValue() && ClientManagers.rotationController.isOwnedBy(this)) {
         event.setMoveFixMode(MoveFixMode.DEFAULT);
      }
   }

   @Override
   public void onMoveFlying(EventMove event) {
      if (!this.moveFix.getValue() && ClientManagers.rotationController.isOwnedBy(this)) {
         event.setYaw(MoveUtil.getMovementYaw());
      }
   }

   @Override
   public void onJumpMove(EventMove event) {
      if (!this.moveFix.getValue() && ClientManagers.rotationController.isOwnedBy(this)) {
         event.setYaw(MoveUtil.getMovementYaw());
      }
   }

   @Override
   public void onRayCast() {
      if (this.targetChest != null && ClientManagers.rotationController.isOwnedBy(this)) {
         this.updateMouseOverChest(1.0F);
      }
   }

   private void updateMouseOverChest(float f) {
      C_42232651 renderViewEntity = mc.m_67314413();
      if (renderViewEntity != null && mc.f_26407825 != null) {
         mc.f_30642501 = (C_42232651)null;
         double blockReachDistance = mc.f_17639899.m_36718273();
         blockReachDistance = Math.max(blockReachDistance, this.range.getValue());
         if (this.throughWalls.getValue()) {
            Minecraft mc2 = mc;
            mc2.f_81460813 = RayTraceUtil.rayTraceBlock(
               this.targetChest.m_98430793(), mc.f_28396371.f_80130373, mc.f_28396371.f_03549461, this.range.getValue()
            );
            if (mc.f_81460813 != null) {
               mc2 = mc;
               mc2.f_81460813 = new C_24654288(mc.f_81460813.f_94083482, mc.f_81460813.f_72698539, this.targetChest.m_98430793());
            } else {
               mc2 = mc;
               mc2.f_81460813 = renderViewEntity.m_85711859(blockReachDistance, f);
            }
         } else {
            mc.f_81460813 = renderViewEntity.m_85711859(blockReachDistance, f);
         }

         double d = blockReachDistance;
         C_94584382 positionEyes = renderViewEntity.m_53162711(f);
         boolean flag = false;
         if (blockReachDistance > 3.0) {
            flag = true;
         }

         if (mc.f_81460813 != null) {
            d = mc.f_81460813.f_94083482.m_74339345(positionEyes);
         }

         if (this.throughEntities.getValue()) {
            return;
         }

         C_94584382 look = renderViewEntity.m_95361306(f);
         C_94584382 vec = positionEyes.m_88858529(
            look.f_96140729 * blockReachDistance, look.f_95060918 * blockReachDistance, look.f_88390642 * blockReachDistance
         );
         mc.f_19113424.f_53007848 = null;
         C_94584382 vec2 = null;
         float f4 = 1.0F;
         List list = mc.f_26407825
            .m_37011560(
               renderViewEntity,
               renderViewEntity.m_41837471()
                  .m_92810883(look.f_96140729 * blockReachDistance, look.f_95060918 * blockReachDistance, look.f_88390642 * blockReachDistance)
                  .m_76425512(f4, f4, f4),
               Predicates.and(C_11036025.f_92919607, new EntityCollidablePredicate(mc.f_19113424))
            );
         double d2 = d;

         for (int i = 0; i < list.size(); i++) {
            C_42232651 entity = (C_42232651)list.get(i);
            float collisionBorderSize = entity.m_27118460();
            C_82690114 box = entity.m_41837471().m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            C_24654288 hit5 = box.m_06512568(positionEyes, vec);
            if (box.m_95858943(positionEyes)) {
               if (d2 >= 0.0) {
                  mc.f_19113424.f_53007848 = entity;
                  vec2 = hit5 == null ? positionEyes : hit5.f_94083482;
                  d2 = 0.0;
               }
            } else if (hit5 != null) {
               double distance = positionEyes.m_74339345(hit5.f_94083482);
               if (distance < d2 || d2 == 0.0) {
                  if (entity == renderViewEntity.f_03824457) {
                     if (d2 == 0.0) {
                        mc.f_19113424.f_53007848 = entity;
                        vec2 = hit5.f_94083482;
                     }
                  } else {
                     mc.f_19113424.f_53007848 = entity;
                     vec2 = hit5.f_94083482;
                     d2 = distance;
                  }
               }
            }
         }

         if (mc.f_19113424.f_53007848 != null && flag && positionEyes.m_74339345(vec2) > 3.0) {
            mc.f_19113424.f_53007848 = null;
            mc.f_81460813 = new C_24654288(C_25850426.f_05942551, vec2, (C_28786548)null, new C_32594356(vec2));
         }

         if (mc.f_19113424.f_53007848 != null && (d2 < d || mc.f_81460813 == null)) {
            mc.f_81460813 = new C_24654288(mc.f_19113424.f_53007848, vec2);
            if (mc.f_19113424.f_53007848 instanceof C_74425583 || mc.f_19113424.f_53007848 instanceof C_26894433) {
               C_42232651 pointedEntity = mc.f_19113424.f_53007848;
               mc.f_30642501 = pointedEntity;
            }
         }
      }
   }

   private boolean canSeeChestPoint(C_94584382 vec, C_40735137 tileEntity) {
      C_24654288 hit = mc.f_26407825
         .rayTraceBlocks(
            mc.f_28396371.f_78826675,
            mc.f_28396371.f_31030949 + mc.f_28396371.m_75246573(),
            mc.f_28396371.f_97691941,
            vec.f_96140729,
            vec.f_95060918,
            vec.f_88390642,
            false,
            false,
            true
         );
      return hit != null && hit.f_92820457 == C_25850426.f_13890456 && hit.m_76126067().equalsPos(tileEntity.m_98430793());
   }

   private boolean isValidChest(C_40735137 tileEntity) {
      if (tileEntity instanceof C_51369719 || tileEntity instanceof C_85546361) {
         C_94584382 vec = new C_94584382(
            tileEntity.m_98430793().m_32364273() + 0.5, tileEntity.m_98430793().m_62825721() + 0.5, tileEntity.m_98430793().m_23514936() + 0.5
         );
         if (mc.f_28396371.m_65039111(vec.f_96140729, vec.f_95060918, vec.f_88390642) < this.preRange.getValue()) {
            for (C_94584382 vec2 : this.openedChestPositions) {
               if (vec2 != null && vec.f_96140729 == vec2.f_96140729 && vec.f_95060918 == vec2.f_95060918 && vec.f_88390642 == vec2.f_88390642) {
                  return false;
               }
            }

            if (mc.f_26407825.m_77852500(tileEntity.m_98430793().m_61542932()).m_41958956().m_80741346()) {
               return false;
            }

            return true;
         }
      }

      return false;
   }
}
