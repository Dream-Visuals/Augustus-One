package net.augustus.ui.account;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import net.augustus.Augustus;
import net.augustus.alt.AltUsernameGenerator;
import net.augustus.config.ClientSettingsConfigFile;
import net.augustus.render.RenderUtil;
import net.augustus.settings.property.BooleanProperty;
import net.augustus.settings.property.StringProperty;
import net.augustus.ui.GuiButtonClickHandler;
import net.augustus.ui.GuiPasswordField;
import net.augustus.ui.menu.ClientMenuTab;
import net.augustus.ui.widgets.ScrollBar;
import net.augustus.utils.TuplePair;
import net.augustus.utils.file.ClientFileUtil;
import net.augustus.utils.file.ClientPaths;
import net.minecraft.unmapped.C_08565163;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88095733;
import net.minecraft.unmapped.C_91543234;
import org.apache.commons.lang3.Validate;

public class AccountManagerScreen extends ClientMenuTab {
   public static AccountManagerScreen instance;
   public static List randomNames = new ArrayList();
   private final List<C_91543234> savedServers;
   public static final CopyOnWriteArrayList<AccountEntry> accounts = new CopyOnWriteArrayList();
   public final BooleanProperty removeInvalidAccounts;
   private CompletableFuture activeLoginTask = null;
   private final StringProperty apiKey;
   private C_16178213 emailOrTokenField;
   private AccountEntry selectedAccount;
   public static final ScrollBar scrollBar = new ScrollBar(42);
   private GuiPasswordField passwordField;

