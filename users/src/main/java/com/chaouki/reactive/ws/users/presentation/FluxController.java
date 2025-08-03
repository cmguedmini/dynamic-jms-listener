package com.chaouki.reactive.ws.users.presentation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class FluxController {

    @GetMapping("/")
    public Flux<String> getMeberFamily() {
        return members();
    }

    private Flux<String> members() {
        return Flux
                .just("Ismail", "Meriem", "Malek", "Rym", "Chaouki");
    }

    public static void main(String[] args) {
        FluxController controller = new FluxController();
        controller.getMeberFamily()
                .log()
                .subscribe();
    }
}
