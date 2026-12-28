package com.dknextroom;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayPosition;

class DkNextRoomOverlay extends Overlay
{
	private static final String PREFIX = "Next";

	private static final int HEIGHT = 26;
	private static final int PADDING = 8;
	private static final int GAP = 6;
	private static final int BASELINE = 19;

	private static final Color GOLD = new Color(0xFF, 0xC8, 0x3D);
	private static final Color IVORY = new Color(0xFF, 0xF4, 0xDC);
	private static final Color SHADOW = new Color(0, 0, 0, 220);
	private static final Color TEAL = new Color(0x12, 0x3F, 0x43, 225);
	private static final Color TEAL_BORDER = new Color(0x4C, 0x8C, 0x8E);
	private static final Color BURGUNDY = new Color(0x4F, 0x18, 0x26, 225);
	private static final Color BURGUNDY_BORDER = new Color(0xA0, 0x55, 0x65);

	private final DkNextRoomPlugin plugin;

	@Inject
	DkNextRoomOverlay(DkNextRoomPlugin plugin)
	{
		super(plugin);
		this.plugin = plugin;
		setPosition(OverlayPosition.ABOVE_CHATBOX_RIGHT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Room next = plugin.getNextRoom();
		if (next == null)
		{
			return null;
		}

		Font prefixFont = FontManager.getRunescapeSmallFont();
		Font roomFont = FontManager.getRunescapeBoldFont();

		// Sized for the longer name so the label doesn't change width between rooms.
		int roomX = PADDING + graphics.getFontMetrics(prefixFont).stringWidth(PREFIX) + GAP;
		int roomWidth = Math.max(
			graphics.getFontMetrics(roomFont).stringWidth(Room.STANDARD.getLabel()),
			graphics.getFontMetrics(roomFont).stringWidth(Room.SLAYER.getLabel()));
		int width = roomX + roomWidth + PADDING;

		boolean slayer = next == Room.SLAYER;
		graphics.setColor(slayer ? BURGUNDY : TEAL);
		graphics.fillRect(0, 0, width, HEIGHT);
		graphics.setColor(slayer ? BURGUNDY_BORDER : TEAL_BORDER);
		graphics.drawRect(0, 0, width - 1, HEIGHT - 1);

		drawText(graphics, prefixFont, PREFIX, PADDING, GOLD);
		drawText(graphics, roomFont, next.getLabel(), roomX, IVORY);

		return new Dimension(width, HEIGHT);
	}

	private static void drawText(Graphics2D graphics, Font font, String text, int x, Color color)
	{
		graphics.setFont(font);
		graphics.setColor(SHADOW);
		graphics.drawString(text, x + 1, BASELINE + 1);
		graphics.setColor(color);
		graphics.drawString(text, x, BASELINE);
	}
}
