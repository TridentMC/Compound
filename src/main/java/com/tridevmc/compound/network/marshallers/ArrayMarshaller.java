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

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

public class ArrayMarshaller<E> extends Marshaller<E[]> {

    private final Marshaller<E> elementMarshaller;
    private final E[] emptyArray;

    @SuppressWarnings("unchecked")
    public ArrayMarshaller(Marshaller<E> elementMarshaller, Class<?> elementType) {
        this.elementMarshaller = elementMarshaller;
        this.emptyArray = (E[]) Array.newInstance(elementType, 0);
    }

    @Override
    public E[] readFrom(ByteBuf buf) {
        int size = VarInt.read(buf);
        List<E> values = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            values.add(this.elementMarshaller.readFrom(buf));
        }
        return values.toArray(this.emptyArray);
    }

    @Override
    public void writeTo(ByteBuf buf, E[] values) {
        VarInt.write(buf, values.length);
        for (E value : values) {
            this.elementMarshaller.writeTo(buf, value);
        }
    }

}
