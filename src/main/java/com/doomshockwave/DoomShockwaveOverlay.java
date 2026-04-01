package com.doomshockwave;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;

public class DoomShockwaveOverlay extends Overlay
{
	private final DoomShockwavePlugin plugin;

	@Inject
	public DoomShockwaveOverlay(DoomShockwavePlugin plugin)
	{
		this.plugin = plugin;
		setPosition(OverlayPosition.TOP_CENTER);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(OverlayPriority.HIGH);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!plugin.isTimerActive())
		{
			return null;
		}

		graphics.setRenderingHint(
			RenderingHints.KEY_TEXT_ANTIALIASING,
			RenderingHints.VALUE_TEXT_ANTIALIAS_ON
		);

		int ticks = plugin.getTicksRemaining();

		// Color shifts green -> yellow -> red as time runs out
		Color timerColor;
		if (ticks > 12)
		{
			timerColor = Color.GREEN;
		}
		else if (ticks > 6)
		{
			timerColor = Color.YELLOW;
		}
		else
		{
			timerColor = Color.RED;
		}

		int boxWidth = 180;
		int boxHeight = 50;

		// Background
		graphics.setColor(new Color(0, 0, 0, 180));
		graphics.fillRoundRect(0, 0, boxWidth, boxHeight, 10, 10);

		// Border
		graphics.setColor(timerColor);
		graphics.drawRoundRect(0, 0, boxWidth, boxHeight, 10, 10);

		// Label
		graphics.setFont(new Font("Arial", Font.BOLD, 12));
		graphics.setColor(Color.WHITE);
		String label = "SHOCKWAVE IN";
		FontMetrics labelMetrics = graphics.getFontMetrics();
		int labelX = (boxWidth - labelMetrics.stringWidth(label)) / 2;
		graphics.drawString(label, labelX, 18);

		// Tick count
		graphics.setFont(new Font("Arial", Font.BOLD, 22));
		graphics.setColor(timerColor);
		String tickText = ticks + " ticks";
		FontMetrics tickMetrics = graphics.getFontMetrics();
		int tickX = (boxWidth - tickMetrics.stringWidth(tickText)) / 2;
		graphics.drawString(tickText, tickX, 42);

		return new Dimension(boxWidth, boxHeight);
	}
}
