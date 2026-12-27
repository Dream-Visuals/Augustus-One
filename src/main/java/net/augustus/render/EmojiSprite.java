package net.augustus.render;

import net.minecraft.unmapped.C_22168528;

public class EmojiSprite {
   public int halfSize;
   public int offsetY;
   public int offsetX;
   public String textureName;
   private C_22168528 resourceLocation;

   public C_22168528 getResourceLocation() {
      return this.resourceLocation;
   }

   @Override
   public String toString() {
      return this.offsetX + "," + this.offsetY + "," + this.halfSize;
   }

   public EmojiSprite(String str, int n, int n2, int n3) {
      this.textureName = str;
      this.offsetX = n;
      this.offsetY = n2;
      this.halfSize = n3;
      this.resourceLocation = new C_22168528("augustus", "emojifymod/" + this.textureName);
   }

   public EmojiSprite(String str, int n, int n2) {
      this.textureName = str;
      this.offsetX = 0;
      this.offsetY = n;
      this.halfSize = n2;
      this.resourceLocation = new C_22168528("augustus", "emojifymod/" + this.textureName);
   }
}
