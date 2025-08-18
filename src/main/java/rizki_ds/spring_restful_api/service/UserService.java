package rizki_ds.spring_restful_api.service;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Validator;
import rizki_ds.spring_restful_api.entity.User;
import rizki_ds.spring_restful_api.model.RegisterUserRequest;
import rizki_ds.spring_restful_api.model.UpdateUserRequest;
import rizki_ds.spring_restful_api.model.UserResponse;
import rizki_ds.spring_restful_api.repository.UserRepository;
import rizki_ds.spring_restful_api.security.BCrypt;

@Service
public class UserService {

	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private ValidationService validationService;
	
	@Autowired
	private Validator validator;
	
	@Transactional
	public UserResponse register(RegisterUserRequest request) {
		validationService.validate(request);
		
		if (userRepository.existsById(request.getUsername())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already registered");
		}
		
		User user = new User();
		user.setUsername(request.getUsername());
		user.setPassword(BCrypt.hashpw(request.getPassword(), BCrypt.gensalt()));
		user.setName(request.getName());
		
		userRepository.save(user);
		
		return this.toUserResponse(user);
	}
	
	public UserResponse get(User user) {
		return this.toUserResponse(user);
	}
	
	private UserResponse toUserResponse(User user) {
		return UserResponse.builder()
			.username(user.getUsername())
			.name(user.getName())
			.build();
	}
	
	@Transactional
	public UserResponse update(User user, UpdateUserRequest request) {
		validationService.validate(request);
		
		if (Objects.nonNull(request.getName())) {
			user.setName(request.getName());
		}
		
		if (Objects.nonNull(request.getPassword())) {
			user.setPassword(BCrypt.hashpw(request.getPassword(), BCrypt.gensalt()));
		}
		
		userRepository.save(user);
		
		return this.toUserResponse(user);
	}
}
