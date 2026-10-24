package com.example.group_chat.user.service;

import ch.qos.logback.classic.spi.IThrowableProxy;
import com.example.group_chat.auth.dto.UserDto;
import com.example.group_chat.exception.ResourceNotFoundException;
import com.example.group_chat.user.dto.UpdateProfileRequest;
import com.example.group_chat.user.entity.User;
import com.example.group_chat.user.repo.UserRepository;
import com.example.group_chat.util.AppUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;
    private final ModelMapper mapper;
    @Override
    public User getUserById(Long userId) {
        return userRepository.findById(userId).orElseThrow(()-> new ResourceNotFoundException("user with this id is not found"));
    }

    @Override
    public UserDto getUserProfile() {
        User user = AppUtils.getCurrentUsr();
        log.info("Getting the profile for user with id: {}", user.getId());
        return mapper.map(user , UserDto.class);
    }

    @Override
    public UserDto updateProfile(UpdateProfileRequest updateProfileRequest) {
        User user = AppUtils.getCurrentUsr();
        if(updateProfileRequest.getName() != null) user.setName(updateProfileRequest.getName());
        if(updateProfileRequest.getBio() != null) user.setBio(updateProfileRequest.getBio());
        if(updateProfileRequest.getProfileImageUrl() != null) user.setProfileImageUrl(updateProfileRequest.getProfileImageUrl());
        userRepository.save(user);
        log.info(
                "Updating profile for user with ID: {}",
                user.getId()
        );
        return mapper.map(user , UserDto.class);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Invalid email or password"
                        )
                );
    }

}
