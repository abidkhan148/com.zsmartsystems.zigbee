/**
 * Copyright (c) 2016-2026 by the respective copyright holders.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 */
package com.zsmartsystems.zigbee.dongle.ember.ezsp.structure;

import java.util.HashMap;
import java.util.Map;

/**
 * The sl_Status codes of the Silicon Labs Simplicity SDK, which EZSP 14 (EmberZNet 8.0) and later put on the wire
 * wherever EZSP 13 and earlier sent an {@link EmberStatus} or an {@link EzspStatus}. Four bytes, little endian.
 * <p>
 * The generic codes are 0x0000 to 0x005D; the Zigbee stack has its own range at 0x0C00. The driver reasons in
 * {@link EmberStatus}, so each code it can act on maps back to its EmberStatus counterpart through
 * {@link #toEmberStatus()}; a code with no counterpart maps to {@link EmberStatus#UNKNOWN}, never to success.
 *
 * @author Chris Jackson
 */
public enum SlStatus {
    /**
     * A value the NCP sent that this enumeration does not know.
     */
    UNKNOWN(-1),

    OK(0x0000),
    FAIL(0x0001),
    INVALID_STATE(0x0002),
    NOT_READY(0x0003),
    BUSY(0x0004),
    IN_PROGRESS(0x0005),
    ABORT(0x0006),
    TIMEOUT(0x0007),
    PERMISSION(0x0008),
    WOULD_BLOCK(0x0009),
    IDLE(0x000A),
    IS_WAITING(0x000B),
    NONE_WAITING(0x000C),
    SUSPENDED(0x000D),
    NOT_AVAILABLE(0x000E),
    NOT_SUPPORTED(0x000F),
    INITIALIZATION(0x0010),
    NOT_INITIALIZED(0x0011),
    ALREADY_INITIALIZED(0x0012),
    DELETED(0x0013),
    ISR(0x0014),
    NETWORK_UP(0x0015),
    NETWORK_DOWN(0x0016),
    NOT_JOINED(0x0017),
    NO_BEACONS(0x0018),
    ALLOCATION_FAILED(0x0019),
    NO_MORE_RESOURCE(0x001A),
    EMPTY(0x001B),
    FULL(0x001C),
    WOULD_OVERFLOW(0x001D),
    HAS_OVERFLOWED(0x001E),
    OWNERSHIP(0x001F),
    IS_OWNER(0x0020),
    INVALID_PARAMETER(0x0021),
    NULL_POINTER(0x0022),
    INVALID_CONFIGURATION(0x0023),
    INVALID_MODE(0x0024),
    INVALID_HANDLE(0x0025),
    INVALID_TYPE(0x0026),
    INVALID_INDEX(0x0027),
    INVALID_RANGE(0x0028),
    INVALID_KEY(0x0029),
    INVALID_CREDENTIALS(0x002A),
    INVALID_COUNT(0x002B),
    INVALID_SIGNATURE(0x002C),
    NOT_FOUND(0x002D),
    ALREADY_EXISTS(0x002E),
    IO(0x002F),
    IO_TIMEOUT(0x0030),
    TRANSMIT(0x0031),
    TRANSMIT_UNDERFLOW(0x0032),
    TRANSMIT_INCOMPLETE(0x0033),
    TRANSMIT_BUSY(0x0034),
    RECEIVE(0x0035),
    OBJECT_READ(0x0036),
    OBJECT_WRITE(0x0037),
    MESSAGE_TOO_LONG(0x0038),
    EEPROM_MFG_VERSION_MISMATCH(0x0039),
    EEPROM_STACK_VERSION_MISMATCH(0x003A),
    FLASH_WRITE_INHIBITED(0x003B),
    FLASH_VERIFY_FAILED(0x003C),
    FLASH_PROGRAM_FAILED(0x003D),
    FLASH_ERASE_FAILED(0x003E),
    MAC_NO_DATA(0x003F),
    MAC_NO_ACK_RECEIVED(0x0040),
    MAC_INDIRECT_TIMEOUT(0x0041),
    MAC_UNKNOWN_HEADER_TYPE(0x0042),
    MAC_ACK_HEADER_TYPE(0x0043),
    MAC_COMMAND_TRANSMIT_FAILURE(0x0044),
    CLI_STORAGE_NVM_OPEN_ERROR(0x0045),
    SECURITY_IMAGE_CHECKSUM_ERROR(0x0046),
    SECURITY_DECRYPT_ERROR(0x0047),
    COMMAND_IS_INVALID(0x0048),
    COMMAND_TOO_LONG(0x0049),
    COMMAND_INCOMPLETE(0x004A),
    BUS_ERROR(0x004B),
    CCA_FAILURE(0x004C),
    MAC_SCANNING(0x004D),
    MAC_INCORRECT_SCAN_TYPE(0x004E),
    INVALID_CHANNEL_MASK(0x004F),
    BAD_SCAN_DURATION(0x0050),
    MAC_TRANSMIT_QUEUE_FULL(0x0053),
    TRANSMIT_SCHEDULER_FAIL(0x0054),
    TRANSMIT_INVALID_CHANNEL(0x0055),
    TRANSMIT_INVALID_POWER(0x0056),
    TRANSMIT_ACK_RECEIVED(0x0057),
    TRANSMIT_BLOCKED(0x0058),
    NVM3_ALIGNMENT_INVALID(0x0059),
    NVM3_SIZE_TOO_SMALL(0x005A),
    NVM3_PAGE_SIZE_NOT_SUPPORTED(0x005B),
    NVM3_TOKEN_INIT_FAILED(0x005C),
    NVM3_OPENED_WITH_OTHER_PARAMETERS(0x005D),

