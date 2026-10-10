/**
 * Copyright (c) 2016-2026 by the respective copyright holders.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 */
package com.zsmartsystems.zigbee.dongle.ember.ezsp.structure;

import com.zsmartsystems.zigbee.dongle.ember.ezsp.EzspFrame;
import com.zsmartsystems.zigbee.dongle.ember.internal.serializer.EzspDeserializer;

/**
 * Class to implement the Ember Structure <b>EmberTokenInfo</b>: one entry of the NCP's token table, as
 * answered by <b>getTokenInfo</b> (EZSP 9 and later).
 * <p>
 * The size is one byte up to EZSP 18 and four bytes from EZSP 19 (EmberZNet 9.1, Simplicity SDK 2025.12,
 * sl_zigbee_token_info_t), as bellows' SlZigbeeTokenInfo has it; the bench's 9.1.1 stick answers so.
 *
 * @author Chris Jackson - Initial contribution of Java code generator
 */
public class EmberTokenInfo {

    /**
     * The NVM3 key of the token.
     * <p>
     * EZSP type is <i>uint32_t</i> - Java type is {@link int}
     */
    private int nvm3Key;

    /**
     * True when the token is a counter.
     */
    private boolean counter;

    /**
     * True when the token is indexed (an array).
     */
    private boolean indexed;

    /**
     * The size of the token, or of one element of an indexed token, in bytes.
     */
    private int size;

    /**
     * The number of elements: 1 for a token that is not indexed.
     */
    private int arraySize;

    public EmberTokenInfo() {
    }

    public EmberTokenInfo(EzspDeserializer deserializer) {
        deserialize(deserializer);
    }

    public int getNvm3Key() {
        return nvm3Key;
    }

    public void setNvm3Key(int nvm3Key) {
        this.nvm3Key = nvm3Key;
    }

    public boolean isCounter() {
        return counter;
    }

    public void setCounter(boolean counter) {
        this.counter = counter;
    }

    public boolean isIndexed() {
        return indexed;
    }

    public void setIndexed(boolean indexed) {
        this.indexed = indexed;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getArraySize() {
        return arraySize;
    }

    public void setArraySize(int arraySize) {
        this.arraySize = arraySize;
    }

    /**
     * Deserialise the contents of the EZSP structure.
     *
     * @param deserializer the {@link EzspDeserializer} used to deserialize
     */
    public void deserialize(EzspDeserializer deserializer) {
        nvm3Key = deserializer.deserializeUInt32();
        counter = deserializer.deserializeBool();
        indexed = deserializer.deserializeBool();
        if (EzspFrame.getEzspVersion() >= EzspFrame.EZSP_FIRST_WIDE_TOKEN_SIZE_VERSION) {
            size = deserializer.deserializeUInt32();
        } else {
            size = deserializer.deserializeUInt8();
        }
        arraySize = deserializer.deserializeUInt8();
    }

    @Override
    public String toString() {
        final StringBuilder builder = new StringBuilder(96);
        builder.append("EmberTokenInfo [nvm3Key=");
        builder.append(String.format("%08X", nvm3Key));
        builder.append(", counter=");
        builder.append(counter);
        builder.append(", indexed=");
        builder.append(indexed);
        builder.append(", size=");
        builder.append(size);
        builder.append(", arraySize=");
        builder.append(arraySize);
        builder.append(']');
        return builder.toString();
    }
}
