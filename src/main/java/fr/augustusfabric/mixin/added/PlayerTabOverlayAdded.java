package fr.augustusfabric.mixin.added;

import com.mojang.authlib.GameProfile;
import fr.augustusfabric.added.PlayerTabOverlayStatics;
import java.awt.Color;
import java.util.List;
import net.augustus.ClientManagers;
import net.augustus.render.RenderUtil;
import net.minecraft.unmapped.C_16311865;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88812351;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_66561723.C_12475464;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_16311865.class)
public abstract class PlayerTabOverlayAdded extends C_16311865 {
   protected PlayerTabOverlayAdded() {
      super((net.minecraft.client.Minecraft)null, (net.minecraft.unmapped.C_97866173)null);
   }

   @Shadow private net.minecraft.unmapped.C_95231345 f_44018624;
   @Shadow @Final private net.minecraft.client.Minecraft f_54004679;
   @Shadow private net.minecraft.unmapped.C_95231345 f_96045337;

   public C_95231345 getFooter() {
      return this.f_44018624;
   }

   public C_95231345 getHeader() {
      return this.f_96045337;
   }

   public void augustus$patch$PlayerTabOverlay$render(int n, C_73166169 scoreboard, C_30593188 scoreObjective) {
      C_88014908 sendQueue = this.f_54004679.f_28396371.f_92520382;
      List list = PlayerTabOverlayStatics.ENTRY_ORDERING.sortedCopy(sendQueue.m_14477822());
      int n2 = 0;
      int n3 = 0;

      for (C_97147141 networkPlayerInfo : (Iterable<C_97147141>)list) {
         int stringWidth = this.f_54004679
            .f_21497584
            .m_09235706(PlayerTabOverlayStatics.getDisplayName(networkPlayerInfo) + " " + networkPlayerInfo.m_77971615());
         n2 = Math.max(n2, stringWidth);
         if (scoreObjective != null && scoreObjective.m_40717454() != C_12475464.f_37604264) {
            stringWidth = this.f_54004679
               .f_21497584
               .m_09235706(" " + scoreboard.m_82461954(networkPlayerInfo.m_15269411().getName(), scoreObjective).m_68168285());
            n3 = Math.max(n3, stringWidth);
         }
      }

      list = list.subList(0, Math.min(list.size(), 80));
      int size = list.size();
      int n4 = size;

      int n5;
      for (n5 = 1; n4 > 20; n4 = (size + n5 - 1) / n5) {
         n5++;
      }

      boolean flag = this.f_54004679.m_16222516() || this.f_54004679.m_55181026().m_35397109().m_82295725();
      int n6;
      if (scoreObjective != null) {
         if (scoreObjective.m_40717454() == C_12475464.f_37604264) {
            n6 = 90;
         } else {
            n6 = n3;
         }
      } else {
         n6 = 0;
      }

      int n7 = Math.min(n5 * ((flag ? 9 : 0) + n2 + n6 + 13), n - 50) / n5;
      int n8 = n / 2 - (n7 * n5 + (n5 - 1) * 5) / 2;
      int n9 = 10;
      int n10 = n7 * n5 + (n5 - 1) * 5;
      List list2 = null;
      List list3 = null;
      if (this.f_96045337 != null) {
         list2 = this.f_54004679.f_21497584.m_99776868(this.f_96045337.m_42269114(), n - 50);

         for (String str : (Iterable<String>)list2) {
            n10 = Math.max(n10, this.f_54004679.f_21497584.m_09235706(str));
         }
      }

      if (this.f_44018624 != null) {
         list3 = this.f_54004679.f_21497584.m_99776868(this.f_44018624.m_42269114(), n - 50);

         for (String str2 : (Iterable<String>)list3) {
            n10 = Math.max(n10, this.f_54004679.f_21497584.m_09235706(str2));
         }
      }

      if (list2 != null) {
         RenderUtil.drawRect(n / 2 - n10 / 2 - 1, n9 - 1, n / 2 + n10 / 2 + 1, n9 + list2.size() * this.f_54004679.f_21497584.f_30706543, Integer.MIN_VALUE);

         for (String str3 : (Iterable<String>)list2) {
            int stringWidth2 = this.f_54004679.f_21497584.m_09235706(str3);
            this.f_54004679.f_21497584.m_27673420(str3, n / 2 - stringWidth2 / 2, n9, -1);
            n9 += this.f_54004679.f_21497584.f_30706543;
         }

         n9++;
      }

      RenderUtil.drawRect(n / 2 - n10 / 2 - 1, n9 - 1, n / 2 + n10 / 2 + 1, n9 + n4 * 9, Integer.MIN_VALUE);

      for (int i = 0; i < size; i++) {
         int n11 = i / n4;
         int n12 = i % n4;
         int n13 = n8 + n11 * n7 + n11 * 5;
         int n14 = n9 + n12 * 9;
         RenderUtil.drawRect(n13, n14, n13 + n7, n14 + 8, 553648127);
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_37925375.m_65692258();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         if (i < list.size()) {
            C_97147141 networkPlayerInfo2 = (C_97147141)list.get(i);
            Object playerName = PlayerTabOverlayStatics.getDisplayName(networkPlayerInfo2);
            GameProfile gameProfile = networkPlayerInfo2.m_15269411();
            if (flag) {
               C_40996800 playerEntityByUUID = this.f_54004679.f_26407825.m_25677377(gameProfile.getId());
               boolean flag2 = playerEntityByUUID != null
                  && playerEntityByUUID.m_05104748(C_88812351.f_22798232)
                  && (gameProfile.getName().equals("Dinnerbone") || gameProfile.getName().equals("Grumm"));
               this.f_54004679.m_65924382().m_69671809(networkPlayerInfo2.m_29959732());
               int n15 = 8 + (flag2 ? 8 : 0);
               int n16 = 8 * (flag2 ? -1 : 1);
               C_29058632.m_83816474(n13, n14, 8.0F, n15, 8, n16, 8, 8, 64.0F, 64.0F);
               if (playerEntityByUUID != null && playerEntityByUUID.m_05104748(C_88812351.f_90857227)) {
                  int n17 = 8 + (flag2 ? 8 : 0);
                  int n18 = 8 * (flag2 ? -1 : 1);
                  C_29058632.m_83816474(n13, n14, 40.0F, n17, 8, n18, 8, 8, 64.0F, 64.0F);
               }

               n13 += 9;
            }

            if (networkPlayerInfo2.m_10134581() == C_36868821.f_72834269) {
               playerName = C_49122968.f_64299428.toString() + playerName;
               this.f_54004679.f_21497584.m_27673420((String)playerName, n13, n14, -1862270977);
            } else {
               this.f_54004679.f_21497584.m_27673420((String)playerName, n13, n14, -1);
            }

            if (scoreObjective != null && networkPlayerInfo2.m_10134581() != C_36868821.f_72834269) {
               int n19 = n13 + n2 + 1;
               int n20 = n19 + n6;
               if (n20 - n19 > 5) {
                  this.m_27215196(scoreObjective, n14, gameProfile.getName(), n19, n20, networkPlayerInfo2);
               }
            }

            this.m_68575845(n7, n13 - (flag ? 9 : 0), n14, networkPlayerInfo2);
         }
      }

      if (list3 != null) {
         n9 = n9 + n4 * 9 + 1;
         RenderUtil.drawRect(n / 2 - n10 / 2 - 1, n9 - 1, n / 2 + n10 / 2 + 1, n9 + list3.size() * this.f_54004679.f_21497584.f_30706543, Integer.MIN_VALUE);

         for (String str4 : (Iterable<String>)list3) {
            int stringWidth3 = this.f_54004679.f_21497584.m_09235706(str4);
            this.f_54004679.f_21497584.m_27673420(str4, n / 2 - stringWidth3 / 2, n9, -1);
            n9 += this.f_54004679.f_21497584.f_30706543;
         }
      }
   }

