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

import java.util.LinkedHashMap;
import java.util.Map;

public class MapMarshaller<K, V> extends Marshaller<Map<K, V>> {

    private final Marshaller<K> keyMarshaller;
    private final Marshaller<V> valueMarshaller;

    public MapMarshaller(Marshaller<K> keyMarshaller, Marshaller<V> valueMarshaller) {
        this.keyMarshaller = keyMarshaller;
        this.valueMarshaller = valueMarshaller;
    }

    @Override
    public Map<K, V> readFrom(ByteBuf buf) {
        int size = VarInt.read(buf);
        Map<K, V> values = new LinkedHashMap<>();
        for (int i = 0; i < size; i++) {
            K key = this.keyMarshaller.readFrom(buf);
            values.put(key, this.valueMarshaller.readFrom(buf));
        }
        return values;
    }

    @Override
    public void writeTo(ByteBuf buf, Map<K, V> values) {
        VarInt.write(buf, values.size());
        values.forEach((key, value) -> {
            this.keyMarshaller.writeTo(buf, key);
            this.valueMarshaller.writeTo(buf, value);
        });
    }

}
