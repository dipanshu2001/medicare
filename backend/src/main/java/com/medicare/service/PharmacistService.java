
package com.medicare.service;

import com.medicare.dto.request.CreatePharmacistRequest;
import com.medicare.dto.response.PharmacistResponse;

public interface PharmacistService {

    PharmacistResponse createPharmacist(CreatePharmacistRequest request);
}
