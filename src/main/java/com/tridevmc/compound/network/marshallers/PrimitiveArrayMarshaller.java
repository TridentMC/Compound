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

package com.tridevmc.compound.network.marshallers;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.VarInt;

import java.lang.reflect.Array;
import java.util.function.IntFunction;

public class PrimitiveArrayMarshaller<A> extends Marshaller<A> {

    private final IntFunction<A> factory;
    private final IElementHandler<A> reader;
    private final IElementHandler<A> writer;

    public PrimitiveArrayMarshaller(IntFunction<A> factory, IElementHandler<A> reader, IElementHandler<A> writer) {
        this.factory = factory;
        this.reader = reader;
        this.writer = writer;
    }

    @Override
    public A readFrom(ByteBuf buf) {
        int size = VarInt.read(buf);
        if (size < 0 || size > buf.readableBytes())
            throw new DecoderException("Array of size " + size + " is larger than the remaining " + buf.readableBytes() + " bytes");

        A array = this.factory.apply(size);
        for (int i = 0; i < size; i++) {
            this.reader.handle(buf, array, i);
        }
        return array;
    }

    @Override
    public void writeTo(ByteBuf buf, A array) {
        int size = Array.getLength(array);
        VarInt.write(buf, size);
        for (int i = 0; i < size; i++) {
            this.writer.handle(buf, array, i);
        }
    }

    @FunctionalInterface
    public interface IElementHandler<A> {
        void handle(ByteBuf buf, A array, int index);
    }

}
