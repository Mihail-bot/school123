import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

// ВАЖНО: импортируем свой класс User, а не org.apache.catalina.User
import ru.hogwarts.school123.exception.ResourceNotFoundException;
import ru.hogwarts.school123.model.User;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        if (id == 0) {
            throw new ResourceNotFoundException("Пользователь с id=" + id + " не найден");
        }
        return new User(id, "John Doe"); // теперь используется наш User
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@Valid @RequestBody User user) {
        return user;
    }
}