   public void m_52921597(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      super.m_52921597(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
      double d = mouseY;
      scrollBar.handleMouseDrag(d);
   }

   private void loginFromClipboard() {
      if (this.activeLoginTask == null || this.activeLoginTask.isDone()) {
         String clipboardString = C_85740840.m_38845775();
         String[] parts = clipboardString.split(":");
         if (parts.length == 1 && parts[0].contains("@alt")) {
            this.setActiveLoginTask(CompletableFuture.runAsync(() -> loginClipboardAlteningToken(parts)));
         } else if (clipboardString.startsWith("eyJra") && clipboardString.length() > 16) {
            this.setActiveLoginTask(CompletableFuture.runAsync(() -> loginClipboardAccessToken(clipboardString)));
         } else if (parts.length == 1) {
            this.setActiveLoginTask(CompletableFuture.runAsync(() -> loginClipboardEasyMc(clipboardString)));
         } else if (parts.length == 2) {
            this.setActiveLoginTask(CompletableFuture.runAsync(() -> AccountAuthenticator.loginMicrosoftCredentials(parts[0], parts[1])));
         }
      }
   }

   private void loadRandomNames() {
      randomNames.clear();
      String str = Augustus.getInstance().getName().toLowerCase() + "/names";
      ClientFileUtil.extractResource("assets/augustus/RandomNames.txt", str, false);

      try {
         BufferedReader reader = new BufferedReader(new FileReader(ClientPaths.CLIENT_DIR + "/names/RandomNames.txt"));

         String str3;
         while ((str3 = reader.readLine()) != null) {
            if (!str3.equals("")) {
               randomNames.add(str3.trim());
            }
         }

         reader.close();
      } catch (IOException e) {
      }

      Collections.shuffle(randomNames);
   }

   private static void loginAlteningApiKey(String str) {
      AccountAuthenticator.generateAndLoginTheAltening(str);
   }

   public void m_29921564() {
      super.m_29921564();
      scrollBar.handleMouseWheel();
   }

   private void loginInputCredentials() {
      AccountAuthenticator.loginMicrosoftCredentials(this.emailOrTokenField.m_79292215(), this.passwordField.getText());
   }

   private void performFieldLogin() {
      if (this.activeLoginTask == null || this.activeLoginTask.isDone()) {
         if (this.emailOrTokenField.m_79292215().isEmpty() && this.passwordField.getText().isEmpty()) {
            CompletableFuture completableFuture = CompletableFuture.runAsync(() -> {
               String str;
               if (ThreadLocalRandom.current().nextBoolean()) {
                  str = SyllableUsernameGenerator.generateUsername();
               } else {
                  str = AltUsernameGenerator.generateUsername(16);
               }

               AccountAuthenticator.loginCracked(str, false);
            });
            this.setActiveLoginTask(completableFuture);
         } else if (!this.emailOrTokenField.m_79292215().isEmpty() && !this.passwordField.getText().isEmpty()) {
            this.setActiveLoginTask(CompletableFuture.runAsync(() -> this.loginInputCredentials()));
         } else if (!this.emailOrTokenField.m_79292215().isEmpty() && this.passwordField.getText().isEmpty()) {
            String str2 = this.emailOrTokenField.m_79292215().trim();
            if (str2.contains("@alt")) {
               this.setActiveLoginTask(CompletableFuture.runAsync(() -> loginInputAlteningToken(str2)));
            } else if (str2.contains(":") && str2.contains("@")) {
               String[] parts = str2.split(":");
               this.setActiveLoginTask(CompletableFuture.runAsync(() -> loginSplitCredentials(parts)));
            } else if (str2.startsWith("eyJra") && str2.length() > 16) {
               this.setActiveLoginTask(CompletableFuture.runAsync(() -> AccountAuthenticator.loginWithAccessToken(str2)));
            } else {
               this.setActiveLoginTask(CompletableFuture.runAsync(() -> AccountAuthenticator.loginCracked(str2, true)));
            }
         }
      }
   }

   private void onDeleteSelectedClick(C_85125467 button) {
      if (this.selectedAccount != null) {
         accounts.remove(this.selectedAccount);
         scrollBar.setItemCount(accounts.size());
         this.selectedAccount = null;
         AccountAuthenticator.playSuccessSound();
      } else {
         AccountAuthenticator.playFailureSound();
      }
   }

   private static void loginClipboardEasyMc(String str) {
      AccountAuthenticator.loginEasyMc(str);
   }

   @Override
   public void initContent() {
      super.initContent();
      this.loadSavedServerList();
      HashMap map = new HashMap();

      for (C_91543234 serverData : this.savedServers) {
         C_22168528 location = new C_22168528("servers/" + serverData.f_01631523 + "/icon");
         map.put(serverData.f_01631523, this.loadServerIconTexture(serverData, location));
      }

      if (accounts.isEmpty()) {
         Augustus.getInstance().getConfigManager().accountConfig.load();
      }

      for (AccountEntry accountEntry : accounts) {
         accountEntry.refreshServerIcons(map);
      }

      Color green = Color.GREEN;
      this.setStatus("Waiting...", green);
      C_43718703 sr = new C_43718703(this.f_78495264);
      int n = (int)Math.max(118.0F, Math.min(sr.m_39119333() / 2.0F - 100.0F - 20.0F, 150.0F));
      this.emailOrTokenField = this.addTextField(104, 54, n, 20);
      this.passwordField = this.addPasswordField(104, 79, n, 20);
      GuiButtonClickHandler guiButtonClickHandler = button -> this.onLoginButtonClick(button);
      this.addButton(104, 104, n, 20, "Login", guiButtonClickHandler);
      GuiButtonClickHandler guiButtonClickHandler2 = button2 -> this.onGenerateAlteningClick(button2);
      this.addButton(104, 129, n, 20, "Generate", guiButtonClickHandler2);
      GuiButtonClickHandler guiButtonClickHandler3 = button3 -> {
         String[] strings = new String[]{"igd", ""};
         String str4 = "<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body><u:ForceTermination xmlns:u=\"urn:schemas-upnp-org:service:WANIPConnection:1\" /></s:Body></s:Envelope>";

         for (String str5 : strings) {
            try {
               String str6 = "http://fritz.box:49000/" + str5 + "upnp/control/WANIPConn1";
               HttpURLConnection conn = (HttpURLConnection)new URL(str6).openConnection();
               conn.setRequestMethod("POST");
               conn.setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\"");
               conn.setRequestProperty("Connection", "close");
               conn.setRequestProperty("Content-Length", String.valueOf(str4.length()));
               conn.setRequestProperty("HOST", "fritz.box:49000");
               conn.setRequestProperty("SOAPACTION", "\"urn:schemas-upnp-org:service:WANIPConnection:1#ForceTermination\"");
               conn.setDoOutput(true);
               OutputStream outputStream = conn.getOutputStream();

               try {
                  outputStream.write(str4.getBytes("UTF-8"));
               } catch (Throwable var13x) {
                  if (outputStream != null) {
                     try {
                        outputStream.close();
                     } catch (Throwable var12x) {
                        var13x.addSuppressed(var12x);
                     }
                  }

                  throw var13x;
               }

               if (outputStream != null) {
                  outputStream.close();
               }

               int responseCode = conn.getResponseCode();
               System.out.println("Response Code: " + responseCode);
            } catch (Exception var14x) {
               System.err.println("Fehler: " + var14x.getMessage());
            }
         }
      };
      this.addButton(104, 154, n, 20, "Reconnect", guiButtonClickHandler3);
      GuiButtonClickHandler guiButtonClickHandler4 = button4 -> this.onClipboardLoginClick(button4);
      this.addButton(104, 179, n, 20, "Clipboard login", guiButtonClickHandler4);
      GuiButtonClickHandler guiButtonClickHandler5 = button5 -> this.onDeviceCodeLoginClick(button5);
      this.addButton(104, 204, n, 20, "Device code login", guiButtonClickHandler5);
      GuiButtonClickHandler guiButtonClickHandler6 = button6 -> this.onExternalBrowserLoginClick(button6);
      this.addButton(104, 229, n, 20, "External browser login", guiButtonClickHandler6);
      GuiButtonClickHandler guiButtonClickHandler7 = button7 -> this.onDeleteSelectedClick(button7);
      this.addButton(104, 254, n, 20, "Delete selected Alt", guiButtonClickHandler7);
      StringBuilder sb = new StringBuilder().append("Remove invalid: ");
      String str12;
      if (!(Boolean)this.removeInvalidAccounts.getValue()) {
         str12 = "§cFalse";
      } else {
         short s7 = 10780;
         str12 = "§aTrue";
      }

      this.addButton(104, 279, n, 20, sb.append(str12).toString(), button8 -> this.onToggleRemoveInvalidClick(button8));
      GuiButtonClickHandler guiButtonClickHandler9 = button9 -> {
         try {
            Desktop.getDesktop().browse(new URI("https://alts.fernan.club/"));
         } catch (IOException | URISyntaxException e) {
            e.printStackTrace();
         }
      };
      this.addButton(104, 304, n, 20, "§cFernan's Altshop", guiButtonClickHandler9);
      int n2 = this.f_05230747 - 5;
      int height2 = this.f_07021018;
      int width2 = this.f_05230747;
      scrollBar.setBounds(n2, 52, width2, height2);
      scrollBar.setItemCount(accounts.size());
   }

