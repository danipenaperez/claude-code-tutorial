package com.dppware.service.persons.presentation.rest;

import com.dppware.service.persons.application.dto.request.CreatePersonRequest;
import com.dppware.service.persons.application.dto.request.UpdatePersonRequest;
import com.dppware.service.persons.application.dto.response.PersonResponse;
import com.dppware.service.persons.application.service.PersonApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/persons")
public class PersonController {

    private final PersonApplicationService personApplicationService;

    public PersonController(PersonApplicationService personApplicationService) {
        this.personApplicationService = personApplicationService;
    }

    @GetMapping
    public ResponseEntity<List<PersonResponse>> getAllPersons() {
        List<PersonResponse> persons = personApplicationService.getAllPersons();
        return ResponseEntity.ok(persons);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonResponse> getPersonById(@PathVariable Long id) {
        PersonResponse person = personApplicationService.getPersonById(id);
        return ResponseEntity.ok(person);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<PersonResponse> getPersonByEmail(@PathVariable String email) {
        PersonResponse person = personApplicationService.getPersonByEmail(email);
        return ResponseEntity.ok(person);
    }

    @PostMapping
    public ResponseEntity<PersonResponse> createPerson(@Valid @RequestBody CreatePersonRequest request) {
        PersonResponse person = personApplicationService.createPerson(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(person);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonResponse> updatePerson(
        @PathVariable Long id,
        @Valid @RequestBody UpdatePersonRequest request
    ) {
        PersonResponse person = personApplicationService.updatePerson(id, request);
        return ResponseEntity.ok(person);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePerson(@PathVariable Long id) {
        personApplicationService.deletePerson(id);
        return ResponseEntity.noContent().build();
    }
}
