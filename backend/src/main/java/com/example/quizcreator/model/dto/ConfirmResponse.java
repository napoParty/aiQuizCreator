package com.example.quizcreator.model.dto;

import java.util.List;

/**
 * 確定レスポンスDTO。
 */
public record ConfirmResponse(
        int confirmedCount,
        List<ValidationError> errors
) {

    public record ValidationError(
            String id,
            List<String> reasons
    ) {
    }
}
