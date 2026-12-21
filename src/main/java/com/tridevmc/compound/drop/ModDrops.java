package com.tridevmc.compound.drop;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforgespi.language.ModFileScanData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Discovers and manages {@link IModDrop} implementations using NeoForge's annotation scan data.
 * Host mods create an instance, call {@link #load()} during construction, and forward their
 * setup phases to {@link #commonSetup()} and {@link #clientSetup()}.
 */
public class ModDrops {

    private static final Logger LOG = LogManager.getLogger("CompoundDrops");

    private final List<IModDrop> loadedDrops = new ArrayList<>();
    private boolean loaded;

    /**
     * Scans all mods for {@link RegisterDrop}-annotated drops and loads those whose
     * requirements are met. Calling this more than once is a no-op.
     */
    public void load() {
        if (this.loaded) {
            return;
        }
        this.loaded = true;
        boolean client = FMLEnvironment.getDist().isClient();
        Set<String> seen = new HashSet<>();
        for (ModFileScanData scanData : ModList.get().getAllScanData()) {
            for (ModFileScanData.AnnotationData annotation : scanData.getAnnotations()) {
                if (!RegisterDrop.class.getName().equals(annotation.annotationType().getClassName())) {
                    continue;
                }
                if (!seen.add(annotation.memberName())) {
                    continue;
                }
                Map<String, Object> data = annotation.annotationData();
                String requiredMod = data.get("requiredMod") instanceof String value ? value : "";
                boolean clientOnly = Boolean.TRUE.equals(data.get("clientOnly"));
                if (requiredMod.isEmpty() || !ModList.get().isLoaded(requiredMod)) {
                    continue;
                }
                if (clientOnly && !client) {
                    continue;
                }
                try {
                    Class<?> dropClass = Class.forName(annotation.memberName());
                    if (!IModDrop.class.isAssignableFrom(dropClass)) {
                        LOG.warn("Ignoring drop {}: does not implement IModDrop", dropClass.getName());
                        continue;
                    }
                    IModDrop drop = (IModDrop) dropClass.getDeclaredConstructor().newInstance();
                    drop.onLoad();
                    this.loadedDrops.add(drop);
                    LOG.info("Loaded mod drop {} for {}", dropClass.getSimpleName(), requiredMod);
                } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                    LOG.error("Failed to load mod drop {}", annotation.memberName(), e);
                }
            }
        }
    }

    /**
     * Invokes {@link IModDrop#onCommonSetup()} on every loaded drop.
     */
    public void commonSetup() {
        for (IModDrop drop : this.loadedDrops) {
            try {
                drop.onCommonSetup();
            } catch (RuntimeException | LinkageError e) {
                LOG.error("Mod drop failed during common setup: {}", drop.getClass().getName(), e);
            }
        }
    }

    /**
     * Invokes {@link IModDrop#onClientSetup()} on every loaded drop when running on a client.
     */
    public void clientSetup() {
        if (!FMLEnvironment.getDist().isClient()) {
            return;
        }
        for (IModDrop drop : this.loadedDrops) {
            try {
                drop.onClientSetup();
            } catch (RuntimeException | LinkageError e) {
                LOG.error("Mod drop failed during client setup: {}", drop.getClass().getName(), e);
            }
        }
    }

    /**
     * Gets the drops loaded by this instance.
     *
     * @return an immutable list of loaded drops.
     */
    public List<IModDrop> getLoadedDrops() {
        return List.copyOf(this.loadedDrops);
    }

}
