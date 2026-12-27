package fr.augustusfabric.mixin.added;

import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.AttackSlowdownStage;
import net.augustus.events.EventAttackSlowdown;
import net.augustus.events.EventSprint;
import net.augustus.events.SprintEventType;
import net.augustus.events.listeners.AttackSlowdownListener;
import net.augustus.events.listeners.NoClipListener;
import net.augustus.events.listeners.SprintListener;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_23060071;
import net.minecraft.unmapped.C_23805538;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_57526564;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_72633554;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_82850287;
import net.minecraft.unmapped.C_83334639;
import net.minecraft.unmapped.C_87137557;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_95106612;
import net.minecraft.unmapped.C_95236836;
import net.minecraft.unmapped.C_97595263;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_40996800.class)
public abstract class PlayerEntityAdded extends C_40996800 {
   protected PlayerEntityAdded() {
      super((net.minecraft.unmapped.C_64041439)null, (com.mojang.authlib.GameProfile)null);
   }

   @Shadow private int f_27495505;
   @Shadow private int f_28438659;
   @Shadow private net.minecraft.unmapped.C_32594356 f_54572086;
   @Shadow private boolean f_74930701;
   @Shadow private net.minecraft.unmapped.C_88708284 f_80874821;
   @Shadow public abstract float getCurrentHealth();
   @Shadow protected abstract boolean m_29153887();
   @Shadow protected abstract void m_84879541(net.minecraft.unmapped.C_42232651 value);

   public float getSpeedInAir() {
      return this.f_76552083;
   }

   public void setItemInUseCount(int n) {
      this.f_28438659 = n;
   }

   public void setSpeedInAir(float f) {
      this.f_76552083 = f;
   }

   public void setSpeedOnGround(float f) {
      this.f_57752812 = f;
   }

   public String getDisplayNameString() {
      return C_97595263.m_12027240(this.m_00786958(), this.m_98997855()) + C_49122968.f_97748739;
   }

   public boolean isBaby() {
      return Augustus.getInstance().getModuleManager().child.isToggled();
   }

   public boolean augustus$patch$PlayerEntity$hasReducedDebugInfo() {
      return !Augustus.getInstance().getModuleManager().fixes.isNoReducedDebugInfoEnabled() && this.f_74930701;
   }

   @Inject(method = "m_27409739()Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$hasReducedDebugInfo$0(CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$PlayerEntity$hasReducedDebugInfo();
      cir.setReturnValue(result);
   }

   public void augustus$patch$PlayerEntity$tick() {
      super.f_95719371 = this.m_13836848();
      if (((Object)this) instanceof C_57778754) {
         NoClipListener.postNoClip();
      }

      if (this.m_13836848()) {
         super.f_47825615 = false;
      }

      if (this.f_80874821 != null) {
         C_88708284 currentItem = this.f_29439708.m_27760697();
         if (currentItem == this.f_80874821) {
            if (this.f_28438659 <= 25 && this.f_28438659 % 4 == 0) {
               this.m_07149875(currentItem, 5);
            }

            if (--this.f_28438659 == 0 && !super.f_94306729.f_50876584) {
               this.m_29672330();
            }
         } else {
            if (((Object)this) instanceof C_57778754) {
               ClientManagers.moduleManager.killAura.itemUseCleared = true;
            }

            this.m_76118449();
         }
      }

      if (this.f_27073169 > 0) {
         this.f_27073169--;
      }

      if (this.m_18110524()) {
         this.f_27495505++;
         if (this.f_27495505 > 100) {
            this.f_27495505 = 100;
         }

         if (!super.f_94306729.f_50876584) {
            if (!this.m_29153887()) {
               this.m_04784886(true, true, false);
            } else if (super.f_94306729.m_55681841()) {
               this.m_04784886(false, true, true);
            }
         }
      } else if (this.f_27495505 > 0) {
         this.f_27495505++;
         if (this.f_27495505 >= 110) {
            this.f_27495505 = 0;
         }
      }

      if (((Object)this) instanceof C_57778754) {
         ((C_57778754)((Object)this)).ticksSinceLastSwing++;
      }

      super.m_24884718();
      if (!super.f_94306729.f_50876584 && this.f_25936683 != null && !this.f_25936683.m_85465282(this)) {
         this.m_13107648();
         this.f_25936683 = this.f_67740326;
      }

      if (this.m_52552341() && this.f_77844715.f_26706858) {
         this.m_29805310();
      }

      this.f_99890177 = this.f_22466577;
      this.f_62909408 = this.f_60272612;
      this.f_49011524 = this.f_22361063;
      double d = super.f_78826675 - this.f_22466577;
      double d2 = super.f_31030949 - this.f_60272612;
      double d3 = super.f_97691941 - this.f_22361063;
      double d4 = 10.0;
      if (d > d4) {
         this.f_99890177 = this.f_22466577 = super.f_78826675;
      }

      if (d3 > d4) {
         this.f_49011524 = this.f_22361063 = super.f_97691941;
      }

      if (d2 > d4) {
         this.f_62909408 = this.f_60272612 = super.f_31030949;
      }

      if (d < -d4) {
         this.f_99890177 = this.f_22466577 = super.f_78826675;
      }

      if (d3 < -d4) {
         this.f_49011524 = this.f_22361063 = super.f_97691941;
      }

      if (d2 < -d4) {
         this.f_62909408 = this.f_60272612 = super.f_31030949;
      }

      this.f_22466577 += d * 0.25;
      this.f_22361063 += d3 * 0.25;
      this.f_60272612 += d2 * 0.25;
      if (super.f_03824457 == null) {
         this.f_54572086 = null;
      }

      if (!super.f_94306729.f_50876584) {
         this.f_26908852.m_20638750(this);
         this.m_54509024(C_95106612.f_84209338);
         if (this.m_48190713()) {
            this.m_54509024(C_95106612.f_88767999);
         }
      }

      double d5 = C_45510667.m_07556073(super.f_78826675, -2.9999999E7, 2.9999999E7);
      double d6 = C_45510667.m_07556073(super.f_97691941, -2.9999999E7, 2.9999999E7);
      if (d5 != super.f_78826675 || d6 != super.f_97691941) {
         this.m_70517412(d5, super.f_31030949, d6);
      }
   }

