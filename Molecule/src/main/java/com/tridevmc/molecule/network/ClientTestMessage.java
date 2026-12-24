package com.tridevmc.molecule.network;


import com.tridevmc.compound.network.message.RegisteredMessage;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.LogicalSide;

@RegisteredMessage(destination = LogicalSide.CLIENT, channel = "molecule")
public class ClientTestMessage extends TestMessage {

    public ClientTestMessage() {
    }

    public ClientTestMessage(RegistryAccess registries) {
        super(registries);
    }

    @Override
    public void handle(Player player) {
        super.handle(player);
        new ServerTestMessage(player.registryAccess()).sendToServer();
    }

}
