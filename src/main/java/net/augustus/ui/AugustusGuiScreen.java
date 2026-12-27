package net.augustus.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.opengl.GL11;

public class AugustusGuiScreen extends C_85740840 {
   private final List<GuiPasswordField> passwordFields;
   private boolean renderDefaultBackground;
   private final List<C_16178213> textFields;
   private C_85740840 parentScreen;
   private int nextControlId;
   private final Map buttonClickHandlers = new HashMap();

   public static void disableScissor() {
      GL11.glDisable(3089);
   }

   public void navigateBack() {
      this.f_78495264.m_52715402(this.getParentScreen());
   }

   public void drawCenteredString(String str, float f, float f2) {
      this.drawCenteredString(str, f, f2, -1);
   }

   public void disableDefaultBackground() {
      this.renderDefaultBackground = false;
   }

   public void m_95528742(Minecraft mc2, int n, int n2) {
      super.m_95528742(mc2, n, n2);
   }

   private void onBackButtonClicked(C_85125467 button) {
      this.navigateBack();
   }

   public AugustusGuiScreen() {
      this.textFields = new ArrayList();
      this.passwordFields = new ArrayList();
      this.nextControlId = 0;
      this.renderDefaultBackground = true;
   }

   public AugustusGuiScreen(C_85740840 screen) {
      this.parentScreen = screen;
      this.textFields = new ArrayList();
      this.passwordFields = new ArrayList();
      this.nextControlId = 0;
      this.renderDefaultBackground = true;
   }

   public C_85125467 addButton(int n, int n2, int n3, int n4, String str, GuiButtonClickHandler guiButtonClickHandler) {
      int nextControlId2 = this.nextControlId;
      C_85125467 button = new C_85125467(nextControlId2, n, n2, n3, n4, str);
      this.f_78519977.add(button);
      this.buttonClickHandlers.put(nextControlId2, guiButtonClickHandler);
      this.nextControlId++;
      return button;
   }

   public void initContent() {
   }

   public int getCenterY() {
      return this.f_07021018 / 2;
   }

   public static void enableScissor(int n, int n2, int n3, int n4) {
      int n5 = n3 - n;
      int n6 = n4 - n2;
      C_43718703 sr = new C_43718703(Minecraft.m_20213497());
      int scaleFactor = sr.m_51467571();
      GL11.glScissor(n * scaleFactor, (sr.m_16103615() - n4) * scaleFactor, n5 * scaleFactor, n6 * scaleFactor);
      GL11.glEnable(3089);
   }

   public int getCenterX() {
      return this.f_05230747 / 2;
   }

   public void drawTooltip(List list, int n, int n2) {
      this.m_27390762(list, n + 5, n2 + 5);
   }

   public void m_29116903(char typedChar, int keyCode) {
      if (keyCode == 1 && this.getParentScreen() != null) {
         this.navigateBack();
      } else {
         super.m_29116903(typedChar, keyCode);

         for (C_16178213 guiTextField : this.textFields) {
            guiTextField.m_47314154(typedChar, keyCode);
         }

         for (GuiPasswordField guiPasswordField : this.passwordFields) {
            guiPasswordField.textboxKeyTyped(typedChar, keyCode);
         }
      }
   }

   public void drawCenteredString(String str, float f, float f2, int n) {
      Minecraft.m_20213497().f_21497584.m_27673420(str, f - Minecraft.m_20213497().f_21497584.m_09235706(str) / 2.0F, f2, n);
   }

   public void drawString(String str, float f, float f2, int n) {
      Minecraft.m_20213497().f_21497584.m_27673420(str, f, f2, n);
   }

   public void openScreen(C_85740840 screen) {
      Minecraft.m_20213497().m_52715402(screen);
   }

   public void drawString(String str, float f, float f2) {
      this.drawString(str, f, f2, -1);
   }

   public void setParentScreen(C_85740840 screen) {
      this.parentScreen = screen;
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      super.m_23755539(mouseX, mouseY, mouseButton);

      for (C_16178213 guiTextField : this.textFields) {
         guiTextField.m_27301372(mouseX, mouseY, mouseButton);
      }

      for (GuiPasswordField guiPasswordField : this.passwordFields) {
         guiPasswordField.mouseClicked(mouseX, mouseY, mouseButton);
      }
   }

   public void drawCenteredScaledString(String str, float f, float f2, float f3) {
      this.drawScaledString(str, f - Minecraft.m_20213497().f_21497584.m_09235706(str) / 2.0F, f2, f3, -1);
   }

   public void drawScaledString(String str, float f, float f2, float f3, int n) {
      GL11.glPushMatrix();
      GL11.glScalef(f3, f3, f3);
      Minecraft.m_20213497().f_21497584.m_27673420(str, f, f2, n);
      GL11.glPopMatrix();
   }

   public C_85740840 getParentScreen() {
      return this.parentScreen;
   }

   public void drawContent(int n, int n2, float f) {
   }

   public void m_53520780() {
      super.m_53520780();

      for (C_16178213 guiTextField : this.textFields) {
         guiTextField.m_85307449();
      }

      for (GuiPasswordField guiPasswordField : this.passwordFields) {
         guiPasswordField.updateCursorCounter();
      }
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      if (this.renderDefaultBackground) {
         this.m_34695786();
         BlurShadowManager.flushRenderQueues(new C_43718703(this.f_78495264), true);
      }

      for (C_16178213 guiTextField : this.textFields) {
         guiTextField.m_30049367();
      }

      for (GuiPasswordField guiPasswordField : this.passwordFields) {
         guiPasswordField.drawTextBox();
      }

      this.drawContent(mouseX, mouseY, partialTicks);
      super.m_93956703(mouseX, mouseY, partialTicks);
   }

   public GuiPasswordField addPasswordField(int n, int n2, int n3, int n4) {
      int nextControlId2 = this.nextControlId;
      GuiPasswordField guiPasswordField = new GuiPasswordField(nextControlId2, Minecraft.m_20213497().f_21497584, n, n2, n3, n4);
      guiPasswordField.setMaxStringLength(1337);
      this.nextControlId++;
      this.passwordFields.add(guiPasswordField);
      return guiPasswordField;
   }

   public final void m_41805697() {
      super.m_41805697();
      this.buttonClickHandlers.clear();
      this.f_78519977.clear();
      this.textFields.clear();
      this.passwordFields.clear();
      if (this.getParentScreen() != null) {
         int n = this.f_07021018 - 26;
         GuiButtonClickHandler guiButtonClickHandler = button -> this.onBackButtonClicked(button);
         this.addButton(5, n, 20, 20, "<-", guiButtonClickHandler);
      }

      this.initContent();
   }

   public void drawScaledString(String str, float f, float f2, float f3) {
      this.drawScaledString(str, f, f2, f3, -1);
   }

   public int getStringWidth(String str) {
      return Minecraft.m_20213497().f_21497584.m_09235706(str);
   }

   public C_16178213 addTextField(int n, int n2, int n3, int n4) {
      int nextControlId2 = this.nextControlId;
      C_16178213 guiTextField = new C_16178213(nextControlId2, Minecraft.m_20213497().f_21497584, n, n2, n3, n4);
      guiTextField.m_59977312(1337);
      this.nextControlId++;
      this.textFields.add(guiTextField);
      return guiTextField;
   }

   public void m_30778170(C_85125467 button) {
      super.m_30778170(button);

      try {
         ((GuiButtonClickHandler)this.buttonClickHandlers.get(button.f_92999450)).onClick(button);
      } catch (Exception e) {
      }
   }
}
