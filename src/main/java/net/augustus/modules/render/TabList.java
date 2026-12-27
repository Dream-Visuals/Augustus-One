package net.augustus.modules.render;

import com.mojang.authlib.GameProfile;
import fr.augustusfabric.added.PlayerTabOverlayStatics;
import fr.augustusfabric.compat.Ctors;
import java.awt.Color;
import java.util.List;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_16311865;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88812351;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_66561723.C_12475464;
import org.lwjgl.opengl.GL11;

public class TabList extends Module implements RenderListener {
   private final BooleanValue remove = new BooleanValue(this, "Remove", false);
   private final DoubleValue scale = new DoubleValue(this, "Scale", 2.0, 1.0, 4.0, 2).visibleWhen(() -> this.isScaleVisible());
   public final BooleanValue pingNumber = (BooleanValue)new BooleanValue(this, "PingNumber", false).withVisibility(() -> this.isPingNumberVisible());
   public final BooleanValue forceRenderHeads;
   private final BooleanValue alwaysOpen;
   public final BooleanValue fontShadow;
   private final DoubleValue rowSize;
   private final DoubleValue columnSize;
   private final BlurShadowSettings blurShadowSettings;

   public TabList() {
      super("TabList", "TabulaturListe", new Color(162, 250, 115), Categorys.RENDER);
      BooleanValue booleanValue2 = new BooleanValue(this, "ForceRenderHeads", false);
      SettingVisibilityCondition condition3 = () -> !this.remove.getValue();
      this.forceRenderHeads = (BooleanValue)booleanValue2.withVisibility(condition3);
      BooleanValue booleanValue3 = new BooleanValue(this, "AlwaysOpen", false);
      SettingVisibilityCondition condition4 = () -> !this.remove.getValue();
      this.alwaysOpen = (BooleanValue)booleanValue3.withVisibility(condition4);
      this.fontShadow = (BooleanValue)new BooleanValue(this, "FontShadow", true).withVisibility(() -> this.isFontShadowVisible());
      this.rowSize = new DoubleValue(this, "RowSize", 80.0, 10.0, 200.0, 1).named("MaxPlayersToRender").visibleWhen(() -> this.isRowSizeVisible());
      this.columnSize = new DoubleValue(this, "ColumnSize", 20.0, 1.0, 200.0, 1).visibleWhen(() -> this.isColumnSizeVisible());
      this.blurShadowSettings = (BlurShadowSettings)new BlurShadowSettings(this)
         .withCustomShadowColor(Color.black)
         .withVisibility(() -> this.isBlurShadowVisible());
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if ((mc.f_58088711.f_34423269.m_70603120() || this.alwaysOpen.getValue())
         && !mc.m_16222516()
         && !mc.f_28396371.f_92520382.m_14477822().isEmpty()
         && !ClientManagers.moduleManager.antiStrike.shouldHideTabList()
         && (!ClientManagers.moduleManager.tabList.isToggled() || !ClientManagers.moduleManager.tabList.remove.getValue())) {
         GL11.glPushMatrix();
         int scaledWidth = this.applyCustomScale(sr).m_39119333();
         C_73166169 scoreboard = mc.f_26407825.m_63054104();
         C_30593188 objectiveInDisplaySlot = scoreboard.m_63794212(0);
         C_88014908 sendQueue = mc.f_28396371.f_92520382;
         List<C_97147141> list = C_16311865.f_95575611.sortedCopy(sendQueue.m_14477822());
         int n = 0;
         int n2 = 0;

         for (C_97147141 networkPlayerInfo : list) {
            int stringWidth = mc.f_21497584.m_09235706(PlayerTabOverlayStatics.getDisplayName(networkPlayerInfo) + " " + networkPlayerInfo.m_77971615());
            n = Math.max(n, stringWidth);
            if (objectiveInDisplaySlot != null && objectiveInDisplaySlot.m_40717454() != C_12475464.f_37604264) {
               stringWidth = mc.f_21497584
                  .m_09235706(" " + scoreboard.m_82461954(networkPlayerInfo.m_15269411().getName(), objectiveInDisplaySlot).m_68168285());
               n2 = Math.max(n2, stringWidth);
            }
         }

         list = list.subList(0, Math.min(list.size(), (int)this.rowSize.getValue()));
         int size = list.size();
         int n3 = size;
         int value = (int)this.columnSize.getValue();

         int n4;
         for (n4 = 1; n3 > value; n3 = (size + n4 - 1) / n4) {
            n4++;
         }

         boolean flag = mc.m_16222516() || mc.m_55181026().m_35397109().m_82295725() || this.forceRenderHeads.getValue();
         int n5;
         if (objectiveInDisplaySlot != null) {
            if (objectiveInDisplaySlot.m_40717454() == C_12475464.f_37604264) {
               n5 = 90;
            } else {
               n5 = n2;
            }
         } else {
            n5 = 0;
         }

         int n6 = Math.min(n4 * ((flag ? 9 : 0) + n + n5 + 13), scaledWidth - 50) / n4;
         int n7 = scaledWidth / 2 - (n6 * n4 + (n4 - 1) * 5) / 2;
         int n8 = 10;
         int n9 = n6 * n4 + (n4 - 1) * 5;
         List<String> list2 = null;
         List<String> list3 = null;
         C_95231345 header = mc.ingameGUI.m_27426891().getHeader();
         C_95231345 footer = mc.ingameGUI.m_27426891().getFooter();
         if (header != null) {
            list2 = mc.f_21497584.m_99776868(header.m_42269114(), scaledWidth - 50);

            for (String str : list2) {
               n9 = Math.max(n9, mc.f_21497584.m_09235706(str));
            }
         }

         if (footer != null) {
            list3 = mc.f_21497584.m_99776868(footer.m_42269114(), scaledWidth - 50);

            for (String str2 : list3) {
               n9 = Math.max(n9, mc.f_21497584.m_09235706(str2));
            }
         }

         int n10 = this.blurShadowSettings.isBlurActive() ? 1 : 0;
         BlurShadowManager.enableOneShotPass(n10 != 0, this.blurShadowSettings.isShadowActive());
         BlurShadowManager.disableNormalPass();
         int n11 = n9;
         int n12 = n8;
         int n13 = n3;
         List list4 = list3;
         List list5 = list2;
         List list6 = list2;
         BlurShadowManager.submitRenderTask(
            false, shaderRenderPass -> this.renderShaderPass(scaledWidth, n11, n12, n13, list4, list5, n7, n6, size, list6, shaderRenderPass)
         );
         if (list2 != null) {
            RenderUtil.drawRect(
               scaledWidth / 2 - n9 / 2 - 1, n8 - 1, scaledWidth / 2 + n9 / 2 + 1, n8 + list2.size() * mc.f_21497584.f_30706543, Integer.MIN_VALUE
            );

            for (String str3 : list2) {
               int stringWidth2 = mc.f_21497584.m_09235706(str3);
               mc.f_21497584.m_11445413(str3, scaledWidth / 2 - stringWidth2 / 2, n8, -1, this.fontShadow.getValue());
               n8 += mc.f_21497584.f_30706543;
            }

            n8++;
         }

         RenderUtil.drawRect(scaledWidth / 2 - n9 / 2 - 1, n8 - 1, scaledWidth / 2 + n9 / 2 + 1, n8 + n3 * 9, Integer.MIN_VALUE);

         for (int i = 0; i < size; i++) {
            int n14 = i / n3;
            int n15 = i % n3;
            int n16 = n7 + n14 * n6 + n14 * 5;
            int n17 = n8 + n15 * 9;
            RenderUtil.drawRect(n16, n17, n16 + n6, n17 + 8, 553648127);
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            C_37925375.m_65692258();
            C_37925375.m_94088189();
            C_37925375.m_55656894(770, 771, 1, 0);
            if (i < list.size()) {
               C_97147141 networkPlayerInfo2 = (C_97147141)list.get(i);
               Object playerName = PlayerTabOverlayStatics.getDisplayName(networkPlayerInfo2);
               GameProfile gameProfile = networkPlayerInfo2.m_15269411();
               if (flag) {
                  C_40996800 playerEntityByUUID = mc.f_26407825.m_25677377(gameProfile.getId());
                  boolean flag2 = playerEntityByUUID != null
                     && playerEntityByUUID.m_05104748(C_88812351.f_22798232)
                     && (gameProfile.getName().equals("Dinnerbone") || gameProfile.getName().equals("Grumm"));
                  mc.m_65924382().m_69671809(networkPlayerInfo2.m_29959732());
                  int n18 = 8 + (flag2 ? 8 : 0);
                  int n19 = 8 * (flag2 ? -1 : 1);
                  C_29058632.m_83816474(n16, n17, 8.0F, n18, 8, n19, 8, 8, 64.0F, 64.0F);
                  if (playerEntityByUUID != null && playerEntityByUUID.m_05104748(C_88812351.f_90857227)) {
                     int n20 = 8 + (flag2 ? 8 : 0);
                     int n21 = 8 * (flag2 ? -1 : 1);
                     C_29058632.m_83816474(n16, n17, 40.0F, n20, 8, n21, 8, 8, 64.0F, 64.0F);
                  }

                  n16 += 9;
               }

               if (networkPlayerInfo2.m_10134581() == C_36868821.f_72834269) {
                  playerName = C_49122968.f_64299428.toString() + playerName;
                  mc.f_21497584.m_11445413((String)playerName, n16, n17, -1862270977, this.fontShadow.getValue());
               } else {
                  mc.f_21497584.m_11445413((String)playerName, n16, n17, -1, this.fontShadow.getValue());
               }

               if (objectiveInDisplaySlot != null && networkPlayerInfo2.m_10134581() != C_36868821.f_72834269) {
                  int n22 = n16 + n + 1;
                  int n23 = n22 + n5;
                  if (n23 - n22 > 5) {
                     mc.ingameGUI.m_27426891().m_27215196(objectiveInDisplaySlot, n17, gameProfile.getName(), n22, n23, networkPlayerInfo2);
                  }
               }

               mc.ingameGUI.m_27426891().m_68575845(n6, n16 - (flag ? 9 : 0), n17, networkPlayerInfo2);
            }
         }

         C_37925375.m_72824863();
         if (list3 != null) {
            n8 = n8 + n3 * 9 + 1;
            n10 = scaledWidth / 2 - n9 / 2 - 1;
            RenderUtil.drawRect(n10, n8 - 1, scaledWidth / 2 + n9 / 2 + 1, n8 + list3.size() * mc.f_21497584.f_30706543, Integer.MIN_VALUE);

            for (String str4 : list3) {
               int stringWidth3 = mc.f_21497584.m_09235706(str4);
               mc.f_21497584.m_11445413(str4, scaledWidth / 2 - stringWidth3 / 2, n8, -1, this.fontShadow.getValue());
               n8 += mc.f_21497584.f_30706543;
            }
         }

         GL11.glPopMatrix();
         RenderUtil.resetGlColorState();
      }
   }

