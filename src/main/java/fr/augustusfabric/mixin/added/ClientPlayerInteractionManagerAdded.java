package fr.augustusfabric.mixin.added;

import de.florianmichael.dietrichevents2.StateTypes;
import net.augustus.ClientManagers;
import net.augustus.events.BlockPlaceStage;
import net.augustus.events.EventManager;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.BlockBreakListener;
import net.augustus.events.listeners.BlockPlaceListener;
import net.augustus.utils.TimeHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_00535600;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_21412062;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34267874;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_75957563;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88033048;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_98608386;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_94816707.C_11587539;
import net.minecraft.unmapped.C_98608386.C_61305662;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_34267874.class)
public abstract class ClientPlayerInteractionManagerAdded extends C_34267874 {
   protected ClientPlayerInteractionManagerAdded() {
      super((net.minecraft.client.Minecraft)null, (net.minecraft.unmapped.C_88014908)null);
   }

   @Shadow @Final private net.minecraft.unmapped.C_88014908 f_01138942;
   @Shadow private net.minecraft.unmapped.C_06007608.C_36868821 f_14768439;
   @Shadow @Final private net.minecraft.client.Minecraft f_17565231;
   @Shadow private net.minecraft.unmapped.C_88708284 f_33630533;
   @Shadow private float f_45530888;
   @Shadow private float f_65470646;
   @Shadow private int f_74318294;
   @Shadow protected abstract boolean m_05927187(net.minecraft.unmapped.C_32594356 value);

   public TimeHelper timeHelper;

   public void abortBlockBreaking(boolean flag) {
      if (flag) {
         this.f_01138942.m_43500316(new C_98608386(C_61305662.f_77610326, this.f_51411759, C_28786548.f_49145803));
         this.f_65470646 = 0.0F;
         this.f_17565231.f_26407825.m_97254881(this.f_17565231.f_28396371.m_27036738(), this.f_51411759, -1);
      }
   }

   public boolean checkBlockHitDelay(C_32594356 pos) {
      boolean flag = this.f_74318294 > 0;
      int blockHitDelay2 = this.f_74318294;
      if (flag) {
         this.f_74318294--;
      }

      if (ClientManagers.moduleManager.fastBreak.customBlockHitDelay.getValue()
         && ClientManagers.moduleManager.fastBreak.shouldFastBreakBlock(this.f_17565231.f_26407825.m_77852500(pos).m_41958956())
         && blockHitDelay2 <= (int)(5.0 - ClientManagers.moduleManager.fastBreak.blockHitDelay.getValue(true))) {
         flag = false;
      }

      return flag;
   }

   public C_57778754 createClientPlayer(C_64041439 world, C_00535600 statFileWriter) {
      return new C_57778754(this.f_17565231, world, this.f_01138942, statFileWriter);
   }

   public float getCurBlockDamageMP() {
      return this.f_65470646;
   }

   public boolean isHittingBlock() {
      return this.f_02920086;
   }

