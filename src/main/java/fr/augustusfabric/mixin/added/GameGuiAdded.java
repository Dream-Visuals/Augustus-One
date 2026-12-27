package fr.augustusfabric.mixin.added;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import fr.augustusfabric.added.cls.client.gui.GuiIngame$FilterPredicate;
import fr.augustusfabric.compat.Ctors;
import java.util.ArrayList;
import java.util.Collection;
import net.augustus.ClientManagers;
import net.augustus.ui.GuiIngameHook;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_21828899;
import net.minecraft.unmapped.C_25287165;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82850287;
import net.minecraft.unmapped.C_87137557;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_93010634;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.augustus.modules.render.AntiStrike;
import net.augustus.settings.BlurShadowSettings;
import net.minecraft.unmapped.C_72624737;
import net.augustus.utils.render.ColorUtil;
import net.augustus.render.RenderUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.augustus.utils.TextFormatUtil;

@Mixin(C_97866173.class)
public abstract class GameGuiAdded extends C_97866173 {
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_68562163;
   protected GameGuiAdded() {
      super((net.minecraft.client.Minecraft)null);
   }

   @Shadow private int f_17305341;
   @Shadow @Final private net.minecraft.client.Minecraft f_18124716;
   @Shadow private long f_41745112;
   @Shadow @Final private java.util.Random f_45581419;
   @Shadow private long f_54909530;
   @Shadow private int f_68173287;
   @Shadow private int f_86797423;

   public boolean disableVignette;

   public void renderScoreboard(C_30593188 scoreObjective, C_43718703 sr, boolean flag, boolean flag2) {
      if ((!ClientManagers.moduleManager.scoreboard.remove.getValue() || !ClientManagers.moduleManager.scoreboard.isToggled())
         && !ClientManagers.moduleManager.antiStrike.shouldHideScoreboard()) {
         C_73166169 scoreboard = scoreObjective.m_41012787();
         Collection sortedScores = scoreboard.m_58722273(scoreObjective);
         ArrayList list = Lists.newArrayList(Iterables.filter(sortedScores, new GuiIngame$FilterPredicate(this)));
         ArrayList list2;
         if (list.size() > 15) {
            list2 = Lists.newArrayList(Iterables.skip(list, sortedScores.size() - 15));
         } else {
            list2 = list;
         }

         int stringWidth = this.m_17352667().m_09235706(scoreObjective.m_42112106());

         for (Object obj : list2) {
            String str = C_97595263.m_12027240(scoreboard.m_42132668(((C_25287165)obj).m_94164059()), ((C_25287165)obj).m_94164059())
               + (ClientManagers.moduleManager.scoreboard.isToggled() ? "" : ": " + C_49122968.f_40250287 + ((C_25287165)obj).m_68168285());
            stringWidth = Math.max(stringWidth, this.m_17352667().m_09235706(str));
         }

         int n = list2.size() * this.m_17352667().f_30706543;
         int n2;
         if (ClientManagers.moduleManager.scoreboard.isToggled()) {
            n += this.m_17352667().f_30706543 + 1;
            if (ClientManagers.moduleManager.scoreboard.stick.getValue()) {
               double d = ClientManagers.moduleManager.arrayList.font.getSelectedValue().equals("Minecraft")
                  ? ClientManagers.moduleManager.arrayList.scale.getValue()
                  : 1.0;
               n2 = (int)(GuiIngameHook.arrayListBottomY * (d / ClientManagers.moduleManager.scoreboard.scale.getValue()) + n);
            } else {
               n2 = (int)((sr.m_16103615() - n) * (ClientManagers.moduleManager.scoreboard.positionY.getValue() / 100.0)) + n;
            }
         } else {
            n2 = sr.m_16103615() / 2 + n / 3;
         }

         byte b = 3;
         int n5 = ClientManagers.moduleManager.scoreboard.isToggled()
            ? (int)((sr.m_39119333() - stringWidth - b) * (ClientManagers.moduleManager.scoreboard.positionX.getValue() / 100.0))
            : sr.m_39119333() - stringWidth - b;
         int n3 = list2.size();
         int n4 = ClientManagers.moduleManager.scoreboard.isToggled()
            ? sr.m_39119333()
               - (
                  sr.m_39119333()
                     - stringWidth
                     - b
                     - (int)((sr.m_39119333() - stringWidth - b) * (ClientManagers.moduleManager.scoreboard.positionX.getValue() / 100.0))
               )
            : sr.m_39119333() - b + 2;
         boolean flag3 = ClientManagers.moduleManager.scoreboard.isToggled() && ClientManagers.moduleManager.scoreboard.blurShadowSettings.isBlurActive();
         boolean flag4;
         if (ClientManagers.moduleManager.scoreboard.isToggled()) {
            if (ClientManagers.moduleManager.scoreboard.blurShadowSettings.isShadowActive()) {
               flag4 = true;
            } else {
               flag4 = false;
            }
         } else {
            flag4 = false;
         }

         BlurShadowManager.enableOneShotPass(flag3, flag4);
         String str2 = "";
         ClientManagers.moduleManager.antiStrike.updateScoreboardLineServer(str2);
         final boolean renderFlag = flag;
         final int scoreboardWidth = stringWidth;
         BlurShadowManager.submitRenderTask(false, arg_0 -> this.augustusLambda$renderScoreboard$0(renderFlag, n5, n2, n3, n4, list2, scoreboard, flag2, scoreObjective, scoreboardWidth, arg_0));
      }
   }

