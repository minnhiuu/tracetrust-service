package iuh.fit.ktpm18a.fabric;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FabricOrg {
    private String mspId;
    private String peerEndpoint;
    private String peerHostOverride;
    private String certPath;
    private String keyPath;
    private String tlsCertPath;
}
