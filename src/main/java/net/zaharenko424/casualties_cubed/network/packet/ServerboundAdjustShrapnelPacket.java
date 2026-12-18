package net.zaharenko424.casualties_cubed.network.packet;

import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.minecraft.network.FriendlyByteBuf;

/**
 * @param amount either 1 or -1
 */
public record ServerboundAdjustShrapnelPacket(int targetId, Limb limb, byte amount) {

    public ServerboundAdjustShrapnelPacket(FriendlyByteBuf buf){
        this(buf.readVarInt(), buf.readEnum(Limb.class), buf.readByte());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.targetId);
        buf.writeEnum(this.limb);
        buf.writeByte(this.amount);
    }
}
