package com.bosstripanalyzer;

import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.PluginPanel;

/**
 * Sidebar panel that renders the trip totals once a kill has ended. It blanks itself
 * while the player is fighting, so no numbers are readable during combat.
 */
public class TripSummaryPanel extends PluginPanel
{
	private static final String EMPTY = "\u2014";

	private boolean showing;

	private final JLabel killsValue = valueLabel();
	private final JLabel damageValue = valueLabel();
	private final JLabel foodValue = valueLabel();
	private final JLabel potionsValue = valueLabel();
	private final JLabel bestValue = valueLabel();

	public TripSummaryPanel()
	{
		super(false);
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		JLabel title = new JLabel("Boss Trip Analyzer");
		title.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
		add(title);

		add(row("Kills this trip", killsValue));
		add(row("Damage taken (trip)", damageValue));
		add(row("Food eaten", foodValue));
		add(row("Potion doses", potionsValue));
		add(row("Personal best", bestValue));

		fighting();
	}

	/**
	 * Shows the finished kill. Safe to call from the client thread; the update is
	 * marshalled to the Swing event dispatch thread.
	 */
	public void showTrip(final TripStats stats)
	{
		showing = true;
		SwingUtilities.invokeLater(() ->
		{
			killsValue.setText(String.valueOf(stats.getKillCount()));
			damageValue.setText(String.valueOf(stats.getDamageTakenOther()));
			foodValue.setText(String.valueOf(stats.getFoodEaten()));
			potionsValue.setText(String.valueOf(stats.getPotionsDrunk()));
		});
	}

	/**
	 * Shows the stored record for the boss and marks it when it was just beaten.
	 */
	public void showPersonalBest(final String bossName, final long durationMs)
	{
		showing = true;
		SwingUtilities.invokeLater(() ->
			bestValue.setText(bossName + " " + PersonalRecordStore.format(durationMs) + " (new record)"));
	}

	/**
	 * Blanks the numbers while a fight is in progress.
	 */
	public void fighting()
	{
		if (!showing)
		{
			return;
		}

		showing = false;
		SwingUtilities.invokeLater(() ->
		{
			killsValue.setText(EMPTY);
			damageValue.setText(EMPTY);
			foodValue.setText(EMPTY);
			potionsValue.setText(EMPTY);
			bestValue.setText(EMPTY);
		});
	}

	private static JPanel row(String name, JLabel value)
	{
		JPanel row = new JPanel();
		row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
		row.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
		row.add(new JLabel(name));
		row.add(value);
		return row;
	}

	private static JLabel valueLabel()
	{
		JLabel label = new JLabel(EMPTY);
		label.setForeground(new Color(0xC8, 0xA0, 0x5A));
		label.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
		label.setMinimumSize(new Dimension(40, 16));
		return label;
	}
}
