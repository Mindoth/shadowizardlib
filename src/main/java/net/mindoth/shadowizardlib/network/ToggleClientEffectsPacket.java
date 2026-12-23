package net.mindoth.shadowizardlib.network;

import net.mindoth.shadowizardlib.event.ThanksList;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class ToggleClientEffectsPacket {

    public ToggleClientEffectsPacket() {
    }

    public ToggleClientEffectsPacket(PacketBuffer buffer) {
    }

    public void encode(PacketBuffer buffer) {
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            PlayerEntity sender = context.get().getSender();
            UUID id = sender.getUUID();
            if ( ThanksList.SERVER_ENABLED.contains(id) ) ThanksList.SERVER_ENABLED.remove(id);
            else ThanksList.SERVER_ENABLED.add(id);
            ShadowNetwork.sendToAll(new SyncEnabledListPacket(ThanksList.SERVER_ENABLED));
        });
        context.get().setPacketHandled(true);
    }
}
