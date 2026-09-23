package iuh.fit.ktpm18a.fabric;

import iuh.fit.ktpm18a.config.FabricGatewayConfig;
import io.grpc.ChannelCredentials;
import io.grpc.Grpc;
import io.grpc.ManagedChannel;
import io.grpc.TlsChannelCredentials;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import org.hyperledger.fabric.client.Contract;
import org.hyperledger.fabric.client.Gateway;
import org.hyperledger.fabric.client.Hash;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class FabricConnectionManager {

    private final FabricGatewayConfig fabricGatewayConfig;
    private final FabricIdentityProvider fabricIdentityProvider;
    private final Map<String, FabricConnection> connections = new ConcurrentHashMap<>();

    public Contract getDefaultContract() {
        return getContract(fabricGatewayConfig.getDefaultMspId());
    }

    public Contract getContract(String requestedMspId) {
        FabricOrg org = fabricGatewayConfig.getOrganization(requestedMspId);
        FabricConnection connection = connections.computeIfAbsent(
                org.getMspId(),
                ignored -> createConnection(org)
        );

        return connection.gateway()
                .getNetwork(fabricGatewayConfig.getChannelName())
                .getContract(fabricGatewayConfig.getChaincodeName());
    }

    private FabricConnection createConnection(FabricOrg org) {
        validateOrg(org);

        try {
            ChannelCredentials credentials = TlsChannelCredentials
                    .newBuilder()
                    .trustManager(Path.of(org.getTlsCertPath()).toFile())
                    .build();

            ManagedChannel channel = Grpc.newChannelBuilder(
                            org.getPeerEndpoint(),
                            credentials
                    )
                    .overrideAuthority(org.getPeerHostOverride())
                    .build();

            Gateway gateway = Gateway.newInstance()
                    .identity(fabricIdentityProvider.identityFor(org))
                    .signer(fabricIdentityProvider.signerFor(org))
                    .hash(Hash.SHA256)
                    .connection(channel)
                    .evaluateOptions(options ->
                            options.withDeadlineAfter(
                                    5,
                                    TimeUnit.SECONDS
                            )
                    )
                    .endorseOptions(options ->
                            options.withDeadlineAfter(
                                    15,
                                    TimeUnit.SECONDS
                            )
                    )
                    .submitOptions(options ->
                            options.withDeadlineAfter(
                                    5,
                                    TimeUnit.SECONDS
                            )
                    )
                    .commitStatusOptions(options ->
                            options.withDeadlineAfter(
                                    1,
                                    TimeUnit.MINUTES
                            )
                    )
                    .connect();

            return new FabricConnection(gateway, channel);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to create Fabric Gateway for " + org.getMspId(), e);
        }
    }

    private void validateOrg(FabricOrg org) {
        requireValue(org.getMspId(), "mspId");
        requireValue(org.getPeerEndpoint(), "peerEndpoint");
        requireValue(org.getPeerHostOverride(), "peerHostOverride");
        requireValue(org.getCertPath(), "certPath");
        requireValue(org.getKeyPath(), "keyPath");
        requireValue(org.getTlsCertPath(), "tlsCertPath");
    }

    private void requireValue(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Fabric organization is missing required field: " + fieldName);
        }
    }

    @PreDestroy
    public void close() {
        connections.values().forEach(FabricConnection::close);
        connections.clear();
    }

    private record FabricConnection(Gateway gateway, ManagedChannel channel) {
        void close() {
            gateway.close();
            channel.shutdownNow();
        }
    }
}
