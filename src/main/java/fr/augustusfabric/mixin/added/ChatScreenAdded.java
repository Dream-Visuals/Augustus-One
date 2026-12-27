package fr.augustusfabric.mixin.added;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.TabCompleteEvent;
import java.io.IOException;
import net.augustus.Augustus;
import net.augustus.modules.render.Chat;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_59311987;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_24654288.C_25850426;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_63704535.class)
public abstract class ChatScreenAdded extends C_63704535 {
   @Shadow private java.lang.String f_16002242;
   @Shadow private boolean f_16072174;
   @Shadow private boolean f_20847942;
   @Shadow private java.lang.String f_43448917;
   @Shadow private int f_46505611;
   @Shadow private java.util.List f_73116063;
   @Shadow private int f_97198123;
   @Shadow protected abstract void m_63691428(java.lang.String str, java.lang.String str2);

   public void augustus$patch$ChatScreen$reset() {
      if (this.f_16072174) {
         this.f_48091600.m_44562688(this.f_48091600.getNthWordFromPosWS(-1, this.f_48091600.m_54957687(), false) - this.f_48091600.m_54957687());
         if (this.f_97198123 >= this.f_73116063.size()) {
            this.f_97198123 = 0;
         }
      } else {
         int nthWordFromPosWS = this.f_48091600.getNthWordFromPosWS(-1, this.f_48091600.m_54957687(), false);
         this.f_73116063.clear();
         this.f_97198123 = 0;
         String str = this.f_48091600.m_79292215().substring(nthWordFromPosWS).toLowerCase();
         this.m_63691428(this.f_48091600.m_79292215().substring(0, this.f_48091600.m_54957687()), str);
         if (this.f_73116063.isEmpty()) {
            return;
         }

         this.f_16072174 = true;
         this.f_48091600.m_44562688(nthWordFromPosWS - this.f_48091600.m_54957687());
      }

      if (this.f_73116063.size() > 1) {
         StringBuilder sb = new StringBuilder();

         for (String str3 : (Iterable<String>)this.f_73116063) {
            if (sb.length() > 0) {
               sb.append(", ");
            }

            sb.append(str3);
         }

         super.f_78495264.ingameGUI.m_20387035().m_21304075(new C_69136080(sb.toString()), 1);
      }

      if (this.f_97198123 >= this.f_73116063.size()) {
         this.f_97198123 = 0;
      }

      if (!this.f_73116063.isEmpty()) {
         this.f_48091600.m_27672042((String)this.f_73116063.get(this.f_97198123++));
      }
   }

   @Inject(method = "m_90567152()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$reset$0(CallbackInfo ci) {
      this.augustus$patch$ChatScreen$reset();
      ci.cancel();
   }

