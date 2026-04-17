package com.hooklog.api.endpoint;

import com.hooklog.api.endpoint.EndpointDtos.CreateEndpointRequest;
import com.hooklog.api.endpoint.EndpointDtos.EndpointResponse;
import com.hooklog.api.endpoint.EndpointDtos.UpdateEndpointRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/endpoints")
public class EndpointController {
    private final EndpointService service;

    public EndpointController(EndpointService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    EndpointResponse create(@Valid @RequestBody(required = false) CreateEndpointRequest request) {
        return service.create(request == null ? new CreateEndpointRequest(null) : request);
    }

    @GetMapping
    List<EndpointResponse> list() {
        return service.list();
    }

    @GetMapping("/{publicId}")
    EndpointResponse get(@PathVariable String publicId) {
        return service.get(publicId);
    }

    @PatchMapping("/{publicId}")
    EndpointResponse update(@PathVariable String publicId, @Valid @RequestBody UpdateEndpointRequest request) {
        return service.update(publicId, request);
    }

    @DeleteMapping("/{publicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String publicId) {
        service.delete(publicId);
    }
}
