/*
 * Copyright 2018 - 2026 TridentMC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.tridevmc.compound.network.message;

import com.tridevmc.compound.network.core.CompoundNetwork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Stores information about a message for use in serializing and deserializing.
 * <p>
 * For internal use only.
 */
public class MessageConcept {

    private final CompoundNetwork network;
    private final Class<? extends Message> messageClass;
    private final LogicalSide messageSide;
    private final List<MessageField> messageFields;
    private final List<MessageField> booleanFields;

    private final Identifier messageId;
    private final CustomPacketPayload.Type<MessagePayload> messageType;

    public MessageConcept(CompoundNetwork network, Class<? extends Message> messageClass,
                          ArrayList<MessageField> messageFields, LogicalSide messageSide) {
        this.network = network;
        this.messageClass = messageClass;
        this.messageSide = messageSide;
        this.messageFields = messageFields.stream().filter(field -> !this.isFieldBoolean(field)).toList();
        this.booleanFields = messageFields.stream()
                .filter(this::isFieldBoolean)
                .sorted(Comparator.comparing(field -> field.getField().getName()))
                .toList();
        var canonicalNameUnderscoresAroundUpper = messageClass.getCanonicalName().replaceAll("([A-Z])", "_$1").toLowerCase();
        this.messageId = Identifier.fromNamespaceAndPath(network.getNetworkId().getNamespace(),
                messageSide.name().toLowerCase() + "/" + canonicalNameUnderscoresAroundUpper);
        this.messageType = new CustomPacketPayload.Type<>(this.messageId);
    }

    public LogicalSide getMessageSide() {
        return this.messageSide;
    }

    public Identifier getMessageId() {
        return this.messageId;
    }

    public void toBytes(Message msg, ByteBuf target) {
        byte currentByte = 0;
        for (int i = 0; i < this.booleanFields.size(); i++) {
            int bitIndex = i % 8;
            if ((boolean) this.booleanFields.get(i).getValue(msg)) {
                currentByte |= (1 << bitIndex);
            }

            if (bitIndex == 7 || i + 1 == this.booleanFields.size()) {
                target.writeByte(currentByte);
                currentByte = 0;
            }
        }

        for (var msgField : this.messageFields) {
            msgField.writeField(msg, target);
        }
    }

    public <M extends Message> M fromBytes(FriendlyByteBuf source) {
        M msg = null;
        try {
            msg = (M) this.messageClass.getConstructor().newInstance();
            this.fromBytes(msg, source.capacity(source.capacity()));
        } catch (Exception e) {
            this.network.getLogger().error("Failed to create new instance of {}, caused by {}", this.messageClass.getName(), e);
        }
        return msg;
    }

    public void fromBytes(Message msg, ByteBuf source) {
        byte currentByte = 0;
        for (int i = 0; i < this.booleanFields.size(); i++) {
            int bitIndex = i % 8;
            if (bitIndex == 0) {
                currentByte = source.readByte();
            }

            this.booleanFields.get(i).setValue(msg, (currentByte & (1 << bitIndex)) != 0);
        }

        for (var msgField : this.messageFields) {
            msgField.readField(msg, source);
        }
    }


    public MessagePayload createPayload(Message msg) {
        return new MessagePayload(this, msg);
    }

    private boolean isFieldBoolean(MessageField<?> msgField) {
        return msgField.getType() == Boolean.class || msgField.getType() == boolean.class;
    }

    public CustomPacketPayload.Type<MessagePayload> getMessageType() {
        return this.messageType;
    }

    public StreamCodec<FriendlyByteBuf, MessagePayload> getPayloadCodec() {
        return CustomPacketPayload.codec(
                MessagePayload::write,
                pBuffer -> MessageConcept.this.createPayload(MessageConcept.this.fromBytes(pBuffer))
        );
    }

    public IPayloadHandler<MessagePayload> getPayloadHandler() {
        return (payload, context) -> {
            var message = payload.getMessage();
            if (message != null) {
                message.handle(context.player());
            }
        };
    }
}
