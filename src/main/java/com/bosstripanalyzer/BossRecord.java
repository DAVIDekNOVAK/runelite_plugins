package com.bosstripanalyzer;

import lombok.Data;

@Data
public class BossRecord
{
	private String bossName;
	private long bestDurationMs;
	private int lowestDamageTaken;
}
