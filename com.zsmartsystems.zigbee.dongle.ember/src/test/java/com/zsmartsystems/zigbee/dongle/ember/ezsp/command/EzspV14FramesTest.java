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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.zsmartsystems.zigbee.IeeeAddress;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.EzspFrame;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.EzspFrameResponse;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.EzspFrameTest;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EmberApsFrame;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EmberIncomingMessageType;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EmberOutgoingMessageType;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EmberStatus;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.EzspStatus;
import com.zsmartsystems.zigbee.dongle.ember.ezsp.structure.SlStatus;

/**
 * The wire shapes EZSP 14 (EmberZNet 8.0) changed, checked against the frames bellows and zigbee-herdsman
 * exchange with such an NCP: every status four bytes of sl_Status, the send and the two message handlers
 * reshaped, leaveNetwork with its option, the empty answers that gained a status, and the address table frame
 * that replaced two. The same frames at EZSP 13 keep their old shape.
 */
public class EzspV14FramesTest extends EzspFrameTest {

    /** profile 0104, cluster 0402, endpoints 1 and 1, no options, group 0, sequence 7B. */
    private static final String APS = "04 01 02 04 01 01 00 00 00 00 7B";

    @AfterEach
    public void resetVersion() {
        EzspFrame.setEzspVersion(4);
    }

    /** A serialised request without its sequence number, which comes from a counter shared by every request. */
    private int[] body(int[] serialized) {
        return Arrays.copyOfRange(serialized, 1, serialized.length);
    }

    private EmberApsFrame apsFrame() {
        EmberApsFrame apsFrame = new EmberApsFrame();
        apsFrame.setProfileId(0x0104);
        apsFrame.setClusterId(0x0402);
        apsFrame.setSourceEndpoint(1);
        apsFrame.setDestinationEndpoint(1);
        apsFrame.setGroupId(0);
        apsFrame.setSequence(0x7B);
        return apsFrame;
    }

    @Test
    public void versionRange() {
        assertEquals(19, EzspFrame.EZSP_MAX_VERSION);
        assertTrue(EzspFrame.setEzspVersion(19));
        assertEquals(19, EzspFrame.getEzspVersion());
        assertFalse(EzspFrame.setEzspVersion(20));
        assertEquals(19, EzspFrame.getEzspVersion());
        assertTrue(EzspFrame.setEzspVersion(13));
    }

    @Test
    public void slStatusMapsToEmberStatus() {
        assertEquals(EmberStatus.EMBER_SUCCESS, SlStatus.getSlStatus(0x0000).toEmberStatus());
        assertEquals(EmberStatus.EMBER_NETWORK_UP, SlStatus.getSlStatus(0x0015).toEmberStatus());
        assertEquals(EmberStatus.EMBER_NETWORK_DOWN, SlStatus.getSlStatus(0x0016).toEmberStatus());
        assertEquals(EmberStatus.EMBER_NOT_JOINED, SlStatus.getSlStatus(0x0017).toEmberStatus());
        assertEquals(EmberStatus.EMBER_DELIVERY_FAILED, SlStatus.getSlStatus(0x0C02).toEmberStatus());
        assertEquals(EmberStatus.EMBER_PRECONFIGURED_KEY_REQUIRED, SlStatus.getSlStatus(0x0C1D).toEmberStatus());
        assertEquals(EmberStatus.EMBER_OPERATION_IN_PROGRESS, SlStatus.getSlStatus(0x0005).toEmberStatus());
        // A code with no counterpart is a failure, never success.
        assertEquals(SlStatus.UNKNOWN, SlStatus.getSlStatus(0x7777));
        assertEquals(EmberStatus.UNKNOWN, SlStatus.getSlStatus(0x7777).toEmberStatus());
        assertEquals(EmberStatus.UNKNOWN, SlStatus.ISR.toEmberStatus());
        assertEquals(EzspStatus.EZSP_SUCCESS, SlStatus.OK.toEzspStatus());
        assertNotEquals(EzspStatus.EZSP_SUCCESS, SlStatus.INVALID_PARAMETER.toEzspStatus());
    }