   @Inject(method = "m_35336664(ILnet/minecraft/unmapped/C_73166169;Lnet/minecraft/unmapped/C_30593188;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(int n, C_73166169 value, C_30593188 value2, CallbackInfo ci) {
      this.augustus$patch$PlayerTabOverlay$render(n, value, value2);
      ci.cancel();
   }

   public void augustus$patch$PlayerTabOverlay$renderPing(int n, int n2, int n3, C_97147141 networkPlayerInfo) {
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      if (ClientManagers.moduleManager.tabList.isToggled() && ClientManagers.moduleManager.tabList.pingNumber.getValue()) {
         int rgb = Color.green.getRGB();
         if (networkPlayerInfo.m_77971615() < 70) {
            rgb = Color.green.getRGB();
         } else if (networkPlayerInfo.m_77971615() < 150) {
            rgb = Color.yellow.getRGB();
         } else if (networkPlayerInfo.m_77971615() < 250) {
            rgb = Color.orange.getRGB();
         } else if (networkPlayerInfo.m_77971615() >= 250) {
            rgb = Color.red.getRGB();
         }

         this.f_54004679
            .f_21497584
            .m_72964882(networkPlayerInfo.m_77971615() + "", n2 + n - this.f_54004679.f_21497584.m_09235706(networkPlayerInfo.m_77971615() + ""), n3, rgb);
      } else {
         this.f_54004679.m_65924382().m_69671809(C_16311865.f_01232700);
         byte b2 = 0;
         if (networkPlayerInfo.m_77971615() < 0) {
            b2 = 5;
         } else if (networkPlayerInfo.m_77971615() < 150) {
            b2 = 0;
         } else if (networkPlayerInfo.m_77971615() < 300) {
            b2 = 1;
         } else if (networkPlayerInfo.m_77971615() < 600) {
            b2 = 2;
         } else if (networkPlayerInfo.m_77971615() < 1000) {
            b2 = 3;
         } else {
            b2 = 4;
         }

         super.f_02657644 += 100.0F;
         this.m_66359748(n2 + n - 11, n3, 0, 176 + b2 * 8, 10, 8);
         super.f_02657644 -= 100.0F;
      }
   }

