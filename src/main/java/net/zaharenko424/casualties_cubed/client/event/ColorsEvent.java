package net.zaharenko424.casualties_cubed.client.event;

import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import net.zaharenko424.casualties_cubed.util.ColorUtil;
import net.zaharenko424.casualties_cubed.fluid_system.MultiTankHelper;
import net.zaharenko424.casualties_cubed.item.api.FluidTint;
import net.zaharenko424.casualties_cubed.registry.ModItems;
import net.zaharenko424.casualties_cubed.item.multi_tank.MultiTankFluidItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CasualtiesCubed.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ColorsEvent {

    @SubscribeEvent
    public static void onItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(
                (stack, tintIndex) -> {

                    if (tintIndex == 1) { // only tint the syringe liquid part
                        if (stack.getItem() instanceof MultiTankFluidItem) {
                            if (MultiTankHelper.getFilledTotal(stack) <= 0) {
                                return 0x00FFFFFF;
                            }
                            return ColorUtil.mixColors(MultiTankHelper.getColorRatios(stack)); // return full ARGB or RGB color
                        }
                    }
                    return 0xFFFFFFFF; // white = no tint
                },
                ModItems.MEDICINE_VIAL.get(),
                ModItems.AUTO_INJECTOR.get(),
                ModItems.PILL_BOTTLE.get()
        );

        event.register((stack, tintIndex) -> {
            if (stack.getItem() instanceof FluidTint fluidTint) return fluidTint.getColor(stack, tintIndex);

            return -1;
        }, ModItems.HEROIN_SYRINGE.get(), ModItems.SODIUM_NITROPRUSSIDE_BOTTLE.get(), ModItems.ANTISERUM_SYRINGE.get(),
                ModItems.STREPTOKINASE_SYRINGE.get(), ModItems.WATER_BOTTLE.get(), ModItems.WATER_JUG.get(),
                ModItems.SODA_BOTTLE.get(), ModItems.LEMONADE_JAR.get(), ModItems.ICED_TEA_BOTTLE.get(), ModItems.BLOOD_BAG.get());
    }
}