    ZIGBEE_PACKET_HANDOFF_DROPPED(0x0C01),
    ZIGBEE_DELIVERY_FAILED(0x0C02),
    ZIGBEE_MAX_MESSAGE_LIMIT_REACHED(0x0C03),
    ZIGBEE_BINDING_IS_ACTIVE(0x0C04),
    ZIGBEE_ADDRESS_TABLE_ENTRY_IS_ACTIVE(0x0C05),
    ZIGBEE_MOVE_FAILED(0x0C06),
    ZIGBEE_NODE_ID_CHANGED(0x0C07),
    ZIGBEE_INVALID_SECURITY_LEVEL(0x0C08),
    ZIGBEE_IEEE_ADDRESS_DISCOVERY_IN_PROGRESS(0x0C09),
    ZIGBEE_APS_ENCRYPTION_ERROR(0x0C0A),
    ZIGBEE_SECURITY_STATE_NOT_SET(0x0C0B),
    ZIGBEE_TOO_SOON_FOR_SWITCH_KEY(0x0C0C),
    ZIGBEE_SIGNATURE_VERIFY_FAILURE(0x0C0D),
    ZIGBEE_KEY_NOT_AUTHORIZED(0x0C0E),
    ZIGBEE_BINDING_HAS_CHANGED(0x0C0F),
    ZIGBEE_TRUST_CENTER_SWAP_EUI_HAS_CHANGED(0x0C10),
    ZIGBEE_TRUST_CENTER_SWAP_EUI_HAS_NOT_CHANGED(0x0C11),
    ZIGBEE_INSUFFICIENT_RANDOM_DATA(0x0C12),
    ZIGBEE_SOURCE_ROUTE_FAILURE(0x0C13),
    ZIGBEE_MANY_TO_ONE_ROUTE_FAILURE(0x0C14),
    ZIGBEE_STACK_AND_HARDWARE_MISMATCH(0x0C15),
    ZIGBEE_PAN_ID_CHANGED(0x0C16),
    ZIGBEE_CHANNEL_CHANGED(0x0C17),
    ZIGBEE_NETWORK_OPENED(0x0C18),
    ZIGBEE_NETWORK_CLOSED(0x0C19),
    ZIGBEE_RECEIVED_KEY_IN_THE_CLEAR(0x0C1A),
    ZIGBEE_NO_NETWORK_KEY_RECEIVED(0x0C1B),
    ZIGBEE_NO_LINK_KEY_RECEIVED(0x0C1C),
    ZIGBEE_PRECONFIGURED_KEY_REQUIRED(0x0C1D),
    ZIGBEE_EZSP_ERROR(0x0C1E),
    ZIGBEE_ID_DISCOVERY_FAILED(0x0C1F),
    ZIGBEE_NO_APS_ACK(0x0C20),
    ZIGBEE_APS_MESSAGE_CANCELED(0x0C21),
    ZIGBEE_ID_DISCOVERY_NOT_ENABLED(0x0C22),
    ZIGBEE_ID_DISCOVERY_UNDERWAY(0x0C23),
    ZIGBEE_SEND_UNICAST_ROUTE_DISCOVERY_UNDERWAY(0x0C24),
    ZIGBEE_SEND_UNICAST_FAILURE(0x0C25),
    ZIGBEE_SEND_UNICAST_NO_ROUTE(0x0C26),
    ZIGBEE_BROADCAST_TO_SLEEPY_CHILDREN_TIMEOUT(0x0C27),
    ZIGBEE_BROADCAST_RELAY_FAILED(0x0C28);

