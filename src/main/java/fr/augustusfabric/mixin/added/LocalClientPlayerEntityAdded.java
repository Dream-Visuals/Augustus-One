package fr.augustusfabric.mixin.added;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.ChatEvent;
import baritone.api.event.events.PlayerUpdateEvent;
import baritone.api.event.events.SprintStateEvent;
import baritone.api.event.events.type.EventState;
import baritone.behavior.LookBehavior;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import de.florianmichael.dietrichevents2.StateTypes;
import fr.augustusfabric.added.MathHelperStatics;
import fr.augustusfabric.added.cls.util.EnumHand;
import fr.augustusfabric.compat.Ctors;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventLiquidJump;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventSlowDown;
import net.augustus.events.EventSprint;
import net.augustus.events.EventSwing;
import net.augustus.events.MoveEntityPhase;
import net.augustus.events.MoveEventType;
import net.augustus.events.MoveInputStage;
import net.augustus.events.SprintEventType;
import net.augustus.events.listeners.AIMoveSpeedListener;
import net.augustus.events.listeners.ChatListener;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.MoveEntityListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.MoveListener;
import net.augustus.events.listeners.SlowDownListener;
import net.augustus.events.listeners.SprintListener;
import net.augustus.events.listeners.SwingListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.utils.math.Vec2d;
import net.augustus.utils.simulation.PlayerTickSnapshot;
import net.augustus.viaversion.ViaAugustus;
import net.augustus.viaversion.packet.C0APacketSwingHand;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_00535600;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_16198061;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_39385348;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_48895263;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_74445000;
import net.minecraft.unmapped.C_81721916;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_82850287;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95106612;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_20099658.C_04602016;
import net.minecraft.unmapped.C_20099658.C_12465969;
import net.minecraft.unmapped.C_20099658.C_80598010;
import net.minecraft.unmapped.C_39385348.C_47412649;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_57778754.class)
public abstract class LocalClientPlayerEntityAdded extends C_57778754 implements Serializable {
   protected LocalClientPlayerEntityAdded() {
      super((net.minecraft.client.Minecraft)null, (net.minecraft.unmapped.C_64041439)null, (net.minecraft.unmapped.C_88014908)null, (net.minecraft.unmapped.C_00535600)null);
   }

   @Shadow private net.augustus.utils.BoundedHistoryList extraSnapshotHistory;
   @Shadow private double f_00015262;
   @Shadow private int f_08766384;
   @Shadow private int f_35207823;
   @Shadow private double f_39505374;
   @Shadow private float f_63568201;
   @Shadow private boolean f_72609110;
   @Shadow private double f_76444668;
   @Shadow private boolean f_91364234;

   public int airTicks;
   public int autoJumpTime;
   public boolean forceStopSprint;
   public C_94584382 lastGroundPos;
   public double lastGroundY;
   public boolean lastReportedOnGround;
   public int onGroundTicks;
   public C_94584382 prevRenderServerPos;
   public float prevReportedPitch;
   public float prevReportedYaw;
   public C_94584382 prevServerPos;
   public C_94584382 renderServerPos;
   public C_94584382 serverPos;
   public int serverPosLerpSteps;
   public C_94584382 smoothedServerPos;
   public C_85740840 spoofedScreen;
   public boolean sprintResetSTap;
   public boolean sprintResetSilent;
   public boolean sprintResetWTap;
   public C_94584382 targetServerPos;
   public int ticksSinceLastSwing;

   public boolean canAllowFlying(C_81721916 playerCapabilities) {
      IBaritone baritoneForPlayer = BaritoneAPI.getProvider().getBaritoneForPlayer(this);
      return baritoneForPlayer == null ? playerCapabilities.f_77637162 : !baritoneForPlayer.getPathingBehavior().isPathing() && playerCapabilities.f_77637162;
   }

   public double getBaseMoveSpeed() {
      Collection activePotionEffects = this.m_90679760();
      double d = (C_57778754.f_31374791.m_08005645() + 1.0) * 0.1F;
      if (activePotionEffects == null) {
         return d;
      } else {
         int n = -1;
         int n2 = -1;

         for (C_30281404 potionEffect : (Iterable<C_30281404>)activePotionEffects) {
            if (potionEffect.m_18765928() == C_26934808.f_83121517.f_00979005) {
               n2 = potionEffect.m_93377630();
            } else if (potionEffect.m_18765928() == C_26934808.f_48331901.f_00979005) {
               n = potionEffect.m_93377630();
            }
         }

         if (n2 >= 0) {
            d *= (n2 + 1) * 0.2F + 1.0;
         }

         if (n >= 0) {
            d *= (n + 1) * -0.15F + 1.0;
         }

         return d;
      }
   }

   public float getDistance2DToEntity(C_42232651 entity) {
      float f = (float)(super.f_78826675 - entity.f_78826675);
      float f2 = (float)(super.f_97691941 - entity.f_97691941);
      return C_45510667.m_51290972(f * f + f2 * f2);
   }

   public C_94584382 getLastGroundPos() {
      return this.lastGroundPos;
   }

   public float getLastReportedPitch() {
      return this.f_61765645;
   }

   public float getLastReportedYaw() {
      return this.f_65100635;
   }

