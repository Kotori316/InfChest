package com.kotori316.infchest.forge;

import com.kotori316.infchest.common.InfChest;
import com.kotori316.infchest.common.blocks.BlockDeque;
import com.kotori316.infchest.common.blocks.BlockInfChest;
import com.kotori316.infchest.common.blocks.ContentInfChest;
import com.kotori316.infchest.common.guis.ContainerInfChest;
import com.kotori316.infchest.common.guis.GuiInfChest;
import com.kotori316.infchest.common.tiles.TileDeque;
import com.kotori316.infchest.common.tiles.TileInfChest;
import com.kotori316.infchest.forge.blocks.BlockInfChestForge;
import com.kotori316.infchest.forge.packets.PacketHandler;
import com.kotori316.infchest.forge.tiles.TileDequeForge;
import com.kotori316.infchest.forge.tiles.TileInfChestForge;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

import java.util.Set;

import static com.kotori316.infchest.common.InfChest.modID;

@Mod(modID)
public final class InfChestForge {
    public InfChestForge(FMLJavaModLoadingContext context) {
        FMLCommonSetupEvent.getBus(context.getModBusGroup()).addListener(this::preInit);
        BuildCreativeModeTabContentsEvent.BUS.addListener(InfChestForge::creativeTab);
    }

    public void preInit(FMLCommonSetupEvent event) {
        PacketHandler.init();
    }

    public static class Register implements InfChest.TypeAccessor {
        public static final BlockInfChestForge CHEST = new BlockInfChestForge();
        public static final BlockEntityType<TileInfChestForge> INF_CHEST_TYPE = new BlockEntityType<>(TileInfChestForge::new, Set.of(CHEST));
        public static final BlockDeque DEQUE = new BlockDeque();
        public static final BlockEntityType<TileDequeForge> DEQUE_TYPE = new BlockEntityType<>(TileDequeForge::new, Set.of(DEQUE));
        public static final MenuType<ContainerInfChest> INF_CHEST_CONTAINER_TYPE = IForgeMenuType.create(ContainerInfChest::create);

        @Override
        public BlockEntityType<? extends TileInfChest> INF_CHEST_TYPE() {
            return INF_CHEST_TYPE;
        }

        @Override
        public BlockEntityType<? extends TileDeque> DEQUE_TYPE() {
            return DEQUE_TYPE;
        }

        @Override
        public BlockInfChest CHEST() {
            return CHEST;
        }

        @Override
        public BlockDeque DEQUE() {
            return DEQUE;
        }

        @Override
        public MenuType<ContainerInfChest> INF_CHEST_CONTAINER_TYPE() {
            return INF_CHEST_CONTAINER_TYPE;
        }

        @Override
        public boolean isModLoaded(String modId) {
            return ModList.isLoaded(modId);
        }

        static {
            InfChest.accessor = new Register();
        }
    }

    @Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class EventHandlers {

        @SubscribeEvent
        public static void register(RegisterEvent event) {
            event.register(Registries.BLOCK, EventHandlers::registerBlock);
            event.register(Registries.ITEM, EventHandlers::registerItem);
            event.register(Registries.BLOCK_ENTITY_TYPE, EventHandlers::registerTile);
            event.register(Registries.MENU, EventHandlers::registerContainer);
            event.register(Registries.LOOT_FUNCTION_TYPE, helper -> helper.register(ContentInfChest.LOCATION, ContentInfChest.CODEC));
        }

        public static void registerBlock(RegisterEvent.RegisterHelper<Block> event) {
            event.register(Identifier.fromNamespaceAndPath(modID, BlockInfChest.name), Register.CHEST);
            event.register(Identifier.fromNamespaceAndPath(modID, BlockDeque.name), Register.DEQUE);
        }

        public static void registerItem(RegisterEvent.RegisterHelper<Item> event) {
            event.register(Identifier.fromNamespaceAndPath(modID, BlockInfChest.name), Register.CHEST.itemBlock);
            event.register(Identifier.fromNamespaceAndPath(modID, BlockDeque.name), Register.DEQUE.itemBlock);
        }

        public static void registerTile(RegisterEvent.RegisterHelper<BlockEntityType<?>> event) {
            event.register(Identifier.fromNamespaceAndPath(modID, "tile." + BlockInfChest.name), Register.INF_CHEST_TYPE);
            event.register(Identifier.fromNamespaceAndPath(modID, "tile." + BlockDeque.name), Register.DEQUE_TYPE);
        }

        public static void registerContainer(RegisterEvent.RegisterHelper<MenuType<?>> event) {
            event.register(Identifier.parse(TileInfChest.GUI_ID), Register.INF_CHEST_CONTAINER_TYPE);
        }
    }

    @Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientEventHandlers {

        @SubscribeEvent
        public static void register(RegisterEvent event) {
            event.register(ClientRegistries.MENU_SCREEN, ClientEventHandlers::registerMenuScreen);
        }

        public static void registerMenuScreen(RegisterEvent.RegisterHelper<MenuScreens.ScreenConstructor<?, ?>> event) {
            MenuScreens.ScreenConstructor<ContainerInfChest, GuiInfChest> constructor = GuiInfChest::new;
            event.register(Identifier.parse(TileInfChest.GUI_ID), constructor);
        }
    }

    public static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            event.accept(Register.CHEST);
            event.accept(Register.DEQUE);
        }
    }
}
