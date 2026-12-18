package com.bosstripanalyzer;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.HitsplatID;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ItemContainerChanged;
import java.awt.Color;
import java.time.Duration;
import java.util.Optional;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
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

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ChatMessageManager chatMessageManager;

	private PersonalRecordStore recordStore;
	private String lastBossName;
	private int lastKillDamage;
	private long pendingDurationMs;
	private int tickCount;
	private int lastBossTick = -100;
	private int pendingDurationTick = -100;

	private final TripTracker tripTracker = new TripTracker();

	private TripSummaryPanel panel;
	private NavigationButton navButton;

	@Override
	protected void startUp() throws Exception
	{
		recordStore = new PersonalRecordStore(configManager);
		panel = new TripSummaryPanel();
		navButton = NavigationButton.builder()
			.tooltip("Boss Trip Analyzer")
			.icon(createIcon())
			.priority(7)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);

		log.debug("Boss Trip Analyzer started");
	}

	@Override
	protected void shutDown() throws Exception
	{
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
		}

		panel = null;

		log.debug("Boss Trip Analyzer stopped");
	}

	private static BufferedImage createIcon()
	{
		BufferedImage icon = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = icon.createGraphics();
		graphics.setColor(new Color(0x8A, 0x5A, 0x2B));
		graphics.fillRect(2, 2, 12, 12);
		graphics.dispose();
		return icon;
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

		if (panel != null)
		{
			panel.fighting();
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		// Leaving the game ends the trip; the summary is built from what was recorded.
		if (event.getGameState() == GameState.LOGIN_SCREEN)
		{
			tripTracker.end(System.currentTimeMillis());
			lastBossName = null;
			pendingDurationMs = 0;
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
				String bossName = killMessage.getBossName();
				int killDamage = tripTracker.getCurrent().getDamageTakenThisKill();
				lastBossName = bossName;
				lastKillDamage = killDamage;
				lastBossTick = tickCount;
				tripTracker.recordKill();
				showSummary();

				if (pendingDurationMs > 0 && tickCount - pendingDurationTick <= 2)
				{
					long durationMs = pendingDurationMs;
					pendingDurationMs = 0;
					lastBossName = null;
					submitRecord(bossName, durationMs, killDamage);
				}
				else
				{
					pendingDurationMs = 0;
				}
			}

			if (killMessage.getDuration() != null)
			{
				recordFightDuration(killMessage.getDuration());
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
		tickCount++;
		hideSummaryDuringCombat();
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		// TODO: Count food and prayer potion consumption.
		// During combat this handler only records silently; anything shown is
		// displayed after the kill/trip per docs/compliance.md.
	}

	/**
	 * Blanks the summary while the player is fighting, so no numbers are readable
	 * during combat. A tick check catches fights where no hitsplat ever lands on the
	 * player, such as safespotting or a boss that attacks somebody else.
	 */
	private void hideSummaryDuringCombat()
	{
		if (panel == null)
		{
			return;
		}

		Player local = client.getLocalPlayer();
		if (local != null && local.getInteracting() instanceof NPC)
		{
			panel.fighting();
		}
	}

	private boolean isFighting()
	{
		Player local = client.getLocalPlayer();
		return local != null && local.getInteracting() instanceof NPC;
	}

	/**
	 * Handles the fight duration message. Some bosses send it before the kill count
	 * message, so without a boss name it is buffered until the kill count arrives.
	 */
	private void recordFightDuration(String token)
	{
		Optional<Duration> duration = KillMessageParser.toDuration(token);
		if (!duration.isPresent())
		{
			return;
		}

		long millis = duration.get().toMillis();
		if (lastBossName == null || tickCount - lastBossTick > 2)
		{
			lastBossName = null;
			pendingDurationMs = millis;
			pendingDurationTick = tickCount;
			return;
		}

		String bossName = lastBossName;
		lastBossName = null;
		submitRecord(bossName, millis, lastKillDamage);
	}

	/**
	 * Stores the kill duration when it beats the boss record and marks it in the
	 * summary. Called only from a kill message, which arrives after the fight.
	 */
	private void submitRecord(String bossName, long durationMs, int damageTaken)
	{
		if (recordStore == null || !recordStore.submit(bossName, durationMs))
		{
			return;
		}

		tripTracker.getCurrent().getPersonalRecords()
			.put(bossName, new BossRecord(bossName, durationMs, damageTaken));

		if (!config.showSummaryAfterKill() || isFighting())
		{
			return;
		}

		if (panel != null)
		{
			panel.showPersonalBest(bossName, durationMs);
		}

		if (config.chatMessageOnPersonalRecord())
		{
			chatMessageManager.queue(QueuedMessage.builder()
				.type(ChatMessageType.CONSOLE)
				.runeLiteFormattedMessage("Boss Trip Analyzer: new personal best on " + bossName
					+ " in " + PersonalRecordStore.format(durationMs))
				.build());
		}
	}

	private void showSummary()
	{
		if (panel == null || navButton == null || !config.showSummaryAfterKill() || isFighting())
		{
			return;
		}

		panel.showTrip(tripTracker.getCurrent());
		SwingUtilities.invokeLater(() -> clientToolbar.openPanel(navButton));
	}

	@Provides
	BossTripAnalyzerConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BossTripAnalyzerConfig.class);
	}
}
