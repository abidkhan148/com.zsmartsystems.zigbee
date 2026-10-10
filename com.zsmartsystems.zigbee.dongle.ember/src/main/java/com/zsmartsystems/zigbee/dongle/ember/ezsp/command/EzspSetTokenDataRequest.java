/**
 * Copyright (c) 2016-2026 by the respective copyright holders.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 */
package com.zsmartsystems.zigbee.dongle.ember.ezsp.command;

import com.zsmartsystems.zigbee.dongle.ember.ezsp.EzspFrameRequest;
import com.zsmartsystems.zigbee.dongle.ember.internal.serializer.EzspSerializer;

/**
 * Class to implement the Ember EZSP command <b>setTokenData</b>: writes the bytes of one token, or of one
 * element of an indexed token (EZSP 9 and later). The NCP takes the new value at its next reset.
 *
 * @author Chris Jackson - Initial contribution of Java code generator
 */
public class EzspSetTokenDataRequest extends EzspFrameRequest {
    public static final int FRAME_ID = 0x0103;

    private int token;

    private int index;

    private int[] tokenData;

    private EzspSerializer serializer;

    public EzspSetTokenDataRequest() {
        frameId = FRAME_ID;
        serializer = new EzspSerializer();
    }

    public int getToken() {
        return token;
    }

    public void setToken(int token) {
        this.token = token;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int[] getTokenData() {
        return tokenData;
    }

    public void setTokenData(int[] tokenData) {
        this.tokenData = tokenData;
    }

    @Override
    public int[] serialize() {
        serializeHeader(serializer);
        serializer.serializeUInt32(token);
        serializer.serializeUInt32(index);
        serializer.serializeUInt32(tokenData.length);
        serializer.serializeUInt8Array(tokenData);
        return serializer.getPayload();
    }

    @Override
    public String toString() {
        final StringBuilder builder = new StringBuilder(128);
        builder.append("EzspSetTokenDataRequest [networkId=");
        builder.append(networkId);
        builder.append(", token=");
        builder.append(String.format("%08X", token));
        builder.append(", index=");
        builder.append(index);
        builder.append(", tokenData=");
        for (int cnt = 0; cnt < tokenData.length; cnt++) {
            if (cnt > 0) {
                builder.append(' ');
            }
            builder.append(String.format("%02X", tokenData[cnt]));
        }
        builder.append(']');
        return builder.toString();
    }
}