    /**
     * A mapping between the integer code and its corresponding type to facilitate lookup by code.
     */
    private static Map<Integer, SlStatus> codeMapping;

    /**
     * The EmberStatus each code the driver acts on corresponds to.
     */
    private static Map<SlStatus, EmberStatus> emberMapping;

    private int key;

    static {
        codeMapping = new HashMap<Integer, SlStatus>();
        for (SlStatus s : values()) {
            codeMapping.put(s.key, s);
        }

        emberMapping = new HashMap<SlStatus, EmberStatus>();
        emberMapping.put(OK, EmberStatus.EMBER_SUCCESS);
        emberMapping.put(FAIL, EmberStatus.EMBER_ERR_FATAL);
        emberMapping.put(INVALID_STATE, EmberStatus.EMBER_INVALID_CALL);
        emberMapping.put(BUSY, EmberStatus.EMBER_NETWORK_BUSY);
        emberMapping.put(IN_PROGRESS, EmberStatus.EMBER_OPERATION_IN_PROGRESS);
        emberMapping.put(NOT_SUPPORTED, EmberStatus.EMBER_LIBRARY_NOT_PRESENT);
        emberMapping.put(NETWORK_UP, EmberStatus.EMBER_NETWORK_UP);
        emberMapping.put(NETWORK_DOWN, EmberStatus.EMBER_NETWORK_DOWN);
        emberMapping.put(NOT_JOINED, EmberStatus.EMBER_NOT_JOINED);
        emberMapping.put(NO_BEACONS, EmberStatus.EMBER_NO_BEACONS);
        emberMapping.put(ALLOCATION_FAILED, EmberStatus.EMBER_NO_BUFFERS);
        emberMapping.put(NO_MORE_RESOURCE, EmberStatus.EMBER_NO_BUFFERS);
        emberMapping.put(FULL, EmberStatus.EMBER_TABLE_FULL);
        emberMapping.put(INVALID_PARAMETER, EmberStatus.EMBER_BAD_ARGUMENT);
        emberMapping.put(INVALID_INDEX, EmberStatus.EMBER_INDEX_OUT_OF_RANGE);
        emberMapping.put(INVALID_RANGE, EmberStatus.EMBER_INDEX_OUT_OF_RANGE);
        emberMapping.put(INVALID_KEY, EmberStatus.EMBER_KEY_INVALID);
        emberMapping.put(NOT_FOUND, EmberStatus.EMBER_TABLE_ENTRY_ERASED);
        emberMapping.put(MESSAGE_TOO_LONG, EmberStatus.EMBER_MESSAGE_TOO_LONG);
        emberMapping.put(EEPROM_MFG_VERSION_MISMATCH, EmberStatus.EMBER_EEPROM_MFG_VERSION_MISMATCH);
        emberMapping.put(EEPROM_STACK_VERSION_MISMATCH, EmberStatus.EMBER_EEPROM_STACK_VERSION_MISMATCH);
        emberMapping.put(FLASH_WRITE_INHIBITED, EmberStatus.EMBER_ERR_FLASH_WRITE_INHIBITED);
        emberMapping.put(FLASH_VERIFY_FAILED, EmberStatus.EMBER_ERR_FLASH_VERIFY_FAILED);
        emberMapping.put(FLASH_PROGRAM_FAILED, EmberStatus.EMBER_ERR_FLASH_PROG_FAIL);
        emberMapping.put(FLASH_ERASE_FAILED, EmberStatus.EMBER_ERR_FLASH_ERASE_FAIL);
        emberMapping.put(MAC_NO_DATA, EmberStatus.EMBER_MAC_NO_DATA);
        emberMapping.put(MAC_NO_ACK_RECEIVED, EmberStatus.EMBER_MAC_NO_ACK_RECEIVED);
        emberMapping.put(MAC_INDIRECT_TIMEOUT, EmberStatus.EMBER_MAC_INDIRECT_TIMEOUT);
        emberMapping.put(MAC_UNKNOWN_HEADER_TYPE, EmberStatus.EMBER_MAC_UNKNOWN_HEADER_TYPE);
        emberMapping.put(MAC_COMMAND_TRANSMIT_FAILURE, EmberStatus.EMBER_MAC_COMMAND_TRANSMIT_FAILURE);
        emberMapping.put(MAC_SCANNING, EmberStatus.EMBER_MAC_SCANNING);
        emberMapping.put(MAC_INCORRECT_SCAN_TYPE, EmberStatus.EMBER_MAC_INCORRECT_SCAN_TYPE);
        emberMapping.put(INVALID_CHANNEL_MASK, EmberStatus.EMBER_MAC_INVALID_CHANNEL_MASK);
        emberMapping.put(BAD_SCAN_DURATION, EmberStatus.EMBER_MAC_BAD_SCAN_DURATION);
        emberMapping.put(MAC_TRANSMIT_QUEUE_FULL, EmberStatus.EMBER_MAC_TRANSMIT_QUEUE_FULL);
        emberMapping.put(TRANSMIT_INVALID_CHANNEL, EmberStatus.EMBER_PHY_INVALID_CHANNEL);
        emberMapping.put(TRANSMIT_INVALID_POWER, EmberStatus.EMBER_PHY_INVALID_POWER);
        emberMapping.put(TRANSMIT_ACK_RECEIVED, EmberStatus.EMBER_PHY_ACK_RECEIVED);
        emberMapping.put(TRANSMIT_BUSY, EmberStatus.EMBER_PHY_TX_BUSY);
        emberMapping.put(TRANSMIT_UNDERFLOW, EmberStatus.EMBER_PHY_TX_UNDERFLOW);
        emberMapping.put(TRANSMIT_INCOMPLETE, EmberStatus.EMBER_PHY_TX_INCOMPLETE);
        emberMapping.put(CCA_FAILURE, EmberStatus.EMBER_PHY_TX_CCA_FAIL);
        emberMapping.put(ZIGBEE_DELIVERY_FAILED, EmberStatus.EMBER_DELIVERY_FAILED);
        emberMapping.put(ZIGBEE_MAX_MESSAGE_LIMIT_REACHED, EmberStatus.EMBER_MAX_MESSAGE_LIMIT_REACHED);
        emberMapping.put(ZIGBEE_BINDING_IS_ACTIVE, EmberStatus.EMBER_BINDING_IS_ACTIVE);
        emberMapping.put(ZIGBEE_ADDRESS_TABLE_ENTRY_IS_ACTIVE, EmberStatus.EMBER_ADDRESS_TABLE_ENTRY_IS_ACTIVE);
        emberMapping.put(ZIGBEE_MOVE_FAILED, EmberStatus.EMBER_MOVE_FAILED);
        emberMapping.put(ZIGBEE_NODE_ID_CHANGED, EmberStatus.EMBER_NODE_ID_CHANGED);
        emberMapping.put(ZIGBEE_INVALID_SECURITY_LEVEL, EmberStatus.EMBER_INVALID_SECURITY_LEVEL);
        emberMapping.put(ZIGBEE_APS_ENCRYPTION_ERROR, EmberStatus.EMBER_APS_ENCRYPTION_ERROR);
        emberMapping.put(ZIGBEE_SECURITY_STATE_NOT_SET, EmberStatus.EMBER_SECURITY_STATE_NOT_SET);
        emberMapping.put(ZIGBEE_TOO_SOON_FOR_SWITCH_KEY, EmberStatus.EMBER_TOO_SOON_FOR_SWITCH_KEY);
        emberMapping.put(ZIGBEE_KEY_NOT_AUTHORIZED, EmberStatus.EMBER_KEY_NOT_AUTHORIZED);
        emberMapping.put(ZIGBEE_BINDING_HAS_CHANGED, EmberStatus.EMBER_BINDING_HAS_CHANGED);
        emberMapping.put(ZIGBEE_INSUFFICIENT_RANDOM_DATA, EmberStatus.EMBER_INSUFFICIENT_RANDOM_DATA);
        emberMapping.put(ZIGBEE_SOURCE_ROUTE_FAILURE, EmberStatus.EMBER_SOURCE_ROUTE_FAILURE);
        emberMapping.put(ZIGBEE_MANY_TO_ONE_ROUTE_FAILURE, EmberStatus.EMBER_MANY_TO_ONE_ROUTE_FAILURE);
        emberMapping.put(ZIGBEE_STACK_AND_HARDWARE_MISMATCH, EmberStatus.EMBER_STACK_AND_HARDWARE_MISMATCH);
        emberMapping.put(ZIGBEE_PAN_ID_CHANGED, EmberStatus.EMBER_PAN_ID_CHANGED);
        emberMapping.put(ZIGBEE_NETWORK_OPENED, EmberStatus.EMBER_NETWORK_OPENED);
        emberMapping.put(ZIGBEE_NETWORK_CLOSED, EmberStatus.EMBER_NETWORK_CLOSED);
        emberMapping.put(ZIGBEE_RECEIVED_KEY_IN_THE_CLEAR, EmberStatus.EMBER_RECEIVED_KEY_IN_THE_CLEAR);
        emberMapping.put(ZIGBEE_NO_NETWORK_KEY_RECEIVED, EmberStatus.EMBER_NO_NETWORK_KEY_RECEIVED);
        emberMapping.put(ZIGBEE_NO_LINK_KEY_RECEIVED, EmberStatus.EMBER_NO_LINK_KEY_RECEIVED);
        emberMapping.put(ZIGBEE_PRECONFIGURED_KEY_REQUIRED, EmberStatus.EMBER_PRECONFIGURED_KEY_REQUIRED);
        emberMapping.put(ZIGBEE_NO_APS_ACK, EmberStatus.EMBER_DELIVERY_FAILED);
        emberMapping.put(ZIGBEE_SEND_UNICAST_FAILURE, EmberStatus.EMBER_DELIVERY_FAILED);
        emberMapping.put(ZIGBEE_SEND_UNICAST_NO_ROUTE, EmberStatus.EMBER_DELIVERY_FAILED);
        emberMapping.put(ZIGBEE_APS_MESSAGE_CANCELED, EmberStatus.EMBER_DELIVERY_FAILED);
    }

