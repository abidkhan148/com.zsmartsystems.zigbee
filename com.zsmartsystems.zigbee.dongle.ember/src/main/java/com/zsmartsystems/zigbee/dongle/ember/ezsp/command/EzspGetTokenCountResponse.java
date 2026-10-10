/**
 * Copyright (c) 2016-2026 by the respective copyright holders.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 */
package com.zsmartsystems.zigbee.dongle.ember.ezsp.command;

import com.zsmartsystems.zigbee.dongle.ember.ezsp.EzspFrameResponse;

/**
 * Class to implement the Ember EZSP command <b>getTokenCount</b>.
 *
 * @author Chris Jackson - Initial contribution of Java code generator
 */
public class EzspGetTokenCountResponse extends EzspFrameResponse {
    public static final int FRAME_ID = 0x0100;

    /**
     * The number of tokens in the NCP's token table.
     */
    private int count;

    public EzspGetTokenCountResponse(int[] inputBuffer) {
        super(inputBuffer);
        count = deserializer.deserializeUInt8();
    }

    public int getCount() {
        return count;
    }

    @Override
    public String toString() {
        return "EzspGetTokenCountResponse [networkId=" + networkId + ", count=" + count + ']';
    }
}
