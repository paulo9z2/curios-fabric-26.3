/*
 * Copyright (c) 2026 Freebuff port contributors
 *
 * This file is part of Curios, a mod made for Minecraft.
 *
 * Curios is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package top.theillusivec4.curios.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import top.theillusivec4.curios.client.screen.CuriosScreen;
import top.theillusivec4.curios.client.screen.button.CuriosButton;

/**
 * Client game test (run with {@code gradlew runClientGameTest}): a click on the Curios button of
 * the inventory screen opens the Curios screen. It needs a display.
 */
public class CuriosScreenClientGameTest implements FabricClientGameTest {

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }

  @Override
  public void runTest(ClientGameTestContext context) {
    try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
      singleplayer.getConnection().waitForChunksRender();
      context.getInput().pressKey(options -> options.keyInventory);
      context.waitForScreen(InventoryScreen.class);
      context.waitTicks(5);

      // GUI coordinates of the button center -> window pixels.
      int[] pos = context.computeOnClient(mc -> {
        Screen screen = mc.gui.screen();

        if (screen == null) {
          return null;
        }
        for (var child : screen.children()) {
          if (child instanceof CuriosButton button) {
            int wx = (int) Math.round(
                (button.getX() + button.getWidth() / 2.0) * mc.getWindow().getScreenWidth()
                    / screen.width);
            int wy = (int) Math.round(
                (button.getY() + button.getHeight() / 2.0) * mc.getWindow().getScreenHeight()
                    / screen.height);
            return new int[]{wx, wy};
          }
        }
        return null;
      });
      check(pos != null, "the inventory screen must have a Curios button");
      context.getInput().setCursorPos(pos[0], pos[1]);
      context.waitTicks(2);
      // 26.3 uses SDL mouse codes: button 1 is the left button.
      context.getInput().pressMouse(1);
      context.waitTicks(2);
      context.getInput().releaseMouse(1);
      context.waitTicks(10);
      Screen result = context.computeOnClient(mc -> mc.gui.screen());
      check(result instanceof CuriosScreen,
          "clicking the Curios button must open the Curios screen, got " + result);
    }
  }
}
