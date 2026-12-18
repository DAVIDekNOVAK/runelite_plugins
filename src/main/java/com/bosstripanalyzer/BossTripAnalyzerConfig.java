package com.bosstripanalyzer;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("bosstripanalyzer")
public interface BossTripAnalyzerConfig extends Config
{
	@ConfigItem(
		keyName = "showSummaryAfterKill",
		name = "Summary after kill",
		description = "Shows the summary of the kill right after it ends, never while the boss is still alive"
	)
	default boolean showSummaryAfterKill()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showSummaryAfterTrip",
		name = "Summary after trip",
		description = "Shows the summary of the trip when the trip has ended, never during combat"
	)
	default boolean showSummaryAfterTrip()
	{
		return true;
	}

	@ConfigItem(
		keyName = "chatMessageOnPersonalRecord",
		name = "Chat message on personal record",
		description = "Shows a local chat message right after a kill that beats your personal best for that boss (needs Summary after kill on)"
	)
	default boolean chatMessageOnPersonalRecord()
	{
		return false;
	}

	@ConfigItem(
		keyName = "resetTrip",
		name = "Reset trip",
		description = "Turn this on to end the current trip and start a fresh one; it switches itself off again"
	)
	default boolean resetTrip()
	{
		return false;
	}
}
