package com.bosstripanalyzer;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.HitsplatID;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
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

	@Inject
	private ConfigManager configManager;

	private final TripTracker tripTracker = new TripTracker();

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
		if (event.getActor() != client.getLocalPlayer())
		{
			return;
		}

		if (event.getHitsplat().getHitsplatType() == HitsplatID.HEAL)
		{
			return;
		}

		tripTracker.startIfNeeded(System.currentTimeMillis());
		tripTracker.addDamageTaken(event.getHitsplat().getAmount());
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		// Leaving the game ends the trip; the summary is built from what was recorded.
		if (event.getGameState() == GameState.LOGIN_SCREEN)
		{
			tripTracker.end(System.currentTimeMillis());
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!"bosstripanalyzer".equals(event.getGroup()) || !"resetTrip".equals(event.getKey()))
		{
			return;
		}

		if (!"true".equals(event.getNewValue()))
		{
			return;
		}

		tripTracker.reset(System.currentTimeMillis());
		configManager.setConfiguration("bosstripanalyzer", "resetTrip", false);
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

		String message = Text.removeTags(event.getMessage());

		if (ConsumableCounter.isFood(message))
		{
			tripTracker.addFoodEaten();
		}
		else if (ConsumableCounter.isPotion(message))
		{
			tripTracker.addPotionDrunk();
		}

		KillMessageParser.parse(message).ifPresent(killMessage ->
		{
			if (killMessage.getKillCount() >= 0)
			{
				tripTracker.recordKill();
			}

			log.debug("Kill message: boss={} kills={} duration={} pb={}",
				killMessage.getBossName(), killMessage.getKillCount(),
				killMessage.getDuration(), killMessage.isPersonalBest());
		});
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
