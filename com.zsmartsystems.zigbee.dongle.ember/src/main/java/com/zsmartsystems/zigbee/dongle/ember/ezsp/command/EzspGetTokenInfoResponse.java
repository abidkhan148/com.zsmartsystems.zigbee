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
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EmberTokenInfo;

/**
 * Class to implement the Ember EZSP command <b>getTokenInfo</b>. The status is one byte up to EZSP 13 and a
 * four byte sl_Status from EZSP 14; the token info follows only on success.
 *
 * @author Chris Jackson - Initial contribution of Java code generator
 */
public class EzspGetTokenInfoResponse extends EzspFrameResponse {
    public static final int FRAME_ID = 0x0101;

    private EmberStatus status;

    private EmberTokenInfo tokenInfo;

    public EzspGetTokenInfoResponse(int[] inputBuffer) {
        super(inputBuffer);
        status = deserializer.deserializeEmberStatus();
        if (status == EmberStatus.EMBER_SUCCESS) {
            tokenInfo = new EmberTokenInfo(deserializer);
        }
    }

    public EmberStatus getStatus() {
        return status;
    }

    /**
     * @return the token's description, or null when the status was not success
     */
    public EmberTokenInfo getTokenInfo() {
        return tokenInfo;
    }

    @Override
    public String toString() {
        return "EzspGetTokenInfoResponse [networkId=" + networkId + ", status=" + status + ", tokenInfo=" + tokenInfo
                + ']';
    }
}
