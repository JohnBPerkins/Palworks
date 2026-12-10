package dev.dayswork.stress.neoforge;

import dev.dayswork.gametest.TestRegistration;
import dev.dayswork.stress.StressGameTests;
import java.util.List;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Registers the stress test on NeoForge (see TestRegistration and neoforge/build.gradle). */
@Mod("dayswork_stress")
public class DaysWorkStressNeoForge {

    public DaysWorkStressNeoForge(IEventBus modBus) {
        modBus.addListener(
                RegisterGameTestsEvent.class,
                event -> TestRegistration.register(
                        List.of(StressGameTests.class), System.getProperty("neoforge.enabledGameTestNamespaces")));
        TestRegistration.reportTo(System.getProperty("dayswork.gametest.report"));
    }
}
