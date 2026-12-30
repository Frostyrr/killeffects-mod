package com.killeffects;

import static org.lwjgl.opengl.GL11.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.*;
import java.util.*;
import javax.imageio.ImageIO;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

public class Frames {
  public static void main(String[] args) throws Exception {
    Display.setDisplayMode(new DisplayMode(192, 192));
    Display.setLocation(-400, -400);
    Display.create();
    try {
      System.out.println(glGetString(GL_RENDERER));
      BufferedImage tex =
          ImageIO.read(Frames.class.getResourceAsStream("/assets/killeffects/flux.png"));
      int n = tex.getWidth();
      ByteBuffer data = BufferUtils.createByteBuffer(n * n * 4);
      for (int y = 0; y < n; y++)
        for (int x = 0; x < n; x++) {
          int v = tex.getRGB(x, y);
          data.putInt(Integer.reverseBytes(Integer.rotateLeft(v, 8)));
        }
      data.flip();
      glBindTexture(GL_TEXTURE_2D, glGenTextures());
      glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
      glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, n, n, 0, GL_RGBA, GL_UNSIGNED_BYTE, data);
      glMatrixMode(GL_PROJECTION);
      glLoadIdentity();
      glOrtho(-3, 3, -3, 3, -10, 10);
      glMatrixMode(GL_MODELVIEW);
      glRotatef(15, 1, 0, 0);
      glTranslatef(0, -1.6f, 0);
      Scenes scenes = new Scenes();
      BufferedImage sheet = new BufferedImage(1920, 1920, BufferedImage.TYPE_INT_RGB);
      ByteBuffer bytes = BufferUtils.createByteBuffer(192 * 192 * 4);
      Set<Long> unique = new HashSet<Long>();
      Set<String> names = new HashSet<String>();
      for (int i = 1; i <= 100; i++) {
        long hash = 0;
        int visible = 0;
        names.add(Catalog.ALL[i].name);
        for (int j = 1; j < 20; j++) {
          glClear(GL_COLOR_BUFFER_BIT);
          scenes.draw(i, j * .05, Math.PI / 12, 3, 1);
          if (glGetError() != 0
              || glGetInteger(GL_MODELVIEW_STACK_DEPTH) != 1
              || glGetInteger(GL_ATTRIB_STACK_DEPTH) != 0
              || glIsEnabled(GL_BLEND)) throw new Error("GL " + i);
          glReadPixels(0, 0, 192, 192, GL_RGBA, GL_UNSIGNED_BYTE, bytes);
          int lit = 0;
          for (int k = 0; k < 192 * 192; k++) {
            int rgb = Integer.reverseBytes(bytes.getInt(4 * k)) >>> 8;
            if (rgb > 0) lit++;
            hash = hash * 31 + rgb;
            if (j == 11)
              sheet.setRGB((i - 1) % 10 * 192 + k % 192, (i - 1) / 10 * 192 + 191 - k / 192, rgb);
          }
          if (lit > 10) visible++;
        }
        if (visible < 15 || !unique.add(hash)) throw new Error(i + " visible " + visible);
      }
      if (names.size() != 100 || Catalog.ALL.length != 101) throw new Error();
      ImageIO.write(sheet, "png", new File("Frames.png"));
      System.out.println("PASS: 100 unique scenes, 1900 frames, GL state checks");
    } finally {
      Display.destroy();
    }
  }
}
