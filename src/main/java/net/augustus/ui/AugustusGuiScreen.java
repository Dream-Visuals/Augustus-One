package net.augustus.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.Window;
import org.lwjgl.opengl.GL11;

public class AugustusGuiScreen extends Screen {
   private final List passwordFields;
   private boolean renderDefaultBackground;
   private final List textFields;
   private Screen parentScreen;
   private int nextControlId;
   private final Map buttonClickHandlers = new HashMap();

   public static void disableScissor() {
      GL11.glDisable(3089);
   }

   public void navigateBack() {
      this.minecraft.openScreen(this.getParentScreen());
   }

   public void drawCenteredString(String str, float f, float f2) {
      this.drawCenteredString(str, f, f2, -1);
   }

   public void disableDefaultBackground() {
      this.renderDefaultBackground = false;
   }

   @Override
   public void resize(Minecraft mc2, int n, int n2) {
      super.resize(mc2, n, n2);
   }

   private void onBackButtonClicked(ButtonWidget button) {
      this.navigateBack();
   }

   public AugustusGuiScreen() {
      this.textFields = new ArrayList();
      this.passwordFields = new ArrayList();
      this.nextControlId = 0;
      this.renderDefaultBackground = true;
   }

   public AugustusGuiScreen(Screen screen) {
      super();
      this.parentScreen = screen;
      this.textFields = new ArrayList();
      this.passwordFields = new ArrayList();
      this.nextControlId = 0;
      this.renderDefaultBackground = true;
   }

   public ButtonWidget addButton(int n, int n2, int n3, int n4, String str, GuiButtonClickHandler guiButtonClickHandler) {
      int nextControlId2 = this.nextControlId;
      ButtonWidget button = new ButtonWidget(nextControlId2, n, n2, n3, n4, str);
      this.buttons.add(button);
      this.buttonClickHandlers.put(nextControlId2, guiButtonClickHandler);
      this.nextControlId++;
      return button;
   }

   public void initContent() {
   }

   public int getCenterY() {
      return this.height / 2;
   }

   public static void enableScissor(int n, int n2, int n3, int n4) {
      int n5 = n3 - n;
      int n6 = n4 - n2;
      Window sr = new Window(Minecraft.getInstance());
      int scaleFactor = sr.getScale();
      GL11.glScissor(n * scaleFactor, (sr.getHeight() - n4) * scaleFactor, n5 * scaleFactor, n6 * scaleFactor);
      GL11.glEnable(3089);
   }

   public int getCenterX() {
      return this.width / 2;
   }

   public void drawTooltip(List list, int n, int n2) {
      this.renderTooltip(list, n + 5, n2 + 5);
   }

   @Override
   public void keyPressed(char typedChar, int keyCode) throws IOException {
      if (keyCode == 1 && this.getParentScreen() != null) {
         this.navigateBack();
      } else {
         super.keyPressed(typedChar, keyCode);

         for (TextFieldWidget guiTextField : (Iterable<TextFieldWidget>)(Iterable)this.textFields) {
            guiTextField.keyPressed(typedChar, keyCode);
         }

         for (GuiPasswordField guiPasswordField : (Iterable<GuiPasswordField>)(Iterable)this.passwordFields) {
            guiPasswordField.textboxKeyTyped(typedChar, keyCode);
         }
      }
   }

   public void drawCenteredString(String str, float f, float f2, int n) {
      Minecraft.getInstance().textRenderer.drawWithShadow(str, f - Minecraft.getInstance().textRenderer.getWidth(str) / 2.0F, f2, n);
   }

   public void drawString(String str, float f, float f2, int n) {
      Minecraft.getInstance().textRenderer.drawWithShadow(str, f, f2, n);
   }

   public void openScreen(Screen screen) {
      Minecraft.getInstance().openScreen(screen);
   }

   public void drawString(String str, float f, float f2) {
      this.drawString(str, f, f2, -1);
   }

   public void setParentScreen(Screen screen) {
      this.parentScreen = screen;
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);