   @Inject(method = "m_24884718()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$tick$1(CallbackInfo ci) {
      this.augustus$patch$PlayerEntity$tick();
      ci.cancel();
   }

   public void augustus$patch$PlayerEntity$mobTick() {
      if (this.f_46991204 > 0) {
         this.f_46991204--;
      }

      if (super.f_94306729.m_94969461() == C_57526564.f_55214254 && super.f_94306729.m_18124683().m_13095293("naturalRegeneration")) {
         if (this.getCurrentHealth() < this.m_42484344() && super.f_41909716 % 20 == 0) {
            this.m_36201314(1.0F);
         }

         if (this.f_26908852.m_67730114() && super.f_41909716 % 10 == 0) {
            this.f_26908852.m_22865361(this.f_26908852.m_29515665() + 1);
         }
      }

      this.f_29439708.m_69291851();
      this.f_50213638 = this.f_03780072;
      super.m_11642923();
      C_87137557 entityAttribute = this.m_62786131(C_82850287.f_78205111);
      if (!super.f_94306729.f_50876584) {
         entityAttribute.m_98879717(this.f_77844715.m_91400950());
      }

      super.f_12506421 = this.f_76552083;
      EventSprint event = SprintListener.postSprint(SprintEventType.JUMP_SPRINT);
      if (this.m_27780286() || event.isOmniJumpSprint()) {
         super.f_12506421 = (float)(super.f_12506421 + this.f_76552083 * 0.3);
      }

      this.m_92709275((float)entityAttribute.m_00130811());
      float f = C_45510667.m_14578936(super.f_24826402 * super.f_24826402 + super.f_21201587 * super.f_21201587);
      float f2 = (float)(Math.atan(-super.f_35148123 * 0.2F) * 15.0);
      if (f > 0.1F) {
         f = 0.1F;
      }

      if (!super.f_47825615 || this.getCurrentHealth() <= 0.0F) {
         f = 0.0F;
      }

      if (super.f_47825615 || this.getCurrentHealth() <= 0.0F) {
         f2 = 0.0F;
      }

      this.f_03780072 = this.f_03780072 + (f - this.f_03780072) * 0.4F;
      super.f_66910494 = super.f_66910494 + (f2 - super.f_66910494) * 0.8F;
      if (this.getCurrentHealth() > 0.0F && !this.m_13836848()) {
         Object obj = null;
         if (super.f_03824457 != null && !super.f_03824457.f_42219270) {
            obj = this.m_41837471().m_15856033(super.f_03824457.m_41837471()).m_76425512(1.0, 0.0, 1.0);
         } else {
            obj = this.m_41837471().m_76425512(1.0, 0.5, 1.0);
         }

         List list = super.f_94306729.m_31939869(this, (C_82690114)obj);

         for (int i = 0; i < list.size(); i++) {
            C_42232651 entity = (C_42232651)list.get(i);
            if (!entity.f_42219270) {
               this.m_84879541(entity);
            }
         }
      }
   }

   @Inject(method = "m_11642923()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$mobTick$2(CallbackInfo ci) {
      this.augustus$patch$PlayerEntity$mobTick();
      ci.cancel();
   }

