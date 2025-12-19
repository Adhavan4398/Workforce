package com.workforce.integration;

import com.workforce.entity.Shift;

public interface ThirdPartyApiService {

    void notifyShiftAssignment(Shift shift);
}