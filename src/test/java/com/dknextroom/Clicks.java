package com.dknextroom;

import java.lang.reflect.Proxy;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.MenuOptionClicked;

/**
 * Builds menu click events without a game client.
 */
final class Clicks
{
	static final String LADDER = "<col=ffff>Kings' ladder";

	private Clicks()
	{
	}

	static MenuOptionClicked ladder(String option)
	{
		return click(MenuAction.GAME_OBJECT_FIRST_OPTION, option, LADDER);
	}

	static MenuOptionClicked click(MenuAction action, String option, String target)
	{
		MenuEntry entry = (MenuEntry) Proxy.newProxyInstance(
			MenuEntry.class.getClassLoader(),
			new Class<?>[]{MenuEntry.class},
			(proxy, method, args) ->
			{
				switch (method.getName())
				{
					case "getType":
						return action;
					case "getOption":
						return option;
					case "getTarget":
						return target;
					default:
						throw new UnsupportedOperationException(method.getName());
				}
			});
		return new MenuOptionClicked(entry);
	}
}