   public void augustus$patch$ChatScreen$mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      if (mouseButton != 0 || !this.m_20129793(super.f_78495264.ingameGUI.m_20387035().m_84042449(Mouse.getX(), Mouse.getY()))) {
         this.f_48091600.m_27301372(mouseX, mouseY, mouseButton);
         super.m_23755539(mouseX, mouseY, mouseButton);
      }
   }

   @Inject(method = "m_23755539(III)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$mouseClicked$1(int n, int n2, int n3, CallbackInfo ci) {
      try {
         this.augustus$patch$ChatScreen$mouseClicked(n, n2, n3);
         } catch (IOException exception) {
            throw new RuntimeException(exception);
         }
      ci.cancel();
   }

   public void augustus$patch$ChatScreen$removed() {
      Keyboard.enableRepeatEvents(false);
      super.f_78495264.ingameGUI.m_20387035().m_72776213();
   }

   @Inject(method = "m_47002234()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$removed$2(CallbackInfo ci) {
      this.augustus$patch$ChatScreen$removed();
      ci.cancel();
   }

   public void augustus$patch$ChatScreen$goThroughHistory(String str, String str2) {
      if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
         IBaritone primaryBaritone = BaritoneAPI.getProvider().getPrimaryBaritone();
         TabCompleteEvent tabCompleteEvent = new TabCompleteEvent(str);
         primaryBaritone.getGameEventHandler().onPreTabComplete(tabCompleteEvent);
         if (tabCompleteEvent.isCancelled()) {
            return;
         }

         if (tabCompleteEvent.completions != null) {
            this.f_20847942 = true;
            this.m_61836526(tabCompleteEvent.completions);
            return;
         }
      }

      if (str.length() >= 1) {
         C_32594356 pos = null;
         if (super.f_78495264.f_81460813 != null && super.f_78495264.f_81460813.f_92820457 == C_25850426.f_13890456) {
            pos = super.f_78495264.f_81460813.m_76126067();
         }

         super.f_78495264.f_28396371.f_92520382.m_43500316(new C_59311987(str, pos));
         this.f_20847942 = true;
      }
   }

   @Inject(method = "m_63691428(Ljava/lang/String;Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$goThroughHistory$3(String str, String str2, CallbackInfo ci) {
      this.augustus$patch$ChatScreen$goThroughHistory(str, str2);
      ci.cancel();
   }

   public void augustus$patch$ChatScreen$init() {
      Keyboard.enableRepeatEvents(true);
      this.f_46505611 = super.f_78495264.ingameGUI.m_20387035().m_89936002().size();
      this.f_48091600 = new C_16178213(0, super.f_11884601, 4, super.f_07021018 - 12, super.f_05230747 - 4, 12);
      this.f_48091600.m_59977312(100);
      this.f_48091600.m_10610678(false);
      this.f_48091600.m_15958311(true);
      this.f_48091600.m_31911570(this.f_16002242);
      this.f_48091600.m_43135179(false);
   }

   @Inject(method = "m_41805697()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$init$4(CallbackInfo ci) {
      this.augustus$patch$ChatScreen$init();
      ci.cancel();
   }

   public void augustus$patch$ChatScreen$render(int mouseX, int mouseY, float partialTicks) {
      C_63704535.m_57734177(2, super.f_07021018 - 14, super.f_05230747 - 2, super.f_07021018 - 2, Integer.MIN_VALUE);
      Chat chat = Augustus.getInstance().getModuleManager().chat;
      this.f_48091600.drawTextBoxWithShadowOption(!chat.isToggled() || chat.fontShadow.getValue());
      C_95231345 chatComponent = super.f_78495264.ingameGUI.m_20387035().m_84042449(Mouse.getX(), Mouse.getY());
      if (chatComponent != null && chatComponent.m_07293437().m_57419225() != null) {
         this.m_32216324(chatComponent, mouseX, mouseY);
      }

      super.m_93956703(mouseX, mouseY, partialTicks);
   }

   @Inject(method = "m_93956703(IIF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$5(int n, int n2, float f, CallbackInfo ci) {
      this.augustus$patch$ChatScreen$render(n, n2, f);
      ci.cancel();
   }

   public void augustus$patch$ChatScreen$handleMouse() throws IOException {
      super.m_29921564();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         if (eventDWheel > 1) {
            eventDWheel = 1;
         }

         if (eventDWheel < -1) {
            eventDWheel = -1;
         }

         if (!C_63704535.m_31868779()) {
            eventDWheel *= 7;
         }

         super.f_78495264.ingameGUI.m_20387035().m_43105399(eventDWheel);
      }
   }

   @Inject(method = "m_29921564()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleMouse$6(CallbackInfo ci) {
      try {
         this.augustus$patch$ChatScreen$handleMouse();
         } catch (IOException exception) {
            throw new RuntimeException(exception);
         }
      ci.cancel();
   }

   public void augustus$patch$ChatScreen$goThroughHistory(int n) {
      int n2 = this.f_46505611 + n;
      int size = super.f_78495264.ingameGUI.m_20387035().m_89936002().size();
      n2 = C_45510667.m_42950628(n2, 0, size);
      if (n2 != this.f_46505611) {
         if (n2 == size) {
            this.f_46505611 = size;
            this.f_48091600.m_31911570(this.f_43448917);
         } else {
            if (this.f_46505611 == size) {
               this.f_43448917 = this.f_48091600.m_79292215();
            }

            this.f_48091600.m_31911570((String)super.f_78495264.ingameGUI.m_20387035().m_89936002().get(n2));
            this.f_46505611 = n2;
         }
      }
   }

   @Inject(method = "m_52645762(I)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$goThroughHistory$7(int n, CallbackInfo ci) {
      this.augustus$patch$ChatScreen$goThroughHistory(n);
      ci.cancel();
   }

   public void augustus$patch$ChatScreen$keyPressed(char typedChar, int keyCode) throws IOException {
      this.f_20847942 = false;
      if (keyCode == 15) {
         this.m_90567152();
      } else {
         this.f_16072174 = false;
      }

      if (keyCode == 1) {
         C_85740840 screen = (C_85740840)null;
         super.f_78495264.m_52715402(screen);
      } else if (keyCode == 28 || keyCode == 156) {
         String str = this.f_48091600.m_79292215().trim();
         if (str.length() > 0) {
            this.m_06756082(str);
         }

         C_85740840 screen2 = (C_85740840)null;
         super.f_78495264.m_52715402(screen2);
      } else if (keyCode == 200) {
         this.m_52645762(-1);
      } else if (keyCode == 208) {
         this.m_52645762(1);
      } else if (keyCode == 201) {
         super.f_78495264.ingameGUI.m_20387035().m_43105399(super.f_78495264.ingameGUI.m_20387035().m_81289727() - 1);
      } else if (keyCode == 209) {
         super.f_78495264.ingameGUI.m_20387035().m_43105399(-super.f_78495264.ingameGUI.m_20387035().m_81289727() + 1);
      } else {
         this.f_48091600.m_47314154(typedChar, keyCode);
      }
   }

   @Inject(method = "m_29116903(CI)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$keyPressed$8(char c, int n, CallbackInfo ci) {
      try {
         this.augustus$patch$ChatScreen$keyPressed(c, n);
         } catch (IOException exception) {
            throw new RuntimeException(exception);
         }
      ci.cancel();
   }
}
