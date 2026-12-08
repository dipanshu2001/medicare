
package com.medicare.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MedicineResponse(

        Long id,
        String name,
        String strength,
        String dosageForm,
        BigDecimal unitPrice,
        Integer stockQuantity,
        LocalDate expiryDate,
        Boolean active,
        Boolean lowStock

) {
}
