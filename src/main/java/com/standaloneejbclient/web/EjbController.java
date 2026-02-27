package com.standaloneejbclient.web;

import com.standaloneejbclient.client.RemoteEjbClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/")
public class EjbController {

    private final RemoteEjbClient remoteEjbClient;

    public EjbController(RemoteEjbClient remoteEjbClient) {
        this.remoteEjbClient = remoteEjbClient;
    }

    @GetMapping("/calculator/{aAndB}")
    @ResponseStatus(HttpStatus.OK)
    public String calculator(@PathVariable String aAndB) {
        String[] parts = aAndB.split("&");
        if (parts.length != 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Expected path variable in format: {a}&{b}");
        }

        try {
            int a = Integer.parseInt(parts[0].trim());
            int b = Integer.parseInt(parts[1].trim());
            return String.valueOf(remoteEjbClient.add(a, b));
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Both calculator inputs must be integers", e);
        }
    }

    @GetMapping("/cart/{item}")
    @ResponseStatus(HttpStatus.OK)
    public String cart(@PathVariable String item) {
        if (item == null || item.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cart item cannot be blank");
        }
        return remoteEjbClient.addToCartAndView(item);
    }
}
