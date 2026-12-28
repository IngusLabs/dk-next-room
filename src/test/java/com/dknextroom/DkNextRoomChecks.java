package com.dknextroom;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Objects;
import net.runelite.api.GameState;
import net.runelite.api.MenuAction;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Plain main-method checks. Any failure throws, so the process exits non-zero.
 */
public class DkNextRoomChecks
{
	private static int checks;

	public static void main(String[] args) throws Exception
	{
		menuOptions();
		menuTargets();
		menuActions();
		selections();
		consumedClicks();
		gameStates();
		shutDown();
		overlay();
		System.out.println(checks + " checks passed");
	}

	private static void menuOptions()
	{
		MenuAction action = MenuAction.GAME_OBJECT_FIRST_OPTION;
		String[] accepted = {"%s", "<col=ff9040>%s</col>", "Climb-down (%s)", "Climb-down <col=ff9040>%s</col>",
			"Climb-down-%s", "Enter %s", " %s "};
		for (String format : accepted)
		{
			for (Room room : Room.values())
			{
				String option = String.format(format, room.getLabel());
				equal(room, LadderMenu.selectedRoom(action, option, Clicks.LADDER), option);
			}
		}

		String[] ignored = {null, "", "Peek", "Climb-up", "Climb-down", "Climb", "Examine", "Peek Slayer",
			"Peek (Standard)", "Climb-up (Slayer)", "Climb-up Private", "Slayers", "Nonstandard", "Check Slayer"};
		for (String option : ignored)
		{
			equal(null, LadderMenu.selectedRoom(action, option, Clicks.LADDER), "option " + option);
		}
	}

	private static void menuTargets()
	{
		MenuAction action = MenuAction.GAME_OBJECT_FIRST_OPTION;
		String[] accepted = {"Kings' ladder", "<col=ffff>Kings' ladder", "<col=ffff>Kings' ladder</col>",
			"Kings\u2019 ladder", "Kings\u2018 Ladder", "Kings\u02BC ladder", "Kings` ladder", "Kings\u00B4 ladder",
			"King's ladder", "KINGS LADDER", "Kings'\u00A0ladder"};
		for (String target : accepted)
		{
			equal(Room.SLAYER, LadderMenu.selectedRoom(action, "Slayer", target), target);
		}

		String[] ignored = {null, "", "Ladder", "Kings' ladders", "Iron ladder", "Slayer Master", "Kings' ladder guide"};
		for (String target : ignored)
		{
			equal(null, LadderMenu.selectedRoom(action, "Slayer", target), "target " + target);
		}
	}

	private static void menuActions()
	{
		for (MenuAction action : MenuAction.values())
		{
			boolean objectOption = action.name().matches("GAME_OBJECT_(FIRST|SECOND|THIRD|FOURTH|FIFTH)_OPTION");
			equal(objectOption ? Room.STANDARD : null,
				LadderMenu.selectedRoom(action, "Standard", Clicks.LADDER), action.name());
		}
		equal(null, LadderMenu.selectedRoom(null, "Standard", Clicks.LADDER), "null action");
	}

	private static void selections()
	{
		DkNextRoomPlugin plugin = new DkNextRoomPlugin();
		EventBus bus = busFor(plugin);
		equal(null, plugin.getNextRoom(), "before the first selection");

		bus.post(Clicks.ladder("Peek"));
		equal(null, plugin.getNextRoom(), "peek before the first selection");

		bus.post(Clicks.ladder("Standard"));
		equal(Room.SLAYER, plugin.getNextRoom(), "after Standard");
		bus.post(Clicks.ladder("Standard"));
		equal(Room.SLAYER, plugin.getNextRoom(), "after Standard twice");

		bus.post(Clicks.ladder("Slayer"));
		equal(Room.STANDARD, plugin.getNextRoom(), "after Slayer");
		bus.post(Clicks.ladder("Slayer"));
		equal(Room.STANDARD, plugin.getNextRoom(), "after Slayer twice");

		bus.post(Clicks.ladder("Peek"));
		bus.post(Clicks.ladder("Climb-up"));
		bus.post(Clicks.click(MenuAction.EXAMINE_OBJECT, "Examine", Clicks.LADDER));
		bus.post(Clicks.click(MenuAction.GAME_OBJECT_FIRST_OPTION, "Private", "Portal"));
		equal(Room.STANDARD, plugin.getNextRoom(), "after unrelated clicks");

		bus.post(Clicks.ladder("Private"));
		equal(null, plugin.getNextRoom(), "after Private");
	}

