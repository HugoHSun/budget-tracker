package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.model.UserModel;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    @GetMapping
    public List<UserModel> getAll() {
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    public UserModel getById(@PathVariable Long id) {
        return userRepository.findById(id).orElseThrow();
    }

    @PostMapping
    public UserModel create(@RequestBody UserModel user) {
        return userRepository.save(user);
    }

    @PutMapping("/{id}")
    public UserModel update(@PathVariable Long id, @RequestBody UserModel user) {
        user.setId(id);
        return userRepository.save(user);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        userRepository.deleteById(id);
    }
}
