package net.zaharenko424.casualties_cubed.fluid_system;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.zaharenko424.casualties_cubed.item.multi_tank.MultiTankFluidItem;
import net.zaharenko424.casualties_cubed.util.FluidUtil;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MultiFluidHandler implements IFluidHandlerItem {

    protected final ItemStack container;
    protected final List<FluidStack> fluids = new ArrayList<>();
    protected final int capacity;

    public MultiFluidHandler(ItemStack container, int capacity) {
        this.container = container;
        this.capacity = capacity;

        // Load from NBT if present
        loadFromNBT();
    }

    public static Optional<MultiFluidHandler> of(ItemStack stack) {
        return stack.getItem() instanceof MultiTankFluidItem item ? Optional.of(item.getHandler(stack)) : Optional.empty();
    }

    public boolean isEmpty() {
        return totalFluid() <= 0;
    }

    public boolean isFull() {
        return freeSpace() == 0;
    }

    public float totalFluid() {
        float amount = 0;
        for (FluidStack stack : fluids) amount += FluidUtil.amount(stack);
        return amount;
    }

    public float freeSpace() {
        return Math.max(capacity - totalFluid(), 0);
    }

    @ApiStatus.Internal
    public List<FluidStack> getFluids() {
        return fluids;
    }

    @Override
    public ItemStack getContainer() {
        return container;
    }

    @Override
    public int getTanks() {
        return fluids.size();
    }

    @Override
    public FluidStack getFluidInTank(int tankId) {
        if (tankId < 0 || tankId >= fluids.size()) return FluidStack.EMPTY;
        return fluids.get(tankId).copy();
    }

    @Override
    public int getTankCapacity(int tank) {
        return capacity;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return true; // allow any fluid
    }

    /// Normal fill, ignores decimal part since @return is int
    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) return 0;

        int free = Mth.floor(freeSpace());
        if (free <= 0) return 0;

        int fill = Math.min(free, resource.getAmount());
        if (!action.execute()) return fill;

        for (FluidStack existing : fluids) {
            // merge if same type & tags
            if (FluidUtil.isSameFluidSameTag(existing, resource)) {
                existing.grow(fill);
                saveToNBT();
                return fill;
            }
        }

        // otherwise, add as new entry
        fluids.add(new FluidStack(resource.getRawFluid(), fill, resource.getTag()));
        saveToNBT();
        return fill;
    }

    /// Takes the decimal part of the fluidStack into account
    public float fillDecimal(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) return 0;

        float free = freeSpace();
        if (free <= 0) return 0;

        float fill = Math.min(free, FluidUtil.amount(resource));
        if (!action.execute()) return fill;

        for (FluidStack existing : fluids) {
            // merge if same type & tags
            if (FluidUtil.isSameFluidSameTag(existing, resource)) {
                FluidUtil.addAmount(existing, fill);
                saveToNBT();
                return fill;
            }
        }

        // otherwise, add as new entry
        fluids.add(FluidUtil.setAmount(resource.copy(), fill));
        saveToNBT();
        return fill;
    }

    /// Normal drain by type as we don't know whether the caller knows about decimal part
    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        for (FluidStack existing : fluids) {
            if (FluidUtil.isSameFluidSameTag(existing, resource)) {
                int drained = Math.min(existing.getAmount(), resource.getAmount());
                FluidStack out = FluidUtil.sanitizedCopy(existing);
                out.setAmount(drained);

                if (action.execute()) {
                    existing.shrink(drained);
                    if (FluidUtil.isEmpty(existing)) fluids.remove(existing);
                    saveToNBT();
                }

                return out;
            }
        }
        return FluidStack.EMPTY;
    }

    /// Drain of first non-decimal amount > 0 stack, no decimal drain
    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (fluids.isEmpty() || maxDrain <= 0) {
            return FluidStack.EMPTY;
        }

        // Look through all fluids to find one that isn't empty/decimal
        FluidStack existing = null;
        for (FluidStack stack : fluids) {
            if (stack.getAmount() == 0) continue;

            existing = stack;
            break;
        }

        if (existing == null) return FluidStack.EMPTY;

        int drainedAmt = Math.min(existing.getAmount(), maxDrain);
        FluidStack out = FluidUtil.sanitizedCopy(existing);
        out.setAmount(drainedAmt);

        if (action.execute()) {
            existing.shrink(drainedAmt);
            if (FluidUtil.isEmpty(existing)) {
                fluids.remove(existing);
            }
            saveToNBT();
        }

        return out;
    }

    public FluidStack drainDecimal(FluidStack resource, FluidAction action) {
        for (FluidStack existing : fluids) {
            if (FluidUtil.isSameFluidSameTag(existing, resource)) {
                float drained = Math.min(FluidUtil.amount(existing), FluidUtil.amount(resource));
                if (action.execute()) {
                    FluidUtil.addAmount(existing, -drained);
                    if (FluidUtil.isEmpty(existing)) fluids.remove(existing);
                    saveToNBT();
                }

                return FluidUtil.setAmount(existing.copy(), drained);
            }
        }
        return FluidStack.EMPTY;
    }

    public FluidStack drainDecimal(float maxDrain, FluidAction action) {
        if (fluids.isEmpty() || maxDrain <= 0) {
            return FluidStack.EMPTY;
        }

        // No elements should be empty so first one will do
        FluidStack existing = fluids.get(0);
        if (existing == null) return FluidStack.EMPTY;

        float drainedAmt = Math.min(FluidUtil.amount(existing), maxDrain);
        if (action.execute()) {
            FluidUtil.addAmount(existing, -drainedAmt);
            if (FluidUtil.isEmpty(existing)) {
                fluids.remove(existing);
            }
            saveToNBT();
        }

        return FluidUtil.setAmount(existing.copy(), drainedAmt);
    }

    /// Drain total amount distributed proportionally across all fluids
    public List<FluidStack> drainProportional(float maxDrain, FluidAction action) {
        if (fluids.isEmpty() || maxDrain <= 0) {
            return List.of();
        }

        float total = totalFluid();
        if (maxDrain >= total) {
            List<FluidStack> out;
            if (action.execute()) {
                out = List.copyOf(fluids);
                fluids.clear();
                saveToNBT();
            } else {
                out = new ArrayList<>();
                for (FluidStack stack : fluids) out.add(stack.copy());
                out = List.copyOf(out);
            }
            return out;
        }

        List<FluidStack> out = new ArrayList<>();
        float fraction;
        for (FluidStack stack : fluids) {
            fraction = FluidUtil.amount(stack) / total * maxDrain;
            if (action.execute()) FluidUtil.addAmount(stack, -fraction);
            out.add(FluidUtil.setAmount(stack.copy(), fraction));
        }

        if (action.execute()) saveToNBT();
        return List.copyOf(out);
    }

    void saveToNBT() {
        CompoundTag rootTag = container.getOrCreateTag();
        CompoundTag tankTag = new CompoundTag();
        ListTag list = new ListTag();

        for (FluidStack fs : fluids) {
            CompoundTag t = new CompoundTag();
            fs.writeToNBT(t);
            list.add(t);
        }

        tankTag.put("Fluids", list);

        rootTag.put("MultiFluidTank", tankTag);
    }

    private void loadFromNBT() {
        CompoundTag tag = container.getTagElement("MultiFluidTank");
        if (tag == null) return;

        ListTag list = tag.getList("Fluids", Tag.TAG_COMPOUND);
        fluids.clear();

        for (Tag element : list) {
            CompoundTag fsTag = (CompoundTag) element;

            dataFix(fsTag);

            FluidStack stack = FluidStack.loadFluidStackFromNBT(fsTag);
            if (stack.isEmpty()) continue;

            fluids.add(stack);
        }
    }

    public static void dataFix(CompoundTag fluidTag) {
        String fluidName = fluidTag.getString("FluidName");
        if (fluidName.equals("casualties_cubed:medical_fluid")) {
            CompoundTag tag = fluidTag.getCompound("Tag");
            if (tag.contains("MedicalId", Tag.TAG_STRING)) {//TODO remove in the update after this one
                fluidTag.putString("FluidName", tag.getString("MedicalId"));
                tag.remove("MedicalId");
            }
        }
    }
}