    @Test
    public void statusIsFourBytesFrom14() {
        EzspFrame.setEzspVersion(14);
        EzspSendUnicastResponse ok = new EzspSendUnicastResponse(getPacketData("02 80 01 34 00 00 00 00 00 9E"));
        assertEquals(EmberStatus.EMBER_SUCCESS, ok.getStatus());
        assertEquals(0x9E, ok.getSequence());

        EzspSendUnicastResponse failed = new EzspSendUnicastResponse(getPacketData("02 80 01 34 00 02 0C 00 00 9E"));
        assertEquals(EmberStatus.EMBER_DELIVERY_FAILED, failed.getStatus());
        assertEquals(0x9E, failed.getSequence());

        EzspStackStatusHandler up = new EzspStackStatusHandler(getPacketData("03 90 01 19 00 15 00 00 00"));
        assertEquals(EmberStatus.EMBER_NETWORK_UP, up.getStatus());
        EzspStackStatusHandler odd = new EzspStackStatusHandler(getPacketData("03 90 01 19 00 59 05 00 00"));
        assertNotEquals(EmberStatus.EMBER_SUCCESS, odd.getStatus());

        // EzspStatus too
        EzspSetConfigurationValueResponse set = new EzspSetConfigurationValueResponse(
                getPacketData("05 80 01 53 00 00 00 00 00"));
        assertEquals(EzspStatus.EZSP_SUCCESS, set.getStatus());
        EzspSetConfigurationValueResponse bad = new EzspSetConfigurationValueResponse(
                getPacketData("05 80 01 53 00 21 00 00 00"));
        assertNotEquals(EzspStatus.EZSP_SUCCESS, bad.getStatus());

        // and still one byte at 13
        EzspFrame.setEzspVersion(13);
        EzspSendUnicastResponse old = new EzspSendUnicastResponse(getPacketData("02 80 01 34 00 00 9E"));
        assertEquals(EmberStatus.EMBER_SUCCESS, old.getStatus());
        assertEquals(0x9E, old.getSequence());
    }

    @Test
    public void bootloaderStatusStaysOneByte() {
        EzspFrame.setEzspVersion(19);
        EzspLaunchStandaloneBootloaderResponse response = new EzspLaunchStandaloneBootloaderResponse(
                getPacketData("04 80 01 8F 00 00"));
        assertEquals(EzspStatus.EZSP_SUCCESS, response.getStatus());
    }

    @Test
    public void incomingMessageAt14() {
        EzspFrame.setEzspVersion(14);
        EzspIncomingMessageHandler handler = new EzspIncomingMessageHandler(getPacketData(
                "01 90 01 45 00 00 " + APS + " 34 12 01 02 03 04 05 06 07 08 FF FE F0 CE 78 56 34 12 03 18 05 01"));
        assertEquals(EmberIncomingMessageType.EMBER_INCOMING_UNICAST, handler.getType());
        assertEquals(0x0402, handler.getApsFrame().getClusterId());
        assertEquals(0x1234, handler.getSender());
        assertEquals(new IeeeAddress("0807060504030201"), handler.getSenderEui64());
        assertEquals(0xFF, handler.getBindingIndex());
        assertEquals(0xFE, handler.getAddressIndex());
        assertEquals(0xF0, handler.getLastHopLqi());
        assertEquals(-50, handler.getLastHopRssi());
        assertEquals(0x12345678, handler.getLastHopTimestamp());
        assertArrayEquals(new int[] { 0x18, 0x05, 0x01 }, handler.getMessageContents());
    }

    @Test
    public void incomingMessageAt13() {
        EzspFrame.setEzspVersion(13);
        EzspIncomingMessageHandler handler = new EzspIncomingMessageHandler(getPacketData(
                "01 90 01 45 00 00 " + APS + " F0 CE 34 12 FF FE 03 18 05 01"));
        assertEquals(0x1234, handler.getSender());
        assertNull(handler.getSenderEui64());
        assertEquals(0xF0, handler.getLastHopLqi());
        assertEquals(-50, handler.getLastHopRssi());
        assertEquals(0xFF, handler.getBindingIndex());
        assertArrayEquals(new int[] { 0x18, 0x05, 0x01 }, handler.getMessageContents());
    }

