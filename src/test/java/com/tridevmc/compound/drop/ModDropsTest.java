package com.tridevmc.compound.drop;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforgespi.language.ModFileScanData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.objectweb.asm.Type;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class ModDropsTest {

    private static final List<String> EVENTS = new ArrayList<>();

    @BeforeEach
    void resetEvents() {
        EVENTS.clear();
    }

    @Test
    void loadsPresentDropsOnceAndRunsLifecycleHooksOnClient() {
        ModFileScanData scanData = scanData(
                annotation(ClientDrop.class.getName(), "present", true),
                annotation(ClientDrop.class.getName(), "present", true),
                annotation(CommonDrop.class.getName(), "present", false),
                annotation(MissingModDrop.class.getName(), "missing", false)
        );
        ModList modList = mock(ModList.class);
        when(modList.isLoaded("present")).thenReturn(true);
        when(modList.isLoaded("missing")).thenReturn(false);
        when(modList.getAllScanData()).thenReturn(List.of(scanData));

        try (MockedStatic<ModList> modListStatic = mockStatic(ModList.class);
             MockedStatic<FMLEnvironment> environment = mockStatic(FMLEnvironment.class)) {
            modListStatic.when(ModList::get).thenReturn(modList);
            environment.when(FMLEnvironment::getDist).thenReturn(Dist.CLIENT);

            ModDrops drops = new ModDrops();
            drops.load();
            drops.load();

            assertEquals(2, drops.getLoadedDrops().size());
            assertTrue(drops.getLoadedDrops().stream().anyMatch(ClientDrop.class::isInstance));
            assertTrue(drops.getLoadedDrops().stream().anyMatch(CommonDrop.class::isInstance));

            drops.commonSetup();
            drops.clientSetup();
        }

        assertEquals(6, EVENTS.size());
        assertLifecycleOrder("load:client", "common:client", "client:client");
        assertLifecycleOrder("load:common", "common:common", "client:common");
    }

    private static void assertLifecycleOrder(String load, String common, String client) {
        assertTrue(EVENTS.indexOf(load) < EVENTS.indexOf(common));
        assertTrue(EVENTS.indexOf(common) < EVENTS.indexOf(client));
    }

    @Test
    void skipsClientOnlyDropsOnDedicatedServer() {
        ModFileScanData scanData = scanData(
                annotation(ClientDrop.class.getName(), "present", true),
                annotation(CommonDrop.class.getName(), "present", false)
        );
        ModList modList = mock(ModList.class);
        when(modList.isLoaded("present")).thenReturn(true);
        when(modList.getAllScanData()).thenReturn(List.of(scanData));

        try (MockedStatic<ModList> modListStatic = mockStatic(ModList.class);
             MockedStatic<FMLEnvironment> environment = mockStatic(FMLEnvironment.class)) {
            modListStatic.when(ModList::get).thenReturn(modList);
            environment.when(FMLEnvironment::getDist).thenReturn(Dist.DEDICATED_SERVER);

            ModDrops drops = new ModDrops();
            drops.load();
            drops.clientSetup();

            assertEquals(1, drops.getLoadedDrops().size());
            assertTrue(drops.getLoadedDrops().getFirst() instanceof CommonDrop);
        }

        assertEquals(List.of("load:common"), EVENTS);
    }

    @Test
    void ignoresNonDropClassesAndStillLoadsValidDrops() {
        ModFileScanData scanData = scanData(
                annotation(String.class.getName(), "present", false),
                annotation(CommonDrop.class.getName(), "present", false)
        );
        ModList modList = mock(ModList.class);
        when(modList.isLoaded("present")).thenReturn(true);
        when(modList.getAllScanData()).thenReturn(List.of(scanData));

        try (MockedStatic<ModList> modListStatic = mockStatic(ModList.class);
             MockedStatic<FMLEnvironment> environment = mockStatic(FMLEnvironment.class)) {
            modListStatic.when(ModList::get).thenReturn(modList);
            environment.when(FMLEnvironment::getDist).thenReturn(Dist.CLIENT);

            ModDrops drops = new ModDrops();
            drops.load();

            assertEquals(1, drops.getLoadedDrops().size());
            assertTrue(drops.getLoadedDrops().getFirst() instanceof CommonDrop);
        }
    }

    private static ModFileScanData scanData(ModFileScanData.AnnotationData... annotations) {
        ModFileScanData scanData = mock(ModFileScanData.class);
        when(scanData.getAnnotations()).thenReturn(Set.of(annotations));
        return scanData;
    }

    private static ModFileScanData.AnnotationData annotation(String className, String requiredMod, boolean clientOnly) {
        ModFileScanData.AnnotationData annotation = mock(ModFileScanData.AnnotationData.class);
        when(annotation.annotationType()).thenReturn(Type.getObjectType(RegisterDrop.class.getName().replace('.', '/')));
        when(annotation.memberName()).thenReturn(className);
        when(annotation.annotationData()).thenReturn(Map.of("requiredMod", requiredMod, "clientOnly", clientOnly));
        return annotation;
    }

    @RegisterDrop(requiredMod = "present", clientOnly = true)
    public static final class ClientDrop implements IModDrop {
        public ClientDrop() {
        }

        @Override
        public void onLoad() {
            EVENTS.add("load:client");
        }

        @Override
        public void onCommonSetup() {
            EVENTS.add("common:client");
        }

        @Override
        public void onClientSetup() {
            EVENTS.add("client:client");
        }
    }

    @RegisterDrop(requiredMod = "present")
    public static final class CommonDrop implements IModDrop {
        public CommonDrop() {
        }

        @Override
        public void onLoad() {
            EVENTS.add("load:common");
        }

        @Override
        public void onCommonSetup() {
            EVENTS.add("common:common");
        }

        @Override
        public void onClientSetup() {
            EVENTS.add("client:common");
        }
    }

    @RegisterDrop(requiredMod = "missing")
    public static final class MissingModDrop implements IModDrop {
        public MissingModDrop() {
            throw new AssertionError("Missing-mod drop should not be instantiated");
        }
    }

}
