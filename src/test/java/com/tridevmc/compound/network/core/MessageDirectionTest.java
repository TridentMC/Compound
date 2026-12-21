package com.tridevmc.compound.network.core;

import com.tridevmc.compound.network.message.Message;
import com.tridevmc.compound.network.message.MessageConcept;

import net.minecraft.resources.Identifier;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class MessageDirectionTest {
    @Test
    void registersEachPayloadForItsReceivingSide() {
        var network = mock(CompoundNetwork.class);
        when(network.getNetworkId()).thenReturn(Identifier.fromNamespaceAndPath("test", "network"));
        var client = new MessageConcept(network, Message.class, new ArrayList<>(), LogicalSide.CLIENT);
        var server = new MessageConcept(network, Message.class, new ArrayList<>(), LogicalSide.SERVER);
        var registrar = mock(PayloadRegistrar.class);

        CompoundNetwork.registerMessageConcept(registrar, client);
        CompoundNetwork.registerMessageConcept(registrar, server);

        verify(registrar).commonToClient(eq(client.getMessageType()), any(), any());
        verify(registrar).commonToServer(eq(server.getMessageType()), any(), any());
        verifyNoMoreInteractions(registrar);
    }
}
