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
 * Class to implement the Ember EZSP command <b>getTokenData</b>: the bytes of one token, or of one element of
 * an indexed token (EZSP 9 and later).
 *
 * @author Chris Jackson - Initial contribution of Java code generator
 */
public class EzspGetTokenDataRequest extends EzspFrameRequest {
    public static final int FRAME_ID = 0x0102;

    /**
     * The NVM3 key of the token, as getTokenInfo reported it.
     */
    private int token;

    /**
     * The element of an indexed token; 0 for a token that is not indexed.
     */
    private int index;

    private EzspSerializer serializer;

    public EzspGetTokenDataRequest() {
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

    @Override
    public int[] serialize() {
        serializeHeader(serializer);
        serializer.serializeUInt32(token);
        serializer.serializeUInt32(index);
        return serializer.getPayload();
    }

    @Override
    public String toString() {
        return "EzspGetTokenDataRequest [networkId=" + networkId + ", token=" + String.format("%08X", token)
                + ", index=" + index + ']';
    }
}
