/**
 * Copyright (c) 2016-2026 by the respective copyright holders.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 */
package com.zsmartsystems.zigbee.dongle.ember.ezsp.command;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.zsmartsystems.zigbee.IeeeAddress;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.EzspFrame;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.EzspFrameTest;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EmberKeyData;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EmberStatus;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EmberTokenInfo;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EzspSecurityManagerContext;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EzspSecurityManagerKeyType;

/**
 * The NCP token table over EZSP (getTokenCount, getTokenInfo, getTokenData, setTokenData, resetNode, from
 * EZSP 9) and the Security Manager's importKey, as bellows (ezsp/v9/commands.py) and zigbee-herdsman
 * exchange them: the status one byte at EZSP 13 and four at EZSP 14, the data only after a success.
 */
public class EzspTokenFramesTest extends EzspFrameTest {

    @AfterEach
    public void resetVersion() {
        EzspFrame.setEzspVersion(4);
    }

    /** A serialised request without its sequence number, which comes from a counter shared by every request. */
    private int[] body(int[] serialized) {
        return Arrays.copyOfRange(serialized, 1, serialized.length);
    }

    @Test
    public void requestsCarryTheirIdsAndFields() {
        EzspFrame.setEzspVersion(14);
        assertArrayEquals(getPacketData("00 01 00 01"), body(new EzspGetTokenCountRequest().serialize()));

        EzspGetTokenInfoRequest info = new EzspGetTokenInfoRequest();
        info.setIndex(7);
        assertArrayEquals(getPacketData("00 01 01 01 07"), body(info.serialize()));

        EzspGetTokenDataRequest data = new EzspGetTokenDataRequest();
        data.setToken(0x0001E563);
        data.setIndex(0);
        assertArrayEquals(getPacketData("00 01 02 01 63 E5 01 00 00 00 00 00"), body(data.serialize()));

        EzspSetTokenDataRequest set = new EzspSetTokenDataRequest();
        set.setToken(0x00010580);
        set.setIndex(3);
        set.setTokenData(new int[] { 0xAA, 0xBB, 0xCC });
        assertArrayEquals(getPacketData("00 01 03 01 80 05 01 00 03 00 00 00 03 00 00 00 AA BB CC"),
                body(set.serialize()));

        assertArrayEquals(getPacketData("00 01 04 01"), body(new EzspResetNodeRequest().serialize()));
    }

    @Test
    public void tokenCountAndInfoAtBothStatusWidths() {
        EzspFrame.setEzspVersion(14);
        EzspGetTokenCountResponse count = new EzspGetTokenCountResponse(getPacketData("01 80 01 00 01 2A"));
        assertEquals(42, count.getCount());

        EzspGetTokenInfoResponse info = new EzspGetTokenInfoResponse(
                getPacketData("02 80 01 01 01 00 00 00 00 63 E5 01 00 01 00 04 01"));
        assertEquals(EmberStatus.EMBER_SUCCESS, info.getStatus());
        EmberTokenInfo token = info.getTokenInfo();
        assertEquals(0x0001E563, token.getNvm3Key());
        assertTrue(token.isCounter());
        assertFalse(token.isIndexed());
        assertEquals(4, token.getSize());
        assertEquals(1, token.getArraySize());

        EzspGetTokenInfoResponse indexed = new EzspGetTokenInfoResponse(
                getPacketData("02 80 01 01 01 00 00 00 00 80 05 01 00 00 01 0C 40"));
        assertTrue(indexed.getTokenInfo().isIndexed());
        assertEquals(12, indexed.getTokenInfo().getSize());
        assertEquals(64, indexed.getTokenInfo().getArraySize());

        // A failed status (SL_STATUS_INVALID_INDEX 0x0023) carries no info.
        EzspGetTokenInfoResponse bad = new EzspGetTokenInfoResponse(getPacketData("02 80 01 01 01 23 00 00 00"));
        assertFalse(bad.getStatus() == EmberStatus.EMBER_SUCCESS);
        assertNull(bad.getTokenInfo());

        EzspFrame.setEzspVersion(13);
        EzspGetTokenInfoResponse legacy = new EzspGetTokenInfoResponse(
                getPacketData("02 80 01 01 01 00 63 E5 01 00 01 00 04 01"));
        assertEquals(EmberStatus.EMBER_SUCCESS, legacy.getStatus());
        assertEquals(0x0001E563, legacy.getTokenInfo().getNvm3Key());

        // EZSP 19 (EmberZNet 9.1): the size is four bytes. The bench's 9.1.1 stick answers the key table
        // entry as 25 bytes, 12 of them, and the trust centre token as 26 bytes.
        EzspFrame.setEzspVersion(19);
        EzspGetTokenInfoResponse wide = new EzspGetTokenInfoResponse(
                getPacketData("02 80 01 01 01 00 00 00 00 00 06 01 00 00 01 19 00 00 00 0C"));
        assertEquals(0x00010600, wide.getTokenInfo().getNvm3Key());
        assertFalse(wide.getTokenInfo().isCounter());
        assertTrue(wide.getTokenInfo().isIndexed());
        assertEquals(25, wide.getTokenInfo().getSize());
        assertEquals(12, wide.getTokenInfo().getArraySize());
        EzspGetTokenInfoResponse tc = new EzspGetTokenInfoResponse(
                getPacketData("02 80 01 01 01 00 00 00 00 24 E1 01 00 00 00 1A 00 00 00 01"));
        assertEquals(26, tc.getTokenInfo().getSize());
        assertEquals(1, tc.getTokenInfo().getArraySize());
    }

