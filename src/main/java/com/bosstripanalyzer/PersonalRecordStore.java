package com.bosstripanalyzer;

import java.util.Locale;
import net.runelite.client.config.ConfigManager;

/**
 * Stores the fastest kill per boss in the RuneLite configuration. The key is derived
 * from the boss name, so a record survives restarts and is shared by all accounts
 * using the same RuneLite profile.
 */
public class PersonalRecordStore
{
	static final String GROUP = "bosstripanalyzer";
	private static final String KEY_PREFIX = "bestDuration.";

	private final ConfigManager configManager;

	public PersonalRecordStore(ConfigManager configManager)
	{
		this.configManager = configManager;
	}

	/**
	 * Best kill duration for the boss in milliseconds, or {@code 0} when no record
	 * exists yet.
	 */
	public long getBestDuration(String bossName)
	{
		if (bossName == null)
		{
			return 0L;
		}

		String value = configManager.getConfiguration(GROUP, key(bossName));
		if (value == null)
		{
			return 0L;
		}

		try
		{
			return Long.parseLong(value);
		}
		catch (NumberFormatException ex)
		{
			return 0L;
		}
	}

	/**
	 * Stores the duration when it beats the existing record. Returns true when a new
	 * record was written.
	 */
	public boolean submit(String bossName, long durationMs)
	{
		if (bossName == null || durationMs <= 0)
		{
			return false;
		}

		long best = getBestDuration(bossName);
		if (best > 0 && durationMs >= best)
		{
			return false;
		}

		configManager.setConfiguration(GROUP, key(bossName), Long.toString(durationMs));
		return true;
	}

	/**
	 * Configuration key for a boss, lower-cased with every run of other characters
	 * replaced by an underscore.
	 */
	static String key(String bossName)
	{
		return KEY_PREFIX + bossName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
	}

	/**
	 * Formats milliseconds as minutes, seconds and tenths, e.g. {@code 1:23.4}.
	 */
	public static String format(long durationMs)
	{
		long tenths = Math.max(0L, durationMs) / 100L;
		return (tenths / 600) + ":" + String.format(Locale.ROOT, "%02d.%d", (tenths / 10) % 60, tenths % 10);
	}
}
