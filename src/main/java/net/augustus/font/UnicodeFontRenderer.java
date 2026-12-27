package net.augustus.font;

import fr.augustusfabric.added.GlStateManagerStatics;
import java.awt.Color;
import java.awt.Font;
import net.augustus.utils.render.GlStateSaver;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import org.lwjgl.opengl.GL11;
import org.newdawn.slick.SlickException;
import org.newdawn.slick.UnicodeFont;
import org.newdawn.slick.font.effects.ColorEffect;

public class UnicodeFontRenderer {
   private final Font awtFont;
   private final UnicodeFont unicodeFont;
   private final GlStateSaver glStateSaver = GlStateSaver.create();
   private final float scaleFactor;

   public void loadGlyphs() {
      try {
         this.unicodeFont.loadGlyphs();
      } catch (SlickException e) {
         throw new RuntimeException(e);
      }
   }

   public float drawStringWithShadow(String str, float f, float f2, int n) {
      this.drawString(str, f + 1.0F, f2 + 1.0F, -16777216);
      return this.drawString(str, f, f2, n);
   }

   public int getCharWidth(char ch) {
      return (int)(this.getStringWidth(Character.toString(ch)) / this.scaleFactor);
   }

   public Font getAwtFont() {
      return this.awtFont;
   }

   public void drawCenteredString(String str, float f, float f2, int n) {
      this.drawString(str, f - this.getStringWidth(str) / 2, f2, n);
   }

   public int getStringHeight(String str) {
      return (int)(this.unicodeFont.getHeight(str) / this.scaleFactor);
   }

   public int getStringWidth(String str) {
      return (int)(this.unicodeFont.getWidth(str) / this.scaleFactor);
   }

   public UnicodeFontRenderer(Font font) {
      this.scaleFactor = new C_43718703(Minecraft.m_20213497()).m_51467571();
      this.unicodeFont = new UnicodeFont(font.deriveFont(0, font.getSize() / 2.0F * this.scaleFactor));
      this.awtFont = font;
      this.unicodeFont.addGlyphs(0, 8303);
      this.unicodeFont.addGlyphs("❤");
      this.unicodeFont.getEffects().add(new ColorEffect(Color.WHITE));
      this.loadGlyphs();
   }

   public UnicodeFontRenderer(Font font, float f) {
      this.scaleFactor = f;
      this.unicodeFont = new UnicodeFont(font.deriveFont(0, font.getSize() / 2.0F * this.scaleFactor));
      this.awtFont = font;
      this.unicodeFont.addGlyphs(0, 8303);
      this.unicodeFont.addGlyphs("❤");
      this.unicodeFont.getEffects().add(new ColorEffect(Color.WHITE));
      this.loadGlyphs();
   }

   public float drawString(String str, float f, float f2, int n) {
      if (str == null) {
         return 0.0F;
      } else {
         GL11.glPushMatrix();
         GL11.glScaled(1.0F / this.scaleFactor, 1.0F / this.scaleFactor, 1.0);
         this.glStateSaver.setBlend(true);
         this.glStateSaver.setLighting(false);
         this.glStateSaver.setTexture2D(false);
         this.glStateSaver.setAlpha(false);
         f *= this.scaleFactor;
         f2 *= this.scaleFactor;
         this.unicodeFont.drawString(f, f2, str, new org.newdawn.slick.Color(n));
         GL11.glDisable(3553);
         GL11.glBindTexture(3553, 0);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         C_16155876.m_16089536(
            GlStateManagerStatics.getBlendSrcFactor(),
            GlStateManagerStatics.getBlendDstFactor(),
            GlStateManagerStatics.getBlendSrcFactorAlpha(),
            GlStateManagerStatics.getBlendDstFactorAlpha()
         );
         this.glStateSaver.restoreAlpha();
         this.glStateSaver.restoreTexture2D();
         this.glStateSaver.restoreLighting();
         this.glStateSaver.restoreBlend();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
         C_37925375.m_20466433(0);
         return f;
      }
   }
}
