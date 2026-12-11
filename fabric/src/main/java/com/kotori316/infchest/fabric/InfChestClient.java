package com.kotori316.infchest.fabric;

import com.kotori316.infchest.common.guis.ContainerInfChest;
import com.kotori316.infchest.common.guis.GuiInfChest;
import com.kotori316.infchest.fabric.packets.PacketHandler;
import com.kotori316.infchest.fabric.tiles.TileInfChestFabric;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class InfChestClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PacketHandler.Client.initClient();
        MenuScreens.ScreenConstructor<ContainerInfChest, GuiInfChest> constructor = GuiInfChest::new;
        var key = ResourceKey.create(ClientRegistries.MENU_SCREEN, Identifier.parse(TileInfChestFabric.GUI_ID));
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, key, constructor);
    }
}
