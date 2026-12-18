package com.bosstripanalyzer;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BossRecord
{
	private String bossName;
	private long bestDurationMs;
	private int lowestDamageTaken;
}
