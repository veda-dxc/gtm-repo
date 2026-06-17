
package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping
    public User save(@RequestBody User u) {
        return service.save(u);
    }

    @GetMapping
    public List<User> all() {
        return service.all();
    }
}
