/*
 * Copyright (c) 2026 uParis, Freebuff port contributors
 *
 * This file is part of Curios, a mod made for Minecraft.
 *
 * Curios is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package top.theillusivec4.curios;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import net.minecraft.advancements.predicates.MinMaxBounds;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotPredicate;
import top.theillusivec4.curios.api.common.DropRule;
import top.theillusivec4.curios.api.common.slot.SlotTypePredicate;

/**
 * JUnit tests of the pure matching logic of the slot filters (no Minecraft server needed).
 */
class SlotFilterTest {

  private static SlotContext context(String id, int index) {
    return new SlotContext(id, null, index, false, true);
  }

  @Test
  void slotPredicateMatchesIdentifierAndIndexRange() {
    SlotPredicate predicate = SlotPredicate.Builder.slot()
        .of("ring", "necklace")
        .withIndex(MinMaxBounds.Ints.between(0, 1))
        .build();

    assertTrue(predicate.matches(context("ring", 0)));
    assertTrue(predicate.matches(context("necklace", 1)));
    assertFalse(predicate.matches(context("ring", 2)));
    assertFalse(predicate.matches(context("belt", 0)));
  }

  @Test
  void emptySlotPredicateMatchesNothing() {
    SlotPredicate predicate = SlotPredicate.Builder.slot().build();

    assertFalse(predicate.matches(context("ring", 0)));
  }

  @Test
  void slotTypePredicateBuilderStoresItsFilters() {
    SlotTypePredicate predicate = SlotTypePredicate.builder()
        .withId("ring", "belt")
        .withSize(MinMaxBounds.Ints.atLeast(2))
        .withDropRule(DropRule.ALWAYS_DROP)
        .hasCosmetic(true)
        .canToggleRendering(false)
        .build();

    org.junit.jupiter.api.Assertions.assertEquals(java.util.List.of("ring", "belt"), predicate.id());
    org.junit.jupiter.api.Assertions.assertEquals(MinMaxBounds.Ints.atLeast(2), predicate.size());
    org.junit.jupiter.api.Assertions.assertEquals(java.util.Optional.of(DropRule.ALWAYS_DROP),
        predicate.dropRule());
    org.junit.jupiter.api.Assertions.assertEquals(java.util.Optional.of(true), predicate.hasCosmetic());
    org.junit.jupiter.api.Assertions.assertEquals(java.util.Optional.of(false),
        predicate.canToggleRendering());
  }

  @Test
  void anySlotTypePredicateHasNoFilter() {
    assertTrue(SlotTypePredicate.ANY.id().isEmpty());
    assertTrue(SlotTypePredicate.ANY.size().isAny());
    assertTrue(SlotTypePredicate.ANY.dropRule().isEmpty());
    assertTrue(SlotTypePredicate.ANY.hasCosmetic().isEmpty());
    assertTrue(SlotTypePredicate.ANY.canToggleRendering().isEmpty());
  }

  @Test
  void dropRuleSerializedNamesAreLowerCase() {
    org.junit.jupiter.api.Assertions.assertEquals("default", DropRule.DEFAULT.getSerializedName());
    org.junit.jupiter.api.Assertions.assertEquals("always_drop", DropRule.ALWAYS_DROP.getSerializedName());
    org.junit.jupiter.api.Assertions.assertEquals("always_keep", DropRule.ALWAYS_KEEP.getSerializedName());
    org.junit.jupiter.api.Assertions.assertEquals("destroy", DropRule.DESTROY.getSerializedName());
  }
}
