package net.augustus.ui;

import java.util.UUID;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;

public class BungeeHackScreen extends AugustusGuiScreen {
   public static boolean enabled = false;
   private C_16178213 targetAddressField;
   public static String spoofedUuid = UUID.randomUUID().toString();
   public static String spoofedIp = "127.0.0.1";
   private C_16178213 playerUuidField;

   private void onToggleButtonClicked(C_85125467 button) {
      enabled = !enabled;
      button.f_35112386 = this.getToggleButtonLabel();
   }

   public BungeeHackScreen(C_85740840 screen) {
      super(screen);
   }

   private String getToggleButtonLabel() {
      return "Enabled: " + (enabled ? C_49122968.f_90479454 + "yes" : C_49122968.f_40250287 + "no");
   }

   public static String appendBungeeForwarding(String str) {
      if (enabled) {
         str = str + "\u0000" + spoofedIp + "\u00000" + spoofedUuid.replace("-", "");
      }

      return str;
   }

   @Override
   public void drawContent(int n, int n2, float f) {
      this.f_78495264
         .f_21497584
         .m_27673420(
            "Target Address",
            this.targetAddressField.f_62122459 + this.targetAddressField.m_91553814() + 12,
            this.targetAddressField.f_90267608 + this.targetAddressField.getHeight() / 4.0F,
            -1
         );
      this.f_78495264
         .f_21497584
         .m_27673420(
            "Player UUID",
            this.playerUuidField.f_62122459 + this.playerUuidField.m_91553814() + 12,
            this.playerUuidField.f_90267608 + this.playerUuidField.getHeight() / 4.0F,
            -1
         );
   }

   @Override
   public void initContent() {
      super.initContent();
      int n = this.f_07021018 / 4 + 48;
      int n2 = this.f_05230747 / 2 - 100;
      this.targetAddressField = this.addTextField(n2, n, 200, 20);
      n2 = this.f_05230747 / 2 - 100;
      this.playerUuidField = this.addTextField(n2, n + 20 + 3, 200, 20);
      this.targetAddressField.m_31911570(spoofedIp);
      this.playerUuidField.m_31911570(spoofedUuid);
      this.targetAddressField.setTextChangeListener(obj -> spoofedIp = (String)obj);
      this.playerUuidField.setTextChangeListener(obj2 -> spoofedUuid = (String)obj2);
      int n7 = this.f_05230747 / 2 - 100;
      n2 = this.f_07021018 / 2 + 40;
      this.addButton(n7, n2, 200, 20, this.getToggleButtonLabel(), button -> this.onToggleButtonClicked(button));
   }
}
