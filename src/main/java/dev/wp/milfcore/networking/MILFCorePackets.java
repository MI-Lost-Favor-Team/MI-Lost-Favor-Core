package dev.wp.milfcore.networking;

import dev.wp.milfcore.networking.payloads.ArtifactFeedPayload;
import dev.wp.milfcore.networking.payloads.LecternCraftPayload;
import dev.wp.milfcore.networking.payloads.PouchUsePayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class MILFCorePackets {

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(LecternCraftPayload.TYPE, LecternCraftPayload.CODEC, LecternCraftPayload.getPayloadHandler());
        registrar.playToServer(PouchUsePayload.TYPE, PouchUsePayload.CODEC, PouchUsePayload.getPayloadHandler());
        registrar.playToServer(ArtifactFeedPayload.TYPE, ArtifactFeedPayload.CODEC, ArtifactFeedPayload.getPayloadHandler());
    }

}