   public void loadSavedServerList() {
      try {
         this.savedServers.clear();
         C_74087615 tag = C_08565163.m_55568032(new File(this.f_78495264.f_25803373, "servers.dat"));
         if (tag == null) {
            return;
         }

         C_79370641 tagList = tag.m_95654166("servers", 10);

         for (int i = 0; i < tagList.m_89439680(); i++) {
            this.savedServers.add(C_91543234.m_24508005(tagList.m_41419071(i)));
         }
      } catch (Exception e) {
      }
   }

   private void onExternalBrowserLoginClick(C_85125467 button) {
      this.startExternalBrowserLogin();
   }

   public void setActiveLoginTask(CompletableFuture completableFuture) {
      this.activeLoginTask = completableFuture;
   }

   private TuplePair loadServerIconTexture(C_91543234 serverData, C_22168528 location) {
      C_66554568 dynamicTexture = null;
      if (serverData.m_93007113() == null) {
         this.f_78495264.m_65924382().m_85604610(location);
         dynamicTexture = null;
      } else {
         ByteBuf buf = Unpooled.copiedBuffer(serverData.m_93007113(), Charsets.UTF_8);
         ByteBuf buf2 = Base64.decode(buf);

         BufferedImage image;
         load: {
            TuplePair tuplePair;
            try {
               image = C_88095733.m_44042584(new ByteBufInputStream(buf2));
               Validate.validState(image.getWidth() == 64, "Must be 64 pixels wide");
               Validate.validState(image.getHeight() == 64, "Must be 64 pixels high");
               break load;
            } catch (Throwable e) {
               serverData.m_19541485((String)null);
               tuplePair = new TuplePair(location, null);
            } finally {
               buf.release();
               buf2.release();
            }

            return tuplePair;
         }

         dynamicTexture = new C_66554568(image.getWidth(), image.getHeight());
         this.f_78495264.m_65924382().m_33729172(location, dynamicTexture);

         try {
            image.getRGB(0, 0, image.getWidth(), image.getHeight(), dynamicTexture.m_64648215(), 0, image.getWidth());
         } catch (Throwable e) {
         }

         dynamicTexture.m_43836065();
      }

      return new TuplePair(location, dynamicTexture);
   }