    private SlStatus(int key) {
        this.key = key;
    }

    /**
     * Looks up a code; {@link #UNKNOWN} for one this enumeration does not know.
     *
     * @param code the 32 bit sl_Status value
     * @return the {@link SlStatus}
     */
    public static SlStatus getSlStatus(int code) {
        SlStatus status = codeMapping.get(code);
        return status == null ? UNKNOWN : status;
    }

    /**
     * Returns the sl_Status value of this status.
     *
     * @return the 32 bit code, or -1 for {@link #UNKNOWN}
     */
    public int getKey() {
        return key;
    }

    /**
     * The {@link EmberStatus} this status stands for, so that code written against EZSP 13 and earlier keeps
     * working. Success is the only code that maps to {@link EmberStatus#EMBER_SUCCESS}; anything with no
     * counterpart is {@link EmberStatus#UNKNOWN}, a failure.
     *
     * @return the {@link EmberStatus}
     */
    public EmberStatus toEmberStatus() {
        EmberStatus status = emberMapping.get(this);
        return status == null ? EmberStatus.UNKNOWN : status;
    }

    /**
     * The {@link EzspStatus} this status stands for, where the frame used to carry one: success, or a failure.
     * The sl_Status codes are not the EzspStatus codes, so only success is named; every other value is reported
     * as {@link EzspStatus#EZSP_ERROR_INVALID_CALL} with the real code in the log line that printed the frame.
     *
     * @return the {@link EzspStatus}
     */
    public EzspStatus toEzspStatus() {
        switch (this) {
            case OK:
                return EzspStatus.EZSP_SUCCESS;
            case INVALID_PARAMETER:
            case INVALID_INDEX:
            case INVALID_RANGE:
                return EzspStatus.EZSP_ERROR_INVALID_VALUE;
            case NOT_SUPPORTED:
            case NOT_AVAILABLE:
                return EzspStatus.EZSP_ERROR_INVALID_ID;
            default:
                return EzspStatus.EZSP_ERROR_INVALID_CALL;
        }
    }
}
