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
 * Class to implement the Ember EZSP command <b>setTokenData</b>. The status is one byte up to EZSP 13 and a
 * four byte sl_Status from EZSP 14.
 *
 * @author Chris Jackson - Initial contribution of Java code generator
 */
public class EzspSetTokenDataResponse extends EzspFrameResponse {
    public static final int FRAME_ID = 0x0103;

    private EmberStatus status;

    public EzspSetTokenDataResponse(int[] inputBuffer) {
        super(inputBuffer);
        status = deserializer.deserializeEmberStatus();
    }

    public EmberStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "EzspSetTokenDataResponse [networkId=" + networkId + ", status=" + status + ']';
    }
}
