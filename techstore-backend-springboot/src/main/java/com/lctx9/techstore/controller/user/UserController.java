package com.lctx9.techstore.controller.user;

import com.lctx9.techstore.dto.request.user.AddressRequest;
import com.lctx9.techstore.dto.response.user.AddressResponse;
import com.lctx9.techstore.dto.response.user.UserResponse;
import com.lctx9.techstore.service.user.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(Principal principal) {
        return ResponseEntity.ok(userService.getMyProfile(principal.getName()));
    }

    @GetMapping("/addresses")
    public ResponseEntity<List<AddressResponse>> getMyAddresses(Principal principal) {
        return ResponseEntity.ok(userService.getMyAddresses(principal.getName()));
    }

    @PostMapping("/addresses")
    public ResponseEntity<AddressResponse> addAddress(
            Principal principal,
            @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.addAddress(principal.getName(), request));
    }

    @PutMapping("/addresses/{id}")
    public ResponseEntity<AddressResponse> updateAddress(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(userService.updateAddress(principal.getName(), id, request));
    }

    @DeleteMapping("/addresses/{id}")
    public ResponseEntity<Void> deleteAddress(Principal principal, @PathVariable Long id) {
        userService.deleteAddress(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