   private C_43718703 applyCustomScale(C_43718703 sr) {
      GL11.glScaled(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0);
      GL11.glScaled(this.scale.getValue(), this.scale.getValue(), 1.0);
      return Ctors.new_Window(mc.f_31800787 * (1.0 / this.scale.getValue()), mc.f_74192110 * (1.0 / this.scale.getValue()), (int)this.scale.getValue());
   }

   private void renderBlurMask(int n, int n2, int n3, int n4, int n5, int n6, int n7, List list, List list2) {
      if (list2 != null) {
         int n8 = n3;
         RenderUtil.drawRect(n / 2 - n2 / 2 - 1, n8 - 1, n / 2 + n2 / 2 + 1, n8 + list2.size() * mc.f_21497584.f_30706543, Integer.MIN_VALUE);
         n3 = n8 + mc.f_21497584.f_30706543 * list2.size();
         n3++;
      }

      RenderUtil.drawRect(n / 2 - n2 / 2 - 1, n3 - 1, n / 2 + n2 / 2 + 1, n3 + n4 * 9, Integer.MIN_VALUE);

      for (int i = 0; i < n7; i++) {
         int n9 = i / n4;
         int n10 = i % n4;
         int n11 = n5 + n9 * n6 + n9 * 5;
         int n12 = n3 + n10 * 9;
         RenderUtil.drawRect(n11, n12, n11 + n6, n12 + 8, 553648127);
      }

      if (list != null) {
         n3 = n3 + n4 * 9 + 1;
         RenderUtil.drawRect(n / 2 - n2 / 2 - 1, n3 - 1, n / 2 + n2 / 2 + 1, n3 + list.size() * mc.f_21497584.f_30706543, Integer.MIN_VALUE);
      }
   }

