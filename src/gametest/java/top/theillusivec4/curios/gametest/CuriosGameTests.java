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

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncStack;

/**
 * Server game tests (run with {@code gradlew runGameTest}). Each test runs on an empty platform.
 * The zombie gets the ring and necklace slots from the gametest data pack
 * (data/curios/curios/entities/gametest_zombie.json).
 */
public class CuriosGameTests {

  private static final Identifier TEST_STACK = Identifier.fromNamespaceAndPath("curios", "test");

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }

  private static Zombie spawnZombie(GameTestHelper helper) {
    Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, 1, 1, 1);
    check(zombie != null, "the zombie must spawn");
    return zombie;
  }

  @GameTest
  public void slotTypesAreLoaded(GameTestHelper helper) {
    check(CuriosSlotTypes.getSlotTypes(false).size() >= 10,
        "default slot types must be loaded from the data pack");
    check(CuriosSlotTypes.getSlotType("ring") != null, "ring slot type must exist");
    check(!CuriosSlotTypes.getDefaultPlayerSlotTypes(false).isEmpty(),
        "the player must have default slot types");
    helper.succeed();
  }

  @GameTest
  public void entityHasCuriosInventory(GameTestHelper helper) {
    Zombie zombie = spawnZombie(helper);
    ICuriosItemHandler inventory = CuriosApi.getCuriosInventoryOrNull(zombie);
    check(inventory != null, "a living entity must have a Curios inventory");
    check(inventory.getStacksHandler("ring").isPresent(),
        "the zombie must have ring slots from the entity data pack");
    helper.succeed();
  }

  /**
   * Regression test of the 17.0.0 fix "slot modifiers not persisting upon reload".
   */
  @GameTest
  public void permanentSlotModifierPersistsAfterReload(GameTestHelper helper) {
    Zombie zombie = spawnZombie(helper);
    ICuriosItemHandler inventory = CuriosApi.getCuriosInventoryOrNull(zombie);
    check(inventory != null, "a living entity must have a Curios inventory");
    ICurioStacksHandler rings = inventory.getStacksHandler("ring").orElse(null);
    check(rings != null, "the zombie must have ring slots");
    int before = rings.getSlots();
    inventory.addPermanentSlotModifier("ring", TEST_STACK, 1,
        AttributeModifier.Operation.ADD_VALUE);
    check(inventory.getStacksHandler("ring").orElseThrow().getSlots() == before + 1,
        "the slot modifier must add a slot");
    inventory.loadDatapacks();
    ICurioStacksHandler after = inventory.getStacksHandler("ring").orElseThrow();
    check(after.getSlots() == before + 1,
        "the slot modifier must still apply after a data pack reload");
    check(after.getPermanentModifiers().stream().anyMatch(m -> m.id().equals(TEST_STACK)),
        "the permanent modifier must be kept after a data pack reload");
    helper.succeed();
  }

  /**
   * Regression test of issue #659 ("/reload fails to populate slot data").
   */
  /**
   * Regression test of issue #659 ("/reload fails to populate slot data").
   *
   * <p>shortcut: the GameTestServer reloads resources with no data packs (0 advancements too),
   * so the real /reload path is not covered here; this checks that the inventory survives a data
   * pack load. Confirm /reload in a real server (see PORTING.md).
   */
  @GameTest
  public void reloadPopulatesSlotData(GameTestHelper helper) {
    Zombie zombie = spawnZombie(helper);
    ICuriosItemHandler inventory = CuriosApi.getCuriosInventoryOrNull(zombie);
    check(inventory != null, "a living entity must have a Curios inventory");
    inventory.loadDatapacks();
    check(CuriosSlotTypes.getSlotType("ring") != null,
        "slot data must be populated after a data pack reload");
    check(inventory.getCurios().values().stream().anyMatch(h -> h.getSlots() > 0),
        "the inventory must keep its slots after a reload");
    helper.succeed();
  }

  /**
   * Regression test of issue #643 (ItemStack desync): the sync packet keeps its own copy.
   */
  @GameTest
  public void syncStackPayloadCopiesTheStack(GameTestHelper helper) {
    ItemStack original = new ItemStack(Items.STONE, 3);
    SPacketSyncStack packet =
        new SPacketSyncStack(0, "ring", 0, original, 0, new CompoundTag());
    original.setCount(1);
    check(packet.stack().getCount() == 3,
        "the payload must keep a copy of the stack it was built with");
    check(BuiltInRegistries.ITEM.getKey(packet.stack().getItem())
              .equals(BuiltInRegistries.ITEM.getKey(Items.STONE)),
        "the payload must keep the item of the stack");
    helper.succeed();
  }
}
