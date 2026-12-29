package tinkers_create.registry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import tinkers_create.TinkersCreate;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class TCFluids {

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, TinkersCreate.MODID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, TinkersCreate.MODID);

    public static final RegistryObject<FluidType> HEATED_FUEL_TYPE =
            registerFuelType("heated_fuel", 1500, 0xFFFF7A1A);
    public static final RegistryObject<Fluid> HEATED_FUEL =
            FLUIDS.register("heated_fuel", () -> new VirtualFuelFluid(HEATED_FUEL_TYPE));

    public static final RegistryObject<FluidType> SUPERHEATED_FUEL_TYPE =
            registerFuelType("superheated_fuel", 3000, 0xFF38B6FF);
    public static final RegistryObject<Fluid> SUPERHEATED_FUEL =
            FLUIDS.register("superheated_fuel", () -> new VirtualFuelFluid(SUPERHEATED_FUEL_TYPE));

    private static RegistryObject<FluidType> registerFuelType(String name, int temperature, int tintColor) {
        return FLUID_TYPES.register(name, () -> new FluidType(FluidType.Properties.create()
                .lightLevel(15)
                .temperature(temperature)
                .density(1500)
                .viscosity(1500)) {
            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(new IClientFluidTypeExtensions() {
                    private static final ResourceLocation STILL =
                            ResourceLocation.withDefaultNamespace("block/lava_still");
                    private static final ResourceLocation FLOW =
                            ResourceLocation.withDefaultNamespace("block/lava_flow");

                    @Override
                    public ResourceLocation getStillTexture() {
                        return STILL;
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return FLOW;
                    }

                    @Override
                    public int getTintColor() {
                        return tintColor;
                    }
                });
            }
        });
    }

    private static final class VirtualFuelFluid extends Fluid {

        private final Supplier<FluidType> typeSupplier;

        private VirtualFuelFluid(Supplier<FluidType> typeSupplier) {
            this.typeSupplier = typeSupplier;
        }

        @Override
        public FluidType getFluidType() {
            return typeSupplier.get();
        }

        @Override
        public Item getBucket() {
            return Items.AIR;
        }

        @Override
        protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction) {
            return false;
        }

        @Override
        protected Vec3 getFlow(BlockGetter level, BlockPos pos, FluidState state) {
            return Vec3.ZERO;
        }

        @Override
        public int getTickDelay(LevelReader level) {
            return 0;
        }

        @Override
        protected float getExplosionResistance() {
            return 0.0f;
        }

        @Override
        public float getHeight(FluidState state, BlockGetter level, BlockPos pos) {
            return 0.0f;
        }

        @Override
        public float getOwnHeight(FluidState state) {
            return 0.0f;
        }

        @Override
        protected BlockState createLegacyBlock(FluidState state) {
            return Blocks.AIR.defaultBlockState();
        }

        @Override
        public boolean isSource(FluidState state) {
            return true;
        }

        @Override
        public int getAmount(FluidState state) {
            return 8;
        }

        @Override
        public VoxelShape getShape(FluidState state, BlockGetter level, BlockPos pos) {
            return Shapes.empty();
        }

        @Override
        public boolean isSame(Fluid other) {
            return other == this;
        }
    }

    private TCFluids() {}
}
