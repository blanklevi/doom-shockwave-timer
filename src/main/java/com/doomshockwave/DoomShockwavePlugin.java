package com.doomshockwave;

import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.NpcDespawned;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
	name = "Doom Shockwave Timer",
	description = "Displays a 20-tick countdown when volatile earth spawns during the Doom of Mokhaiotl fight",
	tags = {"doom", "mokhaiotl", "shockwave", "timer", "delve", "boss", "pvm"}
)
public class DoomShockwavePlugin extends Plugin
{
	static final int VOLATILE_EARTH_NPC_ID = 14714;
	static final int SHOCKWAVE_TICKS = 20;

	@Inject
	private Client client;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private DoomShockwaveOverlay overlay;

	@Getter
	private int ticksRemaining = -1;

	@Getter
	private boolean timerActive = false;

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
		resetTimer();
		log.info("Doom Shockwave Timer started");
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		resetTimer();
		log.info("Doom Shockwave Timer stopped");
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		NPC npc = event.getNpc();
		if (npc.getId() == VOLATILE_EARTH_NPC_ID && !timerActive)
		{
			ticksRemaining = SHOCKWAVE_TICKS;
			timerActive = true;
			log.info("Volatile earth detected! Shockwave in {} ticks", SHOCKWAVE_TICKS);
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (timerActive)
		{
			ticksRemaining--;

			if (ticksRemaining <= 0)
			{
				resetTimer();
			}
		}
	}

	private void resetTimer()
	{
		ticksRemaining = -1;
		timerActive = false;
	}
}
