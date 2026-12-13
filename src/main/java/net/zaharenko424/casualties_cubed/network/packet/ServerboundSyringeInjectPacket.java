package net.zaharenko424.casualties_cubed.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.util.Util;

public record ServerboundSyringeInjectPacket(int targetId, Limb limb, InteractionHand usedHand, byte bagSlot, float multiplier) {

    public ServerboundSyringeInjectPacket(FriendlyByteBuf buf) {
        this(buf.readVarInt(), buf.readEnum(Limb.class), buf.readEnum(InteractionHand.class), buf.readByte(),
                Math.min(buf.readFloat(), Util.TICK_TO_SEC));//sanity check
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(targetId);
        buf.writeEnum(limb);
        buf.writeEnum(usedHand);
        buf.writeByte(bagSlot);
        buf.writeFloat(multiplier);
    }
}
