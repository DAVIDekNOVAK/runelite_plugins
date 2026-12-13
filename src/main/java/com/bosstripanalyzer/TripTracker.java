package com.bosstripanalyzer;

import java.util.HashMap;

/**
 * Owns the trip that is currently being recorded. A trip starts with the first damage
 * the player takes and ends when the player leaves the game or resets it from the
 * config. Nothing here displays anything, so it is safe to run during combat.
 */
public class TripTracker
{
	private TripStats current = new TripStats();

	public TripStats getCurrent()
	{
		return current;
	}

	public boolean isActive()
	{
		return current.isActive();
	}

	/**
	 * Starts a new trip unless one is already running. Personal records survive the
	 * reset, because they belong to the player rather than to one trip.
	 */
	public void startIfNeeded(long now)
	{
		if (current.isActive())
		{
			return;
		}

		TripStats stats = new TripStats();
		stats.setTripStart(now);
		stats.setActive(true);
		stats.setPersonalRecords(new HashMap<>(current.getPersonalRecords()));
		current = stats;
	}

	/**
	 * Ends the running trip and freezes its duration. Does nothing when no trip is
	 * active, so a logout without combat is not a trip.
	 */
	public void end(long now)
	{
		if (!current.isActive())
		{
			return;
		}

		current.setTripEnd(now);
		current.setDurationMs(Math.max(0L, now - current.getTripStart()));
		current.setActive(false);
	}

	/**
	 * Ends the current trip and starts from an empty one, keeping the records.
	 */
	public void reset(long now)
	{
		end(now);
		TripStats stats = new TripStats();
		stats.setPersonalRecords(new HashMap<>(current.getPersonalRecords()));
		current = stats;
	}
}
