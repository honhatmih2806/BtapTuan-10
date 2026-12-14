package vn.iotstar.configs;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import vn.iotstar.models.RegisterUserModel;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.services.AuthenticationService;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AuthenticationService authenticationService;

    public DataSeeder(UserRepository userRepository, AuthenticationService authenticationService) {
        this.userRepository = userRepository;
        this.authenticationService = authenticationService;
    }

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("trungnh@hcmute.edu.vn").isEmpty()) {
            authenticationService.signup(new RegisterUserModel(
                    "trungnh@hcmute.edu.vn",
                    "123456",
                    "Nguyen Huu Trung",
                    "https://cdn-icons-png.flaticon.com/512/3135/3135715.png"
            ));
        }
    }
}