   public void augustus$patch$GameGui$renderBossBars() {
      if (C_93010634.f_04281774 != null && C_93010634.f_91711528 > 0) {
         C_93010634.f_91711528--;
         C_43718703 sr = ClientManagers.moduleManager.hotbar.isToggled()
            ? Ctors.new_Window(
               this.f_18124716.f_31800787 * (1.0 / ClientManagers.moduleManager.hotbar.hotbarScale.getValue()),
               this.f_18124716.f_74192110 * (1.0 / ClientManagers.moduleManager.hotbar.hotbarScale.getValue()),
               (int)ClientManagers.moduleManager.hotbar.hotbarScale.getValue()
            )
            : new C_43718703(this.f_18124716);
         int scaledWidth = sr.m_39119333();
         short s = 182;
         int n = scaledWidth / 2 - s / 2;
         int n2 = (int)(C_93010634.f_54671275 * (s + 1));
         byte b = 12;
         this.m_66359748(n, b, 0, 74, s, 5);
         this.m_66359748(n, b, 0, 74, s, 5);
         if (n2 > 0) {
            this.m_66359748(n, b, 0, 79, n2, 5);
         }

         String bossName = C_93010634.f_04281774;
         this.m_17352667().m_27673420(bossName, scaledWidth / 2 - this.m_17352667().m_09235706(bossName) / 2, b - 10, 16777215);
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         this.f_18124716.m_65924382().m_69671809(C_97866173.f_01232700);
      }
   }

   @Inject(method = "m_19807489()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderBossBars$0(CallbackInfo ci) {
      this.augustus$patch$GameGui$renderBossBars();
      ci.cancel();
   }

