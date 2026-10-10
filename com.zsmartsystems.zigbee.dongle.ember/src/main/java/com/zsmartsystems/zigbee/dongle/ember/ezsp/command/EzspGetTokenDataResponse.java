/**
 * Copyright (c) 2016-2026 by the respective copyright holders.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 */
package com.zsmartsystems.zigbee.dongle.ember.ezsp.command;

import com.zsmartsystems.zigbee.dongle.ember.ezsp.EzspFrameResponse;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EmberStatus;

/**
 * Class to implement the Ember EZSP command <b>getTokenData</b>. The status is one byte up to EZSP 13 and a
 * four byte sl_Status from EZSP 14; the data (a four byte length, then the bytes) follows only on success.
 *
 * @author Chris Jackson - Initial contribution of Java code generator
 */
public class EzspGetTokenDataResponse extends EzspFrameResponse {
    public static final int FRAME_ID = 0x0102;

    private EmberStatus status;

    private int[] tokenData;

    public EzspGetTokenDataResponse(int[] inputBuffer) {
        super(inputBuffer);
        status = deserializer.deserializeEmberStatus();
        if (status == EmberStatus.EMBER_SUCCESS) {
            int size = deserializer.deserializeUInt32();
            tokenData = deserializer.deserializeUInt8Array(size);
        }
    }

    public EmberStatus getStatus() {
        return status;
    }

    /**
     * @return the token's bytes, or null when the status was not success
     */
    public int[] getTokenData() {
        return tokenData;
    }

    @Override
    public String toString() {
        final StringBuilder builder = new StringBuilder(128);
        builder.append("EzspGetTokenDataResponse [networkId=");
        builder.append(networkId);
        builder.append(", status=");
        builder.append(status);
        builder.append(", tokenData=");
        if (tokenData == null) {
            builder.append("null");
        } else {
            for (int cnt = 0; cnt < tokenData.length; cnt++) {
                if (cnt > 0) {
                    builder.append(' ');
                }
                builder.append(String.format("%02X", tokenData[cnt]));
            }
        }
        builder.append(']');
        return builder.toString();
    }
}