   private static void loginClipboardAccessToken(String str) {
      AccountAuthenticator.loginWithAccessToken(str);
   }

   private static void loginSplitCredentials(String[] strings) {
      AccountAuthenticator.loginMicrosoftCredentials(strings[0], strings[1]);
   }

   private int drawServerIconRow(Collection<TuplePair> items, int n, int n2, int n3, int n4, int n5) {
      int n6 = 0;
      int n8 = n * this.countLoadedServerIcons(items);

      for (TuplePair tuplePair : items) {
         if (tuplePair.getSecond() != null) {
            C_37925375.m_38257475(1.0F, 1.0F, 1.0F);
            this.drawDetailServerIcon((int)(n2 + (n4 - n2) / 2.0F) - n8 / 2 + n6, n3 + n5, (C_22168528)tuplePair.getFirst());
            n6 += n;
         }
      }

      return n5 + 29;
   }

   public void startExternalBrowserLogin() {
      CompletableFuture.runAsync(() -> AccountAuthenticator.loginExternalBrowser());
   }

   private static void loginClipboardAlteningToken(String[] strings) {
      AccountAuthenticator.loginTheAlteningToken(strings[0]);
   }

   public CompletableFuture getActiveLoginTask() {
      return this.activeLoginTask;
   }

   private void onClipboardLoginClick(C_85125467 button) {
      this.loginFromClipboard();
   }

   private void onLoginButtonClick(C_85125467 button) {
      this.performFieldLogin();
   }

   private void onGenerateAlteningClick(C_85125467 button) {
      this.generateAlteningAccount();
   }

   private void onToggleRemoveInvalidClick(C_85125467 button) {
      BooleanProperty removeInvalidAccounts2 = this.removeInvalidAccounts;
      Boolean bool = !(Boolean)this.removeInvalidAccounts.getValue();
      removeInvalidAccounts2.setValue(bool);
      StringBuilder sb = new StringBuilder().append("Remove invalid: ");
      String str;
      if (!(Boolean)this.removeInvalidAccounts.getValue()) {
         str = "§cFalse";
      } else {
         short s = 20679;
         str = "§aTrue";
      }

      button.f_35112386 = sb.append(str).toString();
   }

   private void onDeviceCodeLoginClick(C_85125467 button) {
      this.startDeviceCodeLogin();
   }

