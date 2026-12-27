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
import org.spongepowered.asm.mixin.MixinEnvironment;
import top.theillusivec4.curios.client.CuriosKeyMappings;
import top.theillusivec4.curios.client.screen.CuriosScreenEvents;

/**
 * Client game test (run with {@code gradlew runClientGameTest}): mixin audit and client
 * entrypoint checks. It needs a display; it does not run headless.
 */
public class CuriosClientGameTest implements FabricClientGameTest {

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }

  @Override
  public void runTest(ClientGameTestContext context) {
    MixinEnvironment environment = MixinEnvironment.getCurrentEnvironment();
    check(environment != null, "the mixin environment must be available");
    // Fails the test on any mixin that did not apply or has an invalid injection.
    environment.audit();
    check(CuriosKeyMappings.OPEN_CURIOS_INVENTORY != null, "the Curios key mapping must exist");
    context.runOnClient(mc -> {
      check(CuriosKeyMappings.OPEN_CURIOS_INVENTORY.getTranslatedKeyMessage() != null,
          "the key mapping must have a name");
      check(CuriosScreenEvents.class != null, "the screen events class must be loaded");
    });
  }
}
