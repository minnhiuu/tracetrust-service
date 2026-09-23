package iuh.fit.ktpm18a.fabric;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BatchOperation {
    CREATE_BATCH("FarmOrgMSP"),
    UPDATE_HEALTH_RECORD("FarmOrgMSP"),
    REQUEST_TRANSPORT("FarmOrgMSP"),

    VERIFY_HEALTH("VeterinaryOrgMSP"),
    INSPECT_MEAT("VeterinaryOrgMSP"),

    ACCEPT_TRANSPORT("TransportOrgMSP"),
    DELIVER_TO_SLAUGHTER("TransportOrgMSP"),
    TRANSPORT_TO_RETAIL("TransportOrgMSP"),
    DELIVER_TO_RETAIL("TransportOrgMSP"),

    RECEIVE_AT_SLAUGHTER("SlaughterOrgMSP"),
    RECORD_SLAUGHTER("SlaughterOrgMSP"),
    PACKAGE_MEAT("SlaughterOrgMSP"),
    GENERATE_QR_CODE("SlaughterOrgMSP"),
    TRANSFER_TO_WHOLESALE("SlaughterOrgMSP"),

    RECEIVE_WHOLESALE("WholesaleOrgMSP"),

    RECEIVE_RETAIL("RetailOrgMSP"),
    PUT_ON_SHELF("RetailOrgMSP"),
    SELL_PRODUCT("RetailOrgMSP"),

    SUSPEND_BATCH("RegulatorOrgMSP"),
    RECALL_BATCH("RegulatorOrgMSP"),
    RELEASE_BATCH("RegulatorOrgMSP");

    private final String requiredMspId;
}
