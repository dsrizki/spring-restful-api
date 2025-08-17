package rizki_ds.spring_restful_api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import rizki_ds.spring_restful_api.WebConfiguration;
import rizki_ds.spring_restful_api.entity.User;
import rizki_ds.spring_restful_api.model.ContactResponse;
import rizki_ds.spring_restful_api.model.CreateContactRequest;
import rizki_ds.spring_restful_api.model.UpdateContactRequest;
import rizki_ds.spring_restful_api.model.WebResponse;
import rizki_ds.spring_restful_api.service.ContactService;

@RestController
public class ContactController {

    private final WebConfiguration webConfiguration;

	@Autowired
	private ContactService contactService;

    ContactController(WebConfiguration webConfiguration) {
        this.webConfiguration = webConfiguration;
    }
	
	@PostMapping(
		path = "/api/contacts",
		consumes = MediaType.APPLICATION_JSON_VALUE,
		produces = MediaType.APPLICATION_JSON_VALUE
	)
	@ResponseStatus(code = HttpStatus.CREATED)
	public WebResponse<ContactResponse> create(User user, @RequestBody CreateContactRequest request) {
		ContactResponse contactResponse = contactService.create(user, request);
		
		return WebResponse.<ContactResponse>builder()
			.code(HttpStatus.CREATED.value())
			.message("Contact successfully created")
			.data(contactResponse)
			.build();
	}
	
	@GetMapping(
		path = "/api/contacts/{contactId}",
		produces = MediaType.APPLICATION_JSON_VALUE
	)
	@ResponseStatus(code = HttpStatus.OK)
	public WebResponse<ContactResponse> get(User user, @PathVariable("contactId") String contactId) {
		ContactResponse contactResponse = contactService.get(user, contactId);
		
		return WebResponse.<ContactResponse>builder()
			.code(HttpStatus.OK.value())
			.message("Contact successfully fetched")
			.data(contactResponse)
			.build();
	}
	
	@PutMapping(
		path = "/api/contacts/{contactId}",
		consumes = MediaType.APPLICATION_JSON_VALUE,
		produces = MediaType.APPLICATION_JSON_VALUE
	)
	@ResponseStatus(code = HttpStatus.OK)
	public WebResponse<ContactResponse> create(
		User user,
		@RequestBody UpdateContactRequest request,
		@PathVariable("contactId") String contactId
	) {
		request.setId(contactId);
	
		ContactResponse contactResponse = contactService.update(user, request);
		
		return WebResponse.<ContactResponse>builder()
			.code(HttpStatus.OK.value())
			.message("Contact successfully updated")
			.data(contactResponse)
			.build();
	}
	
	@DeleteMapping(
		path = "/api/contacts/{contactId}",
		produces = MediaType.APPLICATION_JSON_VALUE
	)
	@ResponseStatus(code = HttpStatus.OK)
	public WebResponse<ContactResponse> delete(User user, @PathVariable("contactId") String contactId) {
		contactService.delete(user, contactId);
		
		return WebResponse.<ContactResponse>builder()
			.code(HttpStatus.OK.value())
			.message("Contact successfully deleted")
			.build();
	}
}
