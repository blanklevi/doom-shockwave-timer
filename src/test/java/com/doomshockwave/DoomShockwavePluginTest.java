package com.doomshockwave;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class DoomShockwavePluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(DoomShockwavePlugin.class);
		RuneLite.main(args);
	}
}
