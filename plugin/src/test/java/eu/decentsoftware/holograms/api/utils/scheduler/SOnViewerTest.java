package eu.decentsoftware.holograms.api.utils.scheduler;

import eu.decentsoftware.holograms.platform.api.player.PlatformPlayer;
import eu.decentsoftware.holograms.platform.api.player.PlatformPlayerService;
import eu.decentsoftware.holograms.platform.api.scheduler.PlatformScheduler;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SOnViewerTest {

    @Test
    void runsInlineOnPlatformsWithoutRegions() {
        PlatformScheduler scheduler = mock(PlatformScheduler.class);
        when(scheduler.isRegionThreaded()).thenReturn(false);
        bind(scheduler);

        AtomicBoolean ran = new AtomicBoolean(false);
        S.onViewer(mock(Player.class), () -> ran.set(true));

        assertTrue(ran.get(), "Paper/Spigot must run the task on the calling thread");
        verify(scheduler, never()).runForPlayer(any(), any());
    }

    @Test
    void handsTheTaskToThePlayersRegionOnFolia() {
        PlatformScheduler scheduler = mock(PlatformScheduler.class);
        when(scheduler.isRegionThreaded()).thenReturn(true);
        Player player = mock(Player.class);
        PlatformPlayer platformPlayer = mock(PlatformPlayer.class);
        PlatformPlayerService playerService = mock(PlatformPlayerService.class);
        when(playerService.getPlayer(player)).thenReturn(platformPlayer);
        S.initialize(scheduler, playerService);

        AtomicBoolean ran = new AtomicBoolean(false);
        S.onViewer(player, () -> ran.set(true));

        assertFalse(ran.get(), "Folia must not run the task on the caller's thread");
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).runForPlayer(Mockito.eq(platformPlayer), captor.capture());
        captor.getValue().run();
        assertTrue(ran.get());
    }

    private static void bind(PlatformScheduler scheduler) {
        S.initialize(scheduler, mock(PlatformPlayerService.class));
    }
}
