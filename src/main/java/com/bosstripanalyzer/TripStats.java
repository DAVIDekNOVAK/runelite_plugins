package com.bosstripanalyzer;

import java.util.HashMap;
import java.util.Map;
import lombok.Data;

/**
 * In-memory model for one trip; a fresh instance is used once the trip has ended.
 */
@Data
public class TripStats
{
	private long tripStart;
	private long tripEnd;
	private long durationMs;
	private int killCount;
	private int damageTakenMelee;
	private int damageTakenRanged;
	private int damageTakenMagic;
	private int damageTakenOther;
	private int damageTakenThisKill;
	private int foodEaten;
	private int prayerPotionsDrunk;
	private Map<String, BossRecord> personalRecords = new HashMap<>();
	private boolean active;
}
