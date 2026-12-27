package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.GlStateManagerStatics;
import fr.augustusfabric.added.TextRendererStatics;
import fr.augustusfabric.compat.StaticInits;
import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.CustomColors;
import fr.augustusfabric.compat.optifine.GlBlendState;
import java.util.regex.Pattern;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.font.IFontRenderer;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_23014920.class)
public abstract class TextRendererAdded extends C_23014920 implements MC, IFontRenderer {
   protected TextRendererAdded() {
      super((net.minecraft.unmapped.C_76792751)null, (net.minecraft.unmapped.C_22168528)null, (net.minecraft.unmapped.C_82920792)null, false);
   }

   @Shadow private float f_05426864;
   @Shadow private boolean f_05537463;
   @Shadow private boolean f_11210598;
   @Shadow private float f_15886489;
   @Shadow @Final private net.minecraft.unmapped.C_22168528 f_17758444;
   @Shadow private boolean f_28543058;
   @Shadow private boolean f_37600056;
   @Shadow private float f_39818106;
   @Shadow private boolean f_54450819;
   @Shadow private int f_56142666;
   @Shadow private float f_60959653;
   @Shadow @Final private net.minecraft.unmapped.C_82920792 f_62601189;
   @Shadow private boolean f_76264799;
   @Shadow private float f_85293190;
   @Shadow private int[] f_85537185;
   @Shadow private float f_85565820;
   @Shadow private boolean f_89745975;
   @Shadow private byte[] f_90606761;
   @Shadow protected abstract java.lang.String m_00181024(java.lang.String str);
   @Shadow protected abstract float m_02598855(char c, boolean flag);
   @Shadow protected abstract void m_81476468();

   public Pattern altDomainPattern;
   public Pattern altPlayerNamePattern;
   public boolean blend;
   public float[] charWidth;
   public Pattern customDomainPattern;
   public String lastAltDomain;
   public String lastAltPlayerName;
   public String lastCustomDomain;
   public String lastPlayerName;
   public String lastServerIp;
   public float offsetBold;
   public Pattern playerNamePattern;
   public Pattern serverIpPattern;
   public GlBlendState oldBlendState;

   @Override
   public int getStringWidth(String str) {
      return this.m_09235706(str);
   }

   public String applyTextFilters(String str) {
      return this.filterText(str, false);
   }

   public void bindTexture(C_22168528 location) {
      this.f_62601189.m_69671809(location);
   }

   @Override
   public int drawString(String str, float f, float f2, int n) {
      return this.drawStringInternal(str, f, f2, n, false, true, true, false, 1.0F);
   }

   public int drawStringFiltered(String str, float f, float f2, int n, boolean flag, boolean flag2, boolean flag3) {
      return this.drawStringInternal(str, f, f2, n, flag, flag2, true, flag3, 1.0F);
   }

   public int drawStringInt(String str, int n, int n2, int n3, boolean flag) {
      return this.drawStringInternal(str, n, n2, n3, flag, true, true, false, 1.0F);
   }

   public int drawStringInternal(String str, float f, float f2, int n, boolean flag, boolean flag2, boolean flag3, boolean flag4, float f3) {
      this.enableAlpha();
      if (this.blend) {
         GlStateManagerStatics.getBlendState(this.oldBlendState);
         C_37925375.m_94088189();
         C_37925375.m_12614319(770, 771);
      }

      this.m_81476468();
      if (flag2) {
         str = this.filterText(str, !flag3);
      }

      this.bindTexture(this.f_17758444);
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(7, C_90362304.f_70949019);
      int n2;
      if (flag) {
         n2 = this.renderStringShadow(str, f + f3, f2 + f3, n, worldRenderer, flag4);
         n2 = Math.max(n2, this.renderStringForeground(str, f, f2, n, worldRenderer, flag4));
      } else {
         n2 = this.renderStringForeground(str, f, f2, n, worldRenderer, flag4);
      }

      instance.m_70070273();
      if (this.blend) {
         GlStateManagerStatics.setBlendState(this.oldBlendState);
      }

      return n2;
   }

   public int drawStringNoColorFilter(String str, int n, int n2, int n3) {
      return this.drawStringInternal(str, n, n2, n3, false, true, true, true, 1.0F);
   }

   public int drawStringUnfiltered(String str, float f, float f2, int n) {
      return this.drawStringInternal(str, f, f2, n, false, true, true, true, 1.0F);
   }