    @Test
    public void messageSentAt14() {
        EzspFrame.setEzspVersion(14);
        EzspMessageSentHandler handler = new EzspMessageSentHandler(getPacketData(
                "06 90 01 3F 00 00 00 00 00 00 34 12 " + APS + " 05 00 00"));
        assertEquals(EmberStatus.EMBER_SUCCESS, handler.getStatus());
        assertEquals(EmberOutgoingMessageType.EMBER_OUTGOING_DIRECT, handler.getType());
        assertEquals(0x1234, handler.getIndexOrDestination());
        assertEquals(0x0402, handler.getApsFrame().getClusterId());
        assertEquals(5, handler.getMessageTag());
        assertEquals(0, handler.getMessageContents().length);

        EzspMessageSentHandler failed = new EzspMessageSentHandler(getPacketData(
                "06 90 01 3F 00 02 0C 00 00 00 34 12 " + APS + " 05 01 00"));
        assertEquals(EmberStatus.EMBER_DELIVERY_FAILED, failed.getStatus());
        assertEquals(0x0105, failed.getMessageTag());
    }

    @Test
    public void sendUnicastAt14() {
        EzspFrame.setEzspVersion(14);
        EzspSendUnicastRequest request = new EzspSendUnicastRequest();
        request.setType(EmberOutgoingMessageType.EMBER_OUTGOING_DIRECT);
        request.setIndexOrDestination(0x1234);
        request.setApsFrame(apsFrame());
        request.setMessageTag(0x99);
        request.setMessageContents(new int[] { 0x18, 0x05, 0x01 });
        assertArrayEquals(getPacketData("00 01 34 00 00 34 12 " + APS + " 99 00 03 18 05 01"), body(request.serialize()));

        EzspFrame.setEzspVersion(13);
        request = new EzspSendUnicastRequest();
        request.setType(EmberOutgoingMessageType.EMBER_OUTGOING_DIRECT);
        request.setIndexOrDestination(0x1234);
        request.setApsFrame(apsFrame());
        request.setMessageTag(0x99);
        request.setMessageContents(new int[] { 0x18, 0x05, 0x01 });
        assertArrayEquals(getPacketData("00 01 34 00 00 34 12 " + APS + " 99 03 18 05 01"), body(request.serialize()));
    }

    @Test
    public void sendBroadcastAt14() {
        EzspFrame.setEzspVersion(14);
        EzspSendBroadcastRequest request = new EzspSendBroadcastRequest();
        request.setDestination(0xFFFD);
        request.setApsFrame(apsFrame());
        request.setRadius(30);
        request.setMessageTag(5);
        request.setMessageContents(new int[] {});
        assertArrayEquals(getPacketData("00 01 36 00 FF FF FD FF 00 " + APS + " 1E 05 00 00"), body(request.serialize()));

        EzspFrame.setEzspVersion(13);
        request = new EzspSendBroadcastRequest();
        request.setDestination(0xFFFD);
        request.setApsFrame(apsFrame());
        request.setRadius(30);
        request.setMessageTag(5);
        request.setMessageContents(new int[] {});
        assertArrayEquals(getPacketData("00 01 36 00 FD FF " + APS + " 1E 05 00"), body(request.serialize()));
    }

    @Test
    public void sendMulticastAt14() {
        EzspFrame.setEzspVersion(14);
        EzspSendMulticastRequest request = new EzspSendMulticastRequest();
        request.setApsFrame(apsFrame());
        request.setHops(12);
        request.setNonmemberRadius(7);
        request.setMessageTag(7);
        request.setMessageContents(new int[] {});
        assertArrayEquals(getPacketData("00 01 38 00 " + APS + " 0C FD FF FF FF 00 07 00 00"), body(request.serialize()));

        EzspFrame.setEzspVersion(13);
        request = new EzspSendMulticastRequest();
        request.setApsFrame(apsFrame());
        request.setHops(12);
        request.setNonmemberRadius(7);
        request.setMessageTag(7);
        request.setMessageContents(new int[] {});
        assertArrayEquals(getPacketData("00 01 38 00 " + APS + " 0C 07 07 00"), body(request.serialize()));
    }

    @Test
    public void leaveNetworkCarriesOptionFrom14() {
        EzspFrame.setEzspVersion(14);
        assertArrayEquals(getPacketData("00 01 20 00 00"), body(new EzspLeaveNetworkRequest().serialize()));
        EzspFrame.setEzspVersion(13);
        assertArrayEquals(getPacketData("00 01 20 00"), body(new EzspLeaveNetworkRequest().serialize()));
    }

