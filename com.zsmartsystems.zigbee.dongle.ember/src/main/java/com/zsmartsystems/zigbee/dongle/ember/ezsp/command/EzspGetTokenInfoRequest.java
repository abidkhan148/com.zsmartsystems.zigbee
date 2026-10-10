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
 * Class to implement the Ember EZSP command <b>getTokenInfo</b>: the description of one entry of the NCP's
 * token table (EZSP 9 and later).
 *
 * @author Chris Jackson - Initial contribution of Java code generator
 */
public class EzspGetTokenInfoRequest extends EzspFrameRequest {
    public static final int FRAME_ID = 0x0101;

    /**
     * The index into the token table, 0 to getTokenCount - 1.
     */
    private int index;

    private EzspSerializer serializer;

    public EzspGetTokenInfoRequest() {
        frameId = FRAME_ID;
        serializer = new EzspSerializer();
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
        serializer.serializeUInt8(index);
        return serializer.getPayload();
    }

    @Override
    public String toString() {
        return "EzspGetTokenInfoRequest [networkId=" + networkId + ", index=" + index + ']';
    }
}