	private static void consumedClicks()
	{
		DkNextRoomPlugin plugin = new DkNextRoomPlugin();
		EventBus bus = busFor(plugin);
		EventBus.Subscriber blocker = bus.register(MenuOptionClicked.class, MenuOptionClicked::consume, 0);
		bus.post(Clicks.ladder("Standard"));
		equal(null, plugin.getNextRoom(), "consumed click");

		bus.unregister(blocker);
		bus.post(Clicks.ladder("Standard"));
		equal(Room.SLAYER, plugin.getNextRoom(), "same click when not consumed");
	}

	private static void gameStates()
	{
		for (GameState state : GameState.values())
		{
			DkNextRoomPlugin plugin = new DkNextRoomPlugin();
			EventBus bus = busFor(plugin);
			bus.post(Clicks.ladder("Standard"));

			GameStateChanged event = new GameStateChanged();
			event.setGameState(state);
			bus.post(event);

			boolean clears = state == GameState.HOPPING
				|| state == GameState.LOGIN_SCREEN
				|| state == GameState.LOGIN_SCREEN_AUTHENTICATOR;
			equal(clears ? null : Room.SLAYER, plugin.getNextRoom(), state.name());
		}
	}

	private static void shutDown() throws Exception
	{
		// The manager's collaborators are only needed when adding or drawing overlays.
		Constructor<?> constructor = OverlayManager.class.getDeclaredConstructors()[0];
		constructor.setAccessible(true);
		Object manager = constructor.newInstance(new Object[constructor.getParameterCount()]);

		DkNextRoomPlugin plugin = new DkNextRoomPlugin();
		inject(plugin, "overlayManager", manager);
		inject(plugin, "overlay", new DkNextRoomOverlay(plugin));
		plugin.onMenuOptionClicked(Clicks.ladder("Slayer"));
		equal(Room.STANDARD, plugin.getNextRoom(), "before shutdown");
		plugin.shutDown();
		equal(null, plugin.getNextRoom(), "after shutdown");
	}

	private static void overlay()
	{
		DkNextRoomPlugin plugin = new DkNextRoomPlugin();
		DkNextRoomOverlay overlay = new DkNextRoomOverlay(plugin);
		equal(OverlayPosition.ABOVE_CHATBOX_RIGHT, overlay.getPosition(), "default position");
		equal(true, overlay.isMovable(), "movable");
		equal(true, overlay.isSnappable(), "snappable");
		equal(true, overlay.isResettable(), "resettable");

		BufferedImage canvas = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = canvas.createGraphics();
		equal(null, overlay.render(graphics), "hidden before the first selection");
		plugin.onMenuOptionClicked(Clicks.ladder("Standard"));
		Dimension slayer = overlay.render(graphics);
		plugin.onMenuOptionClicked(Clicks.ladder("Slayer"));
		Dimension standard = overlay.render(graphics);
		plugin.onMenuOptionClicked(Clicks.ladder("Private"));
		equal(null, overlay.render(graphics), "hidden after Private");
		graphics.dispose();

		equal(slayer, standard, "same size in both states");
		equal(true, slayer.width < 146 && slayer.height < 39, "smaller than 146x39, was " + slayer);
		for (int x = 0; x < canvas.getWidth(); x++)
		{
			for (int y = 0; y < canvas.getHeight(); y++)
			{
				if ((x >= slayer.width || y >= slayer.height) && canvas.getRGB(x, y) != 0)
				{
					throw new AssertionError("drew outside the reported size at " + x + "," + y);
				}
			}
		}
		checks++;
	}

	private static EventBus busFor(DkNextRoomPlugin plugin)
	{
		EventBus bus = new EventBus(failure ->
		{
			throw new AssertionError("subscriber failed", failure);
		});
		bus.register(plugin);
		return bus;
	}

	private static void inject(Object owner, String name, Object value) throws Exception
	{
		Field field = owner.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(owner, value);
	}

	private static void equal(Object expected, Object actual, String what)
	{
		if (!Objects.equals(expected, actual))
		{
			throw new AssertionError(what + ": expected " + expected + " but got " + actual);
		}
		checks++;
	}
}
