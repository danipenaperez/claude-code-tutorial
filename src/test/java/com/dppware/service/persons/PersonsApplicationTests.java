package com.dppware.service.persons;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.dppware.service.persons.application.dto.request.AddressDto;
import com.dppware.service.persons.application.dto.request.CreatePersonRequest;
import com.dppware.service.persons.application.dto.request.UpdatePersonRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class PersonsApplicationTests {

	@Autowired
	private WebApplicationContext webApplicationContext;

	private final ObjectMapper objectMapper = new ObjectMapper();

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void shouldGetAllPersons() throws Exception {
		mockMvc.perform(get("/api/persons"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$", hasSize(5)))
			.andExpect(jsonPath("$[0].firstName", is("John")))
			.andExpect(jsonPath("$[0].lastName", is("Doe")))
			.andExpect(jsonPath("$[0].email", is("john.doe@example.com")))
			.andExpect(jsonPath("$[0].fullName", is("John Doe")))
			.andExpect(jsonPath("$[0].address.street", is("123 Main St")))
			.andExpect(jsonPath("$[0].address.city", is("New York")))
			.andExpect(jsonPath("$[0].address.state", is("NY")))
			.andExpect(jsonPath("$[0].address.postalCode", is("10001")))
			.andExpect(jsonPath("$[0].address.country", is("USA")))
			.andExpect(jsonPath("$[0].createdAt", notNullValue()))
			.andExpect(jsonPath("$[0].updatedAt", notNullValue()));
	}

	@Test
	void shouldGetPersonById() throws Exception {
		mockMvc.perform(get("/api/persons/1"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.id", is(1)))
			.andExpect(jsonPath("$.firstName", is("John")))
			.andExpect(jsonPath("$.lastName", is("Doe")))
			.andExpect(jsonPath("$.email", is("john.doe@example.com")))
			.andExpect(jsonPath("$.phoneNumber", is("+15550101")))
			.andExpect(jsonPath("$.fullName", is("John Doe")))
			.andExpect(jsonPath("$.address.street", is("123 Main St")))
			.andExpect(jsonPath("$.address.city", is("New York")));
	}

	@Test
	void shouldReturnBadRequestWhenPersonIdNotFound() throws Exception {
		mockMvc.perform(get("/api/persons/999"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message", containsString("not found")));
	}

	@Test
	void shouldGetPersonByEmail() throws Exception {
		mockMvc.perform(get("/api/persons/email/jane.smith@example.com"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.firstName", is("Jane")))
			.andExpect(jsonPath("$.lastName", is("Smith")))
			.andExpect(jsonPath("$.email", is("jane.smith@example.com")))
			.andExpect(jsonPath("$.phoneNumber", is("+15550102")));
	}

	@Test
	void shouldReturnBadRequestWhenEmailNotFound() throws Exception {
		mockMvc.perform(get("/api/persons/email/nonexistent@example.com"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message", containsString("not found")));
	}

	@Test
	void shouldCreatePersonWithValidData() throws Exception {
		AddressDto address = new AddressDto(
			"789 New St",
			"Boston",
			"MA",
			"02101",
			"USA"
		);

		CreatePersonRequest request = new CreatePersonRequest(
			"Alice",
			"Johnson",
			"alice.johnson@example.com",
			"+15550199",
			address
		);

		mockMvc.perform(post("/api/persons")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id", notNullValue()))
			.andExpect(jsonPath("$.firstName", is("Alice")))
			.andExpect(jsonPath("$.lastName", is("Johnson")))
			.andExpect(jsonPath("$.email", is("alice.johnson@example.com")))
			.andExpect(jsonPath("$.phoneNumber", is("+15550199")))
			.andExpect(jsonPath("$.fullName", is("Alice Johnson")))
			.andExpect(jsonPath("$.address.street", is("789 New St")))
			.andExpect(jsonPath("$.address.city", is("Boston")))
			.andExpect(jsonPath("$.address.state", is("MA")))
			.andExpect(jsonPath("$.address.postalCode", is("02101")))
			.andExpect(jsonPath("$.address.country", is("USA")))
			.andExpect(jsonPath("$.createdAt", notNullValue()))
			.andExpect(jsonPath("$.updatedAt", notNullValue()));
	}

	@Test
	void shouldReturnValidationErrorWhenCreatingPersonWithInvalidEmail() throws Exception {
		AddressDto address = new AddressDto(
			"789 New St",
			"Boston",
			"MA",
			"02101",
			"USA"
		);

		CreatePersonRequest request = new CreatePersonRequest(
			"Alice",
			"Johnson",
			"invalid-email",
			"+15550199",
			address
		);

		mockMvc.perform(post("/api/persons")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message", is("Validation failed")))
			.andExpect(jsonPath("$.errors.email", notNullValue()));
	}

	@Test
	void shouldReturnValidationErrorWhenCreatingPersonWithMissingRequiredFields() throws Exception {
		CreatePersonRequest request = new CreatePersonRequest(
			"",
			"",
			"",
			null,
			null
		);

		mockMvc.perform(post("/api/persons")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message", is("Validation failed")))
			.andExpect(jsonPath("$.errors.firstName", notNullValue()))
			.andExpect(jsonPath("$.errors.lastName", notNullValue()))
			.andExpect(jsonPath("$.errors.email", notNullValue()));
	}

	@Test
	void shouldReturnBadRequestWhenCreatingPersonWithDuplicateEmail() throws Exception {
		AddressDto address = new AddressDto(
			"789 New St",
			"Boston",
			"MA",
			"02101",
			"USA"
		);

		CreatePersonRequest request = new CreatePersonRequest(
			"Alice",
			"Johnson",
			"john.doe@example.com",
			"+15550199",
			address
		);

		mockMvc.perform(post("/api/persons")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message", containsString("already exists")));
	}

	@Test
	void shouldUpdatePersonWithValidData() throws Exception {
		AddressDto newAddress = new AddressDto(
			"999 Updated St",
			"Seattle",
			"WA",
			"98101",
			"USA"
		);

		UpdatePersonRequest request = new UpdatePersonRequest(
			"John",
			"Updated",
			"john.updated@example.com",
			"+15550999",
			newAddress
		);

		mockMvc.perform(put("/api/persons/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id", is(1)))
			.andExpect(jsonPath("$.firstName", is("John")))
			.andExpect(jsonPath("$.lastName", is("Updated")))
			.andExpect(jsonPath("$.email", is("john.updated@example.com")))
			.andExpect(jsonPath("$.phoneNumber", is("+15550999")))
			.andExpect(jsonPath("$.fullName", is("John Updated")))
			.andExpect(jsonPath("$.address.street", is("999 Updated St")))
			.andExpect(jsonPath("$.address.city", is("Seattle")))
			.andExpect(jsonPath("$.address.state", is("WA")));
	}

	@Test
	void shouldUpdatePersonPartially() throws Exception {
		UpdatePersonRequest request = new UpdatePersonRequest(
			null,
			null,
			"john.newemail@example.com",
			null,
			null
		);

		mockMvc.perform(put("/api/persons/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id", is(1)))
			.andExpect(jsonPath("$.firstName", is("John")))
			.andExpect(jsonPath("$.lastName", is("Doe")))
			.andExpect(jsonPath("$.email", is("john.newemail@example.com")));
	}

	@Test
	void shouldReturnBadRequestWhenUpdatingNonExistentPerson() throws Exception {
		UpdatePersonRequest request = new UpdatePersonRequest(
			"John",
			"Updated",
			"john.updated@example.com",
			null,
			null
		);

		mockMvc.perform(put("/api/persons/999")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message", containsString("not found")));
	}

	@Test
	void shouldReturnBadRequestWhenUpdatingWithDuplicateEmail() throws Exception {
		UpdatePersonRequest request = new UpdatePersonRequest(
			null,
			null,
			"jane.smith@example.com",
			null,
			null
		);

		mockMvc.perform(put("/api/persons/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message", containsString("already exists")));
	}

	@Test
	void shouldDeletePerson() throws Exception {
		mockMvc.perform(delete("/api/persons/1"))
			.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/persons/1"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message", containsString("not found")));
	}

	@Test
	void shouldReturnBadRequestWhenDeletingNonExistentPerson() throws Exception {
		mockMvc.perform(delete("/api/persons/999"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message", containsString("not found")));
	}

	@Test
	void shouldValidatePhoneNumberFormat() throws Exception {
		AddressDto address = new AddressDto(
			"789 New St",
			"Boston",
			"MA",
			"02101",
			"USA"
		);

		CreatePersonRequest request = new CreatePersonRequest(
			"Alice",
			"Johnson",
			"alice@example.com",
			"invalid-phone",
			address
		);

		mockMvc.perform(post("/api/persons")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message", is("Validation failed")))
			.andExpect(jsonPath("$.errors.phoneNumber", notNullValue()));
	}

	@Test
	void shouldValidateAddressRequiredFields() throws Exception {
		AddressDto invalidAddress = new AddressDto(
			"",
			"",
			"MA",
			"02101",
			""
		);

		CreatePersonRequest request = new CreatePersonRequest(
			"Alice",
			"Johnson",
			"alice@example.com",
			"+15550199",
			invalidAddress
		);

		mockMvc.perform(post("/api/persons")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message", is("Validation failed")))
			.andExpect(jsonPath("$.errors['address.street']", notNullValue()))
			.andExpect(jsonPath("$.errors['address.city']", notNullValue()))
			.andExpect(jsonPath("$.errors['address.country']", notNullValue()));
	}

	@Test
	void shouldCreatePersonWithoutOptionalFields() throws Exception {
		AddressDto address = new AddressDto(
			"789 New St",
			"Boston",
			null,
			null,
			"USA"
		);

		CreatePersonRequest request = new CreatePersonRequest(
			"Bob",
			"Wilson",
			"bob.wilson@example.com",
			null,
			address
		);

		mockMvc.perform(post("/api/persons")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.firstName", is("Bob")))
			.andExpect(jsonPath("$.lastName", is("Wilson")))
			.andExpect(jsonPath("$.email", is("bob.wilson@example.com")))
			.andExpect(jsonPath("$.phoneNumber").doesNotExist())
			.andExpect(jsonPath("$.address.street", is("789 New St")))
			.andExpect(jsonPath("$.address.city", is("Boston")))
			.andExpect(jsonPath("$.address.state").doesNotExist())
			.andExpect(jsonPath("$.address.postalCode").doesNotExist())
			.andExpect(jsonPath("$.address.country", is("USA")));
	}

	@Test
	void shouldNormalizeEmailToLowerCase() throws Exception {
		AddressDto address = new AddressDto(
			"789 New St",
			"Boston",
			"MA",
			"02101",
			"USA"
		);

		CreatePersonRequest request = new CreatePersonRequest(
			"Alice",
			"Johnson",
			"ALICE.JOHNSON@EXAMPLE.COM",
			"+15550199",
			address
		);

		mockMvc.perform(post("/api/persons")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.email", is("alice.johnson@example.com")));
	}
}