   public int drawStringWithShadowOffset(String str, float f, float f2, int n, boolean flag, float f3) {
      return this.drawStringInternal(str, f, f2, n, flag, true, true, false, f3);
   }

   public void enableAlpha() {
      C_37925375.m_65692258();
   }

   public String filterText(String str, boolean flag) {
      if (mc.f_28396371 == null) {
         return str;
      } else {
         if (ClientManagers.moduleManager.protector.isToggled()) {
            for (String str3 : (Iterable<String>)Augustus.getInstance().getProtectorManager().trackedNames) {
               if (str.contains(str3)) {
                  String str4 = (String)Augustus.getInstance().getProtectorManager().nameMappings.get(str3);
                  if (str4 != null) {
                     str = StringUtils.replace(str, str3, str4);
                  }
               }
            }
         }

         if (ClientManagers.moduleManager.antiStrike.isToggled() && ClientManagers.moduleManager.antiStrike.replaceServerName.getValue()) {
            boolean value = ClientManagers.moduleManager.antiStrike.useAdvancedFilter.getValue();
            if (mc.m_73689431() != null && mc.m_73689431().f_01631523 != null && !mc.m_73689431().f_01631523.isEmpty()) {
               String serverIP = mc.m_73689431().f_01631523;
               str = TextRendererStatics.replaceWithCachedPattern(
                  str, serverIP, "Augustus.top", this::augustusLambda$filterText$0, this::augustusLambda$filterText$1, this::augustusLambda$filterText$2, value
               );
               this.lastServerIp = serverIP;
            }

            if (!ClientManagers.moduleManager.antiStrike.getScoreboardTitleServerIp().isEmpty()) {
               String str5 = ClientManagers.moduleManager.antiStrike.getScoreboardTitleServerIp();
               str = TextRendererStatics.replaceWithCachedPattern(
                  str, str5, "Augustus.top", this::augustusLambda$filterText$3, this::augustusLambda$filterText$4, this::augustusLambda$filterText$5, value
               );
               this.lastCustomDomain = str5;
            }

            if (!ClientManagers.moduleManager.antiStrike.getScoreboardLineServerIp().isEmpty()) {
               String scoreboardLineServerIp = ClientManagers.moduleManager.antiStrike.getScoreboardLineServerIp();
               str = TextRendererStatics.replaceWithCachedPattern(
                  str,
                  ClientManagers.moduleManager.antiStrike.getScoreboardLineServerIp(),
                  "Augustus.top",
                  this::augustusLambda$filterText$6,
                  this::augustusLambda$filterText$7,
                  this::augustusLambda$filterText$8,
                  value
               );
               this.lastAltDomain = scoreboardLineServerIp;
            }

            if (!ClientManagers.moduleManager.antiStrike.getScoreboardTitleServerName().isEmpty()) {
               String str6 = ClientManagers.moduleManager.antiStrike.getScoreboardTitleServerName();
               str = TextRendererStatics.replaceWithCachedPattern(
                  str,
                  ClientManagers.moduleManager.antiStrike.getScoreboardTitleServerName(),
                  "Augustus",
                  this::augustusLambda$filterText$9,
                  this::augustusLambda$filterText$10,
                  this::augustusLambda$filterText$11,
                  value
               );
               this.lastPlayerName = str6;
            }

            if (!ClientManagers.moduleManager.antiStrike.getScoreboardLineServerName().isEmpty()) {
               String str7 = ClientManagers.moduleManager.antiStrike.getScoreboardLineServerName();
               str = TextRendererStatics.replaceWithCachedPattern(
                  str,
                  ClientManagers.moduleManager.antiStrike.getScoreboardLineServerName(),
                  "Augustus",
                  this::augustusLambda$filterText$12,
                  this::augustusLambda$filterText$13,
                  this::augustusLambda$filterText$14,
                  value
               );
               this.lastAltPlayerName = str7;
            }
         }

         return str;
      }
   }

   public float getCharWidthFloat(char ch) {
      if (ch == 167) {
         return -1.0F;
      } else if (ch != ' ' && ch != 160) {
         int n = ch < TextRendererStatics.ASCII_CHAR_LOOKUP.length ? TextRendererStatics.ASCII_CHAR_LOOKUP[ch] : -1;
         if (ch > 0 && n != -1 && !this.f_37600056) {
            return this.charWidth[n];
         } else if (this.f_90606761[ch] != 0) {
            int n2 = this.f_90606761[ch] >>> 4 & 15;
            int n3 = this.f_90606761[ch] & 15;
            n3++;
            return (n3 - n2) / 2.0F + 1.0F;
         } else {
            return 0.0F;
         }
      } else {
         return this.f_37600056 ? 4.0F : this.charWidth[32];
      }
   }

