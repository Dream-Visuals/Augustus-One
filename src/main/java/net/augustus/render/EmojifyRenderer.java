package net.augustus.render;

import java.util.UUID;
import net.augustus.modules.render.EmojiRegistry;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.opengl.GL11;

public class EmojifyRenderer implements MC {
   private int comboHitCount;
   private long targetTimeoutMs;
   private long displayUntilMs;
   public final EmojiRegistry emojiRegistry = new EmojiRegistry();
   private UUID targetPlayerUuid;

   public void onAttackEntity(C_42232651 entity) {
      if (entity instanceof C_40996800) {
         UUID uniqueID = entity.m_90846921();
         if (!uniqueID.equals(this.targetPlayerUuid)) {
            this.comboHitCount = 0;
         }

         this.targetPlayerUuid = uniqueID;
         this.targetTimeoutMs = System.currentTimeMillis() + 2000L;
      }
   }

   public void renderEmoji(C_40996800 player, double x, double y, double z) {
      C_57778754 thePlayer = mc.f_28396371;
      if (this.emojiRegistry.getSelectedSprite() != null
         && mc.f_58088711.f_33865429 == 0
         && !player.equals(thePlayer)
         && !player.m_92789396(thePlayer)
         && (this.emojiRegistry.getComboHits() == 0 || player.m_90846921().equals(this.targetPlayerUuid) && System.currentTimeMillis() <= this.displayUntilMs)) {
         EmojiSprite selectedSprite = this.emojiRegistry.getSelectedSprite();
         double horizontalDistance = Math.sqrt(x * x + z * z);
         if (horizontalDistance <= 1.0) {
            return;
         }

         C_37925375.m_55305366();
         double yawRad = Math.atan2(z, x);
         double pitchRad = Math.atan2(y, horizontalDistance);
         double offsetDistance = 0.8;
         double offsetX = -Math.cos(yawRad) * Math.cos(pitchRad);
         double offsetZ = -Math.sin(yawRad) * Math.cos(pitchRad);
         double offsetY = -Math.sin(pitchRad);
         GL11.glTranslated(x, y + player.m_75246573() - 0.2, z);
         GL11.glTranslated(offsetX * offsetDistance, offsetY * offsetDistance, offsetZ * offsetDistance);
         GL11.glRotated(-mc.m_64046137().f_72637476, 0.0, 1.0, 0.0);
         GL11.glRotated(mc.m_64046137().f_56957493, 1.0, 0.0, 0.0);
         GL11.glRotated(180.0, 0.0, 0.0, 1.0);
         GL11.glScaled(-0.02666667, -0.02666667, 0.02666667);
         GL11.glTranslated(0.0, 9.374999, 0.0);
         GL11.glTranslated(-selectedSprite.offsetX, -selectedSprite.offsetY, 0.0);
         if (player.m_40164672()) {
            GL11.glTranslated(0.0, -8.0, 0.0);
         }

         C_37925375.m_04437956();
         C_37925375.m_94091499(true);
         C_37925375.m_94088189();
         C_37925375.m_33736929();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_22168528 resourceLocation = selectedSprite.getResourceLocation();
         mc.m_65924382().m_69671809(resourceLocation);
         C_96603444 tessellator = C_96603444.m_23865043();
         C_93396801 worldRenderer = tessellator.m_74061400();
         worldRenderer.m_90389466(7, C_90362304.f_70949019);
         int halfSize = selectedSprite.halfSize;
         worldRenderer.m_07150154(-halfSize, -halfSize, 0.0).m_37170459(1.0, 1.0).m_78017585(255, 255, 255, 255).m_27858740();
         worldRenderer.m_07150154(-halfSize, halfSize, 0.0).m_37170459(1.0, 0.0).m_78017585(255, 255, 255, 255).m_27858740();
         worldRenderer.m_07150154(halfSize, halfSize, 0.0).m_37170459(0.0, 0.0).m_78017585(255, 255, 255, 255).m_27858740();
         worldRenderer.m_07150154(halfSize, -halfSize, 0.0).m_37170459(0.0, 1.0).m_78017585(255, 255, 255, 255).m_27858740();
         tessellator.m_70070273();
         C_37925375.m_72824863();
         C_37925375.m_23590488();
      }
   }

   public void onEntityHurt(C_42232651 entity) {
      if (entity != null) {
         if (!entity.equals(mc.f_28396371)) {
            UUID uniqueID = entity.m_90846921();
            long now = System.currentTimeMillis();
            if (uniqueID.equals(this.targetPlayerUuid) && now < this.targetTimeoutMs) {
               this.comboHitCount++;
               if (this.comboHitCount >= this.emojiRegistry.getComboHits()) {
                  this.displayUntilMs = now + this.emojiRegistry.getComboTime() * 1000L;
               }
            }
         } else {
            this.comboHitCount = 0;
         }
      }
   }
}
