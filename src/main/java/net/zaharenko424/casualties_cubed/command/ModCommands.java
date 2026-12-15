package net.zaharenko424.casualties_cubed.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.server.command.EnumArgument;
import net.zaharenko424.casualties_cubed.PlayerHealthProvider;
import net.zaharenko424.casualties_cubed.item.multi_tank.MultiTankFluidItem;
import net.zaharenko424.casualties_cubed.limbs.*;
import net.zaharenko424.casualties_cubed.registry.ModFluids;
import net.zaharenko424.casualties_cubed.util.FluidUtil;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModCommands {

    private static final SuggestionProvider<CommandSourceStack> LIMBS = (context, builder) ->
            SharedSuggestionProvider.suggest(Arrays.stream(Limb.values()).map(limb -> limb.name().toLowerCase()), builder);

    private static final Function<CommandContext<CommandSourceStack>, Limb> LIMB_ARG = ctx ->
            Limb.valueOf(StringArgumentType.getString(ctx, "limb").toUpperCase());

    private static final SuggestionProvider<CommandSourceStack> MED_FLUIDS = (context, builder) ->
            SharedSuggestionProvider.suggestResource(ModFluids.FLUIDS.getEntries().stream().map(RegistryObject::getId), builder);

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        LiteralCommandNode<CommandSourceStack> node = dispatcher.register(
                Commands.literal("casualties_cubed")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))

                        .then(Commands.literal("addExp")
                                .then(Commands.argument("stat", EnumArgument.enumArgument(Stat.class))
                                        .then(Commands.argument("exp", FloatArgumentType.floatArg(0, 1000000))
                                                .executes(ctx -> ctx.getSource().isPlayer() ? addExp(ctx, List.of(ctx.getSource().getPlayerOrException())) : 0)
                                                .then(Commands.argument("targets", EntityArgument.players())
                                                        .executes(ctx -> addExp(ctx, EntityArgument.getPlayers(ctx, "targets")))
                                                )
                                        )
                                )
                        )

                        .then(Commands.literal("coagulate")
                                .executes(ctx -> ctx.getSource().isPlayer() ? coagulate(ctx, List.of(ctx.getSource().getPlayerOrException())) : 0)
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> coagulate(ctx, EntityArgument.getPlayers(ctx, "targets")))
                                )
                        )

                        .then(Commands.literal("heal")
                                .executes(ctx -> ctx.getSource().isPlayer() ? heal(ctx, List.of(ctx.getSource().getPlayerOrException())) : 0)
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> heal(ctx, EntityArgument.getPlayers(ctx, "targets")))
                                )
                        )

                        .then(Commands.literal("checklimb")
                                .then(Commands.argument("limb", StringArgumentType.word())
                                        .suggests(LIMBS)
                                        .executes(ctx -> ctx.getSource().isPlayer() ? checkLimb(ctx, ctx.getSource().getPlayerOrException(), LIMB_ARG.apply(ctx)) : 0)
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .executes(ctx -> checkLimb(ctx, EntityArgument.getPlayer(ctx, "target"), LIMB_ARG.apply(ctx)))
                                        )
                                )
                        )

                        .then(Commands.literal("checkbody")
                                .executes(ctx -> ctx.getSource().isPlayer() ? checkBody(ctx, ctx.getSource().getPlayerOrException()) : 0)
                                .then(Commands.argument("target", EntityArgument.player())
                                        .executes(ctx -> checkBody(ctx, EntityArgument.getPlayer(ctx, "target")))
                                )
                        )

                        .then(Commands.literal("setlimb")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("limb", StringArgumentType.word())
                                                .suggests(LIMBS)
                                                .then(Commands.argument("field", StringArgumentType.word())
                                                        .suggests((ctx, builder) -> {
                                                            builder.suggest("skinhealth");
                                                            builder.suggest("musclehealth");
                                                            builder.suggest("pain");
                                                            builder.suggest("infection");
                                                            builder.suggest("fracturetimer");
                                                            builder.suggest("dislocatedtimer");
                                                            builder.suggest("bleedrate");
                                                            builder.suggest("desinfectiontimer");
                                                            return builder.buildFuture();
                                                        })
                                                        .then(Commands.argument("value", FloatArgumentType.floatArg())
                                                                .executes(ctx -> {
                                                                    Limb limb = LIMB_ARG.apply(ctx);
                                                                    String raw = StringArgumentType.getString(ctx, "field");
                                                                    float value = FloatArgumentType.getFloat(ctx, "value");
                                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");

                                                                    target.getCapability(PlayerHealthProvider.PLAYER_HEALTH_DATA).ifPresent(data -> {
                                                                        LimbStatistics stats = data.getLimb(limb);
                                                                        switch (raw) {
                                                                            case "skinhealth" ->
                                                                                    stats.skinHealth(value);
                                                                            case "musclehealth" ->
                                                                                    stats.muscleHealth(value);
                                                                            case "pain" ->
                                                                                    stats.pain(value);
                                                                            case "infection" ->
                                                                                    stats.infection(value);
                                                                            case "fracturetimer" ->
                                                                                    stats.boneHealTimer(value);
                                                                            case "dislocatedtimer" ->
                                                                                    stats.dislocationTimer(value);
                                                                            case "desinfectiontimer" ->
                                                                                    stats.disinfectionTime(value);
                                                                            case "bleedrate" ->
                                                                                    stats.bleedRate(value);
                                                                            default ->
                                                                                    ctx.getSource().sendFailure(Component.translatable("commands.casualties_cubed.error.unknown_field", raw));
                                                                        }
                                                                    });
                                                                    ctx.getSource().sendSuccess(() ->
                                                                                    Component.translatable("commands.casualties_cubed.setlimb.success", value, limb, raw, target.getName()),
                                                                            false);
                                                                    return 1;
                                                                })
                                                        )
                                                )
                                        )
                                )
                        )

                        .then(Commands.literal("setbody")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("field", StringArgumentType.word())
                                                .suggests((ctx, builder) -> {
                                                    // suggest all available fields
                                                    builder.suggest("blood");
                                                    builder.suggest("consciousness");
                                                    builder.suggest("hemothorax");
                                                    builder.suggest("internalBleeding");
                                                    builder.suggest("oxygen");
                                                    builder.suggest("weightOffset");
                                                    builder.suggest("energy");
                                                    builder.suggest("bloodViscosity");
                                                    builder.suggest("brainHealth");
                                                    builder.suggest("dirtiness");
                                                    builder.suggest("painShock");
                                                    builder.suggest("temperature");
                                                    builder.suggest("leftEyeBlind");
                                                    builder.suggest("rightEyeBlind");
                                                    builder.suggest("disfigured");
                                                    builder.suggest("thirst");
                                                    builder.suggest("hunger");
                                                    builder.suggest("chipState");
                                                    return builder.buildFuture();
                                                })
                                                .then(Commands.argument("value", FloatArgumentType.floatArg())
                                                        .executes(ctx -> {
                                                            String field = StringArgumentType.getString(ctx, "field");
                                                            float value = FloatArgumentType.getFloat(ctx, "value");
                                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");

                                                            // Access the player's capability or component that stores these stats
                                                            target.getCapability(PlayerHealthProvider.PLAYER_HEALTH_DATA).ifPresent(h -> {
                                                                switch (field) {
                                                                    case "blood" -> h.bloodVolume(value);
                                                                    case "consciousness" -> h.consciousness(value);
                                                                    case "hemothorax" -> h.hemothorax(value);
                                                                    case "internalBleeding" ->
                                                                            h.internalBleeding(value);
                                                                    case "oxygen" -> h.bloodOxygen(value);
                                                                    case "weightOffset" -> h.weightOffset(value);
                                                                    case "energy" -> h.energy(value);
                                                                    case "bloodViscosity" -> h.bloodViscosity(value);
                                                                    case "brainHealth" -> h.brainHealth(value);
                                                                    case "dirtiness" -> h.dirtiness(value);
                                                                    case "painShock" -> h.shock(value);
                                                                    case "temperature" -> h.temperature(value);
                                                                    case "leftEyeBlind" -> h.setLeftEyeBlind(value > 0);
                                                                    case "rightEyeBlind" ->
                                                                            h.setRightEyeBlind(value > 0);
                                                                    case "disfigured" -> h.disfigured(value > 0);
                                                                    case "thirst" -> h.thirst(value);
                                                                    case "hunger" -> h.hunger(value);
                                                                    case "chipState" -> h.chip(ChipState.values()[(int) (value % 3)]);
                                                                    default ->
                                                                            ctx.getSource().sendFailure(Component.translatable("commands.casualties_cubed.error.unknown_field", field));
                                                                }
                                                            });

                                                            ctx.getSource().sendSuccess(() ->
                                                                            Component.translatable("commands.casualties_cubed.setbody.success", value, field, target.getName()),
                                                                    false);
                                                            return 1;
                                                        })
                                                )
                                        )
                                )
                        )

                        .then(Commands.literal("amputate")
                                .then(Commands.argument("limb", StringArgumentType.word())
                                        .suggests(LIMBS)
                                        .executes(ctx -> ctx.getSource().isPlayer() ? amputate(ctx, ctx.getSource().getPlayerOrException(), LIMB_ARG.apply(ctx)) : 0)
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .executes(ctx -> amputate(ctx, EntityArgument.getPlayer(ctx, "target"), LIMB_ARG.apply(ctx)))
                                        )
                                )
                        )

                        .then(Commands.literal("fillfluid")
                                .then(Commands.argument("fluid", ResourceLocationArgument.id())
                                        .suggests(MED_FLUIDS)
                                        .then(Commands.argument("amount", FloatArgumentType.floatArg(0, 10000))
                                                .executes(ctx -> {
                                                    ResourceLocation id = ResourceLocationArgument.getId(ctx, "fluid");
                                                    ServerPlayer serverplayer = ctx.getSource().getPlayer();
                                                    if (serverplayer == null) {
                                                        ctx.getSource().sendFailure(Component.translatable("commands.casualties_cubed.fillfluid.error.player_only"));
                                                        return 1;
                                                    }

                                                    Optional<Fluid> fluid = BuiltInRegistries.FLUID.getOptional(id);
                                                    if (fluid.isEmpty()) {
                                                        ctx.getSource().sendFailure(Component.translatable("commands.casualties_cubed.fillfluid.error.invalid_fluid"));
                                                        return 1;
                                                    }

                                                    ItemStack itemStack = serverplayer.getItemInHand(InteractionHand.MAIN_HAND);
                                                    if (itemStack.isEmpty() || !(itemStack.getItem() instanceof MultiTankFluidItem item)) {
                                                        ctx.getSource().sendFailure(Component.translatable("commands.casualties_cubed.fillfluid.error.no_item"));
                                                        return 1;
                                                    }

                                                    float amount = FloatArgumentType.getFloat(ctx, "amount");
                                                    float added = item.getHandler(itemStack).fillDecimal(FluidUtil.setAmount(new FluidStack(fluid.get(), 0), amount), IFluidHandler.FluidAction.EXECUTE);
                                                    ctx.getSource().sendSuccess(() ->
                                                            Component.translatable("commands.casualties_cubed.fillfluid.success", added, id), true);
                                                    return 1;
                                                })
                                        )
                                )
                        )
        );

        dispatcher.register(Commands.literal("ccu")
                .requires(ctx -> ctx.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .redirect(node));
    }

    private static int addExp(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets) {
        Stat stat = ctx.getArgument("stat", Stat.class);
        float exp = FloatArgumentType.getFloat(ctx, "exp");

        for (ServerPlayer player : targets) {
            player.getCapability(PlayerHealthProvider.PLAYER_HEALTH_DATA).ifPresent(data ->
                    data.skills.addExp(player, stat, exp));
        }

        ctx.getSource().sendSuccess(() ->
                Component.translatable("commands.casualties_cubed.add_exp.success", exp, stat, targets.size()), true);

        return targets.size();
    }

    private static int coagulate(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets) {
        for (ServerPlayer player : targets) {
            player.getCapability(PlayerHealthProvider.PLAYER_HEALTH_DATA).ifPresent(data -> {
                for (Limb limb : Limb.values()) {
                    data.getLimb(limb).bleedRate(0);
                }
                data.internalBleeding(0);
            });
        }

        ctx.getSource().sendSuccess(() ->
                Component.translatable("commands.casualties_cubed.coagulate.success", targets.size()), true);

        return targets.size();
    }

    private static int heal(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets) {
        for (ServerPlayer player : targets) {
            player.getCapability(PlayerHealthProvider.PLAYER_HEALTH_DATA).ifPresent(data ->
                    data.heal(player));
        }

        ctx.getSource().sendSuccess(() ->
                Component.translatable("commands.casualties_cubed.heal.success", targets.size()), true);

        return targets.size();
    }

    private static int checkLimb(CommandContext<CommandSourceStack> ctx, ServerPlayer target, Limb limb) {
        target.getCapability(PlayerHealthProvider.PLAYER_HEALTH_DATA).ifPresent(data ->
                ctx.getSource().sendSuccess(() -> Component.literal(data.getLimb(limb).toString()), false)
        );

        return 1;
    }

    private static int checkBody(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        Optional<String> text = target.getCapability(PlayerHealthProvider.PLAYER_HEALTH_DATA).map(PlayerHealthData::baseToString);
        ctx.getSource().sendSuccess(() ->
                Component.literal(String.valueOf(text)), false);
        return 1;
    }

    private static int amputate(CommandContext<CommandSourceStack> ctx, ServerPlayer target, Limb limb) {
        target.getCapability(PlayerHealthProvider.PLAYER_HEALTH_DATA).ifPresent(h -> {
            h.dismember(limb);
            ctx.getSource().sendSuccess(() -> Component.translatable("commands.casualties_cubed.amputate.success", limb.comp), true);
        });

        return 1;
    }
}
