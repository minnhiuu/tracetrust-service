package iuh.fit.ktpm18a.config;

import iuh.fit.ktpm18a.fabric.FabricOrg;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Data
@Configuration
@ConfigurationProperties(prefix = "fabric")
public class FabricGatewayConfig {

    private String mspId;
    private String channelName;
    private String chaincodeName;
    private String peerEndpoint;
    private String peerHostOverride;
    private String certPath;
    private String keyPath;
    private String tlsCertPath;
    private Map<String, FabricOrg> organizations = new HashMap<>();

    public String getDefaultMspId() {
        return mspId;
    }

    public FabricOrg getOrganization(String requestedMspId) {
        String effectiveMspId = normalizeMspId(requestedMspId);
        if (effectiveMspId == null || effectiveMspId.isBlank()) {
            throw new IllegalArgumentException("Fabric MSP ID is required");
        }

        FabricOrg configuredOrg = findConfiguredOrganization(effectiveMspId);

        if (configuredOrg != null) {
            return mergeWithMspId(effectiveMspId, configuredOrg);
        }

        if (mspId != null && mspId.equalsIgnoreCase(effectiveMspId)) {
            return legacyDefaultOrganization();
        }

        throw new IllegalArgumentException("Fabric organization is not configured: " + effectiveMspId);
    }

    public String normalizeMspId(String requestedMspId) {
        if (requestedMspId == null || requestedMspId.isBlank()) {
            return mspId;
        }
        return requestedMspId.trim();
    }

    private FabricOrg findConfiguredOrganization(String requestedMspId) {
        if (organizations == null || organizations.isEmpty()) {
            return null;
        }

        FabricOrg exactMatch = organizations.get(requestedMspId);
        if (exactMatch != null) {
            return exactMatch;
        }

        String normalizedKey = requestedMspId.toLowerCase(Locale.ROOT);
        for (Map.Entry<String, FabricOrg> entry : organizations.entrySet()) {
            FabricOrg org = entry.getValue();
            if (entry.getKey().equalsIgnoreCase(requestedMspId)
                    || org.getMspId() != null && org.getMspId().equalsIgnoreCase(requestedMspId)
                    || entry.getKey().equalsIgnoreCase(normalizedKey)) {
                return org;
            }
        }

        return null;
    }

    private FabricOrg mergeWithMspId(String requestedMspId, FabricOrg configuredOrg) {
        String effectiveMspId = configuredOrg.getMspId() != null && !configuredOrg.getMspId().isBlank()
                ? configuredOrg.getMspId()
                : requestedMspId;

        return FabricOrg.builder()
                .mspId(effectiveMspId)
                .peerEndpoint(configuredOrg.getPeerEndpoint())
                .peerHostOverride(configuredOrg.getPeerHostOverride())
                .certPath(configuredOrg.getCertPath())
                .keyPath(configuredOrg.getKeyPath())
                .tlsCertPath(configuredOrg.getTlsCertPath())
                .build();
    }

    private FabricOrg legacyDefaultOrganization() {
        return FabricOrg.builder()
                .mspId(mspId)
                .peerEndpoint(peerEndpoint)
                .peerHostOverride(peerHostOverride)
                .certPath(certPath)
                .keyPath(keyPath)
                .tlsCertPath(tlsCertPath)
                .build();
    }
}