   public void augustus$patch$GameGui$renderStatusBars(C_43718703 sr) {
      if (this.f_18124716.m_67314413() instanceof C_40996800) {
         C_40996800 renderViewEntity = (C_40996800)this.f_18124716.m_67314413();
         int n = C_45510667.m_16134950(renderViewEntity.getCurrentHealth());
         boolean flag = this.f_41745112 > this.f_86797423 && (this.f_41745112 - this.f_86797423) / 3L % 2L == 1L;
         if (n < this.f_17305341 && renderViewEntity.f_02385719 > 0) {
            this.f_54909530 = Minecraft.m_55160953();
            this.f_41745112 = this.f_86797423 + 20;
         } else if (n > this.f_17305341 && renderViewEntity.f_02385719 > 0) {
            this.f_54909530 = Minecraft.m_55160953();
            this.f_41745112 = this.f_86797423 + 10;
         }

         if (Minecraft.m_55160953() - this.f_54909530 > 1000L) {
            this.f_17305341 = n;
            this.f_68173287 = n;
            this.f_54909530 = Minecraft.m_55160953();
         }

         this.f_17305341 = n;
         int lastPlayerHealth2 = this.f_68173287;
         this.f_45581419.setSeed(this.f_86797423 * 312871);
         boolean flag2 = false;
         C_21828899 foodStats = renderViewEntity.m_78327552();
         int foodLevel = foodStats.m_29515665();
         int prevFoodLevel = foodStats.m_47760430();
         C_87137557 entityAttribute = renderViewEntity.m_62786131(C_82850287.f_85684425);
         int n2 = sr.m_39119333() / 2 - 91;
         int n3 = sr.m_39119333() / 2 + 91;
         int n4 = sr.m_16103615() - 39;
         float attributeValue = (float)entityAttribute.m_00130811();
         float absorptionAmount = renderViewEntity.m_25185826();
         int n5 = C_45510667.m_16134950((attributeValue + absorptionAmount) / 2.0F / 10.0F);
         int n6 = Math.max(10 - (n5 - 2), 3);
         int n7 = n4 - (n5 - 1) * n6 - 10;
         float f = absorptionAmount;
         int totalArmorValue = renderViewEntity.m_75145386();
         int n8 = -1;
         if (renderViewEntity.m_27258118(C_26934808.f_20427533)) {
            n8 = this.f_86797423 % C_45510667.m_16134950(attributeValue + 5.0F);
         }

         this.f_18124716.f_40149437.m_31706472("armor");

         for (int i = 0; i < 10; i++) {
            if (totalArmorValue > 0) {
               int n9 = n2 + i * 8;
               if (i * 2 + 1 < totalArmorValue) {
                  this.m_66359748(n9, n7, 34, 9, 9, 9);
               }

               if (i * 2 + 1 == totalArmorValue) {
                  this.m_66359748(n9, n7, 25, 9, 9, 9);
               }

               if (i * 2 + 1 > totalArmorValue) {
                  this.m_66359748(n9, n7, 16, 9, 9, 9);
               }
            }
         }

         this.f_18124716.f_40149437.m_00042816("health");

         for (int j = C_45510667.m_16134950((attributeValue + absorptionAmount) / 2.0F) - 1; j >= 0; j--) {
            int n10 = 16;
            if (renderViewEntity.m_27258118(C_26934808.f_28356883)) {
               n10 += 36;
            } else if (renderViewEntity.m_27258118(C_26934808.f_30018412)) {
               n10 += 72;
            }

            byte b = 0;
            if (flag) {
               b = 1;
            }

            int n11 = C_45510667.m_16134950((j + 1) / 10.0F) - 1;
            int n12 = n2 + j % 10 * 8;
            int n13 = n4 - n11 * n6;
            if (n <= 4) {
               n13 += this.f_45581419.nextInt(2);
            }

            if (j == n8) {
               n13 -= 2;
            }

            byte b2 = 0;
            if (renderViewEntity.f_94306729.m_67440400().m_54777902()) {
               b2 = 5;
            }

            this.m_66359748(n12, n13, 16 + b * 9, 9 * b2, 9, 9);
            if ((ClientManagers.moduleManager.legacyAnimations.isLegacyHeartAnimation() || flag)
               && !ClientManagers.moduleManager.legacyAnimations.isMinimalHeartAnimation()) {
               if (j * 2 + 1 < lastPlayerHealth2) {
                  this.m_66359748(n12, n13, n10 + 54, 9 * b2, 9, 9);
               }

               if (j * 2 + 1 == lastPlayerHealth2) {
                  this.m_66359748(n12, n13, n10 + 63, 9 * b2, 9, 9);
               }
            }

            if (f <= 0.0F) {
               if (j * 2 + 1 < n) {
                  this.m_66359748(n12, n13, n10 + 36, 9 * b2, 9, 9);
               }

               if (j * 2 + 1 == n) {
                  this.m_66359748(n12, n13, n10 + 45, 9 * b2, 9, 9);
               }
            } else {
               if (f == absorptionAmount && absorptionAmount % 2.0F == 1.0F) {
                  this.m_66359748(n12, n13, n10 + 153, 9 * b2, 9, 9);
               } else {
                  this.m_66359748(n12, n13, n10 + 144, 9 * b2, 9, 9);
               }

               f -= 2.0F;
            }
         }

         C_42232651 ridingEntity = renderViewEntity.f_03824457;
         if (ridingEntity == null) {
            this.f_18124716.f_40149437.m_00042816("food");

            for (int k = 0; k < 10; k++) {
               int n14 = n4;
               int n15 = 16;
               byte b3 = 0;
               if (renderViewEntity.m_27258118(C_26934808.f_62712340)) {
                  n15 += 36;
                  b3 = 13;
               }

               if (renderViewEntity.m_78327552().m_46919241() <= 0.0F && this.f_86797423 % (foodLevel * 3 + 1) == 0) {
                  n14 = n4 + (this.f_45581419.nextInt(3) - 1);
               }

               if (flag2) {
                  b3 = 1;
               }

               int n16 = n3 - k * 8 - 9;
               this.m_66359748(n16, n14, 16 + b3 * 9, 27, 9, 9);
               if (flag2) {
                  if (k * 2 + 1 < prevFoodLevel) {
                     this.m_66359748(n16, n14, n15 + 54, 27, 9, 9);
                  }

                  if (k * 2 + 1 == prevFoodLevel) {
                     this.m_66359748(n16, n14, n15 + 63, 27, 9, 9);
                  }
               }

               if (k * 2 + 1 < foodLevel) {
                  this.m_66359748(n16, n14, n15 + 36, 27, 9, 9);
               }

               if (k * 2 + 1 == foodLevel) {
                  this.m_66359748(n16, n14, n15 + 45, 27, 9, 9);
               }
            }
         } else if (ridingEntity instanceof C_74425583) {
            this.f_18124716.f_40149437.m_00042816("mountHealth");
            C_74425583 entity = (C_74425583)ridingEntity;
            int n17 = (int)Math.ceil(entity.getCurrentHealth());
            int n18 = (int)(entity.m_42484344() + 0.5F) / 2;
            if (n18 > 30) {
               n18 = 30;
            }

            int n19 = n4;

            for (int m = 0; n18 > 0; m += 20) {
               int n20 = Math.min(n18, 10);
               n18 -= n20;

               for (int idx = 0; idx < n20; idx++) {
                  byte b4 = 52;
                  byte b5 = 0;
                  if (flag2) {
                     b5 = 1;
                  }

                  int n21 = n3 - idx * 8 - 9;
                  this.m_66359748(n21, n19, b4 + b5 * 9, 9, 9, 9);
                  if (idx * 2 + 1 + m < n17) {
                     this.m_66359748(n21, n19, b4 + 36, 9, 9, 9);
                  }

                  if (idx * 2 + 1 + m == n17) {
                     this.m_66359748(n21, n19, b4 + 45, 9, 9, 9);
                  }
               }

               n19 -= 10;
            }
         }

         this.f_18124716.f_40149437.m_00042816("air");
         if (renderViewEntity.m_52586232(C_89604096.f_99458234)) {
            int air = this.f_18124716.f_28396371.m_57296419();
            int n22 = C_45510667.m_78771816((air - 2) * 10.0 / 300.0);
            int n23 = C_45510667.m_78771816(air * 10.0 / 300.0) - n22;

            for (int index = 0; index < n22 + n23; index++) {
               if (index < n22) {
                  this.m_66359748(n3 - index * 8 - 9, n7, 16, 18, 9, 9);
               } else {
                  this.m_66359748(n3 - index * 8 - 9, n7, 25, 18, 9, 9);
               }
            }
         }

         this.f_18124716.f_40149437.m_05582507();
      }
   }

