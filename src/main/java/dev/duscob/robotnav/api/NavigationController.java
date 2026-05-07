package dev.duscob.robotnav.api;

import dev.duscob.robotnav.service.NavigationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/navigate")
public class NavigationController {

    private final NavigationService service;

    public NavigationController(NavigationService service) {
        this.service = service;
    }

    @PostMapping
    public NavigationResponse navigate(@Valid @RequestBody NavigationRequest request) {
        return service.execute(request);
    }
}