   public boolean onPlayerDamageBlockWithSlot(C_32594356 pos, C_28786548 facing, int n) {
      this.m_52287065();
      if (this.checkBlockHitDelay(pos)) {
         return true;
      } else if (this.f_14768439.m_86131637() && this.f_17565231.f_26407825.m_03846112().m_17500029(pos)) {
         this.resetBlockHitDelay();
         this.f_01138942.m_43500316(new C_98608386(C_61305662.f_00180718, pos, facing));
         C_34267874.m_75235061(this.f_17565231, this, pos, facing);
         return true;
      } else if (this.m_05927187(pos)) {
         C_81592558 block = this.f_17565231.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            this.f_02920086 = false;
            return false;
         } else {
            ClientManagers.moduleManager.fastBreak.logDebugBreakSpeed(block, pos);
            if (ClientManagers.moduleManager.fastBreak.shouldFastBreakBlock(block)
               && this.f_65470646 >= 0.0F
               && (!(block instanceof C_75957563) || !ClientManagers.moduleManager.fastBreak.ignoreBeds.getValue())
               && (
                  !ClientManagers.moduleManager.fastBreak.onlyWhenBlink.getValue()
                     || ClientManagers.moduleManager.packetHandler.hasQueuedOutgoingPackets()
                     || ClientManagers.moduleManager.packetHandler.isDelayingIncoming()
               )) {
               if (ClientManagers.moduleManager.fastBreak.isInstantBreak(block)) {
                  this.f_65470646 = 2.0F;
               } else {
                  this.f_65470646 = this.f_65470646
                     + block.m_04780401(this.f_17565231.f_28396371, this.f_17565231.f_28396371.f_94306729, pos)
                        * (float)ClientManagers.moduleManager.fastBreak.getBreakSpeedMultiplier(block);
               }
            } else {
               this.f_65470646 = this.f_65470646 + block.m_04780401(this.f_17565231.f_28396371, this.f_17565231.f_28396371.f_94306729, pos);
            }

            if (this.f_45530888 % 4.0F == 0.0F) {
               this.f_17565231
                  .m_08508000()
                  .m_76360080(
                     new C_70106630(
                        new C_22168528(block.f_13889746.m_48793905()),
                        (block.f_13889746.m_48828997() + 1.0F) / 8.0F,
                        block.f_13889746.m_35890820() * 0.5F,
                        pos.m_32364273() + 0.5F,
                        pos.m_62825721() + 0.5F,
                        pos.m_23514936() + 0.5F
                     )
                  );
            }

            this.f_45530888++;
            if (this.f_65470646 >= 1.0F) {
               if (!BlockBreakListener.onBlockBreak().isCancelled()) {
                  this.f_02920086 = false;
                  this.f_01138942.m_43500316(new C_98608386(C_61305662.f_86491769, pos, facing));
                  this.m_30410395(pos, facing);
                  this.f_65470646 = 0.0F;
                  this.f_45530888 = 0.0F;
                  this.resetBlockHitDelay();
               } else {
                  this.f_65470646 = 0.0F;
               }
            }

            this.f_17565231.f_26407825.m_97254881(this.f_17565231.f_28396371.m_27036738(), this.f_51411759, (int)(this.f_65470646 * 10.0F) - 1);
            return true;
         }
      } else {
         return this.m_60676490(pos, facing);
      }
   }

   public void resetBlockHitDelay() {
      this.f_74318294 = 5;
   }

   public void setCurBlockDamageMP(float f) {
      this.f_65470646 = f;
   }

   public boolean augustus$patch$ClientPlayerInteractionManager$useBlock(
      C_57778754 player, C_34399650 world, C_88708284 stack, C_32594356 pos, C_28786548 facing, C_94584382 vec
   ) {
      this.m_52287065();
      float f = (float)(vec.f_96140729 - pos.m_32364273());
      float f2 = (float)(vec.f_95060918 - pos.m_62825721());
      float f3 = (float)(vec.f_88390642 - pos.m_23514936());
      boolean flag = false;
      if (!this.f_17565231.f_26407825.m_03846112().m_17500029(pos)) {
         return false;
      } else {
         if (this.f_14768439 != C_36868821.f_72834269) {
            C_15815210 blockState = world.m_77852500(pos);
            if ((!player.m_40164672() || player.m_68650840() == null) && blockState.m_41958956().m_39069644(world, pos, blockState, player, facing, f, f2, f3)) {
               flag = true;
            }

            if (!flag && stack != null && stack.m_23235460() instanceof C_71827890) {
               C_71827890 item = (C_71827890)stack.m_23235460();
               if ((!ClientManagers.moduleManager.fly.isToggled() || !ClientManagers.moduleManager.fly.mode.getSelectedValue().equals("AirPlace"))
                  && !item.m_65420170(world, pos, facing, player, stack)) {
                  return false;
               }
            }
         }

         this.f_01138942.m_43500316(new C_18902094(pos, facing.m_56607180(), stack, f, f2, f3));
         if (flag || this.f_14768439 == C_36868821.f_72834269) {
            BlockPlaceListener.postBlockPlace(BlockPlaceStage.POST);
            return true;
         } else if (stack == null) {
            return false;
         } else if (this.f_14768439.m_86131637()) {
            int metadata = stack.m_21098843();
            int stackSize = stack.f_60602012;
            boolean flag2 = stack.m_45093273(player, world, pos, facing, f, f2, f3);
            stack.m_88755881(metadata);
            stack.f_60602012 = stackSize;
            if (flag2) {
               BlockPlaceListener.postBlockPlace(BlockPlaceStage.POST);
            }

            return flag2;
         } else {
            boolean flag3 = stack.m_45093273(player, world, pos, facing, f, f2, f3);
            if (flag3) {
               BlockPlaceListener.postBlockPlace(BlockPlaceStage.POST);
            }

            return flag3;
         }
      }
   }

   @Inject(
      method = "m_10759796(Lnet/minecraft/unmapped/C_57778754;Lnet/minecraft/unmapped/C_34399650;Lnet/minecraft/unmapped/C_88708284;Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_28786548;Lnet/minecraft/unmapped/C_94584382;)Z",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$useBlock$0(
      C_57778754 value, C_34399650 value2, C_88708284 value3, C_32594356 value4, C_28786548 value5, C_94584382 value6, CallbackInfoReturnable cir
   ) {
      Boolean result = this.augustus$patch$ClientPlayerInteractionManager$useBlock(value, value2, value3, value4, value5, value6);
      cir.setReturnValue(result);
   }

   public void augustus$patch$ClientPlayerInteractionManager$attackEntity(C_40996800 player, C_42232651 entity) {
      AttackEntityListener.onAttackEntity(entity, StateTypes.PRE);
      this.m_52287065();
      this.f_01138942.m_43500316(new C_94816707(entity, C_11587539.f_13181237));
      if (entity instanceof C_74425583 && ((C_74425583)entity).f_51635995 == 0 && System.currentTimeMillis() - entity.lastDamageAttackTime > 225L) {
         entity.lastDamageAttackTime = System.currentTimeMillis();
      }

      if (entity instanceof C_74425583) {
         entity.lastAttackTime = System.currentTimeMillis();
      }

      AttackEntityListener.onAttackEntity(entity, StateTypes.POST);
      if (this.f_14768439 != C_36868821.f_72834269) {
         player.m_09197368(entity);
         if (player instanceof C_57778754) {
            this.f_17565231.f_28396371.resetTicksSinceLastSwing();
         }
      }
   }

   @Inject(method = "m_41462154(Lnet/minecraft/unmapped/C_40996800;Lnet/minecraft/unmapped/C_42232651;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$attackEntity$1(C_40996800 value, C_42232651 value2, CallbackInfo ci) {
      this.augustus$patch$ClientPlayerInteractionManager$attackEntity(value, value2);
      ci.cancel();
   }

   public C_88708284 augustus$patch$ClientPlayerInteractionManager$clickSlot(int n, int n2, int n3, int n4, C_40996800 player) {
      short nextTransactionID = player.f_25936683.m_70406153(player.f_29439708);

      C_88708284 stack;
      try {
         stack = player.f_25936683.m_52631380(n2, n3, n4, player);
      } catch (IndexOutOfBoundsException e) {
         EventManager.reportException(new RuntimeException(player.f_25936683 + " " + n + " " + n2 + " " + n3 + " " + n4, e));
         return null;
      }

      this.f_01138942.m_43500316(new C_88033048(n, n2, n3, n4, stack, nextTransactionID));
      return stack;
   }

   @Inject(
      method = "m_01117962(IIIILnet/minecraft/unmapped/C_40996800;)Lnet/minecraft/unmapped/C_88708284;",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$clickSlot$2(int n, int n2, int n3, int n4, C_40996800 value, CallbackInfoReturnable cir) {
      C_88708284 value2 = this.augustus$patch$ClientPlayerInteractionManager$clickSlot(n, n2, n3, n4, value);
      cir.setReturnValue(value2);
   }

   public boolean augustus$patch$ClientPlayerInteractionManager$startMiningBlock(C_32594356 pos, C_28786548 facing) {
      if (this.f_14768439.m_95922956()) {
         if (this.f_14768439 == C_36868821.f_72834269) {
            return false;
         }

         if (!this.f_17565231.f_28396371.m_21240230()) {
            C_81592558 block = this.f_17565231.f_26407825.m_77852500(pos).m_41958956();
            C_88708284 currentEquippedItem = this.f_17565231.f_28396371.m_01577449();
            if (currentEquippedItem == null) {
               return false;
            }

            if (!currentEquippedItem.m_68410444(block)) {
               return false;
            }
         }
      }

      if (!this.f_17565231.f_26407825.m_03846112().m_17500029(pos)) {
         return false;
      } else {
         if (this.f_14768439.m_86131637()) {
            this.f_01138942.m_43500316(new C_98608386(C_61305662.f_00180718, pos, facing));
            C_34267874.m_75235061(this.f_17565231, this, pos, facing);
            this.resetBlockHitDelay();
         } else if (!this.f_02920086 || !this.m_05927187(pos)) {
            if (this.f_02920086) {
               this.f_01138942.m_43500316(new C_98608386(C_61305662.f_77610326, this.f_51411759, facing));
            }

            this.f_01138942.m_43500316(new C_98608386(C_61305662.f_00180718, pos, facing));
            C_81592558 block2 = this.f_17565231.f_26407825.m_77852500(pos).m_41958956();
            boolean flag = block2.m_80029306() != C_89604096.f_74758574;
            if (flag && this.f_65470646 == 0.0F) {
               block2.m_47302500(this.f_17565231.f_26407825, pos, this.f_17565231.f_28396371);
            }

            if (!flag || !(block2.m_04780401(this.f_17565231.f_28396371, this.f_17565231.f_28396371.f_94306729, pos) >= 1.0F)) {
               this.f_02920086 = true;
               this.f_51411759 = pos;
               this.f_33630533 = this.f_17565231.f_28396371.m_68650840();
               this.f_65470646 = 0.0F;
               this.f_45530888 = 0.0F;
               this.f_17565231.f_26407825.m_97254881(this.f_17565231.f_28396371.m_27036738(), this.f_51411759, (int)(this.f_65470646 * 10.0F) - 1);
            } else if (!BlockBreakListener.onBlockBreak().isCancelled()) {
               this.m_30410395(pos, facing);
            }
         }

         return true;
      }
   }

   @Inject(method = "m_60676490(Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_28786548;)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$startMiningBlock$3(C_32594356 value, C_28786548 value2, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$ClientPlayerInteractionManager$startMiningBlock(value, value2);
      cir.setReturnValue(result);
   }

   public void augustus$patch$ClientPlayerInteractionManager$updateSelectedHotbarSlot() {
      int currentItem = this.f_17565231.f_28396371.f_29439708.f_13682807;
      if (currentItem != this.f_08673889) {
         this.f_08673889 = currentItem;
         this.f_01138942.m_43500316(new C_21412062(this.f_08673889));
         this.timeHelper.reset();
      }
   }

   @Inject(method = "m_52287065()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$updateSelectedHotbarSlot$4(CallbackInfo ci) {
      this.augustus$patch$ClientPlayerInteractionManager$updateSelectedHotbarSlot();
      ci.cancel();
   }

   public boolean augustus$patch$ClientPlayerInteractionManager$tickBlockMining(C_32594356 pos, C_28786548 facing) {
      this.m_52287065();
      if (this.checkBlockHitDelay(pos)) {
         return true;
      } else if (this.f_14768439.m_86131637() && this.f_17565231.f_26407825.m_03846112().m_17500029(pos)) {
         this.resetBlockHitDelay();
         this.f_01138942.m_43500316(new C_98608386(C_61305662.f_00180718, pos, facing));
         C_34267874.m_75235061(this.f_17565231, this, pos, facing);
         return true;
      } else if (this.m_05927187(pos)) {
         C_81592558 block = this.f_17565231.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            this.f_02920086 = false;
            return false;
         } else {
            ClientManagers.moduleManager.fastBreak.logDebugBreakSpeed(block, pos);
            if (ClientManagers.moduleManager.fastBreak.shouldFastBreakBlock(block)
               && this.f_65470646 >= 0.0F
               && (!(block instanceof C_75957563) || !ClientManagers.moduleManager.fastBreak.ignoreBeds.getValue())
               && (
                  !ClientManagers.moduleManager.fastBreak.onlyWhenBlink.getValue()
                     || ClientManagers.moduleManager.packetHandler.hasQueuedOutgoingPackets()
                     || ClientManagers.moduleManager.packetHandler.isDelayingIncoming()
               )) {
               if (ClientManagers.moduleManager.fastBreak.isInstantBreak(block)) {
                  this.f_65470646 = 2.0F;
               } else {
                  this.f_65470646 = this.f_65470646
                     + block.m_04780401(this.f_17565231.f_28396371, this.f_17565231.f_28396371.f_94306729, pos)
                        * (float)ClientManagers.moduleManager.fastBreak.getBreakSpeedMultiplier(block);
               }
            } else {
               this.f_65470646 = this.f_65470646 + block.m_04780401(this.f_17565231.f_28396371, this.f_17565231.f_28396371.f_94306729, pos);
            }

            if (this.f_45530888 % 4.0F == 0.0F) {
               this.f_17565231
                  .m_08508000()
                  .m_76360080(
                     new C_70106630(
                        new C_22168528(block.f_13889746.m_48793905()),
                        (block.f_13889746.m_48828997() + 1.0F) / 8.0F,
                        block.f_13889746.m_35890820() * 0.5F,
                        pos.m_32364273() + 0.5F,
                        pos.m_62825721() + 0.5F,
                        pos.m_23514936() + 0.5F
                     )
                  );
            }

            this.f_45530888++;
            if (this.f_65470646 >= 1.0F) {
               if (!BlockBreakListener.onBlockBreak().isCancelled()) {
                  this.f_02920086 = false;
                  this.f_01138942.m_43500316(new C_98608386(C_61305662.f_86491769, pos, facing));
                  this.m_30410395(pos, facing);
                  this.f_65470646 = 0.0F;
                  this.f_45530888 = 0.0F;
                  this.resetBlockHitDelay();
               } else {
                  this.f_65470646 = 0.0F;
               }
            }

            this.f_17565231.f_26407825.m_97254881(this.f_17565231.f_28396371.m_27036738(), this.f_51411759, (int)(this.f_65470646 * 10.0F) - 1);
            return true;
         }
      } else {
         return this.m_60676490(pos, facing);
      }
   }

   @Inject(method = "m_16761237(Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_28786548;)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$tickBlockMining$5(C_32594356 value, C_28786548 value2, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$ClientPlayerInteractionManager$tickBlockMining(value, value2);
      cir.setReturnValue(result);
   }

   @Inject(method = "<init>(Lnet/minecraft/client/Minecraft;Lnet/minecraft/unmapped/C_88014908;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(Minecraft mc, C_88014908 value, CallbackInfo ci) {
      this.timeHelper = new TimeHelper();
   }
}
