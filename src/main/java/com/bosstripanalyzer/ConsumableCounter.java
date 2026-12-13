package com.bosstripanalyzer;

import java.util.regex.Pattern;

/**
 * Pure classifier for the two chat messages RuneLite prints when the player eats or
 * drinks. It has no state and no client dependency, so it can be unit tested alone.
 * Messages must arrive with their colour markup removed.
 */
public final class ConsumableCounter
{
	private static final Pattern FOOD_PATTERN =
		Pattern.compile("^You eat (?:the|some of the|the last of the) .+\\.$");

	private static final Pattern POTION_PATTERN =
		Pattern.compile("^You drink (?:some of your|the last of your) .+\\.$");

	private ConsumableCounter()
	{
	}

	public static boolean isFood(String message)
	{
		return message != null && FOOD_PATTERN.matcher(message).matches();
	}

	public static boolean isPotion(String message)
	{
		return message != null && POTION_PATTERN.matcher(message).matches();
	}
}
