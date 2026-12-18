package com.bosstripanalyzer;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class PersonalRecordStoreTest
{
	@Test
	public void buildsStableKeysPerBoss()
	{
		assertEquals("bestDuration.vorkath", PersonalRecordStore.key("Vorkath"));
		assertEquals("bestDuration.the_nightmare", PersonalRecordStore.key("The Nightmare"));
		assertEquals(PersonalRecordStore.key("The  Nightmare"), PersonalRecordStore.key("The Nightmare"));
		assertEquals("bestDuration.kalphite_queen_echo", PersonalRecordStore.key("Kalphite Queen (Echo)"));
	}

	@Test
	public void formatsDurations()
	{
		assertEquals("0:00.0", PersonalRecordStore.format(0L));
		assertEquals("0:05.9", PersonalRecordStore.format(5_900L));
		assertEquals("1:23.4", PersonalRecordStore.format(83_400L));
		assertEquals("2:06.4", PersonalRecordStore.format(126_400L));
	}
}
