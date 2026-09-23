package iuh.fit.ktpm18a.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OrganizationType {
    FARM("FarmOrgMSP", "FARM"),
    VETERINARY("VeterinaryOrgMSP", "VET"),
    TRANSPORT("TransportOrgMSP", "TRANS"),
    SLAUGHTER("SlaughterOrgMSP", "SLA"),
    WHOLESALE("WholesaleOrgMSP", "WHO"),
    RETAIL("RetailOrgMSP", "RET"),
    REGULATOR("RegulatorOrgMSP", "REG");

    private final String fabricMspId;
    private final String codePrefix;
}
