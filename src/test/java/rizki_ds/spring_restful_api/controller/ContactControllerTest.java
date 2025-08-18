package rizki_ds.spring_restful_api.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigInteger;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import rizki_ds.spring_restful_api.entity.Contact;
import rizki_ds.spring_restful_api.entity.User;
import rizki_ds.spring_restful_api.model.ContactResponse;
import rizki_ds.spring_restful_api.model.CreateContactRequest;
import rizki_ds.spring_restful_api.model.UpdateContactRequest;
import rizki_ds.spring_restful_api.model.WebResponse;
import rizki_ds.spring_restful_api.repository.ContactRepository;
import rizki_ds.spring_restful_api.repository.UserRepository;
import rizki_ds.spring_restful_api.security.BCrypt;

@SpringBootTest
@AutoConfigureMockMvc
public class ContactControllerTest {

	@Autowired
	private MockMvc mockMvc;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ContactRepository contactRepository;
	
	@BeforeEach
	void setUp() {
		contactRepository.deleteAll();
		userRepository.deleteAll();
		
		User user = new User();
		user.setUsername("test");
		user.setPassword(BCrypt.hashpw("test", BCrypt.gensalt()));
		user.setName("test");
		user.setToken("test");
		user.setTokenExpiredAt(BigInteger.valueOf(System.currentTimeMillis() + 1_000_000L));
		userRepository.save(user); 
	}
	
