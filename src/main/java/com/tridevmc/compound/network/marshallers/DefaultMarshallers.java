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

import com.google.common.base.Function;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps.EntryTransformer;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

/**
 * Default marshallers, creates marshallers to handle primitives and common objects.
 */
public class DefaultMarshallers {

    public static List<MarshallerMetadata> genDefaultMarshallers() {
        List<MarshallerMetadata> out = Lists.newArrayList();

        // Register the var int/long stuff first so its less likely to be used.
        out.add(new MarshallerMetadata(new String[]{"varint"}, new StaticSimpleMarshaller<Integer>(
                DefaultMarshallers::readVarInt,
                DefaultMarshallers::writeVarInt),
                new Class[]{Integer.class, int.class}));

        out.add(new MarshallerMetadata(new String[]{"varlong"}, new StaticSimpleMarshaller<Long>(
                DefaultMarshallers::readVarLong,
                DefaultMarshallers::writeVarLong),
                new Class[]{Long.class, long.class}));

        // Register all of the normal marshallers.
        out.add(new MarshallerMetadata(new String[]{"float"}, new SimpleMarshaller<Float>(
                ByteBuf::readFloat,
                ByteBuf::writeFloat),
                new Class[]{Float.class, float.class}));

        out.add(new MarshallerMetadata(new String[]{"double"}, new SimpleMarshaller<Double>(
                ByteBuf::readDouble,
                ByteBuf::writeDouble),
                new Class[]{Double.class, double.class}));

        out.add(new MarshallerMetadata(new String[]{"byte", "i8"}, new SimpleMarshaller<Byte>(
                ByteBuf::readByte,
                ByteBuf::writeByte),
                new Class[]{Byte.class, byte.class, Integer.class, int.class}));

        out.add(new MarshallerMetadata(new String[]{"short", "i16"}, new SimpleMarshaller<Short>(
                ByteBuf::readShort,
                ByteBuf::writeShort),
                new Class[]{Short.class, short.class, Integer.class, int.class}));

        out.add(new MarshallerMetadata(new String[]{"long", "i64"}, new SimpleMarshaller<Long>(
                ByteBuf::readLong,
                ByteBuf::writeLong),
                new Class[]{Long.class, long.class, Integer.class, int.class}));

        out.add(new MarshallerMetadata(new String[]{"int", "i32"}, new SimpleMarshaller<Integer>(
                ByteBuf::readInt,
                ByteBuf::writeInt
        ), new Class[]{Integer.class, int.class}));

        out.add(new MarshallerMetadata(new String[]{"boolean"}, new SimpleMarshaller<Boolean>(
                ByteBuf::readBoolean,
                ByteBuf::writeBoolean),
                new Class[]{Boolean.class, boolean.class}));

        out.add(new MarshallerMetadata(new String[]{"char"}, new SimpleMarshaller<Character>(
                ByteBuf::readChar,
                ByteBuf::writeChar
        ), new Class[]{Character.class, char.class}));

        out.add(new MarshallerMetadata(new String[]{"byte[]"}, new StaticSimpleMarshaller<byte[]>(
                DefaultMarshallers::readByteArray,
                DefaultMarshallers::writeByteArray),
                new Class[]{byte[].class}));

        out.add(new MarshallerMetadata(new String[]{"short[]"}, new PrimitiveArrayMarshaller<>(short[]::new,
                (buf, array, i) -> array[i] = buf.readShort(),
                (buf, array, i) -> buf.writeShort(array[i])),
                new Class[]{short[].class}));

        out.add(new MarshallerMetadata(new String[]{"int[]"}, new PrimitiveArrayMarshaller<>(int[]::new,
                (buf, array, i) -> array[i] = buf.readInt(),
                (buf, array, i) -> buf.writeInt(array[i])),
                new Class[]{int[].class}));

        out.add(new MarshallerMetadata(new String[]{"long[]"}, new PrimitiveArrayMarshaller<>(long[]::new,
                (buf, array, i) -> array[i] = buf.readLong(),
                (buf, array, i) -> buf.writeLong(array[i])),
                new Class[]{long[].class}));

        out.add(new MarshallerMetadata(new String[]{"float[]"}, new PrimitiveArrayMarshaller<>(float[]::new,
                (buf, array, i) -> array[i] = buf.readFloat(),
                (buf, array, i) -> buf.writeFloat(array[i])),
                new Class[]{float[].class}));

        out.add(new MarshallerMetadata(new String[]{"double[]"}, new PrimitiveArrayMarshaller<>(double[]::new,
                (buf, array, i) -> array[i] = buf.readDouble(),
                (buf, array, i) -> buf.writeDouble(array[i])),
                new Class[]{double[].class}));

        out.add(new MarshallerMetadata(new String[]{"boolean[]"}, new PrimitiveArrayMarshaller<>(boolean[]::new,
                (buf, array, i) -> array[i] = buf.readBoolean(),
                (buf, array, i) -> buf.writeBoolean(array[i])),
                new Class[]{boolean[].class}));

        out.add(new MarshallerMetadata(new String[]{"char[]"}, new PrimitiveArrayMarshaller<>(char[]::new,
                (buf, array, i) -> array[i] = buf.readChar(),
                (buf, array, i) -> buf.writeChar(array[i])),
                new Class[]{char[].class}));

        out.add(new MarshallerMetadata(new String[]{"Enum", "enum"},
                new EnumMarshaller<>(Enum.class),
                new Class[]{Enum.class}));

        out.add(new MarshallerMetadata(new String[]{"String"}, new StaticSimpleMarshaller<String>(
                DefaultMarshallers::readString,
                DefaultMarshallers::writeString),
                new Class[]{String.class}));

        out.add(new MarshallerMetadata(new String[]{"ItemStack"}, new StaticSimpleMarshaller<ItemStack>(
                DefaultMarshallers::readItemStack,
                DefaultMarshallers::writeItemStack),
                new Class[]{ItemStack.class}));

        out.add(new MarshallerMetadata(new String[]{"CompoundTag", "NBTTagCompound", "Tag", "NBT"},
                new StaticSimpleMarshaller<CompoundTag>(
                        DefaultMarshallers::readTag,
                        DefaultMarshallers::writeTag),
                new Class[]{CompoundTag.class}));

        out.add(new MarshallerMetadata(new String[]{"BlockPos", "Vec3i"},
                new StaticSimpleMarshaller<BlockPos>(
                        DefaultMarshallers::readBlockPos,
                        DefaultMarshallers::writeBlockPos),
                new Class[]{BlockPos.class, Vec3i.class}));


        return out;
    }

