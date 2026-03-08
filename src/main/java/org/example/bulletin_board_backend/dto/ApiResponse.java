package org.example.bulletin_board_backend.dto;

import lombok.*;
import lombok.experimental.UtilityClass;

import java.time.LocalDate;
import java.time.LocalDateTime;
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ApiResponse<T>{


    private T data;
    private String message;
    private boolean success;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    public static <T> ApiResponse<T>  success(T data) {
        ApiResponse<T> apiResponse = new ApiResponse<>();
        apiResponse.setData(data);
        apiResponse.setSuccess(Boolean.TRUE);
        return apiResponse;
    }

    public static <T>   ApiResponse<T> success(T data,String message) {
        ApiResponse<T> apiResponse = new ApiResponse<>();
        apiResponse.setData(data);
        apiResponse.setSuccess(Boolean.TRUE);
        apiResponse.setMessage(message);
        return apiResponse;
    }

    public static <T> ApiResponse<T> error(String message ) {
        ApiResponse<T> apiResponse = new ApiResponse<>();
        apiResponse.setSuccess(false);
        apiResponse.setMessage(message);
        apiResponse.setSuccess(Boolean.FALSE);
        return apiResponse;
    }


}