   public int getFormatCodeIndex(String str, int n) {
      char ch = Character.toLowerCase(str.charAt(n));
      return ch < TextRendererStatics.COLOR_CODE_LOOKUP.length ? TextRendererStatics.COLOR_CODE_LOOKUP[ch] : -1;
   }

   public double getStringWidthFloat(String str) {
      if (str == null) {
         return 0.0;
      } else {
         float f = 0.0F;
         boolean flag = false;

         for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);
            float charWidthFloat = this.getCharWidthFloat(ch);
            if (charWidthFloat < 0.0F && i < str.length() - 1) {
               ch = str.charAt(++i);
               if (ch == 'l' || ch == 'L') {
                  flag = true;
               } else if (ch == 'r' || ch == 'R') {
                  flag = false;
               }

               charWidthFloat = 0.0F;
            }

            f += charWidthFloat;
            if (flag && charWidthFloat > 0.0F) {
               f += this.f_37600056 ? 0.5F : this.offsetBold;
            }
         }

         return f;
      }
   }

   public float renderChar(char ch, boolean flag, C_93396801 worldRenderer, int n) {
      if (ch != ' ' && ch != 160) {
         return n != -1 && !this.f_37600056 ? this.renderDefaultChar(n, flag, worldRenderer) : this.m_02598855(ch, flag);
      } else {
         return !this.f_37600056 ? this.charWidth[ch] : 4.0F;
      }
   }

   public float renderDefaultChar(int n, boolean flag, C_93396801 worldRenderer) {
      int n2 = n % 16 * 8;
      int n3 = n / 16 * 8;
      int n4 = flag ? 1 : 0;
      float f = this.charWidth[n];
      float f2 = 7.99F;
      worldRenderer.m_07150154(this.f_60959653 + n4, this.f_85565820, 0.0)
         .m_37170459(n2 / 128.0F, n3 / 128.0F)
         .m_01677209(this.f_39818106, this.f_85293190, this.f_15886489, this.f_05426864)
         .m_27858740();
      worldRenderer.m_07150154(this.f_60959653 - n4, this.f_85565820 + 7.99F, 0.0)
         .m_37170459(n2 / 128.0F, (n3 + 7.99F) / 128.0F)
         .m_01677209(this.f_39818106, this.f_85293190, this.f_15886489, this.f_05426864)
         .m_27858740();
      worldRenderer.m_07150154(this.f_60959653 + f2 - 1.0F - n4, this.f_85565820 + 7.99F, 0.0)
         .m_37170459((n2 + f2 - 1.0F) / 128.0F, (n3 + 7.99F) / 128.0F)
         .m_01677209(this.f_39818106, this.f_85293190, this.f_15886489, this.f_05426864)
         .m_27858740();
      worldRenderer.m_07150154(this.f_60959653 + f2 - 1.0F + n4, this.f_85565820, 0.0)
         .m_37170459((n2 + f2 - 1.0F) / 128.0F, n3 / 128.0F)
         .m_01677209(this.f_39818106, this.f_85293190, this.f_15886489, this.f_05426864)
         .m_27858740();
      return f;
   }

   public void renderStringAtPos(String str, C_93396801 worldRenderer, float f, float f2, float f3, float f4, boolean flag) {
      boolean flag2 = ClientManagers.moduleManager.antiStrike.isToggled()
         && ClientManagers.moduleManager.antiStrike.removeColorCodes.getValue()
         && Minecraft.m_20213497().f_28396371 != null
         && !flag;

      for (int i = 0; i < str.length(); i++) {
         char ch = str.charAt(i);
         if (ch == 167 && i + 1 < str.length()) {
            int formatCodeIndex = this.getFormatCodeIndex(str, i + 1);
            if (formatCodeIndex < 16) {
               this.f_54450819 = false;
               this.f_11210598 = false;
               this.f_76264799 = false;
               this.f_28543058 = false;
               this.f_89745975 = false;
               if (formatCodeIndex < 0 || formatCodeIndex > 15) {
                  formatCodeIndex = 15;
               }

               int n = this.f_85537185[formatCodeIndex];
               if (Config.isCustomColors()) {
                  n = CustomColors.getTextColor(formatCodeIndex, n);
               }

               this.f_56142666 = n;
               if (!flag2) {
                  this.f_39818106 = (n >> 16) / 255.0F;
                  this.f_85293190 = (n >> 8 & 0xFF) / 255.0F;
                  this.f_15886489 = (n & 0xFF) / 255.0F;
               }
            } else if (formatCodeIndex == 16) {
               this.f_54450819 = !flag2;
            } else if (formatCodeIndex == 17) {
               this.f_11210598 = !flag2;
            } else if (formatCodeIndex == 18) {
               this.f_76264799 = !flag2;
            } else if (formatCodeIndex == 19) {
               this.f_28543058 = !flag2;
            } else if (formatCodeIndex == 20) {
               this.f_89745975 = !flag2;
            } else if (formatCodeIndex == 21) {
               this.f_54450819 = false;
               this.f_11210598 = false;
               this.f_76264799 = false;
               this.f_28543058 = false;
               this.f_89745975 = false;
               this.f_39818106 = f;
               this.f_15886489 = f3;
               this.f_85293190 = f2;
               this.f_05426864 = f4;
            }

            i++;
         } else {
            int n2 = ch < TextRendererStatics.ASCII_CHAR_LOOKUP.length ? TextRendererStatics.ASCII_CHAR_LOOKUP[ch] : -1;
            if (this.f_54450819 && n2 != -1) {
               int charWidth2 = this.m_11668766(ch);

               char ch2;
               do {
                  n2 = this.f_86442698.nextInt(StaticInits.CHARS.length());
                  ch2 = StaticInits.CHARS.charAt(n2);
               } while (charWidth2 != this.m_11668766(ch2));

               ch = ch2;
            }

            float f5 = n2 != -1 && !this.f_37600056 ? this.offsetBold : 0.5F;
            float f6 = this.renderChar(ch, this.f_89745975, worldRenderer, n2);
            if (this.f_11210598) {
               this.f_60959653 += f5;
               this.renderChar(ch, this.f_89745975, worldRenderer, n2);
               this.f_60959653 -= f5;
               f6 += f5;
            }

            if (this.f_76264799) {
               float posX2 = this.f_60959653;
               float f7 = this.f_85565820 + this.f_30706543 / 2;
               float f8 = this.f_60959653 + f6;
               float f9 = this.f_85565820 + this.f_30706543 / 2 - 1.0F;
               C_37925375.m_52015173();
               this.setColor(this.f_39818106, this.f_85293190, this.f_15886489, this.f_05426864);
               GL11.glBegin(7);
               GL11.glVertex2d(posX2, f7);
               GL11.glVertex2d(f8, f7);
               GL11.glVertex2d(f8, f9);
               GL11.glVertex2d(posX2, f9);
               GL11.glEnd();
               C_37925375.m_33736929();
            }

            if (this.f_28543058) {
               float f10 = this.f_60959653 - 1.0F;
               float f11 = this.f_85565820 + this.f_30706543;
               float f12 = this.f_60959653 + f6;
               float f13 = this.f_85565820 + this.f_30706543 - 1.0F;
               C_37925375.m_52015173();
               this.setColor(this.f_39818106, this.f_85293190, this.f_15886489, this.f_05426864);
               GL11.glBegin(7);
               GL11.glVertex2d(f10, f11);
               GL11.glVertex2d(f12, f11);
               GL11.glVertex2d(f12, f13);
               GL11.glVertex2d(f10, f13);
               GL11.glEnd();
               C_37925375.m_33736929();
            }

            this.f_60959653 += f6;
         }
      }
   }

   public int renderStringForeground(String str, float f, float f2, int n, C_93396801 worldRenderer, boolean flag) {
      if (str == null) {
         return 0;
      } else {
         if (this.f_05537463) {
            str = this.m_00181024(str);
         }

         if ((n & -67108864) == 0) {
            n |= -16777216;
         }

         this.f_39818106 = (n >> 16 & 0xFF) / 255.0F;
         this.f_85293190 = (n >> 8 & 0xFF) / 255.0F;
         this.f_15886489 = (n & 0xFF) / 255.0F;
         this.f_05426864 = (n >> 24 & 0xFF) / 255.0F;
         this.f_60959653 = f;
         this.f_85565820 = f2;
         this.renderStringAtPos(str, worldRenderer, this.f_39818106, this.f_85293190, this.f_15886489, this.f_05426864, flag);
         return (int)this.f_60959653;
      }
   }

   public int renderStringShadow(String str, float f, float f2, int n, C_93396801 worldRenderer, boolean flag) {
      if (str == null) {
         return 0;
      } else {
         if (this.f_05537463) {
            str = this.m_00181024(str);
         }

         if ((n & -67108864) == 0) {
            n |= -16777216;
         }

         n = (n & 16579836) >> 2 | n & 0xFF000000;
         this.f_39818106 = (n >> 16 & 0xFF) / 255.0F;
         this.f_85293190 = (n >> 8 & 0xFF) / 255.0F;
         this.f_15886489 = (n & 0xFF) / 255.0F;
         this.f_05426864 = (n >> 24 & 0xFF) / 255.0F;
         this.setColor(this.f_39818106, this.f_85293190, this.f_15886489, this.f_05426864);
         this.f_60959653 = f;
         this.f_85565820 = f2;
         this.renderStringShadowAtPos(str, worldRenderer, this.f_39818106, this.f_85293190, this.f_15886489, this.f_05426864, flag);
         return (int)this.f_60959653;
      }
   }

   public void renderStringShadowAtPos(String str, C_93396801 worldRenderer, float f, float f2, float f3, float f4, boolean flag) {
      boolean flag2 = ClientManagers.moduleManager.antiStrike.isToggled()
         && ClientManagers.moduleManager.antiStrike.removeColorCodes.getValue()
         && Minecraft.m_20213497().f_28396371 != null
         && !flag;

      for (int i = 0; i < str.length(); i++) {
         char ch = str.charAt(i);
         if (ch == 167 && i + 1 < str.length()) {
            int formatCodeIndex = this.getFormatCodeIndex(str, i + 1);
            if (formatCodeIndex < 16) {
               this.f_54450819 = false;
               this.f_11210598 = false;
               this.f_76264799 = false;
               this.f_28543058 = false;
               this.f_89745975 = false;
               if (formatCodeIndex < 0 || formatCodeIndex > 15) {
                  formatCodeIndex = 15;
               }

               formatCodeIndex += 16;
               int n = this.f_85537185[formatCodeIndex];
               if (Config.isCustomColors()) {
                  n = CustomColors.getTextColor(formatCodeIndex, n);
               }

               this.f_56142666 = n;
               if (!flag2) {
                  this.f_39818106 = (n >> 16) / 255.0F;
                  this.f_85293190 = (n >> 8 & 0xFF) / 255.0F;
                  this.f_15886489 = (n & 0xFF) / 255.0F;
               }
            } else if (formatCodeIndex == 16) {
               this.f_54450819 = !flag2;
            } else if (formatCodeIndex == 17) {
               this.f_11210598 = !flag2;
            } else if (formatCodeIndex == 18) {
               this.f_76264799 = !flag2;
            } else if (formatCodeIndex == 19) {
               this.f_28543058 = !flag2;
            } else if (formatCodeIndex == 20) {
               this.f_89745975 = !flag2;
            } else if (formatCodeIndex == 21) {
               this.f_54450819 = false;
               this.f_11210598 = false;
               this.f_76264799 = false;
               this.f_28543058 = false;
               this.f_89745975 = false;
               this.f_39818106 = f;
               this.f_85293190 = f2;
               this.f_15886489 = f3;
               this.f_05426864 = f4;
            }

            i++;
         } else {
            int n2 = ch < TextRendererStatics.ASCII_CHAR_LOOKUP.length ? TextRendererStatics.ASCII_CHAR_LOOKUP[ch] : -1;
            if (this.f_54450819 && n2 != -1) {
               int charWidth2 = this.m_11668766(ch);

               char ch2;
               do {
                  n2 = this.f_86442698.nextInt(StaticInits.CHARS.length());
                  ch2 = StaticInits.CHARS.charAt(n2);
               } while (charWidth2 != this.m_11668766(ch2));

               ch = ch2;
            }

            float f5 = n2 != -1 && !this.f_37600056 ? this.offsetBold : 0.5F;
            boolean flag3 = ch == 0 || n2 == -1 || this.f_37600056;
            if (flag3) {
               this.f_60959653 -= f5;
               this.f_85565820 -= f5;
            }

            float f6 = this.renderChar(ch, this.f_89745975, worldRenderer, n2);
            if (flag3) {
               this.f_60959653 += f5;
               this.f_85565820 += f5;
            }

            if (this.f_11210598) {
               this.f_60959653 += f5;
               if (flag3) {
                  this.f_60959653 -= f5;
                  this.f_85565820 -= f5;
               }

               this.renderChar(ch, this.f_89745975, worldRenderer, n2);
               this.f_60959653 -= f5;
               if (flag3) {
                  this.f_60959653 += f5;
                  this.f_85565820 += f5;
               }

               f6 += f5;
            }

            if (this.f_76264799) {
               float posX2 = this.f_60959653;
               float f7 = this.f_85565820 + this.f_30706543 / 2;
               float f8 = this.f_60959653 + f6;
               float f9 = this.f_85565820 + this.f_30706543 / 2 - 1.0F;
               C_37925375.m_52015173();
               this.setColor(this.f_39818106, this.f_85293190, this.f_15886489, this.f_05426864);
               GL11.glBegin(7);
               GL11.glVertex2d(posX2, f7);
               GL11.glVertex2d(f8, f7);
               GL11.glVertex2d(f8, f9);
               GL11.glVertex2d(posX2, f9);
               GL11.glEnd();
               C_37925375.m_33736929();
            }

            if (this.f_28543058) {
               float f10 = this.f_60959653 - 1.0F;
               float f11 = this.f_85565820 + this.f_30706543;
               float f12 = this.f_60959653 + f6;
               float f13 = this.f_85565820 + this.f_30706543 - 1.0F;
               C_37925375.m_52015173();
               this.setColor(this.f_39818106, this.f_85293190, this.f_15886489, this.f_05426864);
               GL11.glBegin(7);
               GL11.glVertex2d(f10, f11);
               GL11.glVertex2d(f12, f11);
               GL11.glVertex2d(f12, f13);
               GL11.glVertex2d(f10, f13);
               GL11.glEnd();
               C_37925375.m_33736929();
            }

            this.f_60959653 += f6;
         }
      }
   }

   public void setColor(float f, float f2, float f3, float f4) {
      C_37925375.m_64365553(f, f2, f3, f4);
   }

   @Override
   public float getFontHeight() {
      return this.f_30706543;
   }

   @Inject(
      method = "<init>(Lnet/minecraft/unmapped/C_76792751;Lnet/minecraft/unmapped/C_22168528;Lnet/minecraft/unmapped/C_82920792;Z)V",
      at = @At("CTOR_HEAD"),
      require = 0
   )
   private void augustus$initFields$0(C_76792751 value, C_22168528 value2, C_82920792 value3, boolean flag, CallbackInfo ci) {
      this.offsetBold = 1.0F;
      this.charWidth = new float[256];
      this.blend = false;
      this.oldBlendState = new GlBlendState();
   }

   public Object augustusLambda$filterText$0() {
      return this.serverIpPattern;
   }

   public Object augustusLambda$filterText$1() {
      return this.lastServerIp;
   }

   public Object augustusLambda$filterText$10() {
      return this.lastPlayerName;
   }

   public void augustusLambda$filterText$11(Pattern pattern4) {
      this.playerNamePattern = pattern4;
   }

   public Object augustusLambda$filterText$12() {
      return this.altPlayerNamePattern;
   }

   public Object augustusLambda$filterText$13() {
      return this.lastAltPlayerName;
   }

   public void augustusLambda$filterText$14(Pattern pattern5) {
      this.altPlayerNamePattern = pattern5;
   }

   public void augustusLambda$filterText$2(Pattern pattern) {
      this.serverIpPattern = pattern;
   }

   public Object augustusLambda$filterText$3() {
      return this.customDomainPattern;
   }

   public Object augustusLambda$filterText$4() {
      return this.lastCustomDomain;
   }

   public void augustusLambda$filterText$5(Pattern pattern2) {
      this.customDomainPattern = pattern2;
   }

   public Object augustusLambda$filterText$6() {
      return this.altDomainPattern;
   }

   public Object augustusLambda$filterText$7() {
      return this.lastAltDomain;
   }

   public void augustusLambda$filterText$8(Pattern pattern3) {
      this.altDomainPattern = pattern3;
   }

   public Object augustusLambda$filterText$9() {
      return this.playerNamePattern;
   }

}
