package com.bosstripanalyzer;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ConsumableCounterTest
{
	@Test
	public void recognisesFood()
	{
		assertTrue(ConsumableCounter.isFood("You eat the Shark."));
		assertTrue(ConsumableCounter.isFood("You eat some of the Shark."));
		assertTrue(ConsumableCounter.isFood("You eat the last of the Shark."));
	}

	@Test
	public void recognisesPotions()
	{
		assertTrue(ConsumableCounter.isPotion("You drink some of your prayer potion."));
		assertTrue(ConsumableCounter.isPotion("You drink the last of your super restore potion."));
		assertTrue(ConsumableCounter.isPotion("You drink some of your combat potion."));
	}

	@Test
	public void ignoresOtherMessages()
	{
		assertFalse(ConsumableCounter.isFood("You drink some of your prayer potion."));
		assertFalse(ConsumableCounter.isPotion("You eat the Shark."));
		assertFalse(ConsumableCounter.isFood("Your Vorkath kill count is: 42."));
		assertFalse(ConsumableCounter.isPotion("Fight duration: 3:01 (new personal best)."));
		assertFalse(ConsumableCounter.isFood(null));
		assertFalse(ConsumableCounter.isPotion(null));
	}
}
