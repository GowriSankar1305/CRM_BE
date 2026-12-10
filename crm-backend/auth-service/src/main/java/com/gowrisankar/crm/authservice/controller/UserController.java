package com.gowrisankar.crm.authservice.controller;

import com.gowrisankar.crm.authservice.dto.CrmUserDto;
import com.gowrisankar.crm.authservice.dto.SuccessResponseDto;
import com.gowrisankar.crm.authservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gowrisankar.crm.authservice.controller.doc.UserControllerDoc;

@RestController
@RequestMapping("/auth/user")
public class UserController implements UserControllerDoc {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<SuccessResponseDto> registerUser(@RequestBody @Valid CrmUserDto userDto) {
        return new ResponseEntity<>(this.userService.registerUser(userDto), HttpStatus.CREATED);
    }
}