   @Override
   public void drawContent(int n, int n2, float f) {
      super.drawContent(n, n2, f);
      C_23014920 fontRendererObj2 = this.f_11884601;
      C_43718703 sr = new C_43718703(this.f_78495264);
      int n3 = sr.m_39119333() - 102;
      int n4 = (int)Math.max(118.0F, Math.min(sr.m_39119333() / 2.0F - 100.0F - 20.0F, 150.0F));
      if (this.emailOrTokenField != null && this.emailOrTokenField.m_79292215().isEmpty() && !this.emailOrTokenField.m_88884748()) {
         fontRendererObj2.m_27673420("Email / Email:Password", 109.0F, 60.0F, Color.gray.getRGB());
      }

      if (this.passwordField != null && this.passwordField.getText().isEmpty() && !this.passwordField.isFocused()) {
         fontRendererObj2.m_27673420("Password", 109.0F, 85.0F, Color.gray.getRGB());
      }

      int n5 = Math.min(n3 - n4 - 20, 300);
      int n6 = sr.m_39119333() - 10 - n5;
      int clampedScrollOffset = (int)scrollBar.getClampedScrollOffset();

      for (AccountEntry accountEntry : accounts) {
         if (accountEntry.isMarked()) {
            accountEntry.drawEntry(n6, 57 + clampedScrollOffset, n5, 40, n, n2, accountEntry == this.selectedAccount, this.savedServers);
            clampedScrollOffset += 42;
         }
      }

      for (AccountEntry accountEntry2 : accounts) {
         if (!accountEntry2.isMarked()) {
            accountEntry2.drawEntry(n6, 57 + clampedScrollOffset, n5, 40, n, n2, accountEntry2 == this.selectedAccount, this.savedServers);
            clampedScrollOffset += 42;
         }
      }

      if (n3 - n4 - 330 > 300 && this.selectedAccount != null) {
         int n11 = n4 + 102 + 10;
         byte b3 = 57;
         int n12 = n11 + n3 - n4 - 330;
         int n13 = b3 + 170;
         RenderUtil.drawRect(n11, b3, n12, n13, new Color(0, 0, 0, 100).getRGB());
         RenderUtil.scissorRect(n11 + 5, b3 + 5, n12 - 5, n13 - 5);
         int n14 = 0;
         n14 = this.drawCenteredDetailLine("§7Detailed information:", n11, b3, n12, n13, n14) + 5;
         n14 = this.drawCenteredDetailLine("§7Name: §f" + this.selectedAccount.getUsername(), n11, b3, n12, n13, n14);
         n14 = this.drawCenteredDetailLine("§7Login type: §f" + this.selectedAccount.getLoginType().getDisplayName(), n11, b3, n12, n13, n14);
         StringBuilder sb = new StringBuilder();
         short s = 2334;
         StringBuilder sb2 = sb.append("§7Account state: §f");
         String str4;
         if (this.selectedAccount.isWorking()) {
            str4 = "§aFunctional";
         } else {
            s = 6852;
            str4 = "§cInvalid";
         }

         n14 = this.drawCenteredDetailLine(sb2.append(str4).toString(), n11, b3, n12, n13, n14);
         DateFormat dateInstance = DateFormat.getDateInstance(2);
         DateFormat timeInstance = DateFormat.getTimeInstance(3);
         String str6 = dateInstance.format(this.selectedAccount.getLastLoginTime());
         String str7 = timeInstance.format(this.selectedAccount.getLastLoginTime());
         n14 = this.drawCenteredDetailLine("§7Last login time: §f" + str6 + " " + str7, n11, b3, n12, n13, n14);
         n14 = this.drawCenteredDetailLine("§7Playtime: §f" + this.selectedAccount.getPlayTimeMillis() / 1000L / 60L + " min", n11, b3, n12, n13, n14);
         if (this.countLoadedServerIcons(this.selectedAccount.getBannedServerIcons().values()) > 0) {
            n14 = this.drawCenteredDetailLine("§7Banned on servers:", n11, b3, n12, n13, n14) + 6;
            n14 = this.drawServerIconRow(this.selectedAccount.getBannedServerIcons().values(), 35, n11, b3, n12, n14);
         }

         if (this.countLoadedServerIcons(this.selectedAccount.getUnbannedServerIcons().values()) > 0) {
            n14 = this.drawCenteredDetailLine("§7Unbanned on servers:", n11, b3, n12, n13, n14) + 6;
            this.drawServerIconRow(this.selectedAccount.getUnbannedServerIcons().values(), 35, n11, b3, n12, n14);
         }
      }

      scrollBar.updateAndDraw();
   }

