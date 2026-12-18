package net.zaharenko424.casualties_cubed.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.zaharenko424.casualties_cubed.limbs.Limb;

public record ServerboundAdjustDislocationPacket(int targetId, Limb limb, float diff) {

    public ServerboundAdjustDislocationPacket(FriendlyByteBuf buf) {
        this(buf.readVarInt(), buf.readEnum(Limb.class), buf.readFloat());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(targetId);
        buf.writeEnum(limb);
        buf.writeFloat(diff);
    }
}