   @Inject(method = "m_24393454(Lnet/minecraft/unmapped/C_43718703;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderStatusBars$1(C_43718703 value, CallbackInfo ci) {
      this.augustus$patch$GameGui$renderStatusBars(value);
      ci.cancel();
   }

   public void augustus$patch$GameGui$renderHotbar(C_43718703 sr, float f) {
      if (this.f_18124716.m_67314413() instanceof C_40996800) {
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         this.f_18124716.m_65924382().m_69671809(f_68562163);
         C_40996800 renderViewEntity = (C_40996800)this.f_18124716.m_67314413();
         int n = sr.m_39119333() / 2;
         float zLevel2 = super.f_02657644;
         super.f_02657644 = -90.0F;
         C_37925375.m_94088189();
         C_37925375.m_12614319(770, 771);
         this.m_66359748(n - 91, sr.m_16103615() - 22, 0, 0, 182, 22);
         this.m_66359748(n - 91 - 1 + SilentSlotManager.realHotbarSlot * 20, sr.m_16103615() - 22 - 1, 0, 22, 24, 22);
         super.f_02657644 = zLevel2;
         C_37925375.m_64123799();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_14999373.m_28358909();

         for (int i = 0; i < 9; i++) {
            this.m_43516960(i, sr.m_39119333() / 2 - 90 + i * 20 + 2, sr.m_16103615() - 16 - 3, f, renderViewEntity);
         }

         C_14999373.m_94129982();
         C_37925375.m_73776498();
         C_37925375.m_72824863();
      }
   }

