package com.bosstripanalyzer;

import net.runelite.client.ui.PluginPanel;

/**
 * Swing panel that renders a finished trip; it is never shown during combat.
 */
public class TripSummaryPanel extends PluginPanel
{
	private final TripStats stats;

	public TripSummaryPanel(TripStats stats)
	{
		this.stats = stats;
		// TODO: Build the panel components from the finished trip data.
		// The panel renders the finished trip only after it has ended, per
		// docs/compliance.md.
	}

	public void refresh()
	{
		// TODO: Re-render the finished trip summary.
		// The panel renders the finished trip only after it has ended, per
		// docs/compliance.md.
	}
}
