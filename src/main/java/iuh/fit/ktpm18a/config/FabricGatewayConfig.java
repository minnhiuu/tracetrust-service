package iuh.fit.ktpm18a.config;

import io.grpc.ChannelCredentials;
import io.grpc.Grpc;
import io.grpc.ManagedChannel;
import io.grpc.TlsChannelCredentials;
import org.hyperledger.fabric.client.Contract;
import org.hyperledger.fabric.client.Gateway;
import org.hyperledger.fabric.client.Hash;
import org.hyperledger.fabric.client.Network;
import org.hyperledger.fabric.client.identity.Identities;
import org.hyperledger.fabric.client.identity.Identity;
import org.hyperledger.fabric.client.identity.Signer;
import org.hyperledger.fabric.client.identity.Signers;
import org.hyperledger.fabric.client.identity.X509Identity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.InvalidKeyException;
import java.security.cert.CertificateException;
import java.util.concurrent.TimeUnit;

@Configuration
public class FabricGatewayConfig {

    @Value("${fabric.msp-id}")
    private String mspId;

    @Value("${fabric.channel-name}")
    private String channelName;

    @Value("${fabric.chaincode-name}")
    private String chaincodeName;

    @Value("${fabric.peer-endpoint}")
    private String peerEndpoint;

    @Value("${fabric.peer-host-override}")
    private String peerHostOverride;

    @Value("${fabric.cert-path}")
    private String certPath;

    @Value("${fabric.key-path}")
    private String keyPath;

    @Value("${fabric.tls-cert-path}")
    private String tlsCertPath;

    @Bean
    public ManagedChannel fabricGrpcChannel() throws IOException {
        ChannelCredentials credentials = TlsChannelCredentials
                .newBuilder()
                .trustManager(Path.of(tlsCertPath).toFile())
                .build();

        return Grpc.newChannelBuilder(
                        peerEndpoint,
                        credentials
                )
                .overrideAuthority(peerHostOverride)
                .build();
    }

    @Bean
    public Identity fabricIdentity()
            throws IOException, CertificateException {

        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(certPath),
                StandardCharsets.UTF_8
        )) {
            return new X509Identity(
                    mspId,
                    Identities.readX509Certificate(reader)
            );
        }
    }

    @Bean
    public Signer fabricSigner()
            throws IOException, InvalidKeyException {

        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(keyPath),
                StandardCharsets.UTF_8
        )) {
            return Signers.newPrivateKeySigner(
                    Identities.readPrivateKey(reader)
            );
        }
    }

    @Bean
    public Gateway fabricGateway(
            ManagedChannel fabricGrpcChannel,
            Identity fabricIdentity,
            Signer fabricSigner
    ) {
        return Gateway.newInstance()
                .identity(fabricIdentity)
                .signer(fabricSigner)
                .hash(Hash.SHA256)
                .connection(fabricGrpcChannel)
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
    }

    @Bean
    public Network fabricNetwork(
            Gateway fabricGateway
    ) {
        return fabricGateway.getNetwork(channelName);
    }

    @Bean
    public Contract meatContract(
            Network fabricNetwork
    ) {
        return fabricNetwork.getContract(chaincodeName);
    }
}