    @Test
    public void tokenDataOnlyAfterSuccess() {
        EzspFrame.setEzspVersion(14);
        EzspGetTokenDataResponse data = new EzspGetTokenDataResponse(
                getPacketData("03 80 01 02 01 00 00 00 00 04 00 00 00 10 27 00 00"));
        assertEquals(EmberStatus.EMBER_SUCCESS, data.getStatus());
        assertArrayEquals(new int[] { 0x10, 0x27, 0x00, 0x00 }, data.getTokenData());

        EzspGetTokenDataResponse failed = new EzspGetTokenDataResponse(getPacketData("03 80 01 02 01 01 00 00 00"));
        assertEquals(EmberStatus.EMBER_ERR_FATAL, failed.getStatus());
        assertNull(failed.getTokenData());

        EzspSetTokenDataResponse set = new EzspSetTokenDataResponse(getPacketData("04 80 01 03 01 00 00 00 00"));
        assertEquals(EmberStatus.EMBER_SUCCESS, set.getStatus());

        EzspFrame.setEzspVersion(13);
        EzspGetTokenDataResponse legacy = new EzspGetTokenDataResponse(
                getPacketData("03 80 01 02 01 00 02 00 00 00 AB CD"));
        assertArrayEquals(new int[] { 0xAB, 0xCD }, legacy.getTokenData());
        EzspSetTokenDataResponse legacySet = new EzspSetTokenDataResponse(getPacketData("04 80 01 03 01 00"));
        assertEquals(EmberStatus.EMBER_SUCCESS, legacySet.getStatus());

        EzspResetNodeResponse reset = new EzspResetNodeResponse(getPacketData("05 80 01 04 01"));
        assertEquals(0x0104, reset.getFrameId());
    }

    @Test
    public void importKeyCarriesTheContextAndAFourByteStatus() {
        EzspFrame.setEzspVersion(14);
        EzspSecurityManagerContext context = new EzspSecurityManagerContext();
        context.setKeyType(EzspSecurityManagerKeyType.APP_LINK);
        context.setKeyIndex(2);
        context.setFlags(0x01);
        context.setEui64(new IeeeAddress("0000000000000000"));
        EzspImportKeyRequest request = new EzspImportKeyRequest();
        request.setContext(context);
        EmberKeyData key = new EmberKeyData();
        key.setContents(new int[] { 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D,
                0x0E, 0x0F, 0x10 });
        request.setKey(key);
        assertArrayEquals(getPacketData("00 01 15 01 04 02 00 00 00 00 00 00 00 00 00 00 00 01 00 00 00 00"
                + " 01 02 03 04 05 06 07 08 09 0A 0B 0C 0D 0E 0F 10"), body(request.serialize()));

        EzspImportKeyResponse ok = new EzspImportKeyResponse(getPacketData("06 80 01 15 01 00 00 00 00"));
        assertEquals(0, ok.getSlStatus());
        EzspImportKeyResponse bad = new EzspImportKeyResponse(getPacketData("06 80 01 15 01 21 00 00 00"));
        assertEquals(0x21, bad.getSlStatus());
    }
}
