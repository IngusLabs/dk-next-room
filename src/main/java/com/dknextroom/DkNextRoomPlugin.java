package com.dknextroom;

import javax.annotation.Nullable;
import javax.inject.Inject;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "DK Next Room",
	description = "Shows which Dagannoth Kings room to pick next, alternating Standard and Slayer",
	tags = {"dagannoth", "kings", "dks", "slayer", "boss", "ladder", "waterbirth"}
)
public class DkNextRoomPlugin extends Plugin
{
	@Inject
	private OverlayManager overlayManager;

	@Inject
	private DkNextRoomOverlay overlay;

	// Cleared from the Swing thread on shutdown, otherwise used on the client thread.
	private volatile Room nextRoom;

	@Override
	protected void startUp()
	{
		nextRoom = null;
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		nextRoom = null;
	}

	/**
	 * Runs after default-priority subscribers so that clicks they consume can be ignored.
	 */
	@Subscribe(priority = -1)
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		if (event.isConsumed())
		{
			return;
		}

		Room selected = LadderMenu.selectedRoom(event.getMenuAction(), event.getMenuOption(), event.getMenuTarget());
		if (selected == null)
		{
			return;
		}

		switch (selected)
		{
			case STANDARD:
				nextRoom = Room.SLAYER;
				break;
			case SLAYER:
				nextRoom = Room.STANDARD;
				break;
			case PRIVATE:
				nextRoom = null;
				break;
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		switch (event.getGameState())
		{
			case HOPPING:
			case LOGIN_SCREEN:
			case LOGIN_SCREEN_AUTHENTICATOR:
				nextRoom = null;
				break;
			default:
				// LOADING fires while travelling between rooms, so the hint has to survive it.
				break;
		}
	}

	@Nullable
	Room getNextRoom()
	{
		return nextRoom;
	}
}
