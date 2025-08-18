package rizki_ds.spring_restful_api.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import rizki_ds.spring_restful_api.WebConfiguration;
import rizki_ds.spring_restful_api.entity.User;
import rizki_ds.spring_restful_api.model.ContactResponse;
import rizki_ds.spring_restful_api.model.CreateContactRequest;
import rizki_ds.spring_restful_api.model.PagingResponse;
import rizki_ds.spring_restful_api.model.SearchContactRequest;
import rizki_ds.spring_restful_api.model.UpdateContactRequest;
import rizki_ds.spring_restful_api.model.WebResponse;
import rizki_ds.spring_restful_api.resolver.UserArgumentResolver;
import rizki_ds.spring_restful_api.service.ContactService;

@RestController
public class ContactController {

    private final UserArgumentResolver userArgumentResolver;

    private final WebConfiguration webConfiguration;

	@Autowired
	private ContactService contactService;

    ContactController(WebConfiguration webConfiguration, UserArgumentResolver userArgumentResolver) {
        this.webConfiguration = webConfiguration;
        this.userArgumentResolver = userArgumentResolver;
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
	
	@GetMapping(
		path = "/api/contacts",
		produces = MediaType.APPLICATION_JSON_VALUE
	)
	@ResponseStatus(code = HttpStatus.OK)
	public WebResponse<List<ContactResponse>> search(
		User user,
		@RequestParam(value = "name", required = false) String name,
		@RequestParam(value = "email", required = false) String email,
		@RequestParam(value = "phone", required = false) String phone,
		@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
		@RequestParam(value = "size", required = false, defaultValue = "10") Integer size
	){
		SearchContactRequest request = SearchContactRequest.builder()
			.page(page)
			.size(size)
			.name(name)
			.email(email)
			.phone(phone)
			.build();
		
		Page<ContactResponse> contactResponses = contactService.search(user, request);
		
		return WebResponse.<List<ContactResponse>>builder()
			.code(HttpStatus.OK.value())
			.message("Contact successfully fetched")
			.data(contactResponses.getContent())
			.paging(PagingResponse.builder()
				.currentPage(contactResponses.getNumber())
				.totalPage(contactResponses.getTotalPages())
				.size(contactResponses.getSize())
				.build()
			)
			.build();
			
	}
}
