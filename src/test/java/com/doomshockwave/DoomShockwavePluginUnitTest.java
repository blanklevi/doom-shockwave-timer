package com.doomshockwave;

import net.runelite.api.NPC;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.NpcSpawned;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DoomShockwavePluginUnitTest
{
	private DoomShockwavePlugin plugin;

	@Before
	public void setUp()
	{
		plugin = new DoomShockwavePlugin();
	}

	private NpcSpawned createNpcSpawnedEvent(int npcId)
	{
		NPC npc = Mockito.mock(NPC.class);
		Mockito.when(npc.getId()).thenReturn(npcId);
		return new NpcSpawned(npc);
	}

	@Test
	public void testInitialState()
	{
		assertFalse(plugin.isTimerActive());
		assertEquals(-1, plugin.getTicksRemaining());
	}

	@Test
	public void testVolatileEarthSpawnStartsTimer()
	{
		plugin.onNpcSpawned(createNpcSpawnedEvent(DoomShockwavePlugin.VOLATILE_EARTH_NPC_ID));

		assertTrue(plugin.isTimerActive());
		assertEquals(DoomShockwavePlugin.SHOCKWAVE_TICKS, plugin.getTicksRemaining());
	}

	@Test
	public void testNonVolatileEarthSpawnIgnored()
	{
		plugin.onNpcSpawned(createNpcSpawnedEvent(9999));

		assertFalse(plugin.isTimerActive());
		assertEquals(-1, plugin.getTicksRemaining());
	}

	@Test
	public void testTimerDecrementsOnGameTick()
	{
		plugin.onNpcSpawned(createNpcSpawnedEvent(DoomShockwavePlugin.VOLATILE_EARTH_NPC_ID));

		GameTick tick = new GameTick();
		plugin.onGameTick(tick);

		assertTrue(plugin.isTimerActive());
		assertEquals(DoomShockwavePlugin.SHOCKWAVE_TICKS - 1, plugin.getTicksRemaining());
	}

	@Test
	public void testTimerResetsAtZero()
	{
		plugin.onNpcSpawned(createNpcSpawnedEvent(DoomShockwavePlugin.VOLATILE_EARTH_NPC_ID));

		GameTick tick = new GameTick();
		for (int i = 0; i < DoomShockwavePlugin.SHOCKWAVE_TICKS; i++)
		{
			plugin.onGameTick(tick);
		}

		assertFalse(plugin.isTimerActive());
		assertEquals(-1, plugin.getTicksRemaining());
	}

	@Test
	public void testTimerCountsDownCorrectly()
	{
		plugin.onNpcSpawned(createNpcSpawnedEvent(DoomShockwavePlugin.VOLATILE_EARTH_NPC_ID));

		GameTick tick = new GameTick();
		for (int i = 1; i <= DoomShockwavePlugin.SHOCKWAVE_TICKS; i++)
		{
			plugin.onGameTick(tick);
			int expected = DoomShockwavePlugin.SHOCKWAVE_TICKS - i;
			if (expected <= 0)
			{
				assertFalse("Timer should be inactive at tick " + i, plugin.isTimerActive());
			}
			else
			{
				assertEquals("Wrong ticks remaining at tick " + i, expected, plugin.getTicksRemaining());
			}
		}
	}

	@Test
	public void testDuplicateSpawnDoesNotRestartTimer()
	{
		plugin.onNpcSpawned(createNpcSpawnedEvent(DoomShockwavePlugin.VOLATILE_EARTH_NPC_ID));

		GameTick tick = new GameTick();
		for (int i = 0; i < 5; i++)
		{
			plugin.onGameTick(tick);
		}
		assertEquals(15, plugin.getTicksRemaining());

		// Second spawn while timer is active should be ignored
		plugin.onNpcSpawned(createNpcSpawnedEvent(DoomShockwavePlugin.VOLATILE_EARTH_NPC_ID));
		assertEquals(15, plugin.getTicksRemaining());
	}

	@Test
	public void testNewSpawnAfterTimerExpires()
	{
		plugin.onNpcSpawned(createNpcSpawnedEvent(DoomShockwavePlugin.VOLATILE_EARTH_NPC_ID));

		GameTick tick = new GameTick();
		for (int i = 0; i < DoomShockwavePlugin.SHOCKWAVE_TICKS; i++)
		{
			plugin.onGameTick(tick);
		}
		assertFalse(plugin.isTimerActive());

		// New spawn after timer expired should start a fresh timer
		plugin.onNpcSpawned(createNpcSpawnedEvent(DoomShockwavePlugin.VOLATILE_EARTH_NPC_ID));
		assertTrue(plugin.isTimerActive());
		assertEquals(DoomShockwavePlugin.SHOCKWAVE_TICKS, plugin.getTicksRemaining());
	}

	@Test
	public void testGameTickWithNoActiveTimer()
	{
		GameTick tick = new GameTick();
		plugin.onGameTick(tick);

		// Should remain inactive, no changes
		assertFalse(plugin.isTimerActive());
		assertEquals(-1, plugin.getTicksRemaining());
	}
}
