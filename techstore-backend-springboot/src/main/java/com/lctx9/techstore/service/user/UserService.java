package com.lctx9.techstore.service.user;

import com.lctx9.techstore.dto.request.user.AddressRequest;
import com.lctx9.techstore.dto.response.user.AddressResponse;
import com.lctx9.techstore.dto.response.user.UserResponse;
import com.lctx9.techstore.entity.user.User;

import java.util.List;

public interface UserService {
    UserResponse getMyProfile(String email);
    User getUserByEmail(String email);
    
    List<AddressResponse> getMyAddresses(String email);
    AddressResponse addAddress(String email, AddressRequest request);
    AddressResponse updateAddress(String email, Long addressId, AddressRequest request);
    void deleteAddress(String email, Long addressId);
}
