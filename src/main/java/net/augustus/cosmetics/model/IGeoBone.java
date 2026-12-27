package net.augustus.cosmetics.model;

public interface IGeoBone {
   float getRotationX();

   void setPivotX(float var1);

   default GeoBoneSnapshot saveSnapshot() {
      return new GeoBoneSnapshot(this);
   }

   void setHidden(boolean var1);

   void setName(String var1);

   float getPivotY();

   void setRotationX(float var1);

   float getPositionZ();

   float getScaleZ();

   float getScaleX();

   void setPositionY(float var1);

   void setScaleY(float var1);

   float getScaleY();

   float getRotationZ();

   float getPositionY();

   float getRotationY();

   float getPivotX();

   void setPositionX(float var1);

   float getPivotZ();

   void setScaleX(float var1);

   void setPivotZ(float var1);

   float getPositionX();

   String getName();

   void setPositionZ(float var1);

   void setScaleZ(float var1);

   void saveInitialSnapshot();

   GeoBoneSnapshot getInitialSnapshot();

   void setRotationZ(float var1);

   boolean isHidden();

   void setPivotY(float var1);

   void setRotationY(float var1);
}
