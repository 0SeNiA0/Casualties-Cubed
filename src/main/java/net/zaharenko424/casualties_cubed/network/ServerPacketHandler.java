package net.zaharenko424.casualties_cubed.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.network.NetworkEvent;
import net.zaharenko424.casualties_cubed.CasualtiesCubedTags;
import net.zaharenko424.casualties_cubed.config.ServerConfig;
import net.zaharenko424.casualties_cubed.fluid_system.MultiFluidHandler;
import net.zaharenko424.casualties_cubed.item.api.AbstractBandage;
import net.zaharenko424.casualties_cubed.item.api.IAllowInMedicBags;
import net.zaharenko424.casualties_cubed.item.api.IBag;
import net.zaharenko424.casualties_cubed.item.api.ISimpleMedicalUsable;
import net.zaharenko424.casualties_cubed.item.multi_tank.MultiTankFluidItem;
import net.zaharenko424.casualties_cubed.item.multi_tank.SyringeItem;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.limbs.LimbStatistics;
import net.zaharenko424.casualties_cubed.limbs.PlayerHealthData;
import net.zaharenko424.casualties_cubed.network.packet.*;
import net.zaharenko424.casualties_cubed.util.Util;

import java.util.List;
import java.util.function.Supplier;

//TODO add med session? (keep track of players interacting with other players. potential refuse med interaction keybind)
//TODO ensure that sender actually has the item that they say they are using
public class ServerPacketHandler {

    public static final float TOO_FAR = 3 * 3;

