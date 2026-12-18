package com.bosstripanalyzer;

import java.time.Duration;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure parser for the chat messages RuneLite shows when a boss kill ends. It has no
 * state and no client dependency, so it can be unit tested on its own. Messages must
 * arrive with their colour markup removed.
 */
public final class KillMessageParser
{
	private static final Pattern KILL_COUNT_PATTERN =
		Pattern.compile("^Your (.+) kill count is: ?([0-9,]+)\\.?$");

	private static final Pattern FIGHT_DURATION_PATTERN =
		Pattern.compile("^Fight duration: (\\d+:\\d{2}(?:\\.\\d{1,2})?)[. ]*(?:\\(new personal best\\)|Personal best: .*)?\\.?$");

	private KillMessageParser()
	{
	}

	/**
	 * Parses either end-of-kill message. A kill count message fills the boss name and
	 * the kill count, a fight duration message fills the duration and the personal best
	 * flag; the remaining fields are left as {@code null} and {@code -1}.
	 */
	public static Optional<KillMessage> parse(String message)
	{
		if (message == null)
		{
			return Optional.empty();
		}

		Matcher killCountMatcher = KILL_COUNT_PATTERN.matcher(message);
		if (killCountMatcher.matches())
		{
			Optional<Integer> killCount = toInt(killCountMatcher.group(2));
			if (!killCount.isPresent())
			{
				return Optional.empty();
			}

			return Optional.of(new KillMessage(killCountMatcher.group(1), killCount.get(), null, false));
		}

		Matcher fightDurationMatcher = FIGHT_DURATION_PATTERN.matcher(message);
		if (fightDurationMatcher.matches())
		{
			boolean personalBest = message.contains("(new personal best)");
			return Optional.of(new KillMessage(null, -1, fightDurationMatcher.group(1), personalBest));
		}

		return Optional.empty();
	}

	/**
	 * Extracts the kill count from a "Your Vorkath kill count is: 42." message.
	 */
	public static Optional<Integer> parseKillCount(String message)
	{
		if (message == null)
		{
			return Optional.empty();
		}

		Matcher matcher = KILL_COUNT_PATTERN.matcher(message);
		if (!matcher.matches())
		{
			return Optional.empty();
		}

		return toInt(matcher.group(2));
	}

	/**
	 * Converts "Fight duration: 1:23", "Fight duration: 0:27.6 (new personal best)." or
	 * "Fight duration: 2:06.40. Personal best: 1:19." into a duration; empty when the
	 * message is not a fight duration message. Callers pass messages with colour tags
	 * already removed.
	 */
	public static Optional<Duration> parseFightDuration(String message)
	{
		if (message == null)
		{
			return Optional.empty();
		}

		Matcher matcher = FIGHT_DURATION_PATTERN.matcher(message);
		if (!matcher.matches())
		{
			return Optional.empty();
		}

		return toDuration(matcher.group(1));
	}

	/**
	 * Converts a bare {@code m:ss} or {@code m:ss.s} token into a duration.
	 */
	public static Optional<Duration> toDuration(String token)
	{
		if (token == null)
		{
			return Optional.empty();
		}

		int colon = token.indexOf(':');
		if (colon <= 0)
		{
			return Optional.empty();
		}
		long minutes;
		double seconds;
		try
		{
			minutes = Long.parseLong(token.substring(0, colon));
			seconds = Double.parseDouble(token.substring(colon + 1));
		}
		catch (NumberFormatException ex)
		{
			return Optional.empty();
		}

		long millis = minutes * 60_000L + Math.round(seconds * 1000.0);
		return Optional.of(Duration.ofMillis(millis));
	}

	private static Optional<Integer> toInt(String digits)
	{
		try
		{
			return Optional.of(Integer.parseInt(digits.replace(",", "")));
		}
		catch (NumberFormatException ex)
		{
			return Optional.empty();
		}
	}

	/**
	 * One parsed end-of-kill message. Fields the message does not carry stay at their
	 * default: {@code null} for text, {@code -1} for the kill count.
	 */
	public static final class KillMessage
	{
		private final String bossName;
		private final int killCount;
		private final String duration;
		private final boolean personalBest;

		public KillMessage(String bossName, int killCount, String duration, boolean personalBest)
		{
			this.bossName = bossName;
			this.killCount = killCount;
			this.duration = duration;
			this.personalBest = personalBest;
		}

		public String getBossName()
		{
			return bossName;
		}

		public int getKillCount()
		{
			return killCount;
		}

		public String getDuration()
		{
			return duration;
		}

		public boolean isPersonalBest()
		{
			return personalBest;
		}
	}
}
