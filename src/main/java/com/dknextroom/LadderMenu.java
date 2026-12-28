package com.dknextroom;

import java.util.Locale;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.runelite.api.MenuAction;
import net.runelite.client.util.Text;

/**
 * Works out which room, if any, a menu click on the Kings' ladder selects.
 */
final class LadderMenu
{
	private static final String LADDER_NAME = "kings ladder";
	private static final Pattern APOSTROPHES = Pattern.compile("['`\u00B4\u02BC\u2018\u2019\u2032]");
	private static final Pattern SEPARATORS = Pattern.compile("[^\\p{L}\\p{N}]+");

	private LadderMenu()
	{
	}

	@Nullable
	static Room selectedRoom(MenuAction action, String option, String target)
	{
		// Skip normalization on unrelated object clicks, including tagged menu targets.
		if (!isObjectOption(action) || target == null
			|| (target.indexOf('k') < 0 && target.indexOf('K') < 0)
			|| !LADDER_NAME.equals(normalize(target)))
		{
			return null;
		}

		Room selected = null;
		for (String word : normalize(option).split(" "))
		{
			switch (word)
			{
				case "climb":
				case "down":
				case "enter":
					continue;
				case "standard":
					selected = Room.STANDARD;
					break;
				case "slayer":
					selected = Room.SLAYER;
					break;
				case "private":
					selected = Room.PRIVATE;
					break;
				default:
					// Peek, Climb-up and anything else that isn't a way into a room.
					return null;
			}
		}
		return selected;
	}

	private static boolean isObjectOption(MenuAction action)
	{
		if (action == null)
		{
			return false;
		}

		switch (action)
		{
			case GAME_OBJECT_FIRST_OPTION:
			case GAME_OBJECT_SECOND_OPTION:
			case GAME_OBJECT_THIRD_OPTION:
			case GAME_OBJECT_FOURTH_OPTION:
			case GAME_OBJECT_FIFTH_OPTION:
				return true;
			default:
				return false;
		}
	}

	/**
	 * Drops colour tags and apostrophes, and reduces other punctuation to single spaces.
	 */
	private static String normalize(String text)
	{
		if (text == null)
		{
			return "";
		}

		String plain = APOSTROPHES.matcher(Text.removeTags(text)).replaceAll("");
		return SEPARATORS.matcher(plain).replaceAll(" ").trim().toLowerCase(Locale.ROOT);
	}
}
