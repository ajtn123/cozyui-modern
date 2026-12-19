// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui;

import dev.ajtn123.cozyui.svg.GuiSvg;
import dev.ajtn123.cozyui.svg.SvgResources;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

@Mod(value = "cozyui_modern", dist = Dist.CLIENT)
public final class CozyUIModern {
    public CozyUIModern(IEventBus bus) {
        bus.addListener((AddClientReloadListenersEvent event) ->
                event.addListener(Identifier.fromNamespaceAndPath("cozyui_modern", "svg"), new SvgResources()));
        bus.addListener((RegisterRenderPipelinesEvent event) -> GuiSvg.registerPipelines(event::registerPipeline));
    }
}