   public void startDeviceCodeLogin() {
      CompletableFuture.runAsync(() -> AccountAuthenticator.loginDeviceCode());
   }

   @Override
   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      super.m_23755539(mouseX, mouseY, mouseButton);

      for (AccountEntry accountEntry : accounts) {
         accountEntry.mouseClicked(mouseX, mouseY, mouseButton);
         if ((mouseButton == 1 || mouseButton == 0)
            && RenderUtil.isHovered(
               accountEntry.getRenderX(), accountEntry.getRenderY(), accountEntry.getRenderWidth(), accountEntry.getRenderHeight(), mouseX, mouseY
            )) {
            this.selectedAccount = accountEntry;
         }
      }

      double d = mouseX;
      double d3 = mouseY;
      scrollBar.handleMouseClick(d, d3);
   }

   @Override
   public void m_29116903(char typedChar, int keyCode) {
      super.m_29116903(typedChar, keyCode);
      if ((keyCode == 211 || keyCode == 14) && this.selectedAccount != null && !this.emailOrTokenField.m_88884748() && !this.passwordField.isFocused()) {
         accounts.remove(this.selectedAccount);
         scrollBar.setItemCount(accounts.size());
         this.selectedAccount = null;
      }
   }

   private void drawDetailServerIcon(int n, int n2, C_22168528 location) {
      this.f_78495264.m_65924382().m_69671809(location);
      C_37925375.m_94088189();
      C_29058632.m_38144770(n, n2, 0.0F, 0.0F, 30, 30, 30.0F, 30.0F);
      C_37925375.m_72824863();
   }

   private void generateAlteningAccount() {
      String clipboardString = m_38845775();
      if (clipboardString.contains("api-")) {
         this.apiKey.setValue(clipboardString);
      }

      if (this.activeLoginTask == null || this.activeLoginTask.isDone()) {
         String value = (String)this.apiKey.getValue();
         if (value != null && !value.isEmpty()) {
            this.setActiveLoginTask(CompletableFuture.runAsync(() -> loginAlteningApiKey(value)));
         }
      }
   }

   private int countLoadedServerIcons(Collection<TuplePair> items) {
      int n = 0;

      for (TuplePair tuplePair : items) {
         if (tuplePair.getSecond() != null) {
            n++;
         }
      }

      return n;
   }

   private static void loginInputAlteningToken(String str) {
      AccountAuthenticator.loginTheAlteningToken(str);
   }

   public AccountManagerScreen() {
      super("Account Manager");
      this.savedServers = Lists.newArrayList();
      this.apiKey = new StringProperty(ClientSettingsConfigFile.abstractFeature, "API-Key", "");
      this.removeInvalidAccounts = new BooleanProperty(ClientSettingsConfigFile.abstractFeature, "RemoveInvalidAccounts", false);
      instance = this;
      this.loadRandomNames();
   }

   private int drawCenteredDetailLine(String str, int n, int n2, int n3, int n4, int n5) {
      this.f_11884601.drawString(str, n + (n3 - n) / 2.0F - this.f_11884601.m_09235706(str) / 2.0F, n2 + 5 + n5, Color.white.getRGB());
      return n5 + 11;
   }
}
