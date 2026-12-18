package com.bosstripanalyzer;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TripTrackerTest
{
	@Test
	public void startsOnFirstDamageAndFreezesDuration()
	{
		TripTracker tracker = new TripTracker();
		assertFalse(tracker.isActive());

		tracker.startIfNeeded(1_000L);
		assertTrue(tracker.isActive());
		assertEquals(1_000L, tracker.getCurrent().getTripStart());

		tracker.addDamageTaken(15);
		tracker.addDamageTaken(5);
		assertEquals(20, tracker.getCurrent().getDamageTakenOther());
		assertEquals(20, tracker.getCurrent().getDamageTakenThisKill());

		tracker.end(61_000L);
		assertFalse(tracker.isActive());
		assertEquals(61_000L, tracker.getCurrent().getTripEnd());
		assertEquals(60_000L, tracker.getCurrent().getDurationMs());
	}

	@Test
	public void keepsTripDamageAndResetsKillDamageOnKill()
	{
		TripTracker tracker = new TripTracker();
		tracker.startIfNeeded(0L);
		tracker.addDamageTaken(30);
		tracker.recordKill();
		assertEquals(1, tracker.getCurrent().getKillCount());
		assertEquals(30, tracker.getCurrent().getDamageTakenOther());
		assertEquals(0, tracker.getCurrent().getDamageTakenThisKill());

		tracker.addDamageTaken(12);
		tracker.recordKill();
		assertEquals(2, tracker.getCurrent().getKillCount());
		assertEquals(42, tracker.getCurrent().getDamageTakenOther());
	}

	@Test
	public void ignoresDamageAndKillsWhileIdle()
	{
		TripTracker tracker = new TripTracker();
		tracker.addDamageTaken(10);
		tracker.recordKill();
		tracker.end(500L);
		assertEquals(0, tracker.getCurrent().getDamageTakenOther());
		assertEquals(0, tracker.getCurrent().getKillCount());
		assertEquals(0L, tracker.getCurrent().getDurationMs());
	}

	@Test
	public void resetStartsFreshTrip()
	{
		TripTracker tracker = new TripTracker();
		tracker.startIfNeeded(0L);
		tracker.addDamageTaken(25);
		tracker.recordKill();
		tracker.reset(10_000L);
		assertFalse(tracker.isActive());
		assertEquals(0, tracker.getCurrent().getKillCount());
		assertEquals(0, tracker.getCurrent().getDamageTakenOther());
		assertEquals(0L, tracker.getCurrent().getTripStart());
	}
}