   public C_94584382 getLookCustom(float f, float f2, float f3) {
      return f != 1.0F && f != 2.0F
         ? this.m_17149604(super.f_45219594 + (super.f_03549461 - super.f_45219594) * f, super.f_74900774 + (super.f_80130373 - super.f_74900774) * f)
         : this.m_17149604(f3, f2);
   }

   public C_94584382 getPrevRenderServerPos() {
      return this.prevRenderServerPos;
   }

   public C_94584382 getPrevServerPos() {
      return this.prevServerPos;
   }

   public C_94584382 getRenderServerPos() {
      return this.renderServerPos;
   }

   public C_94584382 getServerPos() {
      return this.serverPos;
   }

   public C_94584382 getSmoothedServerPos() {
      return this.smoothedServerPos;
   }

   public C_85740840 getSpoofedScreen() {
      return this.spoofedScreen;
   }

   public boolean isServerSneakState() {
      return this.f_72609110;
   }

   public boolean isServerSprintState() {
      return this.f_91364234;
   }

   public boolean isSprintKeyDown(C_23708450 keyBinding) {
      if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
         IBaritone baritoneForPlayer = BaritoneAPI.getProvider().getBaritoneForPlayer(this);
         if (baritoneForPlayer == null) {
            return keyBinding.m_70603120();
         }

         SprintStateEvent sprintStateEvent = new SprintStateEvent();
         baritoneForPlayer.getGameEventHandler().onPlayerSprintState(sprintStateEvent);
         if (sprintStateEvent.getState() != null) {
            return sprintStateEvent.getState();
         }

         if (baritoneForPlayer != BaritoneAPI.getProvider().getPrimaryBaritone()) {
            return false;
         }
      }