	@Test
	void createContactUnauthorized() throws Exception {
		CreateContactRequest request = new CreateContactRequest();
		request.setFirstName("");
		request.setEmail("");
		
		mockMvc.perform(
			post("/api/contacts")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(request))
		).andExpectAll(status().isUnauthorized()
		).andDo(result -> {
			WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			
			assertEquals(response.getCode(), HttpStatus.UNAUTHORIZED.value());
			assertEquals(response.getMessage(), "Unauthenticated");
		});
	}
	
	@Test
	void createContactBadRequest() throws Exception {
		CreateContactRequest request = new CreateContactRequest();
		request.setFirstName("");
		request.setEmail("wrong format");
		
		mockMvc.perform(
			post("/api/contacts")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(request))
			.header("X-Api-Key", "test")
		).andExpectAll(status().isBadRequest()
		).andDo(result -> {
			WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			
			assertEquals(response.getCode(), HttpStatus.BAD_REQUEST.value());
			assertThat(response.getMessage()).contains("firstName: must not be blank");
			assertThat(response.getMessage()).contains("email: must be a well-formed email address");
		});
	}
	
	@Test
	void createContactSuccess() throws Exception {
		CreateContactRequest request = new CreateContactRequest();
		request.setFirstName("test");
		request.setLastName("test");
		request.setEmail("test@mail.com");
		request.setPhone("0831234331");
		
		mockMvc.perform(
			post("/api/contacts")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(request))
			.header("X-Api-Key", "test")
		).andExpectAll(status().isCreated()
		).andDo(result -> {
			WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {});
			
			assertNotNull(response.getCode());
			assertEquals(response.getCode(), HttpStatus.CREATED.value());

			assertNotNull(response.getMessage());
			assertEquals(response.getMessage(), "Contact successfully created");

			assertNotNull(response.getData());
			assertNotNull(response.getData().getId());
			assertNotNull(response.getData().getFirstName());
			assertEquals(response.getData().getFirstName(), "test");
			assertNotNull(response.getData().getLastName());
			assertEquals(response.getData().getLastName(), "test");
			assertNotNull(response.getData().getEmail());
			assertEquals(response.getData().getEmail(), "test@mail.com");
			assertNotNull(response.getData().getPhone());
			assertEquals(response.getData().getPhone(), "0831234331");
			
			Contact contactDb = contactRepository.findById(response.getData().getId()).orElse(null);
			assertNotNull(contactDb);
			assertEquals(contactDb.getId(), contactDb.getId());
			assertEquals(contactDb.getFirstName(), contactDb.getFirstName());
			assertEquals(contactDb.getLastName(), contactDb.getLastName());
			assertEquals(contactDb.getEmail(), contactDb.getEmail());
			assertEquals(contactDb.getPhone(), contactDb.getPhone());
		});
	}
	
	@Test
	void getContactNotFound() throws Exception {
		mockMvc.perform(
			get("/api/contacts/123123123")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.header("X-Api-Key", "test")
		).andExpectAll(status().isNotFound()
		).andDo(result -> {
			WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			
			assertEquals(response.getCode(), HttpStatus.NOT_FOUND.value());
		});
	}
	
	@Test
	void getContactSuccess() throws Exception {
		User user = userRepository.findById("test").orElseThrow();
		
		Contact contact = new Contact();
		contact.setId(UUID.randomUUID().toString());
		contact.setUser(user);
		contact.setFirstName("John");
		contact.setLastName("Doe");
		contact.setEmail("john@doe.com");
		contact.setPhone("0812345678");
		contactRepository.save(contact);
		
		mockMvc.perform(
			get("/api/contacts/" + contact.getId())
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.header("X-Api-Key", "test")
		).andExpectAll(status().isOk()
		).andDo(result -> {
			WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			
			assertEquals(response.getCode(), HttpStatus.OK.value());
			assertEquals(response.getMessage(), "Contact successfully fetched");
			
			assertNotNull(response.getData());
			assertNotNull(response.getData().getId());
			assertEquals(response.getData().getId(), contact.getId());
			assertNotNull(response.getData().getFirstName());
			assertEquals(response.getData().getFirstName(), "John");
			assertNotNull(response.getData().getLastName());
			assertEquals(response.getData().getLastName(), "Doe");
			assertNotNull(response.getData().getEmail());
			assertEquals(response.getData().getEmail(), "john@doe.com");
			assertNotNull(response.getData().getPhone());
			assertEquals(response.getData().getPhone(), "0812345678");
		});
	}
	
	@Test
	void updateContactBadRequest() throws Exception {
		UpdateContactRequest request = new UpdateContactRequest();
		request.setFirstName("");
		request.setEmail("wrong format");
		
		mockMvc.perform(
			put("/api/contacts/12345")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(request))
			.header("X-Api-Key", "test")
		).andExpectAll(status().isBadRequest()
		).andDo(result -> {
			WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			
			assertEquals(response.getCode(), HttpStatus.BAD_REQUEST.value());
			assertThat(response.getMessage()).contains("firstName: must not be blank");
			assertThat(response.getMessage()).contains("email: must be a well-formed email address");
		});
	}
	
	@Test
	void updateContactNotFound() throws Exception {
		UpdateContactRequest request = new UpdateContactRequest();
		request.setFirstName("John");
		request.setEmail("john@doe.com");
		
		mockMvc.perform(
			put("/api/contacts/12345")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(request))
			.header("X-Api-Key", "test")
		).andExpectAll(status().isNotFound()
		).andDo(result -> {
			WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			
			assertEquals(response.getCode(), HttpStatus.NOT_FOUND.value());
			assertEquals(response.getMessage(), "Contact not found");
		});
	}
	
	@Test
	void updateContactSuccess() throws Exception {
		User user = userRepository.findById("test").orElseThrow();
		
		Contact contact = new Contact();
		contact.setId(UUID.randomUUID().toString());
		contact.setUser(user);
		contact.setFirstName("John");
		contact.setLastName("Doe");
		contact.setEmail("john@doe.com");
		contact.setPhone("0812345678");
		contactRepository.save(contact);

		UpdateContactRequest request = new UpdateContactRequest();
		request.setFirstName("updated");
		request.setLastName("updated");
		request.setEmail("updated@mail.com");
		request.setPhone("0831234331");
		
		mockMvc.perform(
			put("/api/contacts/" + contact.getId())
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(request))
			.header("X-Api-Key", "test")
		).andExpectAll(status().isOk()
		).andDo(result -> {
			WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {});
			
			assertNotNull(response.getCode());
			assertEquals(response.getCode(), HttpStatus.OK.value());

			assertNotNull(response.getMessage());
			assertEquals(response.getMessage(), "Contact successfully updated");

			assertNotNull(response.getData());
			assertNotNull(response.getData().getId());
			assertEquals(response.getData().getId(), contact.getId());
			assertNotNull(response.getData().getFirstName());
			assertEquals(response.getData().getFirstName(), request.getFirstName());
			assertNotNull(response.getData().getLastName());
			assertEquals(response.getData().getLastName(), request.getLastName());
			assertNotNull(response.getData().getEmail());
			assertEquals(response.getData().getEmail(), request.getEmail());
			assertNotNull(response.getData().getPhone());
			assertEquals(response.getData().getPhone(), request.getPhone());
		});
	}
	
	@Test
	void deleteContactNotFound() throws Exception {
		mockMvc.perform(
			delete("/api/contacts/12345")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.header("X-Api-Key", "test")
		).andExpectAll(status().isNotFound()
		).andDo(result -> {
			WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			
			assertEquals(response.getCode(), HttpStatus.NOT_FOUND.value());
			assertEquals(response.getMessage(), "Contact not found");
		});
	}
	
	@Test
	void deleteContactSuccess() throws Exception {
		User user = userRepository.findById("test").orElseThrow();
		
		Contact contact = new Contact();
		contact.setId(UUID.randomUUID().toString());
		contact.setUser(user);
		contact.setFirstName("John");
		contact.setLastName("Doe");
		contact.setEmail("john@doe.com");
		contact.setPhone("0812345678");
		contactRepository.save(contact);
		
		mockMvc.perform(
			delete("/api/contacts/" + contact.getId())
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.header("X-Api-Key", "test")
		).andExpectAll(status().isOk()
		).andDo(result -> {
			WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			
			assertEquals(response.getCode(), HttpStatus.OK.value());
			assertEquals(response.getMessage(), "Contact successfully deleted");
		});
	}
	
	@Test
	void searchContactNotFound() throws Exception {
		mockMvc.perform(
			get("/api/contacts")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.header("X-Api-Key", "test")
		).andExpectAll(status().isOk()
		).andDo(result -> {
			WebResponse<List<ContactResponse>> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<List<ContactResponse>>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			assertNotNull(response.getData());
			assertNotNull(response.getPaging());
			
			assertEquals(response.getCode(), HttpStatus.OK.value());
			assertEquals(response.getMessage(), "Contact successfully fetched");
			assertEquals(response.getData().size(), 0);
			assertEquals(response.getPaging().getCurrentPage(), 0);
			assertEquals(response.getPaging().getTotalPage(), 0);
			assertEquals(response.getPaging().getSize(), 10);
		});
	}
	
	@Test
	void searchSuccess() throws Exception {
		User user = userRepository.findById("test").orElseThrow();
		
		for (int i = 0; i < 100; i++) {
			Contact contact = new Contact();
			contact.setId(UUID.randomUUID().toString());
			contact.setUser(user);
			contact.setFirstName("John" + i);
			contact.setLastName("Doe");
			contact.setEmail("john@doe.com");
			contact.setPhone("0812345678");
			contactRepository.save(contact);
		}

		mockMvc.perform(
			get("/api/contacts")
			.queryParam("name", "John")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.header("X-Api-Key", "test")
		).andExpectAll(status().isOk()
		).andDo(result -> {
			WebResponse<List<ContactResponse>> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<List<ContactResponse>>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			assertNotNull(response.getData());
			assertNotNull(response.getPaging());
			
			assertEquals(response.getCode(), HttpStatus.OK.value());
			assertEquals(response.getMessage(), "Contact successfully fetched");
			assertEquals(response.getData().size(), 10);
			assertEquals(response.getPaging().getCurrentPage(), 0);
			assertEquals(response.getPaging().getTotalPage(), 10);
			assertEquals(response.getPaging().getSize(), 10);
		});
		
		mockMvc.perform(
			get("/api/contacts")
			.queryParam("name", "Doe")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.header("X-Api-Key", "test")
		).andExpectAll(status().isOk()
		).andDo(result -> {
			WebResponse<List<ContactResponse>> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<List<ContactResponse>>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			assertNotNull(response.getData());
			assertNotNull(response.getPaging());
			
			assertEquals(response.getCode(), HttpStatus.OK.value());
			assertEquals(response.getMessage(), "Contact successfully fetched");
			assertEquals(response.getData().size(), 10);
			assertEquals(response.getPaging().getCurrentPage(), 0);
			assertEquals(response.getPaging().getTotalPage(), 10);
			assertEquals(response.getPaging().getSize(), 10);
		});
		
		mockMvc.perform(
			get("/api/contacts")
			.queryParam("email", "@doe.com")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.header("X-Api-Key", "test")
		).andExpectAll(status().isOk()
		).andDo(result -> {
			WebResponse<List<ContactResponse>> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<List<ContactResponse>>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			assertNotNull(response.getData());
			assertNotNull(response.getPaging());
			
			assertEquals(response.getCode(), HttpStatus.OK.value());
			assertEquals(response.getMessage(), "Contact successfully fetched");
			assertEquals(response.getData().size(), 10);
			assertEquals(response.getPaging().getCurrentPage(), 0);
			assertEquals(response.getPaging().getTotalPage(), 10);
			assertEquals(response.getPaging().getSize(), 10);
		});
		
		mockMvc.perform(
			get("/api/contacts")
			.queryParam("phone", "123456")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.header("X-Api-Key", "test")
		).andExpectAll(status().isOk()
		).andDo(result -> {
			WebResponse<List<ContactResponse>> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<List<ContactResponse>>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			assertNotNull(response.getData());
			assertNotNull(response.getPaging());
			
			assertEquals(response.getCode(), HttpStatus.OK.value());
			assertEquals(response.getMessage(), "Contact successfully fetched");
			assertEquals(response.getData().size(), 10);
			assertEquals(response.getPaging().getCurrentPage(), 0);
			assertEquals(response.getPaging().getTotalPage(), 10);
			assertEquals(response.getPaging().getSize(), 10);
		});
		
		mockMvc.perform(
			get("/api/contacts")
			.queryParam("phone", "123456")
			.queryParam("page", "1000")
			.accept(MediaType.APPLICATION_JSON)
			.contentType(MediaType.APPLICATION_JSON)
			.header("X-Api-Key", "test")
		).andExpectAll(status().isOk()
		).andDo(result -> {
			WebResponse<List<ContactResponse>> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<List<ContactResponse>>>() {});
			
			assertNotNull(response.getCode());
			assertNotNull(response.getMessage());
			assertNotNull(response.getData());
			assertNotNull(response.getPaging());
			
			assertEquals(response.getCode(), HttpStatus.OK.value());
			assertEquals(response.getMessage(), "Contact successfully fetched");
			assertEquals(response.getData().size(), 0);
			assertEquals(response.getPaging().getCurrentPage(), 1000);
			assertEquals(response.getPaging().getTotalPage(), 10);
			assertEquals(response.getPaging().getSize(), 10);
		});
	}
}