    public static void handleRagdoll(ServerboundRagdollPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            PlayerHealthData.of(sender).ifPresent(data -> data.forceRagdoll(sender, packet.ragdoll()));
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleSleep(ServerboundSleepPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            PlayerHealthData.of(sender).ifPresent(data -> data.sleep(sender));
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleAdjustShrapnel(ServerboundAdjustShrapnelPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            Entity entity = sender.level().getEntity(packet.targetId());
            if (!(entity instanceof Player target) || sender.distanceToSqr(entity) > TOO_FAR) return;

            PlayerHealthData targetData = PlayerHealthData.nonNullOf(target);
            if (targetData.isAmputated(packet.limb())) return;// Cant treat missing limb

            targetData.getLimb(packet.limb()).addShrapnel(Mth.clamp(packet.amount(), -1, 1));
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleShrapnelFail(ServerboundShrapnelFailPacket packet, Supplier<NetworkEvent.Context> ctx){
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            Entity entity = sender.level().getEntity(packet.targetId());
            if (!(entity instanceof Player target) || sender.distanceToSqr(entity) > TOO_FAR) return;

            PlayerHealthData targetData = PlayerHealthData.nonNullOf(target);
            if (targetData.isAmputated(packet.limb())) return;// Cant treat missing limb

            LimbStatistics stats = targetData.getLimb(packet.limb());
            if (stats.shrapnel() == 0) return;

            RandomSource random = sender.getRandom();

            stats.addSkinHealth(-(random.nextFloat() * 2 + 4));
            stats.addBleedRate(Util.CU_BLEED_POINT_L_PER_S * (random.nextFloat() * 0.6f + 0.4f));
            target.playSound(SoundEvents.GENERIC_HURT);
            stats.addPain(random.nextFloat() * 7 + 9);

            if (packet.limb() == Limb.HEAD) {
                targetData.brainHealth(targetData.brainHealth() - random.nextFloat());
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleHitDislocatedBone(ServerboundHitDislocatedBonePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            Entity entity = sender.level().getEntity(packet.targetId());
            if (!(entity instanceof Player target) || sender.distanceToSqr(entity) > TOO_FAR) return;

            PlayerHealthData data = PlayerHealthData.nonNullOf(sender);
            if (data.isAmputated(Limb.UPPER_RIGHT_ARM) && data.isAmputated(Limb.UPPER_LEFT_ARM)) return;// Cant interact without arms

            PlayerHealthData.of(target).ifPresent(targetData -> {
                LimbStatistics stats = targetData.getLimb(packet.limb());
                if (stats.isAmputated() || stats.dislocationTimer() == 0) return;

                RandomSource random = sender.getRandom();
                stats.addPain(random.nextFloat() * 9 + 15);
                if (random.nextFloat() > 0.995) {
                    stats.breakBone(sender, target);
                }
            });
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleAdjustDislocation(ServerboundAdjustDislocationPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            Entity entity = sender.level().getEntity(packet.targetId());
            if (!(entity instanceof Player target) || sender.distanceToSqr(entity) > TOO_FAR) return;

            PlayerHealthData data = PlayerHealthData.nonNullOf(sender);
            if (data.isAmputated(Limb.UPPER_RIGHT_ARM) && data.isAmputated(Limb.UPPER_LEFT_ARM)) return;// Cant interact without arms

            PlayerHealthData.of(target).ifPresent(targetData -> {
                LimbStatistics stats = targetData.getLimb(packet.limb());
                if (stats.isAmputated() || stats.dislocationTimer() == 0) return;

                stats.addDislocationTimer(packet.diff());
                if (stats.dislocationTimer() < 3) stats.dislocationTimer(0);
            });
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleSyringeInject(ServerboundSyringeInjectPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null || packet.multiplier() == 0) return;

            Entity entity = sender.level().getEntity(packet.targetId());
            if (!(entity instanceof ServerPlayer target) || sender.distanceToSqr(entity) > TOO_FAR) return;

            PlayerHealthData data = PlayerHealthData.nonNullOf(sender);
            if (data.isAmputated(Limb.getFromHand(packet.usedHand(), sender))) return;// Cant use amputated limb

            PlayerHealthData targetData = sender == target ? data : PlayerHealthData.nonNullOf(target);
            if (targetData.isAmputated(packet.limb())) return;// Cant treat missing limb

            ItemStack stack = sender.getItemInHand(packet.usedHand());
            Item item = stack.getItem();
            if (item instanceof IBag bag) {
                if (!ServerConfig.ALLOW_BAG_IN_HEALTH_SCREEN.get()) return;

                int bagSlot = packet.bagSlot();
                if (bagSlot == -1 || bag.size() <= bagSlot) return;// Bag was not expected / not usable OR too small

                ItemStack stackInBag = bag.getItem(stack, bagSlot);
                item = stackInBag.getItem();

                if (!(item instanceof SyringeItem syringe)) return;// Not syringe?

                syringe.inject(sender, target, packet.limb(), packet.multiplier(), stack);
                bag.setItem(stack, bagSlot, stackInBag);
            }

            if (stack.getItem() instanceof SyringeItem syringe) {// Not syringe?
                syringe.inject(sender, target, packet.limb(), packet.multiplier(), stack);
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleSyringeFail(ServerboundSyringeFailPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            Entity entity = sender.level().getEntity(packet.targetId());
            if (!(entity instanceof Player target) || sender.distanceToSqr(entity) > TOO_FAR) return;

            PlayerHealthData data = PlayerHealthData.nonNullOf(sender);
            if (data.isAmputated(Limb.getFromHand(packet.usedHand(), sender))) return;// Cant use syringe without a hand

            if (!(sender.getItemInHand(packet.usedHand()).getItem() instanceof SyringeItem)) return;

            PlayerHealthData.of(target).ifPresent(targetData -> {
                RandomSource random = sender.getRandom();
                LimbStatistics stats = targetData.getLimb(packet.limb());

                stats.addPain(((random.nextFloat() + 0.5f) * 20));
                stats.addShrapnel(1);
            });
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleUseBandage(ServerboundUseBandagePacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) return;

            Entity entity = sender.level().getEntity(packet.targetId());
            if (!(entity instanceof ServerPlayer target) || sender.distanceToSqr(entity) > ServerPacketHandler.TOO_FAR) return;

            PlayerHealthData data = PlayerHealthData.nonNullOf(sender);
            if (data.isAmputated(Limb.getFromHand(packet.usedHand(), sender))) return;// Cant use amputated limb

            PlayerHealthData targetData = sender == target ? data : PlayerHealthData.nonNullOf(target);
            if (targetData.isAmputated(packet.limb())) return;// Cant treat missing limb

            ItemStack stack = sender.getItemInHand(packet.usedHand());
            Item item = stack.getItem();
            if (item instanceof IBag bag) {
                if (!ServerConfig.ALLOW_BAG_IN_HEALTH_SCREEN.get()) return;

                int bagSlot = packet.bagSlot();
                if (bagSlot == -1 || bag.size() <= bagSlot) return;// Bag was not expected / not usable OR too small

                ItemStack stackInBag = bag.getItem(stack, bagSlot);
                item = stackInBag.getItem();

                if (!(item instanceof AbstractBandage bandage)) return;

                bandage.use(sender, target, packet.limb(), stackInBag);
                bag.setItem(stack, bagSlot, stackInBag);
                return;
            }

            if (item instanceof AbstractBandage bandage) {
                bandage.use(sender, target, packet.limb(), stack);
            }
        });
        context.setPacketHandled(true);
    }

    public static void handleUseMedItem(ServerboundUseMedItemPacket packet, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) return;

            Entity entity = sender.level().getEntity(packet.targetId());
            if (!(entity instanceof ServerPlayer target) || sender.distanceToSqr(entity) > ServerPacketHandler.TOO_FAR) return;

            PlayerHealthData data = PlayerHealthData.nonNullOf(sender);
            if (data.isAmputated(Limb.getFromHand(packet.usedHand(), sender))) return;// Cant use amputated limb

            PlayerHealthData targetData = sender == target ? data : PlayerHealthData.nonNullOf(target);
            if (targetData.isAmputated(packet.limb())) return;// Cant treat missing limb

            ItemStack stack = sender.getItemInHand(packet.usedHand());
            Item item = stack.getItem();
            if (item instanceof IBag bag) {
                if (!ServerConfig.ALLOW_BAG_IN_HEALTH_SCREEN.get()) return;

                int bagSlot = packet.bagSlot();
                if (bagSlot == -1 || bag.size() <= bagSlot) return;// Bag was not expected / not usable OR too small

                ItemStack stackInBag = bag.getItem(stack, bagSlot);
                item = stackInBag.getItem();

                if (stack.is(CasualtiesCubedTags.Item.CAUTERIZE)) {
                    cauterize(sender, target, packet.limb());
                    return;
                }

                if (!(item instanceof ISimpleMedicalUsable usable)) return;

                usable.onMedicalUse(sender, target, packet.limb(), stackInBag);
                bag.setItem(stack, bagSlot, stackInBag);
                return;
            }

            if (stack.is(CasualtiesCubedTags.Item.CAUTERIZE)) {
                cauterize(sender, target, packet.limb());
                return;
            }

            if (item instanceof ISimpleMedicalUsable usable) {
                usable.onMedicalUse(sender, target, packet.limb(), stack);
            }
        });
        context.setPacketHandled(true);
    }

    private static void cauterize(ServerPlayer sender, ServerPlayer target, Limb limb) {
        PlayerHealthData.of(target).ifPresent(targetData -> {
            LimbStatistics stats = targetData.getLimb(limb);
            RandomSource random = sender.getRandom();

            stats.addPain((random.nextFloat() + 1) * 80);
            stats.bleedRate(stats.bleedRate() * 0.4f);
            stats.addMuscleHealth(- (random.nextFloat() + 1) * 15);
            stats.addSkinHealth(- (random.nextFloat() + 1) * 25);
            stats.addBurn(5 + random.nextFloat() * 5);
        });
    }

    public static void handleMedicalAction(ServerboundMedicalActionPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            Entity entity = sender.level().getEntity(packet.targetId());
            if (!(entity instanceof Player target) || sender.distanceToSqr(entity) > TOO_FAR) return;

            PlayerHealthData data = PlayerHealthData.nonNullOf(sender);
            if (data.isAmputated(Limb.UPPER_RIGHT_ARM) && data.isAmputated(Limb.UPPER_LEFT_ARM)) return;// Cant interact without arms

            PlayerHealthData.of(target).ifPresent(targetData ->
                    targetData.medicalAction(packet.action(), packet.limb(), sender));
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleCPR(ServerboundCPRPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            Entity entity = sender.level().getEntity(packet.targetId());
            if (!(entity instanceof Player target) || sender.distanceToSqr(entity) > TOO_FAR) return;

            PlayerHealthData data = PlayerHealthData.nonNullOf(sender);
            if (data.isAmputated(Limb.UPPER_RIGHT_ARM) && data.isAmputated(Limb.UPPER_LEFT_ARM)) return;// Cant interact without arms

            PlayerHealthData.of(target).ifPresent(targetData -> {
                RandomSource random = sender.getRandom();
                LimbStatistics chest = targetData.getLimb(Limb.THORAX);

                switch (packet.success()) {
                    case LOW -> {
                        if (chest.muscleHealth() <= 5)
                            targetData.bloodOxygen(Math.max(targetData.bloodOxygen(), ((random.nextFloat()) / 2 + 0.5f) * 3));
                        else
                            targetData.bloodOxygen(Math.max(targetData.bloodOxygen(), ((random.nextFloat()) / 2 + 0.5f) * 6));

                        chest.addPain((random.nextFloat() + 0.5f) * 30);
                        if (random.nextInt(8) == 0) {
                            chest.addBoneHealTimer(10);
                        }
                        if (random.nextInt(2) == 0) {
                            chest.addMuscleHealth(- (random.nextFloat() + 0.5f) * 8);
                        }
                    }
                    case MEDIUM -> {
                        if (chest.muscleHealth() <= 5)
                            targetData.bloodOxygen(Math.max(targetData.bloodOxygen(), ((random.nextFloat()) / 2 + 0.5f) * 4));
                        else
                            targetData.bloodOxygen(Math.max(targetData.bloodOxygen(), ((random.nextFloat()) / 2 + 0.5f) * 8));

                        chest.addPain((random.nextFloat() + 0.5f) * 20);
                        if (random.nextInt(6) == 0) {
                            chest.addBoneHealTimer(10);
                        }
                        if (random.nextInt(4) == 0) {
                            chest.addMuscleHealth(- (random.nextFloat() + 0.5f) * 5);
                        }
                    }
                    case HIGH -> {
                        if (chest.muscleHealth() <= 5)
                            targetData.bloodOxygen(Math.max(targetData.bloodOxygen(), ((random.nextFloat()) / 2 + 0.5f) * 6));
                        else
                            targetData.bloodOxygen(Math.max(targetData.bloodOxygen(), ((random.nextFloat()) / 2 + 0.5f) * 12));

                        chest.addPain((random.nextFloat() + 0.5f) * 10);
                        if (random.nextInt(4) == 0) {
                            chest.addBoneHealTimer(10);
                        }
                        if (random.nextInt(8) == 0) {
                            chest.addMuscleHealth(- (random.nextFloat() + 0.5f) * 1);
                        }
                    }
                }
                targetData.consciousness(targetData.consciousness() - 5);
            });
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleGiveUp(ServerboundGiveUpPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            PlayerHealthData.of(sender).ifPresent(data -> {
                if (data.consciousness() <= 10) data.kill(sender, true);
            });
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleGuiSyncToggle(ServerboundGuiSyncTogglePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            Entity entity = sender.level().getEntity(packet.targetId());
            if (!(entity instanceof ServerPlayer target) || sender.distanceToSqr(entity) > TOO_FAR) return;

            if (packet.enable()) {
                SyncTracker.add(target, sender);
            } else {
                SyncTracker.removeViewer(sender);
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleTalk(ServerboundTalkPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            PlayerHealthData.of(player).ifPresent(data -> {
                LimbStatistics stats = data.getLimb(Limb.HEAD);
                if (stats.dislocationTimer() > 0) stats.addPain(0.3f);
            });
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleLegUse(ServerboundLegUsePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null || player.isPassenger() || player.isFallFlying() || player.getAbilities().flying) return;

            PlayerHealthData.of(player).ifPresent(PlayerHealthData::onLegUse);
        });
        ctx.get().setPacketHandled(true);
    }

    public static void handleTransferFluid(ServerboundTransferFluidPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) return;

            AbstractContainerMenu menu = sender.containerMenu;
            if (menu == null) return;

            ItemStack fromStack = menu.getCarried();
            Slot toSlot = menu.getSlot(packet.toSlot());
            ItemStack toStack = toSlot.getItem();
            if (fromStack.isEmpty() || !(fromStack.getItem() instanceof MultiTankFluidItem fromTank)
                    || toStack.isEmpty() || !(toStack.getItem() instanceof MultiTankFluidItem toTank)) return;

            float toTransfer = Math.min(packet.amount(), Math.min(fromTank.getHandler(fromStack).totalFluid(), toTank.getHandler(toStack).freeSpace()));

            if (toTransfer < 1) return;

            List<FluidStack> drained = fromTank.getHandler(fromStack).drainProportional(toTransfer, IFluidHandler.FluidAction.EXECUTE);
            MultiFluidHandler toHandler = toTank.getHandler(toStack);
            for (FluidStack stack : drained) {
                toHandler.fillDecimal(stack, IFluidHandler.FluidAction.EXECUTE);
            }

            menu.broadcastChanges();
        });
        context.setPacketHandled(true);
    }

    public static void handleSwapItems(ServerboundSwapItemsPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            if (!ServerConfig.ALLOW_BAG_IN_HEALTH_SCREEN.get() && (packet.bagSlotFrom() != -1 || packet.bagSlotTo() != -1)) return;

            if (packet.armFrom() == packet.armTo() && (packet.bagSlotFrom() == -1 || packet.bagSlotTo() == -1)) return;

            InteractionHand from = sender.getMainArm() == packet.armFrom() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack stack = sender.getItemInHand(from);
            ItemStack itemToSwap;
            if (packet.bagSlotFrom() != -1) {
                if (!(stack.getItem() instanceof IBag bag)) return;

                itemToSwap = bag.getItem(stack, packet.bagSlotFrom());
            } else itemToSwap = stack;

            InteractionHand to = sender.getMainArm() == packet.armTo() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack stack2 = sender.getItemInHand(to);
            ItemStack itemToSwap2;
            if (packet.bagSlotTo() != -1) {
                if (!(stack2.getItem() instanceof IBag bag) || (!itemToSwap.isEmpty() && !(itemToSwap.getItem() instanceof IAllowInMedicBags))) return;

                itemToSwap2 = bag.getItem(stack2, packet.bagSlotTo());
                if (packet.bagSlotFrom() != -1 && stack.getItem() instanceof IBag && !itemToSwap2.isEmpty() && !(itemToSwap2.getItem() instanceof IAllowInMedicBags)) return;

                bag.setItem(stack2, packet.bagSlotTo(), itemToSwap);
            } else {
                itemToSwap2 = stack2;
                if (packet.bagSlotFrom() != -1 && stack.getItem() instanceof IBag && !itemToSwap2.isEmpty() && !(itemToSwap2.getItem() instanceof IAllowInMedicBags)) return;

                sender.setItemInHand(to, itemToSwap);
            }

            if (packet.bagSlotFrom() != -1) {
                ((IBag)stack.getItem()).setItem(stack, packet.bagSlotFrom(), itemToSwap2);
            } else sender.setItemInHand(from, itemToSwap2);
        });
        ctx.get().setPacketHandled(true);
    }


}