      return keyBinding.m_70603120();
   }

   public void onUpdateWalkingPlayer(boolean flag) {
      EventMotion event = flag
         ? MotionListener.postPreMotion(super.f_47825615, super.f_80130373, super.f_03549461, super.f_78826675, this.m_41837471().f_80314167, super.f_97691941)
         : new EventMotion(
            super.f_47825615, super.f_80130373, super.f_03549461, super.f_78826675, this.m_41837471().f_80314167, super.f_97691941, StateTypes.PRE
         );
      boolean flag2 = this.m_27780286() && !this.forceStopSprint;
      if (flag2 != this.f_91364234) {
         if (flag2) {
            this.f_92520382.m_43500316(new C_39385348(this, C_47412649.f_67198469));
         } else {
            this.f_92520382.m_43500316(new C_39385348(this, C_47412649.f_88255035));
         }

         this.sprintResetSilent = false;
         this.sprintResetWTap = false;
         this.sprintResetSTap = false;
         this.f_91364234 = flag2;
      }

      this.forceStopSprint = false;
      boolean isSneaking = this.m_40164672();
      if (isSneaking != this.f_72609110) {
         if (isSneaking) {
            this.f_92520382.m_43500316(new C_39385348(this, C_47412649.f_38620522));
         } else {
            this.f_92520382.m_43500316(new C_39385348(this, C_47412649.f_34422704));
         }

         this.f_72609110 = isSneaking;
      }

      if (this.m_29335142()) {
         double d = event.getX() - this.f_00015262;
         double d2 = event.getY() - this.f_39505374;
         double d3 = event.getZ() - this.f_76444668;
         double d4 = event.getYaw() - this.f_65100635;
         double d5 = event.getPitch() - this.f_61765645;
         if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
            this.f_08766384++;
         }

         boolean flag3 = d * d + d2 * d2 + d3 * d3 > (ViaAugustus.targetProtocolVersion.newerThan(ProtocolVersion.v1_18) ? 4.0E-8 : 9.0E-4)
            || this.f_08766384 >= 20;
         boolean flag4 = d4 != 0.0 || d5 != 0.0;
         if (super.f_03824457 == null) {
            if (flag3 && flag4) {
               this.f_92520382.m_43500316(new C_12465969(event.getX(), event.getY(), event.getZ(), event.getYaw(), event.getPitch(), event.isOnGround()));
            } else if (flag3) {
               this.f_92520382.m_43500316(new C_80598010(event.getX(), event.getY(), event.getZ(), event.isOnGround()));
            } else if (flag4) {
               this.f_92520382.m_43500316(new C_04602016(event.getYaw(), event.getPitch(), event.isOnGround()));
            } else if (ViaAugustus.targetProtocolVersion.olderThanOrEqualTo(ProtocolVersion.v1_8)
               || this.lastReportedOnGround != this.f_86424128.f_28396371.f_47825615) {
               this.f_92520382.m_43500316(new C_20099658(event.isOnGround()));
            }
         } else {
            this.f_92520382.m_43500316(new C_12465969(super.f_24826402, -999.0, super.f_21201587, event.getYaw(), event.getPitch(), event.isOnGround()));
            flag3 = false;
         }

         if (ViaAugustus.targetProtocolVersion.olderThanOrEqualTo(ProtocolVersion.v1_8)) {
            this.f_08766384++;
         }

         if (flag3) {
            this.f_00015262 = event.getX();
            this.f_39505374 = event.getY();
            this.f_76444668 = event.getZ();
            this.f_08766384 = 0;
         }

         this.prevReportedYaw = this.f_65100635;
         this.prevReportedPitch = this.f_61765645;
         if (flag4) {
            this.f_65100635 = event.getYaw();
            this.f_61765645 = event.getPitch();
         }
      }

      this.lastReportedOnGround = super.f_47825615;
      if (this.smoothedServerPos == null) {
         this.smoothedServerPos = new C_94584382(event.getX(), event.getY(), event.getZ());
      }

      if (this.targetServerPos == null) {
         this.targetServerPos = new C_94584382(event.getX(), event.getY(), event.getZ());
      }

      this.serverPosLerpSteps = this.targetServerPos.f_96140729 == event.getX()
            && this.targetServerPos.f_95060918 == event.getY()
            && this.targetServerPos.f_88390642 == event.getZ()
         ? this.serverPosLerpSteps
         : 3;
      if (this.serverPosLerpSteps > 0) {
         this.smoothedServerPos = new C_94584382(
            this.smoothedServerPos.f_96140729 + (event.getX() - this.smoothedServerPos.f_96140729) / this.serverPosLerpSteps,
            this.smoothedServerPos.f_95060918 + (event.getY() - this.smoothedServerPos.f_95060918) / this.serverPosLerpSteps,
            this.smoothedServerPos.f_88390642 + (event.getZ() - this.smoothedServerPos.f_88390642) / this.serverPosLerpSteps
         );
         this.serverPosLerpSteps--;
      }

      this.targetServerPos = new C_94584382(event.getX(), event.getY(), event.getZ());
      if (flag) {
         MotionListener.postPostMotion();
      }

      this.setRenderServerPos(this.getServerPos());
      this.setPrevRenderServerPos(this.getPrevServerPos());
   }

   public C_24654288 rayTraceCustom(double d, float f, float f2, float f3) {
      C_94584382 positionEyes = this.m_53162711(f);
      C_94584382 lookCustom = this.getLookCustom(f, f2, f3);
      C_94584382 vec = positionEyes.m_88858529(lookCustom.f_96140729 * d, lookCustom.f_95060918 * d, lookCustom.f_88390642 * d);
      return super.f_94306729
         .rayTraceBlocks(
            positionEyes.f_96140729, positionEyes.f_95060918, positionEyes.f_88390642, vec.f_96140729, vec.f_95060918, vec.f_88390642, false, false, true
         );
   }

   public C_24654288 rayTraceFromPosition(C_94584382 vec, double d, float f, float f2, float f3) {
      C_94584382 lookCustom = this.getLookCustom(f, f2, f3);
      C_94584382 vec2 = vec.m_88858529(lookCustom.f_96140729 * d, lookCustom.f_95060918 * d, lookCustom.f_88390642 * d);
      return super.f_94306729
         .rayTraceBlocks(vec.f_96140729, vec.f_95060918, vec.f_88390642, vec2.f_96140729, vec2.f_95060918, vec2.f_88390642, false, false, true);
   }

   public void resetTicksSinceLastSwing() {
      this.ticksSinceLastSwing = 0;
   }

   public void setForceStopSprint(boolean flag) {
      this.forceStopSprint = flag;
   }

   public void setPrevRenderServerPos(C_94584382 vec) {
      this.prevRenderServerPos = vec;
   }

   public void setPrevServerPos(C_94584382 vec) {
      this.prevServerPos = vec;
   }

   public void setRenderServerPos(C_94584382 vec) {
      this.renderServerPos = vec;
   }

   public void setServerPos(C_94584382 vec) {
      this.serverPos = vec;
   }

   public void setServerSprintState(boolean flag) {
      this.f_91364234 = flag;
   }

   public void setSpoofedScreen(C_85740840 screen) {
      this.spoofedScreen = screen;
   }

   public void updateAutoJump(float f, float f2) {
      if (this.autoJumpTime <= 0 && super.f_47825615 && !this.m_40164672() && !this.m_38054694()) {
         Vec2d vec2d = new Vec2d(this.f_86424128.f_28396371.f_92990329.f_54482307, this.f_86424128.f_28396371.f_92990329.f_81168741);
         if (vec2d.x != 0.0 || vec2d.y != 0.0) {
            C_94584382 vec = new C_94584382(super.f_78826675, this.m_41837471().f_80314167, super.f_97691941);
            double d = super.f_78826675 + f;
            double d2 = super.f_97691941 + f2;
            C_94584382 vec2 = new C_94584382(d, this.m_41837471().f_80314167, d2);
            C_94584382 vec3 = new C_94584382(f, 0.0, f2);
            float aiMoveSpeed2 = this.m_77759738();
            float f3 = (float)vec3.lengthSquared();
            if (f3 <= 0.001F) {
               double d3 = aiMoveSpeed2 * vec2d.x;
               double d4 = aiMoveSpeed2 * vec2d.y;
               float f4 = C_45510667.m_61414107(super.f_80130373 * (float) (Math.PI / 180.0));
               float f5 = C_45510667.m_64246150(super.f_80130373 * (float) (Math.PI / 180.0));
               vec3 = new C_94584382(d3 * f5 - d4 * f4, vec3.f_95060918, d4 * f5 + d3 * f4);
               f3 = (float)vec3.lengthSquared();
               if (f3 <= 0.001F) {
                  return;
               }
            }

            float f6 = (float)MathHelperStatics.fastInverseSqrt(f3);
            C_94584382 vec4 = vec3.scale(f6);
            C_94584382 vectorForRotation = this.m_17149604(super.f_03549461, super.f_80130373);
            if ((float)(vectorForRotation.f_96140729 * vec4.f_96140729 + vectorForRotation.f_88390642 * vec4.f_88390642) >= -0.15F) {
               C_32594356 pos = new C_32594356(super.f_78826675, this.m_41837471().f_98553650, super.f_97691941);
               C_15815210 blockState = super.f_94306729.m_77852500(pos);
               if (blockState.m_41958956().getCollisionBoundingBox(super.f_94306729, blockState, pos.m_32364273(), pos.m_62825721(), pos.m_23514936()) == null) {
                  pos = pos.m_61542932();
                  C_15815210 blockState2 = super.f_94306729.m_77852500(pos);
                  if (blockState2.m_41958956().getCollisionBoundingBox(super.f_94306729, blockState2, pos.m_32364273(), pos.m_62825721(), pos.m_23514936())
                     == null) {
                     float f8 = 7.0F;
                     float f9 = 1.2F;
                     if (this.m_27258118(C_26934808.f_92758341)) {
                        f9 += (this.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.75F;
                     }

                     C_94584382 vec5 = vec2.m_88217972(vec4.scale(Math.max(aiMoveSpeed2 * 7.0F, 1.0F / f6)));
                     float width2 = super.f_89295741;
                     float height2 = super.f_80245663;
                     C_82690114 box = Ctors.new_Box(vec, vec5.m_88858529(0.0, height2, 0.0)).m_76425512(width2, 0.0, width2);
                     C_94584382 vec6 = vec.m_88858529(0.0, 0.51F, 0.0);
                     vec5 = vec5.m_88858529(0.0, 0.51F, 0.0);
                     C_94584382 vec8 = vec4.m_19123419(new C_94584382(0.0, 1.0, 0.0)).scale(width2 * 0.5F);
                     C_94584382 vec9 = vec6.m_70240096(vec8);
                     C_94584382 vec10 = vec5.m_70240096(vec8);
                     C_94584382 vec11 = vec6.m_88217972(vec8);
                     C_94584382 vec12 = vec5.m_88217972(vec8);
                     List collidingBoundingBoxes = super.f_94306729.m_96987242(this, box);
                     float minvalue = Float.MIN_VALUE;

                     for (C_82690114 box2 : (Iterable<C_82690114>)collidingBoundingBoxes) {
                        if (box2.intersectsWith(vec9, vec10) || box2.intersectsWith(vec11, vec12)) {
                           minvalue = (float)box2.f_98553650;
                           C_94584382 center = box2.getCenter();
                           C_32594356 pos2 = new C_32594356(center);

                           for (int i = 1; !(i >= f9); i++) {
                              C_32594356 pos3 = pos2.m_64154259(i);
                              C_15815210 blockState3 = super.f_94306729.m_77852500(pos3);
                              C_82690114 box3;
                              if ((
                                    box3 = blockState3.m_41958956()
                                       .getCollisionBoundingBox(super.f_94306729, blockState3, pos3.m_32364273(), pos3.m_62825721(), pos3.m_23514936())
                                 )
                                 != null) {
                                 minvalue = (float)box3.f_98553650 + pos3.m_62825721();
                                 if (minvalue - this.m_41837471().f_80314167 > f9) {
                                    return;
                                 }
                              }

                              if (i > 1) {
                                 pos = pos.m_61542932();
                                 C_15815210 blockState4 = super.f_94306729.m_77852500(pos);
                                 if (blockState4.m_41958956()
                                       .getCollisionBoundingBox(super.f_94306729, blockState4, pos3.m_32364273(), pos3.m_62825721(), pos3.m_23514936())
                                    != null) {
                                    return;
                                 }
                              }
                           }
                           break;
                        }
                     }

                     if (minvalue != Float.MIN_VALUE) {
                        float f11 = (float)(minvalue - this.m_41837471().f_80314167);
                        if (f11 > 0.5F && f11 <= f9) {
                           this.autoJumpTime = 1;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void handleJumpLava(EventLiquidJump event) {
      super.f_35148123 = super.f_35148123 + event.getLavaMotionY();
   }

   public void handleJumpWater(EventLiquidJump event) {
      super.f_35148123 = super.f_35148123 + event.getWaterMotionY();
   }

   public float getSpeed() {
      Float attributeValue = (float)this.m_62786131(C_82850287.f_78205111).m_00130811();
      if (SprintListener.postSprint(SprintEventType.MOTION_SPRINT).isMotionSprint()) {
         attributeValue = (float)this.getBaseMoveSpeed();
      }

      attributeValue = AIMoveSpeedListener.postAIMoveSpeed(attributeValue).getMoveSpeed();
      return attributeValue;
   }

   public void rideTick() {
      IBaritone baritoneForPlayer = BaritoneAPI.getProvider().getBaritoneForPlayer(this);
      if (baritoneForPlayer != null) {
         ((LookBehavior)baritoneForPlayer.getLookBehavior()).pig();
      }

      this.m_96965405();
   }

   public C_94584382 getRotationVector(float f) {
      float f2 = ClientManagers.moduleManager.fixes.isMouseDelayFixEnabled() ? super.f_80130373 : super.f_50412996;
      float f3 = ClientManagers.moduleManager.fixes.isMouseDelayFixEnabled() ? super.f_74900774 : super.f_28781883;
      float rotationPitch2 = super.f_03549461;
      if (f == 1.0F) {
         if (ClientManagers.moduleManager.fixes.isIntaveFixEnabled()) {
            f2 %= 360.0F;
         }

         return this.m_17149604(rotationPitch2, f2);
      } else {
         return this.m_17149604(super.f_45219594 + (rotationPitch2 - super.f_45219594) * f, f3 + (f2 - f3) * f);
      }
   }

   public void updateVelocity(float f, float f2, float f3) {
      EventMove event = MoveListener.onMove(super.f_80130373, f2, f, f3, MoveEventType.MOVE_FLYING);
      if (!event.isCancelled()) {
         f = event.getStrafe();
         f2 = event.getForward();
         f3 = event.getFriction();
         float f4 = f * f + f2 * f2;
         if (f4 >= 1.0E-4F) {
            f4 = C_45510667.m_51290972(f4);
            if (f4 < 1.0F) {
               f4 = 1.0F;
            }

            f4 = f3 / f4;
            f *= f4;
            f2 *= f4;
            float f5 = C_45510667.m_61414107(event.getYaw() * (float) Math.PI / 180.0F);
            float f6 = C_45510667.m_64246150(event.getYaw() * (float) Math.PI / 180.0F);
            super.f_24826402 += f * f6 - f2 * f5;
            super.f_21201587 += f2 * f6 + f * f5;
         }
      }
   }

   public void move(double d, double d2, double d3) {
      EventMoveEntity event = MoveEntityListener.onMoveEntity(d, d2, d3, MoveEntityPhase.PRE);
      d = event.getX();
      d2 = event.getY();
      d3 = event.getZ();
      if (!event.isCancelled()) {
         this.m_15512507(d, d2, d3);
      }

      MoveEntityListener.onMoveEntity(d, d2, d3, MoveEntityPhase.POST);
   }

   public void jump() {
      EventMove event = MoveListener.onMove(super.f_80130373, MoveEventType.JUMP);
      if (!event.isCancelled()) {
         super.f_35148123 = this.m_59322099();
         if (this.m_27258118(C_26934808.f_92758341)) {
            super.f_35148123 = super.f_35148123 + (this.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.1F;
         }

         EventSprint event2 = SprintListener.postSprint(SprintEventType.JUMP_SPRINT);
         if ((this.m_27780286() || event2.isOmniJumpSprint()) && event2.isApplyJumpBoost()) {
            if (event2.isOmniJumpSprint()) {
               if (this.f_86424128.f_28396371.f_21699669 < 0.0F) {
                  event.setYaw(event.getYaw() - 180.0F);
               }

               if (this.f_86424128.f_28396371.f_33223369 != 0.0F && this.f_86424128.f_28396371.f_21699669 == 0.0F) {
                  if (this.f_86424128.f_28396371.f_33223369 > 0.0F) {
                     event.setYaw(event.getYaw() - 45.0F);
                  } else if (this.f_86424128.f_28396371.f_33223369 < 0.0F) {
                     event.setYaw(event.getYaw() + 45.0F);
                  }
               }
            }

            float f4 = event.getYaw() * (float) (Math.PI / 180.0);
            super.f_24826402 = super.f_24826402 - C_45510667.m_61414107(f4) * 0.2F;
            super.f_21201587 = super.f_21201587 + C_45510667.m_64246150(f4) * 0.2F;
         }

         super.f_91403686 = true;
         this.m_54509024(C_95106612.f_91671218);
         if (this.m_27780286()) {
            this.m_60677266(0.8F);
         } else {
            this.m_60677266(0.2F);
         }
      }
   }

   public void augustus$patch$LocalClientPlayerEntity$sendChat(String str) {
      if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
         ChatEvent chatEvent = new ChatEvent(str);
         IBaritone baritoneForPlayer = BaritoneAPI.getProvider().getBaritoneForPlayer(this);
         if (baritoneForPlayer == null) {
            return;
         }

         baritoneForPlayer.getGameEventHandler().onSendChatMessage(chatEvent);
         if (chatEvent.isCancelled()) {
            return;
         }
      }

      if (!ChatListener.postChat(str).isCancelled()) {
         this.f_92520382.m_43500316(new C_16198061(str));
      }
   }

   @Inject(method = "m_83442988(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$sendChat$0(String str, CallbackInfo ci) {
      this.augustus$patch$LocalClientPlayerEntity$sendChat(str);
      ci.cancel();
   }

   public void augustus$patch$LocalClientPlayerEntity$mobTick() {
      if (this.f_74824041 > 0) {
         this.f_74824041--;
         if (this.f_74824041 == 0) {
            this.m_48388745(false);
         }
      }

      if (this.f_61582337 > 0) {
         this.f_61582337--;
      }

      this.f_52763846 = this.f_12371388;
      if (super.f_38627865) {
         if (this.f_86424128.f_70816363 != null && !this.f_86424128.f_70816363.m_94022149()) {
            if (ClientManagers.moduleManager.portalScreens.isToggled()) {
               if (!ClientManagers.moduleManager.portalScreens.inventories.getValue()
                  && (this.f_86424128.f_70816363 instanceof C_85589673 || this.f_86424128.f_70816363 instanceof C_87711245)) {
                  this.f_86424128.m_52715402((C_85740840)null);
               }
            } else {
               this.f_86424128.m_52715402((C_85740840)null);
            }
         }

         if (this.f_12371388 == 0.0F) {
            this.f_86424128.m_08508000().m_76360080(C_70106630.m_45291123(new C_22168528("portal.trigger"), super.f_08409563.nextFloat() * 0.4F + 0.8F));
         }

         this.f_12371388 += 0.0125F;
         if (this.f_12371388 >= 1.0F) {
            this.f_12371388 = 1.0F;
         }

         super.f_38627865 = false;
      } else if (this.m_27258118(C_26934808.f_90408006) && this.m_71815087(C_26934808.f_90408006).m_58936292() > 60) {
         this.f_12371388 += 0.006666667F;
         if (this.f_12371388 > 1.0F) {
            this.f_12371388 = 1.0F;
         }
      } else {
         if (this.f_12371388 > 0.0F) {
            this.f_12371388 -= 0.05F;
         }

         if (this.f_12371388 < 0.0F) {
            this.f_12371388 = 0.0F;
         }
      }

      if (super.f_98707765 > 0) {
         super.f_98707765--;
      }

      boolean jump = this.f_92990329.f_92317429;
      boolean sneak = this.f_92990329.f_28813338;
      float f = 0.8F;
      boolean flag = this.f_92990329.f_81168741 >= f;
      this.f_92990329.updatePlayerMoveState(this.f_92990329.f_81168741, this.f_92990329.f_54482307);
      EventSlowDown event = SlowDownListener.onSlowDown(0.2F, 0.2F);
      if (this.m_14571956() && !this.m_38054694()) {
         this.f_92990329.f_54482307 = this.f_92990329.f_54482307 * event.getStrafeMultiplier();
         this.f_92990329.f_81168741 = this.f_92990329.f_81168741 * event.getForwardMultiplier();
         this.f_61582337 = 0;
      }

      boolean flag2 = false;
      if (this.autoJumpTime > 0 && this.f_86424128.isNotInGui()) {
         this.autoJumpTime--;
         flag2 = true;
         this.f_92990329.f_92317429 = true;
      }

      this.m_70240255(super.f_78826675 - super.f_89295741 * 0.35, this.m_41837471().f_80314167 + 0.5, super.f_97691941 + super.f_89295741 * 0.35);
      this.m_70240255(super.f_78826675 - super.f_89295741 * 0.35, this.m_41837471().f_80314167 + 0.5, super.f_97691941 - super.f_89295741 * 0.35);
      this.m_70240255(super.f_78826675 + super.f_89295741 * 0.35, this.m_41837471().f_80314167 + 0.5, super.f_97691941 - super.f_89295741 * 0.35);
      this.m_70240255(super.f_78826675 + super.f_89295741 * 0.35, this.m_41837471().f_80314167 + 0.5, super.f_97691941 + super.f_89295741 * 0.35);
      EventSprint event2 = SprintListener.postSprint(SprintEventType.SPRINT);
      EventMoveInput event3 = MoveInputListener.postMoveInput(
         this.f_92990329.f_54482307, this.f_92990329.f_81168741, this.f_92990329.f_92317429, this.f_92990329.f_28813338, MoveInputStage.POST
      );
      this.f_92990329.f_81168741 = event3.getMoveForward();
      this.f_92990329.f_54482307 = event3.getMoveStrafe();
      boolean flag3 = this.m_78327552().m_29515665() > 6.0F || event2.isIgnoreHunger() || this.canAllowFlying(super.f_77844715);
      float moveForward2 = this.f_92990329.f_81168741;
      if (this.sprintResetSilent || this.sprintResetWTap) {
         this.f_92990329.f_81168741 = 0.0F;
      }

      if (this.sprintResetSTap) {
         this.f_92990329.f_81168741 = -1.0F;
      }

      boolean flag4 = event2.isOverrideSprintKey() ? event2.isSprintKeyDown() : this.isSprintKeyDown(this.f_86424128.f_58088711.f_50204069);
      if (this.m_27780286() && event2.isOverrideSprintKey() && !event2.isSprintKeyDown() && this.f_92990329.f_81168741 >= f) {
         this.f_92990329.f_81168741 = 0.0F;
      }

      if (super.f_47825615
         && !sneak
         && !flag
         && this.f_92990329.f_81168741 >= f
         && !this.m_27780286()
         && flag3
         && (!this.m_14571956() || event.isAllowSprint())
         && !this.m_27258118(C_26934808.f_80991810)) {
         if (this.f_61582337 <= 0 && !flag4) {
            this.f_61582337 = 7;
         } else {
            this.m_48388745(true);
         }
      }

      if (!this.m_27780286()
         && this.f_92990329.f_81168741 >= f
         && flag3
         && (!this.m_14571956() || event.isAllowSprint())
         && !this.m_27258118(C_26934808.f_80991810)
         && flag4) {
         this.m_48388745(true);
      }

      if (this.m_27780286() && (this.f_92990329.f_81168741 < f || super.f_76585361 && !event2.isKeepSprintOnCollision() || !flag3)) {
         this.m_48388745(false);
      }

      if (!event.isAllowSprint() && this.m_14571956() && !this.m_38054694()) {
         this.m_48388745(false);
      }

      if (event2.isForceSprint() && !this.sprintResetSilent && !this.sprintResetWTap && !this.sprintResetSTap) {
         this.m_48388745(true);
      }

      if (this.sprintResetSilent) {
         this.f_92990329.f_81168741 = moveForward2;
         this.sprintResetSilent = false;
      }

      if (this.sprintResetWTap) {
         this.sprintResetWTap = false;
      }

      if (this.sprintResetSTap) {
         this.sprintResetSTap = false;
      }

      EventMoveInput event4 = MoveInputListener.postMoveInput(
         this.f_92990329.f_54482307, this.f_92990329.f_81168741, this.f_92990329.f_92317429, this.f_92990329.f_28813338, MoveInputStage.POST_JUMP
      );
      this.f_92990329.f_92317429 = event4.isJump();
      if (this.canAllowFlying(super.f_77844715)) {
         if (this.f_86424128.f_17639899.m_06582013()) {
            if (!super.f_77844715.f_86452611) {
               super.f_77844715.f_86452611 = true;
               this.m_11118191();
            }
         } else if (!jump && this.f_92990329.f_92317429 && !flag2) {
            if (super.f_46991204 == 0) {
               super.f_46991204 = 7;
            } else {
               super.f_77844715.f_86452611 = !super.f_77844715.f_86452611;
               this.m_11118191();
               super.f_46991204 = 0;
            }
         }
      }

      if (this.f_92990329.f_28813338
         && this.m_26067036()
         && !super.f_77844715.f_86452611
         && ClientManagers.moduleManager.jesus.isToggled()
         && ClientManagers.moduleManager.jesus.mode.getSelectedValue().equals("1.13")) {
         super.f_35148123 += -0.04F;
      }

      if (super.f_77844715.f_86452611 && this.m_29335142()) {
         if (this.f_92990329.f_28813338) {
            super.f_35148123 = super.f_35148123 - super.f_77844715.m_70538752() * 3.0F;
         }

         if (this.f_92990329.f_92317429) {
            super.f_35148123 = super.f_35148123 + super.f_77844715.m_70538752() * 3.0F;
         }
      }

      if (this.m_82873565()) {
         if (this.f_35207823 < 0) {
            this.f_35207823++;
            if (this.f_35207823 == 0) {
               this.f_63568201 = 0.0F;
            }
         }

         if (jump && !this.f_92990329.f_92317429) {
            this.f_35207823 = -10;
            this.m_14610512();
         } else if (!jump && this.f_92990329.f_92317429) {
            this.f_35207823 = 0;
            this.f_63568201 = 0.0F;
         } else if (jump) {
            this.f_35207823++;
            if (this.f_35207823 < 10) {
               this.f_63568201 = this.f_35207823 * 0.1F;
            } else {
               this.f_63568201 = 0.8F + 2.0F / (this.f_35207823 - 9) * 0.1F;
            }
         }
      } else {
         this.f_63568201 = 0.0F;
      }

      super.m_11642923();
      if (super.f_47825615 && super.f_77844715.f_86452611 && !this.f_86424128.f_17639899.m_06582013()) {
         super.f_77844715.f_86452611 = false;
         this.m_11118191();
      }

      this.extraSnapshotHistory.add(new PlayerTickSnapshot(this));
   }

   @Inject(method = "m_11642923()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$mobTick$1(CallbackInfo ci) {
      this.augustus$patch$LocalClientPlayerEntity$mobTick();
      ci.cancel();
   }

   public void augustus$patch$LocalClientPlayerEntity$tick() {
      if (super.f_94306729.m_09893682(new C_32594356(super.f_78826675, 0.0, super.f_97691941))) {
         if (this.f_86424128.f_28396371.f_41909716 <= 1) {
            this.lastGroundPos = null;
         }

         if (this.lastGroundPos == null && super.f_47825615 && !this.m_38054694()) {
            this.lastGroundPos = new C_94584382(super.f_78826675, super.f_31030949, super.f_97691941);
            this.smoothedServerPos = new C_94584382(super.f_78826675, super.f_31030949, super.f_97691941);
         }

         if (!UpdateListener.postUpdate(StateTypes.PRE).isCancelled()) {
            super.m_24884718();
            if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
               IBaritone baritoneForPlayer = BaritoneAPI.getProvider().getBaritoneForPlayer(this);
               if (baritoneForPlayer != null) {
                  baritoneForPlayer.getGameEventHandler().onPlayerUpdate(new PlayerUpdateEvent(EventState.PRE));
               }
            }
         }

         if (super.f_47825615) {
            this.lastGroundY = super.f_31030949;
            this.onGroundTicks++;
            this.airTicks = 0;
         } else {
            this.airTicks++;
            this.onGroundTicks = 0;
         }

         if (UpdateListener.postUpdate(StateTypes.POST).isCancelled()) {
            return;
         }

         if (this.m_38054694()) {
            this.f_92520382.m_43500316(new C_04602016(super.f_80130373, super.f_03549461, super.f_47825615));
            this.f_92520382.m_43500316(new C_74445000(super.f_33223369, super.f_21699669, this.f_92990329.f_92317429, this.f_92990329.f_28813338));
         } else {
            this.onUpdateWalkingPlayer(true);
         }
      }
   }

   @Inject(method = "m_24884718()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$tick$2(CallbackInfo ci) {
      this.augustus$patch$LocalClientPlayerEntity$tick();
      ci.cancel();
   }

   public void augustus$patch$LocalClientPlayerEntity$sendMessage(C_95231345 component) {
      this.f_86424128.ingameGUI.m_20387035().m_01836522(component);
   }

   @Inject(method = "m_28323918(Lnet/minecraft/unmapped/C_95231345;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$sendMessage$3(C_95231345 value, CallbackInfo ci) {
      this.augustus$patch$LocalClientPlayerEntity$sendMessage(value);
      ci.cancel();
   }

   public void augustus$patch$LocalClientPlayerEntity$swingArm() {
      ((LocalClientPlayerEntityAdded)this.f_86424128.f_28396371).resetTicksSinceLastSwing();
      EventSwing event = SwingListener.onSwing();
      if (!super.f_02492148 || super.f_06061990 >= this.m_81297517() / 2 || super.f_06061990 < 0) {
         if (!event.cancelClientSwing()) {
            super.f_06061990 = -1;
            super.f_02492148 = true;
         }

         if (super.f_94306729 instanceof C_70668269) {
            ((C_70668269)super.f_94306729).m_55398598().m_67399431(this, new C_44929569(this, 0));
         }
      }

      if (!event.cancelServerSwing()) {
         if (ViaAugustus.targetProtocolVersion.olderThanOrEqualTo(ProtocolVersion.v1_8)) {
            this.f_92520382.m_43500316(new C_48895263());
         } else {
            this.f_92520382.m_43500316(new C0APacketSwingHand(EnumHand.MAIN_HAND));
         }
      }
   }

   @Inject(method = "m_68509015()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$swingArm$4(CallbackInfo ci) {
      this.augustus$patch$LocalClientPlayerEntity$swingArm();
      ci.cancel();
   }

   public void augustus$patch$LocalClientPlayerEntity$serverTickAi() {
      super.m_86516838();
      if (this.m_29335142()) {
         super.f_33223369 = this.f_92990329.f_54482307;
         super.f_21699669 = this.f_92990329.f_81168741;
         super.f_69621501 = this.f_92990329.f_92317429;
         this.f_11999391 = this.f_67908378;
         this.f_67640190 = this.f_96860657;
         this.f_96860657 = (float)(this.f_96860657 + (Augustus.getInstance().getYawPitchHelper().realPitch - this.f_96860657) * 0.5);
         this.f_67908378 = (float)(this.f_67908378 + (Augustus.getInstance().getYawPitchHelper().realYaw - this.f_67908378) * 0.5);
      }
   }

   @Inject(method = "m_86516838()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$serverTickAi$5(CallbackInfo ci) {
      this.augustus$patch$LocalClientPlayerEntity$serverTickAi();
      ci.cancel();
   }

   public void augustus$patch$LocalClientPlayerEntity$addCritParticles(C_42232651 entity) {
      if (!Augustus.getInstance().getModuleManager().attackEffects.isToggled() && entity.m_27036738() != this.f_86424128.f_28396371.m_27036738()) {
         this.f_86424128.f_49464910.m_71848545(entity, C_53395757.f_80134774);
      }
   }

   @Inject(method = "m_68627031(Lnet/minecraft/unmapped/C_42232651;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$addCritParticles$6(C_42232651 value, CallbackInfo ci) {
      this.augustus$patch$LocalClientPlayerEntity$addCritParticles(value);
      ci.cancel();
   }

   public void augustus$patch$LocalClientPlayerEntity$addMessage(C_95231345 component) {
      this.f_86424128.ingameGUI.m_20387035().m_01836522(component);
   }

   @Inject(method = "m_83523863(Lnet/minecraft/unmapped/C_95231345;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$addMessage$7(C_95231345 value, CallbackInfo ci) {
      this.augustus$patch$LocalClientPlayerEntity$addMessage(value);
      ci.cancel();
   }

   public void augustus$patch$LocalClientPlayerEntity$addEnchantedCritParticles(C_42232651 entity) {
      if (!Augustus.getInstance().getModuleManager().attackEffects.isToggled() && entity.m_27036738() != this.f_86424128.f_28396371.m_27036738()) {
         this.f_86424128.f_49464910.m_71848545(entity, C_53395757.f_15037322);
      }
   }

   @Inject(method = "m_13534601(Lnet/minecraft/unmapped/C_42232651;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$addEnchantedCritParticles$8(C_42232651 value, CallbackInfo ci) {
      this.augustus$patch$LocalClientPlayerEntity$addEnchantedCritParticles(value);
      ci.cancel();
   }

   @Inject(
      method = "<init>(Lnet/minecraft/client/Minecraft;Lnet/minecraft/unmapped/C_64041439;Lnet/minecraft/unmapped/C_88014908;Lnet/minecraft/unmapped/C_00535600;)V",
      at = @At("CTOR_HEAD"),
      require = 0
   )
   private void augustus$initFields$0(Minecraft mc, C_64041439 value, C_88014908 value2, C_00535600 value3, CallbackInfo ci) {
      this.serverPosLerpSteps = 3;
      this.forceStopSprint = false;
      this.sprintResetSilent = false;
      this.sprintResetWTap = false;
      this.sprintResetSTap = false;
      this.serverPos = new C_94584382(0.0, 0.0, 0.0);
      this.prevServerPos = new C_94584382(0.0, 0.0, 0.0);
      this.renderServerPos = new C_94584382(0.0, 0.0, 0.0);
      this.prevRenderServerPos = new C_94584382(0.0, 0.0, 0.0);
   }
}
