package com.bosstripanalyzer;

import java.time.Duration;
import java.util.Optional;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class KillMessageParserTest
{
	@Test
	public void parsesPlainKillCount()
	{
		Optional<KillMessageParser.KillMessage> parsed = KillMessageParser.parse("Your Vorkath kill count is: 42.");
		assertTrue(parsed.isPresent());
		assertEquals("Vorkath", parsed.get().getBossName());
		assertEquals(42, parsed.get().getKillCount());
		assertNull(parsed.get().getDuration());
		assertFalse(parsed.get().isPersonalBest());
	}

	@Test
	public void parsesGroupedKillCount()
	{
		Optional<KillMessageParser.KillMessage> parsed = KillMessageParser.parse("Your Nightmare kill count is: 1,130");
		assertTrue(parsed.isPresent());
		assertEquals("Nightmare", parsed.get().getBossName());
		assertEquals(1130, parsed.get().getKillCount());
	}

	@Test
	public void parsesKillCountWithoutSpace()
	{
		Optional<KillMessageParser.KillMessage> parsed = KillMessageParser.parse("Your Kalphite Queen (Echo) kill count is:1");
		assertTrue(parsed.isPresent());
		assertEquals("Kalphite Queen (Echo)", parsed.get().getBossName());
		assertEquals(1, parsed.get().getKillCount());
	}

	@Test
	public void parsesFightDuration()
	{
		Optional<KillMessageParser.KillMessage> parsed = KillMessageParser.parse("Fight duration: 3:01 (new personal best).");
		assertTrue(parsed.isPresent());
		assertNull(parsed.get().getBossName());
		assertEquals(-1, parsed.get().getKillCount());
		assertEquals("3:01", parsed.get().getDuration());
		assertTrue(parsed.get().isPersonalBest());
	}

	@Test
	public void parsesFightDurationWithPersonalBestLine()
	{
		Optional<KillMessageParser.KillMessage> parsed = KillMessageParser.parse("Fight duration: 2:06.40. Personal best: 1:19.20.");
		assertTrue(parsed.isPresent());
		assertEquals("2:06.40", parsed.get().getDuration());
		assertFalse(parsed.get().isPersonalBest());
	}

	@Test
	public void convertsDurationTokens()
	{
		assertEquals(Optional.of(Duration.ofMillis(83_000L)), KillMessageParser.toDuration("1:23"));
		assertEquals(Optional.of(Duration.ofMillis(27_600L)), KillMessageParser.toDuration("0:27.6"));
		assertEquals(Optional.of(Duration.ofMillis(126_400L)), KillMessageParser.toDuration("2:06.40"));
		assertFalse(KillMessageParser.toDuration("nope").isPresent());
		assertFalse(KillMessageParser.toDuration(":30").isPresent());
	}

	@Test
	public void ignoresUnrelatedMessages()
	{
		assertFalse(KillMessageParser.parse("You eat the shark.").isPresent());
		assertFalse(KillMessageParser.parse("You drink some of your prayer potion.").isPresent());
		assertFalse(KillMessageParser.parse("Your Chambers of Xeric completion count is: 5.").isPresent());
		assertFalse(KillMessageParser.parse("Fight duration: :06").isPresent());
		assertFalse(KillMessageParser.parse(null).isPresent());
	}
}