   public float augustus$patch$PlayerEntity$getMiningSpeed(C_81592558 block) {
      float strVsBlock = this.f_29439708.m_51990427(block);
      if (strVsBlock > 1.0F) {
         int efficiencyModifier = C_47465897.m_36663327(this);
         C_88708284 currentItem = this.f_29439708.m_27760697();
         if (efficiencyModifier > 0 && currentItem != null) {
            strVsBlock += efficiencyModifier * efficiencyModifier + 1;
         }
      }

      boolean flag = ClientManagers.moduleManager.fastBreak.shouldFastBreakBlock(block);
      if (this.m_27258118(C_26934808.f_17080843) || flag && ClientManagers.moduleManager.fastBreak.getArtificialMiningSpeedEffect(block) > 0.0) {
         int n = flag && ClientManagers.moduleManager.fastBreak.getArtificialMiningSpeedEffect(block) > 0.0
            ? (int)ClientManagers.moduleManager.fastBreak.getArtificialMiningSpeedEffect(block)
            : 0;
         if (this.m_27258118(C_26934808.f_17080843)) {
            n += this.m_71815087(C_26934808.f_17080843).m_93377630() + 1;
         }

         strVsBlock *= 1.0F + n * 0.2F;
      }

      if (this.m_27258118(C_26934808.f_69062312) && (!flag || !ClientManagers.moduleManager.fastBreak.ignoreMiningFatigue.getValue())) {
         float f = 1.0F;
         switch (this.m_71815087(C_26934808.f_69062312).m_93377630()) {
            case 0:
               f = 0.3F;
               break;
            case 1:
               f = 0.09F;
               break;
            case 2:
               f = 0.0027F;
               break;
            case 3:
            default:
               f = 8.1E-4F;
         }

         strVsBlock *= f;
      }

      if (this.m_52586232(C_89604096.f_99458234) && !C_47465897.m_42775109(this)) {
         strVsBlock /= 5.0F;
      }

      if (!super.f_47825615) {
         if (flag && ClientManagers.moduleManager.fastBreak.isCustomInAirMultiplierEnabled(block)) {
            return strVsBlock * (float)ClientManagers.moduleManager.fastBreak.getInAirMultiplier(block);
         }

         strVsBlock /= 5.0F;
      }

      return strVsBlock;
   }

