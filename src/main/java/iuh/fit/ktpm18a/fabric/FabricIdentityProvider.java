package iuh.fit.ktpm18a.fabric;

import org.hyperledger.fabric.client.identity.Identities;
import org.hyperledger.fabric.client.identity.Identity;
import org.hyperledger.fabric.client.identity.Signer;
import org.hyperledger.fabric.client.identity.Signers;
import org.hyperledger.fabric.client.identity.X509Identity;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.InvalidKeyException;
import java.security.cert.CertificateException;

@Component
public class FabricIdentityProvider {

    public Identity identityFor(FabricOrg org) throws IOException, CertificateException {
        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(org.getCertPath()),
                StandardCharsets.UTF_8
        )) {
            return new X509Identity(
                    org.getMspId(),
                    Identities.readX509Certificate(reader)
            );
        }
    }

    public Signer signerFor(FabricOrg org) throws IOException, InvalidKeyException {
        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(org.getKeyPath()),
                StandardCharsets.UTF_8
        )) {
            return Signers.newPrivateKeySigner(
                    Identities.readPrivateKey(reader)
            );
        }
    }
}
