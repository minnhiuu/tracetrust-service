package iuh.fit.ktpm18a.util;

import com.github.f4b6a3.uuid.UuidCreator;
import java.util.UUID;

public final class UuidUtils {

    private UuidUtils() {
        // Restrict instantiation
    }

    public static UUID generateUuidV7() {
        return UuidCreator.getTimeOrderedEpoch();
    }
}
