package iuh.fit.ktpm18a.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import iuh.fit.ktpm18a.constant.AppConstants;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    @Builder.Default
    int code = AppConstants.SUCCESS_CODE;
    
    String message;
    T result;

    public static <T> ApiResponse<T> success(T result) {
        return ApiResponse.<T>builder()
                .code(AppConstants.SUCCESS_CODE)
                .message(AppConstants.SUCCESS_MESSAGE)
                .result(result)
                .build();
    }

    public static <T> ApiResponse<T> success(String message, T result) {
        return ApiResponse.<T>builder()
                .code(AppConstants.SUCCESS_CODE)
                .message(message)
                .result(result)
                .build();
    }
}
