package net.augustus.cosmetics.render;

public interface MatrixTransformBridge {
   void pop();

   void push();

   void rotateX(float var1);

   void rotateZ(float var1);

   void rotate(float var1, float var2, float var3);

   void translate(float var1, float var2, float var3);

   void scale(float var1, float var2, float var3);

   default Object getNativeStack() {
      return null;
   }

   void rotateY(float var1);
}