      for (TextFieldWidget guiTextField : (Iterable<TextFieldWidget>)(Iterable)this.textFields) {
         guiTextField.mouseClicked(mouseX, mouseY, mouseButton);
      }

      for (GuiPasswordField guiPasswordField : (Iterable<GuiPasswordField>)(Iterable)this.passwordFields) {
         guiPasswordField.mouseClicked(mouseX, mouseY, mouseButton);
      }
   }

   public void drawCenteredScaledString(String str, float f, float f2, float f3) {
      this.drawScaledString(str, f - Minecraft.getInstance().textRenderer.getWidth(str) / 2.0F, f2, f3, -1);
   }

   public void drawScaledString(String str, float f, float f2, float f3, int n) {
      GL11.glPushMatrix();
      GL11.glScalef(f3, f3, f3);
      Minecraft.getInstance().textRenderer.drawWithShadow(str, f, f2, n);
      GL11.glPopMatrix();
   }

   public Screen getParentScreen() {
      return this.parentScreen;
   }

   public void drawContent(int n, int n2, float f) {
   }

   @Override
   public void tick() {
      super.tick();

      for (TextFieldWidget guiTextField : (Iterable<TextFieldWidget>)(Iterable)this.textFields) {
         guiTextField.tick();
      }

      for (GuiPasswordField guiPasswordField : (Iterable<GuiPasswordField>)(Iterable)this.passwordFields) {
         guiPasswordField.updateCursorCounter();
      }
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      if (this.renderDefaultBackground) {
         this.renderBackground();
         BlurShadowManager.flushRenderQueues(new Window(this.minecraft), true);
      }

      for (TextFieldWidget guiTextField : (Iterable<TextFieldWidget>)(Iterable)this.textFields) {
         guiTextField.render();
      }

      for (GuiPasswordField guiPasswordField : (Iterable<GuiPasswordField>)(Iterable)this.passwordFields) {
         guiPasswordField.drawTextBox();
      }

      this.drawContent(mouseX, mouseY, partialTicks);
      super.render(mouseX, mouseY, partialTicks);
   }

   public GuiPasswordField addPasswordField(int n, int n2, int n3, int n4) {
      int nextControlId2 = this.nextControlId;
      GuiPasswordField guiPasswordField = new GuiPasswordField(nextControlId2, Minecraft.getInstance().textRenderer, n, n2, n3, n4);
      guiPasswordField.setMaxStringLength(1337);
      this.nextControlId++;
      this.passwordFields.add(guiPasswordField);
      return guiPasswordField;
   }

   @Override
   public final void init() {
      super.init();
      this.buttonClickHandlers.clear();
      this.buttons.clear();
      this.textFields.clear();
      this.passwordFields.clear();
      if (this.getParentScreen() != null) {
         int n = this.height - 26;
         GuiButtonClickHandler guiButtonClickHandler = button -> this.onBackButtonClicked(button);
         this.addButton(5, n, 20, 20, "<-", guiButtonClickHandler);
      }

      this.initContent();
   }

   public void drawScaledString(String str, float f, float f2, float f3) {
      this.drawScaledString(str, f, f2, f3, -1);
   }

   public int getStringWidth(String str) {
      return Minecraft.getInstance().textRenderer.getWidth(str);
   }

   public TextFieldWidget addTextField(int n, int n2, int n3, int n4) {
      int nextControlId2 = this.nextControlId;
      TextFieldWidget guiTextField = new TextFieldWidget(nextControlId2, Minecraft.getInstance().textRenderer, n, n2, n3, n4);
      guiTextField.setMaxLength(1337);
      this.nextControlId++;
      this.textFields.add(guiTextField);
      return guiTextField;
   }

   @Override
   public void buttonClicked(ButtonWidget button) throws IOException {
      super.buttonClicked(button);

      try {
         ((GuiButtonClickHandler)this.buttonClickHandlers.get(button.id)).onClick(button);
      } catch (Exception var3) {
      }
   }
}
