package rizki_ds.spring_restful_api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateContactRequest {
	@JsonIgnore
	@NotBlank
	private String id;
	
	@NotBlank
	@Size(max = 100)
	private String firstName;
	
	@Size(max = 100)
	private String lastName;
	
	@Size(max = 100)
	@Email
	private String email;
	
	@Size(max = 100)
	@Pattern(
		regexp = "^(\\+62|62|0)8[1-9][0-9]{6,9}$",
		message = "Invalid Indonesian phone number"
	)
	private String phone;
}
