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
	 * Adds damage the player just took to the trip and to the kill in progress.
	 */
	public void addDamageTaken(int amount)
	{
		if (amount <= 0 || !current.isActive())
		{
			return;
		}

		current.setDamageTakenOther(current.getDamageTakenOther() + amount);
		current.setDamageTakenThisKill(current.getDamageTakenThisKill() + amount);
	}

	/**
	 * Counts a finished kill and resets the per-kill damage, so the next kill starts
	 * from zero while the trip totals keep growing.
	 */
	public void recordKill()
	{
		if (!current.isActive())
		{
			return;
		}

		current.setKillCount(current.getKillCount() + 1);
		current.setDamageTakenThisKill(0);
	}

	/**
	 * Counts one eaten food item.
	 */
	public void addFoodEaten()
	{
		if (current.isActive())
		{
			current.setFoodEaten(current.getFoodEaten() + 1);
		}
	}

	/**
	 * Counts one drunk potion dose.
	 */
	public void addPotionDrunk()
	{
		if (current.isActive())
		{
			current.setPrayerPotionsDrunk(current.getPrayerPotionsDrunk() + 1);
		}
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
