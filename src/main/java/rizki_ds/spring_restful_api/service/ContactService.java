package rizki_ds.spring_restful_api.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rizki_ds.spring_restful_api.entity.Contact;
import rizki_ds.spring_restful_api.entity.User;
import rizki_ds.spring_restful_api.model.ContactResponse;
import rizki_ds.spring_restful_api.model.CreateContactRequest;
import rizki_ds.spring_restful_api.model.UpdateContactRequest;
import rizki_ds.spring_restful_api.repository.ContactRepository;

@Service
public class ContactService {

	@Autowired
	private ContactRepository contactRepository;
	
	@Autowired
	private ValidationService validationService;
	
	@Transactional
	public ContactResponse create(User user, CreateContactRequest request) {
		validationService.validate(request);
		
		Contact contact = new Contact();
		
		contact.setId(UUID.randomUUID().toString());
		contact.setFirstName(request.getFirstName());
		contact.setLastName(request.getLastName());
		contact.setEmail(request.getEmail());
		contact.setPhone(request.getPhone());
		contact.setUser(user);
		contactRepository.save(contact);
		
		return this.toContactResponse(contact);
	}
	
	private ContactResponse toContactResponse(Contact contact) {
		return ContactResponse.builder()
			.id(contact.getId())
			.firstName(contact.getFirstName())
			.lastName(contact.getLastName())
			.email(contact.getEmail())
			.phone(contact.getPhone())
			.build();
	}
	
	@Transactional(readOnly = true)
	public ContactResponse get(User user, String contactId) {
		Contact contact = contactRepository.findFirstByUserAndId(user, contactId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found"));
		
		return this.toContactResponse(contact);
	}
	
	@Transactional
	public ContactResponse update(User user, UpdateContactRequest request) {
		validationService.validate(request);
		
		Contact contact = contactRepository.findFirstByUserAndId(user, request.getId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found"));
		
		contact.setFirstName(request.getFirstName());
		contact.setLastName(request.getLastName());
		contact.setEmail(request.getEmail());
		contact.setPhone(request.getPhone());
		contactRepository.save(contact);
		
		return this.toContactResponse(contact);
	}
	
	@Transactional
	public void delete(User user, String contactId) {
		Contact contact = contactRepository.findFirstByUserAndId(user, contactId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found"));
		
		contactRepository.delete(contact);
	}
}
