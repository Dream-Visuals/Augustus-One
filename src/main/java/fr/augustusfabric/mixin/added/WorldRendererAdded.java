package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.optifine.CloudRenderer;
import java.util.Random;
import net.augustus.ClientManagers;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_53396390;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_75630531;
import net.minecraft.unmapped.C_81227335;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_24384787.class)
public abstract class WorldRendererAdded extends C_24384787 {
   protected WorldRendererAdded() {
      super((net.minecraft.client.Minecraft)null);
   }

   @Shadow @Final private java.util.Map f_22800612;
   @Shadow private net.minecraft.unmapped.C_34399650 f_61719522;
   @Shadow @Final private net.minecraft.client.Minecraft f_73590604;
   @Shadow protected abstract net.minecraft.unmapped.C_47540058 m_76705563(int n, boolean flag, double d, double d2, double d3, double d4, double d5, double d6, int[] ns);
   @Shadow protected abstract void m_80872258(net.minecraft.unmapped.C_53395757 value, double d, double d2, double d3, double d4, double d5, double d6, int[] ns);

   public boolean firstWorldLoad;
   public CloudRenderer cloudRenderer;

   public void checkFirstWorldLoad() {
      if (this.firstWorldLoad) {
         this.m_12518137();
         this.firstWorldLoad = false;
      }
   }

   public void resetClouds() {
      this.cloudRenderer.reset();
   }

