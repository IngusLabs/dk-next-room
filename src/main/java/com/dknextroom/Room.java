package com.dknextroom;

enum Room
{
	STANDARD("Standard"),
	SLAYER("Slayer"),
	PRIVATE("Private");

	private final String label;

	Room(String label)
	{
		this.label = label;
	}

	String getLabel()
	{
		return label;
	}
}
