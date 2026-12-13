package com.bosstripanalyzer;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/**
 * Manual launcher for {@code ./gradlew run}; this is not a unit test.
 */
public class BossTripAnalyzerPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(BossTripAnalyzerPlugin.class);
		RuneLite.main(args);
	}
}
