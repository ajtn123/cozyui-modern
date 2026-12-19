// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.fml.ModList;

public final class SvgResources extends SimplePreparableReloadListener<SvgResources.Preparation> {
    private static final String NAMESPACE = "cozyui_modern";
    private static final String ROOT = "svg";
    private static volatile Map<Identifier, Entry> assets = Map.of();

    record Preparation(Map<Identifier, Entry> assets, SvgAtlas.Raster minimapFrame) {}

    public sealed interface Entry permits Ready, Problem {}
    public record Ready(SvgPicture picture) implements Entry {}

    public enum Problem implements Entry {
        MISSING("missing"), INVALID("invalid"), UNPREPARABLE("unpreparable");

        private final String translationKey;

        Problem(String suffix) { translationKey = "cozyui_modern.svg.error." + suffix; }

        public Component label(Identifier id) {
            String path = id.getPath();
            String name = path.startsWith(ROOT + "/") ? path.substring(ROOT.length() + 1) : id.toString();
            return Component.translatable(translationKey, name);
        }
    }

    /** Builds an ID from an authoring path such as {@code gui/container/chest/three_rows}. */
    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(NAMESPACE, ROOT + "/" + path + ".svg"); }

    /** Lookup again after reload; the top resource is authoritative even if invalid. */
    public static Entry lookup(Identifier id) { return assets.getOrDefault(id, Problem.MISSING); }

    @Override
    protected Preparation prepare(ResourceManager manager, ProfilerFiller profiler) {
        var loaded = new HashMap<Identifier, Entry>();
        long animationStart = System.nanoTime();
        manager.listResources(ROOT, id -> id.getNamespace().equals(NAMESPACE) && id.getPath().endsWith(".svg")
                        && !MinimapFrameArt.SOURCE.equals(id))
                .forEach((id, resource) -> {
                    try (var input = resource.open()) {
                        loaded.put(id, new Ready(new SvgPicture(SvgParser.parse(input, false), animationStart)));
                    } catch (Exception ex) {
                        loaded.put(id, Problem.INVALID);
                        LogUtils.getLogger().warn("Invalid CozyUI Modern SVG {} from {}: {}", id, resource.sourcePackId(), ex.getMessage());
                    }
                });
        var frame = ModList.get().isLoaded("xaerominimap")
                ? manager.getResource(MinimapFrameArt.SOURCE).map(MinimapFrameArt::prepare).orElse(null) : null;
        return new Preparation(Map.copyOf(loaded), frame);
    }

    @Override
    protected void apply(Preparation preparation, ResourceManager manager, ProfilerFiller profiler) {
        assets = preparation.assets();
        MinimapFrameArt.apply(preparation.minimapFrame());
        UiArt.warm();
        LogUtils.getLogger().debug("Reloaded {} CozyUI Modern SVG entries", assets.size());
    }
}