   public void augustus$patch$WorldRenderer$playRecordMusic(String str, C_32594356 pos) {
      C_53396390 sound = (C_53396390)this.f_22800612.get(pos);
      if (sound != null) {
         this.f_73590604.m_08508000().m_46369840(sound);
         this.f_22800612.remove(pos);
      }

      if (str != null) {
         C_81227335 record = C_81227335.m_96926045(str);
         if (record != null) {
            this.f_73590604.ingameGUI.m_93993538(record.m_63451030());
         }

         C_70106630 positionedSoundRecord = C_70106630.m_81380250(new C_22168528(str), pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
         this.f_22800612.put(pos, positionedSoundRecord);
         this.f_73590604.m_08508000().m_76360080(positionedSoundRecord);
      }
   }

   @Inject(method = "m_78544400(Ljava/lang/String;Lnet/minecraft/unmapped/C_32594356;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$playRecordMusic$0(String str, C_32594356 value, CallbackInfo ci) {
      this.augustus$patch$WorldRenderer$playRecordMusic(str, value);
      ci.cancel();
   }

   public void augustus$patch$WorldRenderer$doEvent(C_40996800 player, int n, C_32594356 pos, int n2) {
      Random rand = this.f_61719522.f_33453426;
      switch (n) {
         case 1000:
            this.f_61719522.m_42663608(pos, "random.click", 1.0F, 1.0F, false);
            break;
         case 1001:
            this.f_61719522.m_42663608(pos, "random.click", 1.0F, 1.2F, false);
            break;
         case 1002:
            this.f_61719522.m_42663608(pos, "random.bow", 1.0F, 1.2F, false);
            break;
         case 1003:
            this.f_61719522.m_42663608(pos, "random.door_open", 1.0F, this.f_61719522.f_33453426.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1004:
            this.f_61719522.m_42663608(pos, "random.fizz", 0.5F, 2.6F + (rand.nextFloat() - rand.nextFloat()) * 0.8F, false);
            break;
         case 1005:
            if (C_98888256.m_06629599(n2) instanceof C_81227335) {
               this.f_61719522.m_72733093(pos, "records." + ((C_81227335)C_98888256.m_06629599(n2)).f_10272872);
            } else {
               this.f_61719522.m_72733093(pos, (String)null);
            }
            break;
         case 1006:
            this.f_61719522.m_42663608(pos, "random.door_close", 1.0F, this.f_61719522.f_33453426.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1007:
            this.f_61719522.m_42663608(pos, "mob.ghast.charge", 10.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1008:
            this.f_61719522.m_42663608(pos, "mob.ghast.fireball", 10.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1009:
            this.f_61719522.m_42663608(pos, "mob.ghast.fireball", 2.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1010:
            this.f_61719522.m_42663608(pos, "mob.zombie.wood", 2.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1011:
            this.f_61719522.m_42663608(pos, "mob.zombie.metal", 2.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1012:
            this.f_61719522.m_42663608(pos, "mob.zombie.woodbreak", 2.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1014:
            this.f_61719522.m_42663608(pos, "mob.wither.shoot", 2.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1015:
            this.f_61719522.m_42663608(pos, "mob.bat.takeoff", 0.05F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1016:
            this.f_61719522.m_42663608(pos, "mob.zombie.infect", 2.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1017:
            this.f_61719522.m_42663608(pos, "mob.zombie.unfect", 2.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1020:
            this.f_61719522.m_42663608(pos, "random.anvil_break", 1.0F, this.f_61719522.f_33453426.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1021:
            this.f_61719522.m_42663608(pos, "random.anvil_use", 1.0F, this.f_61719522.f_33453426.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1022:
            this.f_61719522.m_42663608(pos, "random.anvil_land", 0.3F, this.f_61719522.f_33453426.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 2000:
            int n3 = n2 % 3 - 1;
            int n4 = n2 / 3 % 3 - 1;
            double d = pos.m_32364273() + n3 * 0.6 + 0.5;
            double d2 = pos.m_62825721() + 0.5;
            double d3 = pos.m_23514936() + n4 * 0.6 + 0.5;

            for (int i = 0; i < 10; i++) {
               double d4 = rand.nextDouble() * 0.2 + 0.01;
               double d5 = d + n3 * 0.01 + (rand.nextDouble() - 0.5) * n4 * 0.5;
               double d6 = d2 + (rand.nextDouble() - 0.5) * 0.5;
               double d7 = d3 + n4 * 0.01 + (rand.nextDouble() - 0.5) * n3 * 0.5;
               double d8 = n3 * d4 + rand.nextGaussian() * 0.01;
               double d9 = -0.03 + rand.nextGaussian() * 0.01;
               double d10 = n4 * d4 + rand.nextGaussian() * 0.01;
               this.m_80872258(C_53395757.f_48004966, d5, d6, d7, d8, d9, d10, new int[0]);
            }

            return;
         case 2001:
            C_81592558 blockById = C_81592558.m_64320102(n2 & 4095);
            if (blockById.m_80029306() != C_89604096.f_74758574) {
               this.f_73590604
                  .m_08508000()
                  .m_76360080(
                     new C_70106630(
                        new C_22168528(blockById.f_13889746.m_58114629()),
                        (blockById.f_13889746.m_48828997() + 1.0F) / 2.0F,
                        blockById.f_13889746.m_35890820() * 0.8F,
                        pos.m_32364273() + 0.5F,
                        pos.m_62825721() + 0.5F,
                        pos.m_23514936() + 0.5F
                     )
                  );
            }

            if (!ClientManagers.moduleManager.noBlockParticles.isToggled()) {
               this.f_73590604.f_49464910.m_80935546(pos, blockById.m_28027445(n2 >> 12 & 0xFF));
            }
            break;
         case 2002:
            double x = pos.m_32364273();
            double y = pos.m_62825721();
            double z = pos.m_23514936();

            for (int j = 0; j < 8; j++) {
               this.m_80872258(
                  C_53395757.f_76502665,
                  x,
                  y,
                  z,
                  rand.nextGaussian() * 0.15,
                  rand.nextDouble() * 0.2,
                  rand.nextGaussian() * 0.15,
                  new int[]{C_98888256.m_18004261(C_97448347.f_31382395), n2}
               );
            }

            int colorFromDamage = C_97448347.f_31382395.m_14301293(n2);
            float f = (colorFromDamage >> 16 & 0xFF) / 255.0F;
            float f2 = (colorFromDamage >> 8 & 0xFF) / 255.0F;
            float f3 = (colorFromDamage >> 0 & 0xFF) / 255.0F;
            C_53395757 spell = C_53395757.f_62557606;
            if (C_97448347.f_31382395.m_23885942(n2)) {
               spell = C_53395757.f_27121340;
            }

            for (int k = 0; k < 100; k++) {
               double d11 = rand.nextDouble() * 4.0;
               double d12 = rand.nextDouble() * Math.PI * 2.0;
               double d13 = Math.cos(d12) * d11;
               double d14 = 0.01 + rand.nextDouble() * 0.5;
               double d15 = Math.sin(d12) * d11;
               C_47540058 entityFX = this.m_76705563(spell.m_95688027(), spell.m_60472047(), x + d13 * 0.1, y + 0.3, z + d15 * 0.1, d13, d14, d15, new int[0]);
               if (entityFX != null) {
                  float f4 = 0.75F + rand.nextFloat() * 0.25F;
                  entityFX.m_92890268(f * f4, f2 * f4, f3 * f4);
                  entityFX.m_39344274((float)d11);
               }
            }

            this.f_61719522.m_42663608(pos, "game.potion.smash", 1.0F, this.f_61719522.f_33453426.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 2003:
            double d16 = pos.m_32364273() + 0.5;
            double y2 = pos.m_62825721();
            double d17 = pos.m_23514936() + 0.5;

            for (int m = 0; m < 8; m++) {
               this.m_80872258(
                  C_53395757.f_76502665,
                  d16,
                  y2,
                  d17,
                  rand.nextGaussian() * 0.15,
                  rand.nextDouble() * 0.2,
                  rand.nextGaussian() * 0.15,
                  new int[]{C_98888256.m_18004261(C_97448347.f_02265874)}
               );
            }

            for (double idx = 0.0; idx < Math.PI * 2; idx += Math.PI / 20) {
               this.m_80872258(
                  C_53395757.f_89496457,
                  d16 + Math.cos(idx) * 5.0,
                  y2 - 0.4,
                  d17 + Math.sin(idx) * 5.0,
                  Math.cos(idx) * -5.0,
                  0.0,
                  Math.sin(idx) * -5.0,
                  new int[0]
               );
               this.m_80872258(
                  C_53395757.f_89496457,
                  d16 + Math.cos(idx) * 5.0,
                  y2 - 0.4,
                  d17 + Math.sin(idx) * 5.0,
                  Math.cos(idx) * -7.0,
                  0.0,
                  Math.sin(idx) * -7.0,
                  new int[0]
               );
            }

            return;
         case 2004:
            for (int index = 0; index < 20; index++) {
               double d18 = pos.m_32364273() + 0.5 + (this.f_61719522.f_33453426.nextFloat() - 0.5) * 2.0;
               double d19 = pos.m_62825721() + 0.5 + (this.f_61719522.f_33453426.nextFloat() - 0.5) * 2.0;
               double d20 = pos.m_23514936() + 0.5 + (this.f_61719522.f_33453426.nextFloat() - 0.5) * 2.0;
               this.f_61719522.m_35448615(C_53395757.f_48004966, d18, d19, d20, 0.0, 0.0, 0.0, new int[0]);
               this.f_61719522.m_35448615(C_53395757.f_08297449, d18, d19, d20, 0.0, 0.0, 0.0, new int[0]);
            }

            return;
         case 2005:
            C_75630531.m_58853125(this.f_61719522, pos, n2);
      }
   }

   @Inject(method = "m_13444117(Lnet/minecraft/unmapped/C_40996800;ILnet/minecraft/unmapped/C_32594356;I)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$doEvent$1(C_40996800 value, int n, C_32594356 value2, int n2, CallbackInfo ci) {
      this.augustus$patch$WorldRenderer$doEvent(value, n, value2, n2);
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/client/Minecraft;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(Minecraft mc, CallbackInfo ci) {
      this.firstWorldLoad = false;
      this.cloudRenderer = new CloudRenderer(mc);
   }
}
