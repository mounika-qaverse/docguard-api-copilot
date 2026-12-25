package demo;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @GetMapping("/{id}")
    public String getUser(@PathVariable Long id, @RequestParam(required = false) String fields) {
        return "user";
    }

    @PostMapping
    public String createUser(@RequestBody String user) {
        return "created";
    }
}
