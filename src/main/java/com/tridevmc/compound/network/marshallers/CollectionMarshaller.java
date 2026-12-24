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
import net.minecraft.network.VarInt;

import java.util.Collection;
import java.util.function.Supplier;

public class CollectionMarshaller<E, C extends Collection<E>> extends Marshaller<C> {

    private final Marshaller<E> elementMarshaller;
    private final Supplier<C> factory;

    public CollectionMarshaller(Marshaller<E> elementMarshaller, Supplier<C> factory) {
        this.elementMarshaller = elementMarshaller;
        this.factory = factory;
    }

    @Override
    public C readFrom(ByteBuf buf) {
        int size = VarInt.read(buf);
        C values = this.factory.get();
        for (int i = 0; i < size; i++) {
            values.add(this.elementMarshaller.readFrom(buf));
        }
        return values;
    }

    @Override
    public void writeTo(ByteBuf buf, C values) {
        VarInt.write(buf, values.size());
        for (E value : values) {
            this.elementMarshaller.writeTo(buf, value);
        }
    }

}
