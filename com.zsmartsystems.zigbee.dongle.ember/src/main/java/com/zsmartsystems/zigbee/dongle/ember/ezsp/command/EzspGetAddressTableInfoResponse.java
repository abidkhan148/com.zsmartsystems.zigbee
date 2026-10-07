/**
 * Copyright (c) 2016-2026 by the respective copyright holders.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 */
package com.zsmartsystems.zigbee.dongle.ember.ezsp.command;

import com.zsmartsystems.zigbee.IeeeAddress;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.EzspFrameResponse;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EmberStatus;

/**
 * Class to implement the Ember EZSP command <b>getAddressTableInfo</b>.
 * <p>
 * The EUI64 and node id of an address table entry. EZSP 14 (EmberZNet 8.0) and later only; see
 * {@link EzspGetAddressTableInfoRequest}.
 */
public class EzspGetAddressTableInfoResponse extends EzspFrameResponse {
    public static final int FRAME_ID = 0x5E;

    /**
     * The node id of an address table entry that is not in use.
     */
    public static final int TABLE_ENTRY_UNUSED_NODE_ID = 0xFFFF;

    /**
     * The node id of an entry whose EUI64 is valid but whose short id is not known yet.
     */
    public static final int UNKNOWN_NODE_ID = 0xFFFD;

    /**
     * The node id of an entry whose EUI64 is valid and whose short id is being discovered.
     */
    public static final int DISCOVERY_ACTIVE_NODE_ID = 0xFFFC;

    /**
     * An sl_Status: success, or why the entry could not be read.
     */
    private EmberStatus status;

    /**
     * The short id of the entry: a node id, or one of {@link #TABLE_ENTRY_UNUSED_NODE_ID},
     * {@link #UNKNOWN_NODE_ID} and {@link #DISCOVERY_ACTIVE_NODE_ID}.
     * <p>
     * EZSP type is <i>EmberNodeId</i> - Java type is {@link int}
     */
    private int nodeId;

    /**
     * The EUI64 of the entry.
     * <p>
     * EZSP type is <i>EmberEUI64</i> - Java type is {@link IeeeAddress}
     */
    private IeeeAddress eui64;

    /**
     * Response and Handler constructor
     */
    public EzspGetAddressTableInfoResponse(int[] inputBuffer) {
        // Super creates deserializer and reads header fields
        super(inputBuffer);

        // Deserialize the fields
        status = deserializer.deserializeEmberStatus();
        nodeId = deserializer.deserializeUInt16();
        eui64 = deserializer.deserializeEmberEui64();
    }

    /**
     * Success, or why the entry could not be read.
     *
     * @return the {@link EmberStatus}
     */
    public EmberStatus getStatus() {
        return status;
    }

    /**
     * The short id of the entry, or one of the three markers.
     *
     * @return the current nodeId as {@link int}
     */
    public int getNodeId() {
        return nodeId;
    }

    /**
     * The EUI64 of the entry.
     *
     * @return the current eui64 as {@link IeeeAddress}
     */
    public IeeeAddress getEui64() {
        return eui64;
    }

    @Override
    public String toString() {
        final StringBuilder builder = new StringBuilder(110);
        builder.append("EzspGetAddressTableInfoResponse [networkId=");
        builder.append(networkId);
        builder.append(", status=");
        builder.append(status);
        builder.append(", nodeId=");
        builder.append(String.format("%04X", nodeId));
        builder.append(", eui64=");
        builder.append(eui64);
        builder.append(']');
        return builder.toString();
    }
}