   private void renderShadowMask(int n, int n2, int n3, int n4, List list, List list2) {
      if (list2 != null) {
         int n5 = n / 2 - n2 / 2 - 1;
         int n6 = n3;
         RenderUtil.drawRect(
            n5,
            n6 - 1,
            n / 2 + n2 / 2 + 1,
            n6 + list2.size() * mc.f_21497584.f_30706543,
            this.blurShadowSettings.resolveShadowColor(Color.black.getRGB())
         );
         n3 = n6 + mc.f_21497584.f_30706543 * list2.size();
         n3++;
      }

      int n10 = n / 2 - n2 / 2 - 1;
      int n11 = n3 - 1;
      int n12 = n / 2 + n2 / 2 + 1;
      int n13 = n3 + n4 * 9;
      int rgb2 = Color.black.getRGB();
      RenderUtil.drawRect(n10, n11, n12, n13, rgb2);
      if (list != null) {
         n3 = n3 + n4 * 9 + 1;
         n10 = n / 2 - n2 / 2 - 1;
         n11 = n3 - 1;
         n12 = n / 2 + n2 / 2 + 1;
         n13 = n3 + list.size() * mc.f_21497584.f_30706543;
         rgb2 = this.blurShadowSettings.resolveShadowColor(Color.black.getRGB());
         RenderUtil.drawRect(n10, n11, n12, n13, rgb2);
      }
   }

   private void renderShaderPass(int n, int n2, int n3, int n4, List list, List list2, int n5, int n6, int n7, List list3, ShaderRenderPass shaderRenderPass) {
      if (shaderRenderPass == ShaderRenderPass.SHADOW) {
         this.renderShadowMask(n, n2, n3, n4, list, list2);
      } else {
         this.renderBlurMask(n, n2, n3, n4, n5, n6, n7, list, list3);
      }
   }

   private boolean isBlurShadowVisible() {
      return !this.remove.getValue();
   }

   private boolean isColumnSizeVisible() {
      return !this.remove.getValue();
   }

   private boolean isRowSizeVisible() {
      return !this.remove.getValue();
   }

   private boolean isFontShadowVisible() {
      return !this.remove.getValue();
   }

   private boolean isPingNumberVisible() {
      return !this.remove.getValue();
   }

   private boolean isScaleVisible() {
      return !this.remove.getValue();
   }
}
