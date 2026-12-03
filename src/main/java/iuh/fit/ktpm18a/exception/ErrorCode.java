package iuh.fit.ktpm18a.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1001, "Uncategorized error key", HttpStatus.BAD_REQUEST),
    USER_EXISTED(1002, "User existed", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(1003, "Username must be at least 3 characters", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD(1004, "Password must be at least 8 characters", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(1005, "User not existed", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1006, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1007, "You do not have permission", HttpStatus.FORBIDDEN),
    INVALID_EMAIL(1011, "Invalid email address", HttpStatus.BAD_REQUEST),
    EMAIL_REQUIRED(1012, "Email is required", HttpStatus.BAD_REQUEST),
    PASSWORD_REQUIRED(1013, "Password is required", HttpStatus.BAD_REQUEST),
    TOKEN_REQUIRED(1014, "Token is required", HttpStatus.BAD_REQUEST),
    REFRESH_TOKEN_REQUIRED(1015, "Refresh token is required", HttpStatus.BAD_REQUEST),
    INVALID_REFRESH_TOKEN(1016, "Invalid refresh token", HttpStatus.BAD_REQUEST),
    TRANSACTION_NOT_FOUND(2001, "Signature transaction not found", HttpStatus.NOT_FOUND),
    SIGNING_FAILED(2002, "Digital signing process failed", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_NOT_FOUND(2003, "PDF file not found", HttpStatus.NOT_FOUND),
    BATCH_NOT_FOUND(3001, "Batch not found", HttpStatus.NOT_FOUND),
    FABRIC_TRANSACTION_FAILED(3002, "Fabric transaction failed", HttpStatus.BAD_GATEWAY),
    TRACE_DATA_UNAVAILABLE(3003, "Trace data is temporarily unavailable", HttpStatus.SERVICE_UNAVAILABLE),
    BATCH_ALREADY_EXITED_CHAIN(3004, "Batch has already exited the TraceTrust chain", HttpStatus.BAD_REQUEST),
    QR_CODE_NOT_FOUND(3101, "QR code has not been generated for this batch", HttpStatus.NOT_FOUND),
    QR_CODE_STATUS_INVALID(3102, "QR code can only be generated from PACKAGED status onward", HttpStatus.BAD_REQUEST),
    QR_CODE_GENERATION_FAILED(3103, "QR code generation failed", HttpStatus.INTERNAL_SERVER_ERROR),
    INSPECTION_REQUEST_NOT_FOUND(3201, "Inspection request not found for this batch", HttpStatus.NOT_FOUND),
    INSPECTION_VETERINARY_INVALID(3202, "Selected organization is not a veterinary organization", HttpStatus.BAD_REQUEST),
    INSPECTION_VETERINARY_NOT_ASSIGNED(3203, "Only assigned veterinary organization can approve this inspection", HttpStatus.FORBIDDEN),
    ORGANIZATION_REGISTRATION_NOT_FOUND(3301, "Organization registration not found", HttpStatus.NOT_FOUND),
    ORGANIZATION_REGISTRATION_DUPLICATED(3302, "Organization registration is duplicated or already exists", HttpStatus.BAD_REQUEST),
    ORGANIZATION_REGISTRATION_ALREADY_REVIEWED(3303, "Organization registration has already been reviewed", HttpStatus.BAD_REQUEST),
    ORGANIZATION_CODE_EXISTED(3304, "Organization code already exists", HttpStatus.BAD_REQUEST),
    ORGANIZATION_TYPE_REQUIRED(3305, "Organization type is required", HttpStatus.BAD_REQUEST),
    ORGANIZATION_NAME_REQUIRED(3306, "Organization name is required", HttpStatus.BAD_REQUEST),
    REPRESENTATIVE_NAME_REQUIRED(3307, "Representative name is required", HttpStatus.BAD_REQUEST),
    TRANSPORT_ORDER_NOT_FOUND(3401, "Transport order not found", HttpStatus.NOT_FOUND),
    TRANSPORT_ORDER_ORGANIZATION_INVALID(3402, "Selected organization is invalid for this transport order", HttpStatus.BAD_REQUEST),
    TRANSPORT_ORDER_NOT_ASSIGNED(3403, "Only the assigned organization can update this transport order", HttpStatus.FORBIDDEN),
    TRANSPORT_ORDER_STATUS_INVALID(3404, "Transport order status does not allow this operation", HttpStatus.BAD_REQUEST),
    CONTRACT_NOT_FOUND(3501, "Supply contract not found", HttpStatus.NOT_FOUND),
    CONTRACT_ORGANIZATION_INVALID(3502, "Selected organization is invalid for this contract", HttpStatus.BAD_REQUEST),
    CONTRACT_STATUS_INVALID(3503, "Contract status does not allow this operation", HttpStatus.BAD_REQUEST),
    CONTRACT_PARTY_REQUIRED(3504, "Only a contract party can perform this operation", HttpStatus.FORBIDDEN),
    CONTRACT_SIGNATURE_REQUIRED(3505, "Contract requires all mandatory party signatures", HttpStatus.BAD_REQUEST),
    CONTRACT_DOCUMENT_REQUIRED(3506, "Contract requires a verified paper document", HttpStatus.BAD_REQUEST),
    CONTRACT_DOCUMENT_NOT_FOUND(3507, "Contract document not found", HttpStatus.NOT_FOUND),
    CONTRACT_DOCUMENT_INVALID(3508, "Contract document is invalid", HttpStatus.BAD_REQUEST),
    CONTRACT_ACTIVE_REQUIRED(3509, "An active supply contract is required before this transfer", HttpStatus.BAD_REQUEST),
    QUALITY_ALERT_NOT_FOUND(3601, "Quality alert not found", HttpStatus.NOT_FOUND),
    QUALITY_ALERT_INVALID(3602, "Quality alert is invalid", HttpStatus.BAD_REQUEST),
    QUALITY_ALERT_BATCH_REQUIRED(3603, "Batch ID is required for quality alert", HttpStatus.BAD_REQUEST),
    QUALITY_ALERT_DESCRIPTION_REQUIRED(3604, "Quality alert description is required", HttpStatus.BAD_REQUEST),
    QUALITY_ALERT_STATUS_INVALID(3605, "Quality alert status does not allow this operation", HttpStatus.BAD_REQUEST),
    ;

    ErrorCode(int code, String message, HttpStatusCode statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    private final int code;
    private final String message;
    private final HttpStatusCode statusCode;
}