   @Inject(method = "m_17482805(Lnet/minecraft/unmapped/C_43718703;F)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderHotbar$2(C_43718703 value, float f, CallbackInfo ci) {
      this.augustus$patch$GameGui$renderHotbar(value, f);
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/client/Minecraft;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(Minecraft mc, CallbackInfo ci) {
      this.disableVignette = false;
   }

   public void augustusLambda$renderScoreboard$0(boolean flag, int n5, int n7, int n3, int n4, ArrayList list3, C_73166169 scoreboard, boolean flag2, C_30593188 scoreObjective, int n6, ShaderRenderPass shaderRenderPass) {
      int n8 = 0;
      if (!flag || shaderRenderPass != ShaderRenderPass.NONE) {
         if (ClientManagers.moduleManager.scoreboard.isToggled() && ClientManagers.moduleManager.scoreboard.rounded.getValue()) {
            RenderUtil.drawRoundedRect((float)(n5 - 2), (float)(n7 - n3 * this.m_17352667().f_30706543), (float)n4, (float)n7, (float)((float)ClientManagers.moduleManager.scoreboard.roundFactor.getValue()), (int)1, (boolean)false, (boolean)false, (boolean)true, (boolean)true, (int)ClientManagers.moduleManager.scoreboard.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor((ShaderRenderPass)shaderRenderPass, (int)0x50000000)));
         } else {
            C_97866173.m_57734177((int)(n5 - 2), (int)n7, (int)n4, (int)(n7 - n3 * this.m_17352667().f_30706543), (int)ClientManagers.moduleManager.scoreboard.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor((ShaderRenderPass)shaderRenderPass, (int)0x50000000)));
         }
      }
      for (Object obj2 : list3) {
         String displayName;
         int n15 = n7 - ++n8 * this.m_17352667().f_30706543;
         if (shaderRenderPass == ShaderRenderPass.NONE) {
            C_25287165 score = (C_25287165)obj2;
            String str3 = C_97595263.m_12027240((C_72624737)scoreboard.m_42132668(score.m_94164059()), (String)score.m_94164059());
            String str4 = C_49122968.f_40250287 + "" + score.m_68168285();
            if (AntiStrike.DOMAIN_PATTERN.matcher(str3).find()) {
               ClientManagers.moduleManager.antiStrike.updateScoreboardLineServer(str3);
               if (ClientManagers.moduleManager.antiStrike.isToggled() && ClientManagers.moduleManager.antiStrike.replaceServerName.getValue()) {
                  String[] strings = str3.split("\\.");
                  str3 = TextFormatUtil.extractFormattingCodes((String)strings[0], (char)'\u00a7') + "Augustus.top";
               }
            }
            this.m_17352667().drawStringInt(str3, n5, n15, -1, flag2);
            if (!ClientManagers.moduleManager.scoreboard.isToggled()) {
               this.m_17352667().m_72964882(str4, n4 - this.m_17352667().m_09235706(str4), n15, -1);
            }
         }
         if (n8 != list3.size()) continue;
         if (!flag || shaderRenderPass != ShaderRenderPass.NONE) {
            if (ClientManagers.moduleManager.scoreboard.isToggled() && ClientManagers.moduleManager.scoreboard.rounded.getValue()) {
               RenderUtil.drawRoundedRect((float)(n5 - 2), (float)(n15 - this.m_17352667().f_30706543 - 1), (float)n4, (float)(n15 - 1), (float)((float)ClientManagers.moduleManager.scoreboard.roundFactor.getValue()), (int)1, (boolean)true, (boolean)true, (boolean)false, (boolean)false, (int)ClientManagers.moduleManager.scoreboard.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor((ShaderRenderPass)shaderRenderPass, (int)0x60000000)));
               C_97866173.m_57734177((int)(n5 - 2), (int)(n15 - 1), (int)n4, (int)n15, (int)ClientManagers.moduleManager.scoreboard.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor((ShaderRenderPass)shaderRenderPass, (int)0x50000000)));
            } else {
               int n22 = n5 - 2;
               int n23 = n15 - this.m_17352667().f_30706543 - 1;
               int n24 = n15 - 1;
               BlurShadowSettings blurShadowSettings5 = ClientManagers.moduleManager.scoreboard.blurShadowSettings;
               C_97866173.m_57734177((int)n22, (int)n23, (int)n4, (int)n24, (int)blurShadowSettings5.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor((ShaderRenderPass)shaderRenderPass, (int)0x60000000)));
               n22 = n5 - 2;
               n23 = n15 - 1;
               blurShadowSettings5 = ClientManagers.moduleManager.scoreboard.blurShadowSettings;
               C_97866173.m_57734177((int)n22, (int)n23, (int)n4, (int)n15, (int)blurShadowSettings5.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor((ShaderRenderPass)shaderRenderPass, (int)0x50000000)));
            }
         }
         if (AntiStrike.DOMAIN_PATTERN.matcher(displayName = scoreObjective.m_42112106()).find()) {
            ClientManagers.moduleManager.antiStrike.updateScoreboardTitleServer(displayName);
            if (ClientManagers.moduleManager.antiStrike.isToggled() && ClientManagers.moduleManager.antiStrike.replaceServerName.getValue()) {
               String[] strings2 = displayName.split("\\.");
               displayName = TextFormatUtil.extractFormattingCodes((String)strings2[0], (char)'\u00a7') + "Augustus.top";
            }
         } else {
            String str7 = "";
            ClientManagers.moduleManager.antiStrike.updateScoreboardTitleServer(str7);
         }
         this.m_17352667().drawStringInt(displayName, n5 + n6 / 2 - this.m_17352667().m_09235706(displayName) / 2, n15 - this.m_17352667().f_30706543, ClientManagers.moduleManager.scoreboard.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor((ShaderRenderPass)shaderRenderPass, (int)-1)), flag2);
      }
   }

}