    @Test
    public void rejoinCarriesReasonAndNodeTypeFrom14() {
        EzspFrame.setEzspVersion(14);
        EzspFindAndRejoinNetworkRequest request = new EzspFindAndRejoinNetworkRequest();
        request.setHaveCurrentNetworkKey(true);
        request.setChannelMask(0x07FFF800);
        assertArrayEquals(getPacketData("00 01 21 00 01 00 F8 FF 07 FF 00"), body(request.serialize()));
        // A request serialises into its own buffer once; a second call appends, so build it again.
        EzspFrame.setEzspVersion(13);
        request = new EzspFindAndRejoinNetworkRequest();
        request.setHaveCurrentNetworkKey(true);
        request.setChannelMask(0x07FFF800);
        assertArrayEquals(getPacketData("00 01 21 00 01 00 F8 FF 07"), body(request.serialize()));
    }

    @Test
    public void emptyAnswersGainedAStatus() {
        EzspFrame.setEzspVersion(14);
        assertEquals(EmberStatus.EMBER_SUCCESS,
                new EzspSetExtendedTimeoutResponse(getPacketData("07 80 01 7E 00 00 00 00 00")).getStatus());
        assertEquals(EmberStatus.EMBER_BAD_ARGUMENT,
                new EzspSetExtendedTimeoutResponse(getPacketData("07 80 01 7E 00 21 00 00 00")).getStatus());
        assertEquals(EmberStatus.EMBER_SUCCESS,
                new EzspSetPowerDescriptorResponse(getPacketData("07 80 01 16 00 00 00 00 00")).getStatus());
        assertEquals(EmberStatus.EMBER_SUCCESS,
                new EzspSetManufacturerCodeResponse(getPacketData("07 80 01 15 00 00 00 00 00")).getStatus());
        EzspFrame.setEzspVersion(13);
        assertEquals(EmberStatus.EMBER_SUCCESS,
                new EzspSetExtendedTimeoutResponse(getPacketData("07 80 01 7E 00")).getStatus());
    }

    @Test
    public void addressTableInfoTakesOver5EFrom14() {
        EzspFrame.setEzspVersion(14);
        EzspFrameResponse response = EzspFrame
                .createHandler(getPacketData("08 80 01 5E 00 00 00 00 00 34 12 01 02 03 04 05 06 07 08"));
        assertTrue(response instanceof EzspGetAddressTableInfoResponse);
        EzspGetAddressTableInfoResponse info = (EzspGetAddressTableInfoResponse) response;
        assertEquals(EmberStatus.EMBER_SUCCESS, info.getStatus());
        assertEquals(0x1234, info.getNodeId());
        assertEquals(new IeeeAddress("0807060504030201"), info.getEui64());

        EzspGetAddressTableInfoRequest request = new EzspGetAddressTableInfoRequest();
        request.setAddressTableIndex(9);
        assertArrayEquals(getPacketData("00 01 5E 00 09"), body(request.serialize()));

        EzspFrame.setEzspVersion(13);
        response = EzspFrame.createHandler(getPacketData("08 80 01 5E 00 01 02 03 04 05 06 07 08"));
        assertTrue(response instanceof EzspGetAddressTableRemoteEui64Response);
    }

    @Test
    public void exportKeyOrderPerVersion() {
        String key = "11 22 33 44 55 66 77 88 99 AA BB CC DD EE FF 00";
        EzspFrame.setEzspVersion(13);
        EzspExportKeyResponse v13 = new EzspExportKeyResponse(getPacketData("09 80 01 14 01 " + key + " 00 00 00 00"));
        assertEquals(0, v13.getSlStatus());
        assertEquals(0x11, v13.getKey().getContents()[0]);
        assertEquals(0x00, v13.getKey().getContents()[15]);

        EzspFrame.setEzspVersion(14);
        EzspExportKeyResponse v14 = new EzspExportKeyResponse(getPacketData("09 80 01 14 01 00 00 00 00 " + key));
        assertEquals(0, v14.getSlStatus());
        assertEquals(0x11, v14.getKey().getContents()[0]);
    }
}
