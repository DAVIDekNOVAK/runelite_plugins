package com.bosstripanalyzer;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
	name = "Boss Trip Analyzer",
	description = "Summarizes a boss trip after it ends: damage taken by attack type, consumables, duration and records.",
	tags = {"boss", "pvm", "stats", "tracker"}
)
public class BossTripAnalyzerPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private BossTripAnalyzerConfig config;

	@Override
	protected void startUp() throws Exception
	{
		log.debug("Boss Trip Analyzer started");
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.debug("Boss Trip Analyzer stopped");
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		// TODO: Classify damage taken by attack type (melee, ranged, magic or other).
		// During combat this handler only records silently; anything shown is
		// displayed after the kill/trip per docs/compliance.md.
	}

	@Subscribe
	public void onActorDeath(ActorDeath event)
	{
		// TODO: Count kills and detect the end of a trip.
		// During combat this handler only records silently; anything shown is
		// displayed after the kill/trip per docs/compliance.md.
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		// During combat this handler only records silently; anything shown is
		// displayed after the kill/trip per docs/compliance.md.
		if (event.getType() != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}

		KillMessageParser.parse(Text.removeTags(event.getMessage())).ifPresent(killMessage ->
			log.debug("Kill message: boss={} kills={} duration={} pb={}",
				killMessage.getBossName(), killMessage.getKillCount(),
				killMessage.getDuration(), killMessage.isPersonalBest()));
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		// TODO: Record timings and detect idle periods.
		// During combat this handler only records silently; anything shown is
		// displayed after the kill/trip per docs/compliance.md.
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		// TODO: Count food and prayer potion consumption.
		// During combat this handler only records silently; anything shown is
		// displayed after the kill/trip per docs/compliance.md.
	}

	@Provides
	BossTripAnalyzerConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BossTripAnalyzerConfig.class);
	}
}
