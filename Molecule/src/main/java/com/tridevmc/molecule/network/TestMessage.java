package com.tridevmc.molecule.network;

import com.google.common.collect.Maps;
import com.tridevmc.compound.network.message.Message;
import com.tridevmc.molecule.Molecule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.apache.commons.lang3.builder.MultilineRecursiveToStringStyle;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TestMessage extends Message {

    public float myFloat;
    public double myDouble;
    public byte myByte;
    public short myShort;
    public int myInt;
    public long myLong;

    public boolean myBoolean;
    public boolean myOtherBoolean;
    public char myChar;
    public String myString;

    public ItemStack myItemStack;
    public CompoundTag myTag;
    public BlockPos myPos;

    public Direction myFacing;

    public ItemStack myEmptyItemStack;
    public ItemStack myEnchantedItemStack;

    public ItemStack[] myItemStackArray;
    public String[] myStringArray;
    public int[] myIntArray;
    public boolean[] myBooleanArray;
    public byte[] myByteArray;
    public short[] myShortArray;
    public long[] myLongArray;
    public float[] myFloatArray;
    public double[] myDoubleArray;
    public char[] myCharArray;
    public Direction[] myFacingArray;

    public List<ItemStack> myItemStackList;
    public List<String> myStringList;
    public List<String> myEmptyList;
    public List<BlockPos> myPosList;
    public List<Direction> myFacingList;

    public Set<String> myStringSet;
    public Set<Direction> myFacingSet;
    public Map<String, Integer> myIntMap;
    public Map<Direction, BlockPos> myPosMap;
    public Map<String, List<ItemStack>> myNestedMap;
    public List<String>[] myListArray;

    public TestMessage() {
    }

    public TestMessage(RegistryAccess registries) {
        this.myFloat = Float.MAX_VALUE;
        this.myDouble = Double.MAX_VALUE;
        this.myByte = Byte.MAX_VALUE;
        this.myShort = Short.MAX_VALUE;
        this.myInt = Integer.MAX_VALUE;
        this.myLong = Long.MAX_VALUE;

        this.myBoolean = true;
        this.myOtherBoolean = false;
        this.myChar = 'a';
        this.myString = "haha YES";

        this.myItemStack = Items.TRIDENT.getDefaultInstance();
        this.myTag = new CompoundTag();
        this.myTag.putFloat("Float", 4F);
        var rand = RandomSource.create();
        this.myPos = new BlockPos(rand.nextInt(511), rand.nextInt(255), rand.nextInt(511));
        this.myFacing = Direction.getRandom(rand);

        this.myEmptyItemStack = ItemStack.EMPTY;
        this.myEnchantedItemStack = Items.TRIDENT.getDefaultInstance();
        this.myEnchantedItemStack.enchant(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOYALTY), 3);

        this.myItemStackArray = new ItemStack[]{new ItemStack(Items.APPLE, 5), ItemStack.EMPTY, this.myEnchantedItemStack};
        this.myStringArray = new String[]{"haha", "YES"};
        this.myIntArray = new int[]{1, -2, Integer.MAX_VALUE};
        this.myBooleanArray = new boolean[]{true, false, true};
        this.myByteArray = new byte[]{1, -2, Byte.MAX_VALUE};
        this.myShortArray = new short[]{1, -2, Short.MAX_VALUE};
        this.myLongArray = new long[]{1, -2, Long.MAX_VALUE};
        this.myFloatArray = new float[]{1.5F, -2F, Float.MAX_VALUE};
        this.myDoubleArray = new double[]{1.5, -2, Double.MAX_VALUE};
        this.myCharArray = new char[]{'a', 'b'};
        this.myFacingArray = new Direction[]{Direction.UP, Direction.WEST};

        this.myItemStackList = List.of(this.myItemStackArray);
        this.myStringList = List.of(this.myStringArray);
        this.myEmptyList = List.of();
        this.myPosList = List.of(this.myPos, this.myPos.above());
        this.myFacingList = List.of(this.myFacingArray);

        this.myStringSet = Set.of(this.myStringArray);
        this.myFacingSet = Set.of(this.myFacingArray);
        this.myIntMap = Map.of("one", 1, "two", 2);
        this.myPosMap = Map.of(Direction.UP, this.myPos.above(), Direction.WEST, this.myPos.west());
        this.myNestedMap = Map.of("stacks", this.myItemStackList, "empty", List.of());
        this.myListArray = new List[]{this.myStringList, this.myEmptyList};

        Molecule.LOG.info("Sending {}, {}", this.getClass().getName(), this.toString());
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, new MultilineRecursiveToStringStyle())
                .append("myFloat", this.myFloat)
                .append("myDouble", this.myDouble)
                .append("myByte", this.myByte)
                .append("myShort", this.myShort)
                .append("myInt", this.myInt)
                .append("myLong", this.myLong)
                .append("myBoolean", this.myBoolean)
                .append("myOtherBoolean", this.myOtherBoolean)
                .append("myChar", this.myChar)
                .append("myString", this.myString)
                .append("myItemStack", this.myItemStack.getItem() + ":" + this.myItemStack.getDamageValue())
                .append("myTag", this.myTag)
                .append("myPos", this.myPos)
                .append("myFacing", this.myFacing.toString())
                .append("myEmptyItemStack", this.describe(this.myEmptyItemStack))
                .append("myEnchantedItemStack", this.describe(this.myEnchantedItemStack))
                .append("myItemStackArray", this.describe(List.of(this.myItemStackArray)))
                .append("myStringArray", Arrays.toString(this.myStringArray))
                .append("myIntArray", Arrays.toString(this.myIntArray))
                .append("myBooleanArray", Arrays.toString(this.myBooleanArray))
                .append("myByteArray", Arrays.toString(this.myByteArray))
                .append("myShortArray", Arrays.toString(this.myShortArray))
                .append("myLongArray", Arrays.toString(this.myLongArray))
                .append("myFloatArray", Arrays.toString(this.myFloatArray))
                .append("myDoubleArray", Arrays.toString(this.myDoubleArray))
                .append("myCharArray", Arrays.toString(this.myCharArray))
                .append("myFacingArray", Arrays.toString(this.myFacingArray))
                .append("myItemStackList", this.describe(this.myItemStackList))
                .append("myStringList", this.myStringList.toString())
                .append("myEmptyList", this.myEmptyList.toString())
                .append("myPosList", this.myPosList.toString())
                .append("myFacingList", this.myFacingList.toString())
                .append("myStringSet", this.myStringSet.toString())
                .append("myFacingSet", this.myFacingSet.toString())
                .append("myIntMap", this.myIntMap.toString())
                .append("myPosMap", this.myPosMap.toString())
                .append("myNestedMap", Maps.transformValues(this.myNestedMap, this::describe).toString())
                .append("myListArray", Arrays.toString(this.myListArray))
                .toString();
    }

    private String describe(ItemStack stack) {
        return stack + " " + stack.getComponentsPatch();
    }

    private String describe(List<ItemStack> stacks) {
        return stacks.stream().map(this::describe).toList().toString();
    }

    @Override
    public void handle(Player player) {
        Molecule.LOG.info("Received {}, {}", this.getClass().getName(), this.toString());
    }

}
