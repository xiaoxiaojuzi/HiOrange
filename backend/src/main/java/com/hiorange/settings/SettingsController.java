package com.hiorange.settings;

import com.hiorange.cities.CitiesConfig;
import com.hiorange.controller.ApiErrorResponse;
import com.hiorange.session.SessionFilter;
import com.hiorange.session.SessionService;
import com.hiorange.session.SessionData;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
public class SettingsController {

    private final SessionService sessionService;
    private final CitiesConfig citiesConfig;

    public SettingsController(SessionService sessionService, CitiesConfig citiesConfig) {
        this.sessionService = sessionService;
        this.citiesConfig = citiesConfig;
    }

    @GetMapping("/api/settings")
    public ResponseEntity<SettingsDto> getSettings(HttpServletRequest request) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) {
            return ResponseEntity.ok(new SettingsDto(null));
        }
        SessionData session = sessionService.getOrCreate(sessionId);
        return ResponseEntity.ok(new SettingsDto(session.getDefaultAddress()));
    }

    @PutMapping("/api/settings")
    public ResponseEntity<?> putSettings(HttpServletRequest request,
                                        @RequestBody SettingsDto body) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) {
            return ResponseEntity.badRequest().build();
        }
        String path = request.getRequestURI();
        String defaultAddress = body != null ? body.defaultAddress() : null;
        if (defaultAddress == null || defaultAddress.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(ApiErrorResponse.validation(path, List.of(
                            new ApiErrorResponse.Detail("defaultAddress", "defaultAddress is required", null))));
        }
        if (!citiesConfig.isValidCityName(defaultAddress)) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(ApiErrorResponse.validation(path, List.of(
                            new ApiErrorResponse.Detail("defaultAddress", "invalid city name", defaultAddress))));
        }
        SessionData session = sessionService.getOrCreate(sessionId);
        session.setDefaultAddress(defaultAddress);
        return ResponseEntity.ok(new SettingsDto(defaultAddress));
    }
}