   @Inject(method = "m_53120244(Lnet/minecraft/unmapped/C_81592558;)F", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getMiningSpeed$3(C_81592558 value, CallbackInfoReturnable cir) {
      Float result = this.augustus$patch$PlayerEntity$getMiningSpeed(value);
      cir.setReturnValue(result);
   }

   public void augustus$patch$PlayerEntity$attack(C_42232651 entity) {
      if (entity.m_47599957() && !entity.m_32024106(this)) {
         float attributeValue = (float)this.m_62786131(C_82850287.f_68007132).m_00130811();
         int n = 0;
         float f = 0.0F;
         if (entity instanceof C_74425583) {
            f = C_47465897.m_85323163(this.m_68650840(), ((C_74425583)entity).m_21719049());
         } else {
            f = C_47465897.m_85323163(this.m_68650840(), C_23060071.f_05998101);
         }

         if (((Object)this) instanceof C_57778754) {
            ((C_57778754)((Object)this)).resetTicksSinceLastSwing();
         }

         n += C_47465897.m_81396724(this);
         if (this.m_27780286()) {
            n++;
         }

         if (attributeValue > 0.0F || f > 0.0F) {
            boolean flag = super.f_80036488 > 0.0F
               && !super.f_47825615
               && !this.m_05676876()
               && !this.m_26067036()
               && !this.m_27258118(C_26934808.f_80991810)
               && super.f_03824457 == null
               && entity instanceof C_74425583;
            if (flag && attributeValue > 0.0F) {
               attributeValue *= 1.5F;
            }

            attributeValue += f;
            boolean flag2 = false;
            int fireAspectModifier = C_47465897.m_06994827(this);
            if (entity instanceof C_74425583 && fireAspectModifier > 0 && !entity.m_52552341()) {
               flag2 = true;
               entity.m_18799204(1);
            }

            double motionX2 = entity.f_24826402;
            double motionY2 = entity.f_35148123;
            double motionZ2 = entity.f_21201587;
            if (entity.m_40469716(C_83334639.m_67181721(this), attributeValue)) {
               if (n > 0) {
                  entity.m_35111817(
                     -C_45510667.m_61414107(super.f_80130373 * (float) Math.PI / 180.0F) * n * 0.5F,
                     0.1,
                     C_45510667.m_64246150(super.f_80130373 * (float) Math.PI / 180.0F) * n * 0.5F
                  );
                  EventAttackSlowdown event = AttackSlowdownListener.onAttackSlowdown(AttackSlowdownStage.FIRST);
                  super.f_24826402 = super.f_24826402 * event.getSlowDownFactor();
                  super.f_21201587 = super.f_21201587 * event.getSlowDownFactor();
                  this.m_48388745(event.isSprint());
                  ClientManagers.moduleManager.velocity.attackSlowdownCount++;
               } else {
                  EventAttackSlowdown event2 = AttackSlowdownListener.onAttackSlowdown(AttackSlowdownStage.SECOND);
                  if (event2.isApplySecondStage()) {
                     super.f_24826402 = super.f_24826402 * event2.getSlowDownFactor();
                     super.f_21201587 = super.f_21201587 * event2.getSlowDownFactor();
                     this.m_48388745(event2.isSprint());
                     ClientManagers.moduleManager.velocity.attackSlowdownCount++;
                  }
               }

               if (entity instanceof C_49202226 && entity.f_33245636) {
                  ((C_49202226)entity).f_70275341.m_61088315(new C_27971442(entity));
                  entity.f_33245636 = false;
                  entity.f_24826402 = motionX2;
                  entity.f_35148123 = motionY2;
                  entity.f_21201587 = motionZ2;
               }

               if (flag) {
                  this.m_68627031(entity);
               }

               if (f > 0.0F) {
                  this.m_13534601(entity);
               }

               if (attributeValue >= 18.0F) {
                  this.m_54509024(C_95236836.f_00332995);
               }

               this.m_47011519(entity);
               if (entity instanceof C_74425583) {
                  C_47465897.m_81879165((C_74425583)entity, this);
               }

               C_47465897.m_23389572(this, entity);
               C_88708284 currentEquippedItem = this.m_01577449();
               Object obj = entity;
               if (entity instanceof C_23805538) {
                  C_72633554 entityDragonObj = ((C_23805538)entity).f_53833258;
                  if (entityDragonObj instanceof C_74425583) {
                     obj = (C_74425583)entityDragonObj;
                  }
               }

               if (currentEquippedItem != null && obj instanceof C_74425583) {
                  currentEquippedItem.m_51676596((C_74425583)obj, this);
                  if (currentEquippedItem.f_60602012 <= 0) {
                     this.m_59400529();
                  }
               }

               if (entity instanceof C_74425583) {
                  this.m_04336590(C_95106612.f_14420982, Math.round(attributeValue * 10.0F));
                  if (fireAspectModifier > 0) {
                     entity.m_18799204(fireAspectModifier * 4);
                  }
               }

               this.m_60677266(0.3F);
            } else if (flag2) {
               entity.m_29805310();
            }
         }
      }
   }

   @Inject(method = "m_09197368(Lnet/minecraft/unmapped/C_42232651;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$attack$4(C_42232651 value, CallbackInfo ci) {
      this.augustus$patch$PlayerEntity$attack(value);
      ci.cancel();
   }

   public void augustus$patch$PlayerEntity$moveRelative(float f, float f2) {
      double posX2 = super.f_78826675;
      double posY2 = super.f_31030949;
      double posZ2 = super.f_97691941;
      if (this.f_77844715.f_86452611 && super.f_03824457 == null) {
         double motionY2 = super.f_35148123;
         float jumpMovementFactor2 = super.f_12506421;
         super.f_12506421 = this.f_77844715.m_70538752() * (this.m_27780286() ? 2 : 1);
         super.m_52468627(f, f2);
         super.f_35148123 = motionY2 * 0.6;
         super.f_12506421 = jumpMovementFactor2;
      } else {
         if (this.m_26067036()
            && !this.m_38054694()
            && ClientManagers.moduleManager.jesus.isToggled()
            && ClientManagers.moduleManager.jesus.mode.getSelectedValue().equals("1.13")) {
            double yCoord = this.m_17149604(super.f_03549461, super.f_80130373).f_95060918;
            double d = yCoord < -0.2 ? 0.085 : 0.06;
            if (yCoord <= 0.0
               || super.f_69621501
               || !(
                  super.f_94306729.m_77852500(new C_32594356(super.f_78826675, super.f_31030949 + 1.0 - 0.1, super.f_97691941)).m_41958956() instanceof C_13709197
               )) {
               super.f_35148123 = super.f_35148123 + (yCoord - super.f_35148123) * d;
            }
         }

         super.m_52468627(f, f2);
      }

      this.m_78178389(super.f_78826675 - posX2, super.f_31030949 - posY2, super.f_97691941 - posZ2);
   }

   @Inject(method = "m_52468627(FF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$moveRelative$5(float f, float f2, CallbackInfo ci) {
      this.augustus$patch$PlayerEntity$moveRelative(f, f2);
      ci.cancel();
   }
}
