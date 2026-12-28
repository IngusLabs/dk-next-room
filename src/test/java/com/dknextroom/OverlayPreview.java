package com.dknextroom;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 * Draws the real overlay in both states, over dark and light backdrops, at 1x, 1.5x and 2x.
 * Opens a window, or writes a PNG when given a file path.
 */
public class OverlayPreview
{
	private static final double[] SCALES = {1, 1.5, 2};
	private static final Color[] BACKDROPS = {new Color(0x25, 0x2A, 0x2D), new Color(0xB5, 0xA8, 0x85)};

	public static void main(String[] args) throws Exception
	{
		BufferedImage sheet = drawSheet();
		if (args.length > 0)
		{
			ImageIO.write(sheet, "png", new File(args[0]));
			return;
		}

		SwingUtilities.invokeLater(() ->
		{
			JFrame frame = new JFrame("DK Next Room preview");
			frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			frame.add(new JLabel(new ImageIcon(sheet)));
			frame.pack();
			frame.setLocationRelativeTo(null);
			frame.setVisible(true);
		});
	}

	static BufferedImage drawOverlay(String clickedOption)
	{
		DkNextRoomPlugin plugin = new DkNextRoomPlugin();
		plugin.onMenuOptionClicked(Clicks.ladder(clickedOption));
		DkNextRoomOverlay overlay = new DkNextRoomOverlay(plugin);

		BufferedImage canvas = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = canvas.createGraphics();
		Dimension size = overlay.render(graphics);
		graphics.dispose();
		return canvas.getSubimage(0, 0, size.width, size.height);
	}

	private static BufferedImage drawSheet()
	{
		BufferedImage[] states = {drawOverlay("Standard"), drawOverlay("Slayer")};
		BufferedImage sheet = new BufferedImage(560, 400, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = sheet.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

		for (int row = 0; row < BACKDROPS.length; row++)
		{
			int top = row * 200;
			graphics.setColor(BACKDROPS[row]);
			graphics.fillRect(0, top, 560, 200);
			for (int column = 0; column < states.length; column++)
			{
				BufferedImage state = states[column];
				int y = top + 20;
				for (double scale : SCALES)
				{
					int width = (int) Math.round(state.getWidth() * scale);
					int height = (int) Math.round(state.getHeight() * scale);
					graphics.drawImage(state, 20 + column * 270, y, width, height, null);
					y += height + 20;
				}
			}
		}

		graphics.dispose();
		return sheet;
	}
}
