package net.mindoth.shadowizardlib.network;

import net.mindoth.shadowizardlib.event.ThanksList;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

public class SyncEnabledListPacket {

    public Set<UUID> set = new HashSet<>();

    public SyncEnabledListPacket(Set<UUID> set) {
        this.set = set;
    }

    public SyncEnabledListPacket(PacketBuffer buffer) {
        int size = buffer.readInt();
        if ( size > 0 ) for ( int i = 0; i < size; i++ ) this.set.add(buffer.readUUID());
    }

    public void encode(PacketBuffer buffer) {
        if ( !this.set.isEmpty() ) {
            buffer.writeInt(this.set.size());
            for ( UUID id : this.set ) buffer.writeUUID(id);
        }
        else buffer.writeInt(0);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ThanksList.ENABLED = this.set;
        });
        context.get().setPacketHandled(true);
    }
}
