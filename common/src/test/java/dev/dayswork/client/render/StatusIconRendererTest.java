package dev.dayswork.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.dayswork.worker.WorkerStatus;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Which status icons a Pokémon shows, from its aspects. */
class StatusIconRendererTest {

    @Test
    void aHungryWorkerShowsHungry() {
        assertEquals(
                List.of(WorkerStatus.HUNGRY),
                StatusIconRenderer.statusesOf(Set.of("dayswork-hungry", "dayswork-working", "shiny")));
    }

    @Test
    void aTiredHungryWorkerShowsBothInOrder() {
        assertEquals(
                List.of(WorkerStatus.HUNGRY, WorkerStatus.TIRED),
                StatusIconRenderer.statusesOf(Set.of("dayswork-tired", "dayswork-hungry")));
    }

    @Test
    void anUnhappyOrStrikingWorkerShowsItAfterItsNeeds() {
        assertEquals(
                List.of(WorkerStatus.HUNGRY, WorkerStatus.UNHAPPY),
                StatusIconRenderer.statusesOf(Set.of("dayswork-unhappy", "dayswork-hungry")));
        assertEquals(
                List.of(WorkerStatus.TIRED, WorkerStatus.STRIKING),
                StatusIconRenderer.statusesOf(Set.of("dayswork-striking", "dayswork-tired")));
    }

    @Test
    void oneAsleepWithNoSleepAnimationShowsAsleep() {
        assertEquals(List.of(WorkerStatus.ASLEEP), StatusIconRenderer.statusesOf(Set.of("dayswork-asleep")));
    }

    @Test
    void aWorkerWithNowhereToDeliverShowsItAfterItsMood() {
        assertEquals(
                List.of(WorkerStatus.CANT_DELIVER), StatusIconRenderer.statusesOf(Set.of("dayswork-cant_deliver")));
        assertEquals(
                List.of(WorkerStatus.UNHAPPY, WorkerStatus.CANT_DELIVER),
                StatusIconRenderer.statusesOf(Set.of("dayswork-cant_deliver", "dayswork-unhappy")));
    }

    @Test
    void onlyWhatSlowsAWorkerPulses() {
        for (WorkerStatus status : WorkerStatus.values()) {
            assertEquals(status == WorkerStatus.HUNGRY || status == WorkerStatus.TIRED, status.slows(), status.name());
        }
    }

    @Test
    void otherAspectsShowNothing() {
        assertEquals(List.of(), StatusIconRenderer.statusesOf(Set.of("dayswork-working", "shiny")));
    }
}