    private static void writeVarInt(ByteBuf buf, int toWrite) {
        new FriendlyByteBuf(buf).writeVarInt(toWrite);
    }

    private static int readVarInt(ByteBuf buf) {
        return new FriendlyByteBuf(buf).readVarInt();
    }

    private static void writeVarLong(ByteBuf buf, long toWrite) {
        new FriendlyByteBuf(buf).writeVarLong(toWrite);
    }

    private static long readVarLong(ByteBuf buf) {
        return new FriendlyByteBuf(buf).readVarLong();
    }

    private static void writeByteArray(ByteBuf buf, byte[] bytes) {
        new FriendlyByteBuf(buf).writeByteArray(bytes);
    }

    private static byte[] readByteArray(ByteBuf buf) {
        return new FriendlyByteBuf(buf).readByteArray();
    }

    private static void writeString(ByteBuf buf, String str) {
        new FriendlyByteBuf(buf).writeUtf(str);
    }

    private static String readString(ByteBuf buf) {
        return new FriendlyByteBuf(buf).readUtf(32767);
    }

    private static void writeTag(ByteBuf buf, CompoundTag tag) {
        new FriendlyByteBuf(buf).writeNbt(tag);
    }

    private static CompoundTag readTag(ByteBuf buf) {
        return new FriendlyByteBuf(buf).readNbt();
    }

    private static void writeItemStack(ByteBuf buf, ItemStack stack) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode((RegistryFriendlyByteBuf) buf, stack);
    }

    private static ItemStack readItemStack(ByteBuf buf) {
        return ItemStack.OPTIONAL_STREAM_CODEC.decode((RegistryFriendlyByteBuf) buf);
    }

    private static BlockPos readBlockPos(ByteBuf buf) {
        return BlockPos.of(readVarLong(buf));
    }

    private static void writeBlockPos(ByteBuf buf, BlockPos value) {
        writeVarLong(buf, value.asLong());
    }

    private static class SimpleMarshaller<T> extends Marshaller<T> {

        private final Function<ByteBuf, T> readMethod;
        private final EntryTransformer<ByteBuf, T, ByteBuf> writeMethod;

        public SimpleMarshaller(Function<ByteBuf, T> readMethod,
                                EntryTransformer<ByteBuf, T, ByteBuf> writeMethod) {
            this.readMethod = readMethod;
            this.writeMethod = writeMethod;

            Objects.requireNonNull(readMethod);
            Objects.requireNonNull(writeMethod);
        }

        @Override
        public T readFrom(ByteBuf buf) {
            return this.readMethod.apply(buf);
        }

        @Override
        public void writeTo(ByteBuf buf, T obj) {
            this.writeMethod.transformEntry(buf, obj);
        }

    }

    private static class StaticSimpleMarshaller<T> extends Marshaller<T> {

        private final Function<ByteBuf, T> readMethod;
        private final BiConsumer<ByteBuf, T> writeMethod;

        public StaticSimpleMarshaller(Function<ByteBuf, T> readMethod,
                                      BiConsumer<ByteBuf, T> writeMethod) {
            this.readMethod = readMethod;
            this.writeMethod = writeMethod;

            Objects.requireNonNull(readMethod);
            Objects.requireNonNull(writeMethod);
        }

        @Override
        public T readFrom(ByteBuf buf) {
            return this.readMethod.apply(buf);
        }

        @Override
        public void writeTo(ByteBuf buf, T obj) {
            this.writeMethod.accept(buf, obj);
        }

    }

    private static class EnumMarshaller<T extends Enum> extends Marshaller<T> {

        private final T[] values;

        public EnumMarshaller(Class<T> type) {
            this.values = type.getEnumConstants();
        }

        @Override
        public Marshaller<T> forType(Class<T> type) {
            return new EnumMarshaller<>(type);
        }

        @Override
        public T readFrom(ByteBuf buf) {
            return this.values[buf.readInt()];
        }

        @Override
        public void writeTo(ByteBuf buf, T obj) {
            buf.writeInt(obj.ordinal());
        }

    }


}
