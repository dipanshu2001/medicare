
package com.medicare.dto.response;

import java.util.List;

public record DoctorPageResponse(

        List<DoctorResponse> doctors,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last

) {
}
