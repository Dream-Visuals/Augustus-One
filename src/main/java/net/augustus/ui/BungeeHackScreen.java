package net.augustus.ui;

import java.util.UUID;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Formatting;

public class BungeeHackScreen extends AugustusGuiScreen {
   public static boolean enabled = false;
   private TextFieldWidget targetAddressField;
   public static String spoofedUuid = UUID.randomUUID().toString();
   public static String spoofedIp = "127.0.0.1";
   private TextFieldWidget playerUuidField;

   private void onToggleButtonClicked(ButtonWidget button) {
      enabled = !enabled;
      button.message = this.getToggleButtonLabel();
   }

   public BungeeHackScreen(Screen screen) {
      super(screen);
   }

   private String getToggleButtonLabel() {
      return "Enabled: " + (enabled ? Formatting.GREEN + "yes" : Formatting.RED + "no");
   }

   public static String appendBungeeForwarding(String str) {
      if (enabled) {
         str = str + "\u0000" + spoofedIp + "\u00000" + spoofedUuid.replace("-", "");
      }

      return str;
   }

   @Override
   public void drawContent(int n, int n2, float f) {
      this.minecraft
         .textRenderer
         .drawWithShadow(
            "Target Address",
            this.targetAddressField.x + this.targetAddressField.getInnerWidth() + 12,
            this.targetAddressField.y + this.targetAddressField.getHeight() / 4.0F,
            -1
         );
      this.minecraft
         .textRenderer
         .drawWithShadow(
            "Player UUID",
            this.playerUuidField.x + this.playerUuidField.getInnerWidth() + 12,
            this.playerUuidField.y + this.playerUuidField.getHeight() / 4.0F,
            -1
         );
   }

   @Override
   public void initContent() {
      super.initContent();
      int n = this.height / 4 + 48;
      int n2 = this.width / 2 - 100;
      this.targetAddressField = this.addTextField(n2, n, 200, 20);
      n2 = this.width / 2 - 100;
      this.playerUuidField = this.addTextField(n2, n + 20 + 3, 200, 20);
      this.targetAddressField.setText(spoofedIp);
      this.playerUuidField.setText(spoofedUuid);
      this.targetAddressField.setTextChangeListener(obj -> spoofedIp = (String)obj);
      this.playerUuidField.setTextChangeListener(obj2 -> spoofedUuid = (String)obj2);
      int n7 = this.width / 2 - 100;
      n2 = this.height / 2 + 40;
      this.addButton(n7, n2, 200, 20, this.getToggleButtonLabel(), button -> this.onToggleButtonClicked(button));
   }
}
