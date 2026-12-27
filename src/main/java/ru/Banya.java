package ru.banya;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Banya.MODID)
public class Banya {
    public static final String MODID = "banya";

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<Block> STOVE = BLOCKS.register("banya_stove",
            () -> new StoveBlock(BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.STONE)
                    .lightLevel(state -> state.getValue(StoveBlock.LIT) ? 13 : 0)));

    public static final RegistryObject<BlockEntityType<StoveBlockEntity>> STOVE_ENTITY =
            BLOCK_ENTITIES.register("banya_stove",
                    () -> BlockEntityType.Builder.of(StoveBlockEntity::new, STOVE.get()).build(null));

    public static final RegistryObject<Item> BANYA = ITEMS.register("banya",
            () -> new BanyaItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> STOVE_ITEM = ITEMS.register("banya_stove",
            () -> new BlockItem(STOVE.get(), new Item.Properties()));
    public static final RegistryObject<Item> VENIK = ITEMS.register("venik",
            () -> new VenikItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> HAT = ITEMS.register("banya_hat",
            () -> new HatItem(new Item.Properties()));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("banya",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.banya"))
                    .icon(() -> new ItemStack(BANYA.get()))
                    .displayItems((params, output) -> {
                        output.accept(BANYA.get());
                        output.accept(STOVE_ITEM.get());
                        output.accept(VENIK.get());
                        output.accept(HAT.get().getDefaultInstance());
                    })
                    .build());

    public Banya() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        TABS.register(bus);
        Network.register();
        MinecraftForge.EVENT_BUS.addListener(this::onLogin);
    }

    // Чтобы рецепты сразу были видны в книге рецептов
    private void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.awardRecipesByKey(new ResourceLocation[]{
                    new ResourceLocation(MODID, "banya"),
                    new ResourceLocation(MODID, "venik"),
                    new ResourceLocation(MODID, "banya_hat")
            });
        }
    }
}