   @Inject(method = "m_68575845(IIILnet/minecraft/unmapped/C_97147141;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderPing$1(int n, int n2, int n3, C_97147141 value, CallbackInfo ci) {
      this.augustus$patch$PlayerTabOverlay$renderPing(n, n2, n3, value);
      ci.cancel();
   }

   private static String augustus$patch$PlayerTabOverlay$getDisplayName(C_97147141 networkPlayerInfo) {
      String str = networkPlayerInfo.m_93267006() != null
         ? networkPlayerInfo.m_93267006().m_42269114()
         : C_97595263.m_12027240(networkPlayerInfo.m_04726704(), networkPlayerInfo.m_15269411().getName());
      if (ClientManagers.moduleManager.midClick.isFriend(networkPlayerInfo.m_15269411().getName(), true) && ClientManagers.moduleManager.midClick.isToggled()) {
         String name2 = networkPlayerInfo.m_15269411().getName();
         String str3 = str.replace(name2, (ClientManagers.moduleManager.midClick.simple.getValue() ? "§l" : "§a§l") + name2);
         if (!ClientManagers.moduleManager.midClick.simple.getValue()) {
            str = "§7[§2§lFriend§7]§9 " + str3;
         } else {
            str = str3;
         }
      }

      return str + (ClientManagers.moduleManager.murdererFinder.isMurderer(networkPlayerInfo.m_15269411().getName()) ? " §7[§4Murderer§7]§9" : "");
   }

   @Inject(method = "m_63541474(Lnet/minecraft/unmapped/C_97147141;)Ljava/lang/String;", at = @At("HEAD"), cancellable = true, require = 1)
   private static void augustus$replace$getDisplayName$2(C_97147141 value, CallbackInfoReturnable cir) {
      String str = PlayerTabOverlayAdded.augustus$patch$PlayerTabOverlay$getDisplayName(value);
      cir.setReturnValue(str);
   }
}
